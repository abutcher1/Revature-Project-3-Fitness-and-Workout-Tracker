import { isAxiosError } from 'axios'
import { apiClient } from './client.ts'
import type {
  ExerciseLog,
  ExerciseLogInput,
  ProblemDetail,
  WorkoutOption,
} from '../types/exerciseLog.ts'

/**
 * Exercise Log API.
 *
 * Every exported function either talks to the real Spring Boot API (through the
 * shared `apiClient`, which owns the base URL and auth) or to a localStorage-backed
 * mock, depending on USE_MOCK. Components never need to know which.
 */

/**
 * Single switch between mock data and the live API.
 * Defaults to the mock; set `VITE_USE_MOCK_EXERCISES=false` to use the real API.
 *
 * TODO: Flip default / remove mock once Person A merges login UI and client.ts JWT interceptor
 */
export const USE_MOCK = import.meta.env.VITE_USE_MOCK_EXERCISES !== 'false'

// ---------------------------------------------------------------------------
// Errors
// ---------------------------------------------------------------------------

/** Error with a user-presentable message plus any per-field validation messages. */
export class ExerciseLogApiError extends Error {
  status?: number
  /** Field name -> message, from the backend's ProblemDetail `errors` map. */
  fieldErrors: Record<string, string>

  constructor(message: string, status?: number, fieldErrors: Record<string, string> = {}) {
    super(message)
    this.name = 'ExerciseLogApiError'
    this.status = status
    this.fieldErrors = fieldErrors
  }
}

/** Turns anything thrown by axios into an ExerciseLogApiError (parsing RFC 9457 ProblemDetail). */
export function toApiError(err: unknown): ExerciseLogApiError {
  if (err instanceof ExerciseLogApiError) return err

  if (isAxiosError(err)) {
    if (!err.response) {
      return new ExerciseLogApiError(
        'Cannot reach the server. Check that the backend is running.',
      )
    }
    const { status } = err.response
    const problem = (err.response.data ?? {}) as ProblemDetail
    const fieldErrors =
      problem.errors && typeof problem.errors === 'object' ? problem.errors : {}

    let message: string
    if (status === 401) message = 'Your session has expired. Please log in again.'
    else if (status === 403) message = 'You do not have permission to do that.'
    else if (typeof problem.detail === 'string' && problem.detail) message = problem.detail
    else message = `Request failed (${status}).`

    return new ExerciseLogApiError(message, status, fieldErrors)
  }

  return new ExerciseLogApiError(err instanceof Error ? err.message : 'Something went wrong.')
}

async function live<T>(request: () => Promise<T>): Promise<T> {
  try {
    return await request()
  } catch (err) {
    throw toApiError(err)
  }
}

// ---------------------------------------------------------------------------
// Live API (Spring Boot, paths are relative to apiClient's baseURL '/api')
// ---------------------------------------------------------------------------

/** Backend ExerciseLogResponse: `notes` can be null. */
type ExerciseLogDto = Omit<ExerciseLog, 'notes'> & { notes: string | null }

const fromDto = (dto: ExerciseLogDto): ExerciseLog => ({ ...dto, notes: dto.notes ?? '' })

/** Request body without the workout id, which create sends in the URL instead. */
const toCreateBody = (input: ExerciseLogInput) => ({
  exerciseName: input.exerciseName,
  sets: input.sets,
  reps: input.reps,
  weightLbs: input.weightLbs,
  notes: input.notes,
})

async function liveGetWorkouts(): Promise<WorkoutOption[]> {
  const { data } = await apiClient.get<WorkoutOption[]>('/workouts')
  return data
    .map(({ id, name, workoutDate }) => ({ id, name, workoutDate }))
    .sort((a, b) => (b.workoutDate ?? '').localeCompare(a.workoutDate ?? ''))
}

async function liveGetExerciseLogs(workoutId?: number): Promise<ExerciseLog[]> {
  const url = workoutId === undefined ? '/exercises' : `/workouts/${workoutId}/exercises`
  const { data } = await apiClient.get<ExerciseLogDto[]>(url)
  return data.map(fromDto)
}

async function liveCreate(workoutId: number, input: ExerciseLogInput): Promise<ExerciseLog> {
  const { data } = await apiClient.post<ExerciseLogDto>(
    `/workouts/${workoutId}/exercises`,
    toCreateBody(input),
  )
  return fromDto(data)
}

async function liveUpdate(id: number, input: ExerciseLogInput): Promise<ExerciseLog> {
  const { data } = await apiClient.put<ExerciseLogDto>(`/exercises/${id}`, input)
  return fromDto(data)
}

async function liveDelete(id: number): Promise<void> {
  await apiClient.delete(`/exercises/${id}`)
}

// ---------------------------------------------------------------------------
// Mock implementation (localStorage so edits survive a refresh during demos)
// ---------------------------------------------------------------------------

// v2: the field `weight` was renamed to `weightLbs`, so old v1 data is ignored.
const STORAGE_KEY = 'exerciseLog.mock.v2'
const LATENCY_MS = 300

const MOCK_WORKOUTS: WorkoutOption[] = [
  { id: 1, name: 'Push Day', workoutDate: '2026-12-29' },
  { id: 2, name: 'Pull Day', workoutDate: '2026-12-30' },
  { id: 3, name: 'Leg Day', workoutDate: '2026-12-31' },
]

