import { useEffect, useId, useRef, useState } from 'react'
import type { FormEvent } from 'react'
import type {
  ExerciseLog,
  ExerciseLogInput,
  WorkoutOption,
} from '../../types/exerciseLog.ts'

interface ExerciseFormProps {
  /** When provided, the form edits this exercise; otherwise it creates one. */
  exercise?: ExerciseLog
  workouts: WorkoutOption[]
  defaultWorkoutId: number
  saving: boolean
  /** Server/service error from the last submit attempt. */
  submitError: string | null
  onSubmit: (input: ExerciseLogInput) => Promise<void>
  onCancel: () => void
}

interface FormValues {
  workoutId: string
  exerciseName: string
  sets: string
  reps: string
  weight: string
  notes: string
}

type FieldName = keyof FormValues
type FormErrors = Partial<Record<FieldName, string>>

const NOTES_MAX = 300

function validate(values: FormValues): FormErrors {
  const errors: FormErrors = {}

  if (!values.exerciseName.trim()) {
    errors.exerciseName = 'Exercise name is required.'
  }

  const sets = Number(values.sets)
  if (values.sets.trim() === '' || !Number.isFinite(sets)) {
    errors.sets = 'Enter the number of sets.'
  } else if (!Number.isInteger(sets) || sets <= 0) {
    errors.sets = 'Sets must be a whole number greater than 0.'
  }

  const reps = Number(values.reps)
  if (values.reps.trim() === '' || !Number.isFinite(reps)) {
    errors.reps = 'Enter the number of reps.'
  } else if (!Number.isInteger(reps) || reps <= 0) {
    errors.reps = 'Reps must be a whole number greater than 0.'
  }

  const weight = Number(values.weight)
  if (values.weight.trim() === '' || !Number.isFinite(weight)) {
    errors.weight = 'Enter a weight (use 0 for bodyweight).'
  } else if (weight < 0) {
    errors.weight = 'Weight cannot be negative.'
  }

  if (values.notes.length > NOTES_MAX) {
    errors.notes = `Notes must be ${NOTES_MAX} characters or fewer.`
  }

  return errors
}

