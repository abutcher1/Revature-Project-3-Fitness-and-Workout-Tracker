import type {
  ExerciseLog,
  ExerciseLogInput,
  WorkoutOption,
} from '../types/exerciseLog.ts'

/**
 * Mock Exercise Log service.
 *
 * Data lives in localStorage so changes survive a page refresh during demos.
 * Every function is async and has the same signature a real REST implementation
 * would have, so swapping in `apiClient` calls later only touches this file.
 */

const STORAGE_KEY = 'exerciseLog.mock.v1'
const LATENCY_MS = 300

// TODO: Replace with client.ts REST call — workouts will come from the Workout
// endpoint (e.g. GET /api/workouts) once that entity is merged.
export const WORKOUT_OPTIONS: WorkoutOption[] = [
  { id: 1, name: 'Push Day' },
  { id: 2, name: 'Pull Day' },
  { id: 3, name: 'Leg Day' },
]

const SEED_DATA: ExerciseLog[] = [
  { id: 1, workoutId: 1, workoutName: 'Push Day', exerciseName: 'Barbell Bench Press', sets: 4, reps: 8, weight: 135, notes: 'Felt strong. Try 140 next week.' },
  { id: 2, workoutId: 1, workoutName: 'Push Day', exerciseName: 'Overhead Press', sets: 3, reps: 10, weight: 75, notes: '' },
  { id: 3, workoutId: 1, workoutName: 'Push Day', exerciseName: 'Push-Ups', sets: 3, reps: 15, weight: 0, notes: 'Bodyweight finisher.' },
  { id: 4, workoutId: 2, workoutName: 'Pull Day', exerciseName: 'Deadlift', sets: 3, reps: 5, weight: 225, notes: 'Keep back neutral.' },
  { id: 5, workoutId: 2, workoutName: 'Pull Day', exerciseName: 'Lat Pulldown', sets: 4, reps: 12, weight: 100, notes: '' },
  { id: 6, workoutId: 3, workoutName: 'Leg Day', exerciseName: 'Back Squat', sets: 5, reps: 5, weight: 185, notes: 'Depth was good on all sets.' },
  { id: 7, workoutId: 3, workoutName: 'Leg Day', exerciseName: 'Romanian Deadlift', sets: 3, reps: 10, weight: 135, notes: '' },
]

const delay = (ms: number = LATENCY_MS) =>
  new Promise<void>((resolve) => setTimeout(resolve, ms))

function workoutNameFor(workoutId: number): string {
  const workout = WORKOUT_OPTIONS.find((w) => w.id === workoutId)
  if (!workout) throw new Error(`Workout ${workoutId} not found`)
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
    throw new Error('Could not save changes to local storage.')
  }
}

/**
 * List all exercise logs, optionally for one workout.
 * TODO: Replace with client.ts REST call: GET /api/workouts/{workoutId}/exercises
 * (one call per workout, or a combined endpoint if the backend adds one).
 */
export async function getExerciseLogs(workoutId?: number): Promise<ExerciseLog[]> {
  await delay()
  const logs = readStore()
  return workoutId === undefined ? logs : logs.filter((l) => l.workoutId === workoutId)
}

/**
 * Create an exercise under a workout.
 * TODO: Replace with client.ts REST call: POST /api/workouts/{workoutId}/exercises
 */
export async function createExerciseLog(input: ExerciseLogInput): Promise<ExerciseLog> {
  await delay()
  const logs = readStore()
  const created: ExerciseLog = {
    ...input,
    id: logs.reduce((max, l) => Math.max(max, l.id), 0) + 1,
    workoutName: workoutNameFor(input.workoutId),
  }
  writeStore([...logs, created])
  return created
}

/**
 * Update an existing exercise.
 * TODO: Replace with client.ts REST call: PUT /api/exercises/{id}
 */
export async function updateExerciseLog(
  id: number,
  input: ExerciseLogInput,
): Promise<ExerciseLog> {
  await delay()
  const logs = readStore()
  const existing = logs.find((l) => l.id === id)
  if (!existing) throw new Error('That exercise no longer exists.')
  const updated: ExerciseLog = {
    ...input,
    id,
    workoutName: workoutNameFor(input.workoutId),
  }
  writeStore(logs.map((l) => (l.id === id ? updated : l)))
  return updated
}

/**
 * Delete an exercise.
 * TODO: Replace with client.ts REST call: DELETE /api/exercises/{id}
 */
export async function deleteExerciseLog(id: number): Promise<void> {
  await delay()
  const logs = readStore()
  if (!logs.some((l) => l.id === id)) throw new Error('That exercise no longer exists.')
  writeStore(logs.filter((l) => l.id !== id))
}
