import { useState } from 'react'
import type { ExerciseLog } from '../../types/exerciseLog.ts'

interface ExerciseItemProps {
  exercise: ExerciseLog
  /** True while this item (or another mutation) is in flight. */
  busy: boolean
  onEdit: (exercise: ExerciseLog) => void
  onDelete: (exercise: ExerciseLog) => void
}

/** Thousands separators, and up to 2 decimals (e.g. 135.25) without trailing zeros. */
const formatNumber = (n: number) => n.toLocaleString(undefined, { maximumFractionDigits: 2 })

export default function ExerciseItem({
  exercise,
  busy,
  onEdit,
  onDelete,
}: ExerciseItemProps) {
  const [confirmingDelete, setConfirmingDelete] = useState(false)
  const { exerciseName, workoutName, sets, reps, weightLbs, notes } = exercise
  const volume = sets * reps * weightLbs

  return (
    <article className="exercise-card" aria-busy={busy || undefined}>
      <div className="exercise-card__header">
        <h3 className="exercise-card__title">{exerciseName}</h3>
        <span className="exercise-card__badge">{workoutName}</span>
      </div>

      <p className="exercise-card__stats">
        <strong>{sets}</strong> sets × <strong>{reps}</strong> reps
        {' · '}
        {weightLbs > 0 ? (
          <>
            <strong>{formatNumber(weightLbs)}</strong> lb
          </>
        ) : (
          'Bodyweight'
        )}
      </p>

      {volume > 0 && (
        <p className="exercise-card__volume">
          Volume: {formatNumber(volume)} lb
        </p>
      )}

      {notes && <p className="exercise-card__notes">{notes}</p>}

      <div className="exercise-card__actions">
        {confirmingDelete ? (
          <>
            <span className="exercise-card__confirm-text" role="alert">
              Delete this exercise?
            </span>
            <button
              type="button"
              className="exercise-btn exercise-btn--danger-solid"
              disabled={busy}
              onClick={() => {
                setConfirmingDelete(false)
                onDelete(exercise)
              }}
            >
              Yes, delete
            </button>
            <button
              type="button"
              className="exercise-btn"
              disabled={busy}
              onClick={() => setConfirmingDelete(false)}
            >
              Keep
            </button>
          </>
        ) : (
          <>
            <button
              type="button"
              className="exercise-btn"
              disabled={busy}
              onClick={() => onEdit(exercise)}
              aria-label={`Edit ${exerciseName}`}
            >
              Edit
            </button>
            <button
              type="button"
              className="exercise-btn exercise-btn--danger"
              disabled={busy}
              onClick={() => setConfirmingDelete(true)}
              aria-label={`Delete ${exerciseName}`}
            >
              Delete
            </button>
          </>
        )}
      </div>
    </article>
  )
}
