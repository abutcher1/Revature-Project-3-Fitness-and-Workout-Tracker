/** Mirrors the backend `ExerciseLogResponse` record. */
export interface ExerciseLog {
  id: number
  workoutId: number
  /** Derived by the backend from the parent workout's name (e.g. "Push Day"). */
  workoutName: string
  exerciseName: string
  sets: number
  reps: number
  /** Load in lb, 0 or more, up to 2 decimal places. 0 means bodyweight. */
  weightLbs: number
  /** The backend may return null; the service normalizes it to ''. */
  notes: string
}

/**
 * Mirrors the backend `ExerciseLogRequest` record.
 * `workoutId` is only used by PUT /exercises/{id} to move an exercise to another
 * workout; on create the workout id comes from the URL path instead.
 */
export interface ExerciseLogInput {
  exerciseName: string
  sets: number
  reps: number
  weightLbs: number
  notes: string
  workoutId?: number
}

/** What the form hands back: the workout is always chosen in the form. */
export type ExerciseLogFormSubmit = ExerciseLogInput & { workoutId: number }

/** Minimal workout shape for the workout picker and filter (subset of the backend `WorkoutResponse`). */
export interface WorkoutOption {
  id: number
  name: string
  /** ISO date (yyyy-MM-dd). Workout names aren't unique, so the date disambiguates. */
  workoutDate?: string
}

/** RFC 9457 problem+json body returned by the backend for errors. */
export interface ProblemDetail {
  title?: string
  status?: number
  detail?: string
  /** Present on 400 validation failures: field name -> message. */
  errors?: Record<string, string>
}

/** "Push Day — 2026-12-29", or just "Push Day" when the date is unknown. */
export function formatWorkoutLabel(workout: WorkoutOption): string {
  return workout.workoutDate ? `${workout.name} — ${workout.workoutDate}` : workout.name
}