const SEED_DATA: ExerciseLog[] = [
  { id: 1, workoutId: 1, workoutName: 'Push Day', exerciseName: 'Barbell Bench Press', sets: 4, reps: 8, weightLbs: 135, notes: 'Felt strong. Try 140 next week.' },
  { id: 2, workoutId: 1, workoutName: 'Push Day', exerciseName: 'Overhead Press', sets: 3, reps: 10, weightLbs: 75, notes: '' },
  { id: 3, workoutId: 1, workoutName: 'Push Day', exerciseName: 'Push-Ups', sets: 3, reps: 15, weightLbs: 0, notes: 'Bodyweight finisher.' },
  { id: 4, workoutId: 2, workoutName: 'Pull Day', exerciseName: 'Deadlift', sets: 3, reps: 5, weightLbs: 225, notes: 'Keep back neutral.' },
  { id: 5, workoutId: 2, workoutName: 'Pull Day', exerciseName: 'Lat Pulldown', sets: 4, reps: 12, weightLbs: 100, notes: '' },
  { id: 6, workoutId: 3, workoutName: 'Leg Day', exerciseName: 'Back Squat', sets: 5, reps: 5, weightLbs: 185, notes: 'Depth was good on all sets.' },
  { id: 7, workoutId: 3, workoutName: 'Leg Day', exerciseName: 'Romanian Deadlift', sets: 3, reps: 10, weightLbs: 135, notes: '' },
]

const delay = (ms: number = LATENCY_MS) =>
  new Promise<void>((resolve) => setTimeout(resolve, ms))

const notFound = (what: string) => new ExerciseLogApiError(`${what} not found.`, 404)

function mockWorkoutName(workoutId: number): string {
  const workout = MOCK_WORKOUTS.find((w) => w.id === workoutId)
  if (!workout) throw notFound('Workout')
  return workout.name
}

function readStore(): ExerciseLog[] {
  try {
    const raw = localStorage.getItem(STORAGE_KEY)
    if (raw) {
      const parsed: unknown = JSON.parse(raw)
      if (Array.isArray(parsed)) return parsed as ExerciseLog[]
    }
  } catch {
    // Corrupt or unavailable storage: fall through and reseed.
  }
  writeStore(SEED_DATA)
  return [...SEED_DATA]
}

function writeStore(logs: ExerciseLog[]): void {
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(logs))
  } catch {
    throw new ExerciseLogApiError('Could not save changes to local storage.')
  }
}

async function mockGetWorkouts(): Promise<WorkoutOption[]> {
  await delay()
  return [...MOCK_WORKOUTS]
}

async function mockGetExerciseLogs(workoutId?: number): Promise<ExerciseLog[]> {
  await delay()
  const logs = readStore()
  return workoutId === undefined ? logs : logs.filter((l) => l.workoutId === workoutId)
}

async function mockCreate(workoutId: number, input: ExerciseLogInput): Promise<ExerciseLog> {
  await delay()
  const logs = readStore()
  const created: ExerciseLog = {
    exerciseName: input.exerciseName,
    sets: input.sets,
    reps: input.reps,
    weightLbs: input.weightLbs,
    notes: input.notes,
    id: logs.reduce((max, l) => Math.max(max, l.id), 0) + 1,
    workoutId,
    workoutName: mockWorkoutName(workoutId),
  }
  writeStore([...logs, created])
  return created
}

async function mockUpdate(id: number, input: ExerciseLogInput): Promise<ExerciseLog> {
  await delay()
  const logs = readStore()
  const existing = logs.find((l) => l.id === id)
  if (!existing) throw notFound('Exercise')
  const workoutId = input.workoutId ?? existing.workoutId
  const updated: ExerciseLog = {
    exerciseName: input.exerciseName,
    sets: input.sets,
    reps: input.reps,
    weightLbs: input.weightLbs,
    notes: input.notes,
    id,
    workoutId,
    workoutName: mockWorkoutName(workoutId),
  }
  writeStore(logs.map((l) => (l.id === id ? updated : l)))
  return updated
}

async function mockDelete(id: number): Promise<void> {
  await delay()
  const logs = readStore()
  if (!logs.some((l) => l.id === id)) throw notFound('Exercise')
  writeStore(logs.filter((l) => l.id !== id))
}

// ---------------------------------------------------------------------------
// Public API used by the page
// ---------------------------------------------------------------------------

/** Workouts to choose from. Live: GET /api/workouts (read-only). */
export function getWorkouts(): Promise<WorkoutOption[]> {
  return USE_MOCK ? mockGetWorkouts() : live(liveGetWorkouts)
}

/**
 * The current user's exercises, or just one workout's when `workoutId` is given.
 * Live: GET /api/exercises or GET /api/workouts/{workoutId}/exercises
 */
export function getExerciseLogs(workoutId?: number): Promise<ExerciseLog[]> {
  return USE_MOCK ? mockGetExerciseLogs(workoutId) : live(() => liveGetExerciseLogs(workoutId))
}

/** Live: POST /api/workouts/{workoutId}/exercises */
export function createExerciseLog(
  workoutId: number,
  input: ExerciseLogInput,
): Promise<ExerciseLog> {
  return USE_MOCK ? mockCreate(workoutId, input) : live(() => liveCreate(workoutId, input))
}

/** Live: PUT /api/exercises/{id}. Set `input.workoutId` to move it to another workout. */
export function updateExerciseLog(id: number, input: ExerciseLogInput): Promise<ExerciseLog> {
  return USE_MOCK ? mockUpdate(id, input) : live(() => liveUpdate(id, input))
}

/** Live: DELETE /api/exercises/{id} */
export function deleteExerciseLog(id: number): Promise<void> {
  return USE_MOCK ? mockDelete(id) : live(() => liveDelete(id))
}