export default function ExerciseForm({
  exercise,
  workouts,
  defaultWorkoutId,
  saving,
  submitError,
  onSubmit,
  onCancel,
}: ExerciseFormProps) {
  const uid = useId()
  const nameRef = useRef<HTMLInputElement>(null)

  const [values, setValues] = useState<FormValues>({
    workoutId: String(exercise?.workoutId ?? defaultWorkoutId),
    exerciseName: exercise?.exerciseName ?? '',
    sets: exercise ? String(exercise.sets) : '',
    reps: exercise ? String(exercise.reps) : '',
    weight: exercise ? String(exercise.weight) : '',
    notes: exercise?.notes ?? '',
  })
  const [touched, setTouched] = useState<Partial<Record<FieldName, boolean>>>({})
  const [submitted, setSubmitted] = useState(false)

  useEffect(() => {
    nameRef.current?.focus()
  }, [])

  const errors = validate(values)
  const errorFor = (field: FieldName) =>
    submitted || touched[field] ? errors[field] : undefined

  const fieldId = (field: FieldName) => `${uid}-${field}`
  const errorId = (field: FieldName) => `${uid}-${field}-error`

  const update = (field: FieldName, value: string) =>
    setValues((prev) => ({ ...prev, [field]: value }))
  const blur = (field: FieldName) => () =>
    setTouched((prev) => ({ ...prev, [field]: true }))

  const inputProps = (field: FieldName) => ({
    id: fieldId(field),
    'aria-invalid': errorFor(field) ? true : undefined,
    'aria-describedby': errorFor(field) ? errorId(field) : undefined,
    onBlur: blur(field),
  })

  const renderError = (field: FieldName) =>
    errorFor(field) ? (
      <p className="exercise-form__error" id={errorId(field)} role="alert">
        {errorFor(field)}
      </p>
    ) : null

  const handleSubmit = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault()
    setSubmitted(true)
    if (Object.keys(errors).length > 0) {
      // Move focus to the first invalid field for keyboard/screen reader users.
      const first = (Object.keys(errors) as FieldName[])[0]
      document.getElementById(fieldId(first))?.focus()
      return
    }
    await onSubmit({
      workoutId: Number(values.workoutId),
      exerciseName: values.exerciseName.trim(),
      sets: Number(values.sets),
      reps: Number(values.reps),
      weight: Number(values.weight),
      notes: values.notes.trim(),
    })
  }

  const title = exercise ? 'Edit exercise' : 'Add exercise'

  return (
    <form
      className="exercise-form"
      onSubmit={handleSubmit}
      noValidate
      aria-label={title}
    >
      <h2 className="exercise-form__title">{title}</h2>

      <div className="exercise-form__field">
        <label htmlFor={fieldId('workoutId')}>Workout</label>
        <select
          {...inputProps('workoutId')}
          value={values.workoutId}
          onChange={(e) => update('workoutId', e.target.value)}
          disabled={saving}
        >
          {workouts.map((w) => (
            <option key={w.id} value={w.id}>
              {w.name}
            </option>
          ))}
        </select>
      </div>

      <div className="exercise-form__field">
        <label htmlFor={fieldId('exerciseName')}>Exercise name</label>
        <input
          {...inputProps('exerciseName')}
          ref={nameRef}
          type="text"
          value={values.exerciseName}
          placeholder="e.g. Barbell Bench Press"
          onChange={(e) => update('exerciseName', e.target.value)}
          disabled={saving}
          maxLength={80}
        />
        {renderError('exerciseName')}
      </div>

      <div className="exercise-form__row">
        <div className="exercise-form__field">
          <label htmlFor={fieldId('sets')}>Sets</label>
          <input
            {...inputProps('sets')}
            type="number"
            inputMode="numeric"
            min={1}
            step={1}
            value={values.sets}
            onChange={(e) => update('sets', e.target.value)}
            disabled={saving}
          />
          {renderError('sets')}
        </div>
        <div className="exercise-form__field">
          <label htmlFor={fieldId('reps')}>Reps</label>
          <input
            {...inputProps('reps')}
            type="number"
            inputMode="numeric"
            min={1}
            step={1}
            value={values.reps}
            onChange={(e) => update('reps', e.target.value)}
            disabled={saving}
          />
          {renderError('reps')}
        </div>
        <div className="exercise-form__field">
          <label htmlFor={fieldId('weight')}>Weight (lb)</label>
          <input
            {...inputProps('weight')}
            type="number"
            inputMode="decimal"
            min={0}
            step="any"
            value={values.weight}
            onChange={(e) => update('weight', e.target.value)}
            disabled={saving}
          />
          {renderError('weight')}
        </div>
      </div>

      <div className="exercise-form__field">
        <label htmlFor={fieldId('notes')}>
          Notes <span className="exercise-form__optional">(optional)</span>
        </label>
        <textarea
          {...inputProps('notes')}
          rows={3}
          value={values.notes}
          placeholder="Form cues, how it felt, what to try next time…"
          onChange={(e) => update('notes', e.target.value)}
          disabled={saving}
        />
        <p className="exercise-form__hint">
          {values.notes.length}/{NOTES_MAX}
        </p>
        {renderError('notes')}
      </div>

      {submitError && (
        <p className="exercise-form__submit-error" role="alert">
          {submitError}
        </p>
      )}

      <div className="exercise-form__actions">
        <button
          type="button"
          className="exercise-btn"
          onClick={onCancel}
          disabled={saving}
        >
          Cancel
        </button>
        <button
          type="submit"
          className="exercise-btn exercise-btn--primary"
          disabled={saving}
        >
          {saving ? 'Saving…' : exercise ? 'Save changes' : 'Add exercise'}
        </button>
      </div>
    </form>
  )
}
