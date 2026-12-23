/** A single exercise entry logged under a workout. */
export interface ExerciseLog {
  id: number
  workoutId: number
  /** Display label for the parent workout (e.g. "Push Day"). Mocked until the Workout entity is merged. */
  workoutName: string
  exerciseName: string
  sets: number
  reps: number
  /** Load per rep in lb. 0 means bodyweight. */
  weight: number
  notes: string
}

/** Fields the client sends when creating or updating an exercise log. */
export interface ExerciseLogInput {
  workoutId: number
  exerciseName: string
  sets: number
  reps: number
  weight: number
  notes: string
}

/** Minimal workout shape used by the workout picker/filter. */
export interface WorkoutOption {
  id: number
  name: string
}
