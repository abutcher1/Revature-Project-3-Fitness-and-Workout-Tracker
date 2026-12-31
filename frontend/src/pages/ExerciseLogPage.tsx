import { useCallback, useEffect, useMemo, useState } from 'react'
import {
  USE_MOCK,
  ExerciseLogApiError,
  createExerciseLog,
  deleteExerciseLog,
  getExerciseLogs,
  getWorkouts,
  updateExerciseLog,
} from '../api/exerciseLogService.ts'
import ExerciseForm from '../components/exercise/ExerciseForm.tsx'
import ExerciseItem from '../components/exercise/ExerciseItem.tsx'
import { formatWorkoutLabel } from '../types/exerciseLog.ts'
import type {
  ExerciseLog,
  ExerciseLogFormSubmit,
  WorkoutOption,
} from '../types/exerciseLog.ts'
import './ExerciseLogPage.css'

type Mode =
  | { kind: 'idle' }
  | { kind: 'create' }
  | { kind: 'edit'; id: number }

interface Notice {
  type: 'success' | 'error'
  text: string
}

const errorMessage = (err: unknown, fallback: string) =>
  err instanceof Error ? err.message : fallback

const formatNumber = (n: number) => n.toLocaleString(undefined, { maximumFractionDigits: 2 })

export default function ExerciseLogPage() {
  const [logs, setLogs] = useState<ExerciseLog[]>([])
  const [workouts, setWorkouts] = useState<WorkoutOption[]>([])
  const [loading, setLoading] = useState(true)
  const [loadError, setLoadError] = useState<string | null>(null)

  const [mode, setMode] = useState<Mode>({ kind: 'idle' })
  const [saving, setSaving] = useState(false)
  const [formError, setFormError] = useState<string | null>(null)
  const [fieldErrors, setFieldErrors] = useState<Record<string, string>>({})
  const [deletingId, setDeletingId] = useState<number | null>(null)
  const [notice, setNotice] = useState<Notice | null>(null)

  const [search, setSearch] = useState('')
  const [workoutFilter, setWorkoutFilter] = useState<'all' | number>('all')

  // `loading` starts true, so the first fetch needn't set it; retries do.
  const loadData = useCallback(async () => {
    try {
      const [loadedLogs, loadedWorkouts] = await Promise.all([
        getExerciseLogs(),
        getWorkouts(),
      ])
      setLogs(loadedLogs)
      setWorkouts(loadedWorkouts)
    } catch (err) {
      setLoadError(errorMessage(err, 'Could not load your exercises.'))
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    void loadData()
  }, [loadData])

  // Auto-dismiss success notices; errors stay until dismissed.
  useEffect(() => {
    if (notice?.type !== 'success') return
    const timer = setTimeout(() => setNotice(null), 4000)
    return () => clearTimeout(timer)
  }, [notice])

  const filtered = useMemo(() => {
    const query = search.trim().toLowerCase()
    return logs.filter(
      (l) =>
        (workoutFilter === 'all' || l.workoutId === workoutFilter) &&
        (query === '' || l.exerciseName.toLowerCase().includes(query)),
    )
  }, [logs, search, workoutFilter])

  const summary = useMemo(
    () => ({
      exercises: filtered.length,
      sets: filtered.reduce((sum, l) => sum + l.sets, 0),
      // Round to cents-of-a-pound to hide floating point noise (e.g. 1234.5000000001).
      volume:
        Math.round(
          filtered.reduce((sum, l) => sum + l.sets * l.reps * l.weightLbs, 0) * 100,
        ) / 100,
    }),
    [filtered],
  )

  const isFiltered = search.trim() !== '' || workoutFilter !== 'all'
  const noWorkouts = !loading && !loadError && workouts.length === 0
  const editing =
    mode.kind === 'edit' ? logs.find((l) => l.id === mode.id) : undefined

  const clearFormErrors = () => {
    setFormError(null)
    setFieldErrors({})
  }

  const closeForm = () => {
    setMode({ kind: 'idle' })
    clearFormErrors()
  }

  const openCreate = () => {
    clearFormErrors()
    setMode({ kind: 'create' })
  }

  const openEdit = (exercise: ExerciseLog) => {
    clearFormErrors()
    setMode({ kind: 'edit', id: exercise.id })
  }

  const handleSubmit = async (input: ExerciseLogFormSubmit) => {
    setSaving(true)
    clearFormErrors()
    try {
      if (mode.kind === 'edit') {
        const updated = await updateExerciseLog(mode.id, input)
        setLogs((prev) => prev.map((l) => (l.id === updated.id ? updated : l)))
        setNotice({ type: 'success', text: `Updated “${updated.exerciseName}”.` })
      } else {
        const created = await createExerciseLog(input.workoutId, input)
        setLogs((prev) => [...prev, created])
        setNotice({ type: 'success', text: `Added “${created.exerciseName}”.` })
      }
      closeForm()
    } catch (err) {
      if (err instanceof ExerciseLogApiError && Object.keys(err.fieldErrors).length > 0) {
        // Backend validation failed: show each message next to its field.
        setFieldErrors(err.fieldErrors)
        setFormError('Please fix the highlighted fields.')
      } else {
        setFormError(errorMessage(err, 'Could not save the exercise. Please try again.'))
      }
    } finally {
      setSaving(false)
    }
  }

  const handleDelete = async (exercise: ExerciseLog) => {
    setDeletingId(exercise.id)
    try {
      await deleteExerciseLog(exercise.id)
      setLogs((prev) => prev.filter((l) => l.id !== exercise.id))
      setNotice({ type: 'success', text: `Deleted “${exercise.exerciseName}”.` })
    } catch (err) {
      setNotice({
        type: 'error',
        text: errorMessage(err, 'Could not delete the exercise. Please try again.'),
      })
    } finally {
      setDeletingId(null)
    }
  }

  const retryLoad = () => {
    setLoading(true)
    setLoadError(null)
    void loadData()
  }

  const clearFilters = () => {
    setSearch('')
    setWorkoutFilter('all')
  }

  const defaultWorkoutId =
    workoutFilter === 'all' ? (workouts[0]?.id ?? 0) : workoutFilter

  return (
    <section className="exercise-page">
      <header className="exercise-page__header">
        <div>
          <h1 className="exercise-page__title">Exercise Log</h1>
          <p className="exercise-page__subtitle">
            Track sets, reps and weight for every workout.
          </p>
          {USE_MOCK && (
            <p className="exercise-page__mode">
              Demo mode: sample data stored in this browser only.
            </p>
          )}
        </div>
        <button
          type="button"
          className="exercise-btn exercise-btn--primary"
          onClick={openCreate}
          disabled={loading || !!loadError || noWorkouts || mode.kind === 'create'}
        >
          + Add exercise
        </button>
      </header>

      <div className="exercise-page__notices" aria-live="polite">
        {notice && (
          <div
            className={`exercise-notice exercise-notice--${notice.type}`}
            role={notice.type === 'error' ? 'alert' : 'status'}
          >
            <span>{notice.text}</span>
            <button
              type="button"
              className="exercise-notice__close"
              onClick={() => setNotice(null)}
              aria-label="Dismiss message"
            >
              ×
            </button>
          </div>
        )}
      </div>

      <dl className="exercise-summary" aria-label="Exercise summary">
        <div className="exercise-summary__item">
          <dt>Exercises</dt>
          <dd>{summary.exercises}</dd>
        </div>
        <div className="exercise-summary__item">
          <dt>Total sets</dt>
          <dd>{summary.sets.toLocaleString()}</dd>
        </div>
        <div className="exercise-summary__item">
          <dt>Total volume</dt>
          <dd>
            {formatNumber(summary.volume)} <small>lb</small>
          </dd>
        </div>
      </dl>
      {isFiltered && !loading && (
        <p className="exercise-page__filter-note">
          Totals reflect the current filter ({logs.length} logged overall).
        </p>
      )}

      <div className="exercise-toolbar">
        <div className="exercise-toolbar__field exercise-toolbar__field--grow">
          <label htmlFor="exercise-search">Search</label>
          <input
            id="exercise-search"
            type="search"
            value={search}
            placeholder="Search by exercise name"
            onChange={(e) => setSearch(e.target.value)}
          />
        </div>
        <div className="exercise-toolbar__field">
          <label htmlFor="exercise-workout-filter">Workout</label>
          <select
            id="exercise-workout-filter"
            value={workoutFilter}
            onChange={(e) =>
              setWorkoutFilter(e.target.value === 'all' ? 'all' : Number(e.target.value))
            }
          >
            <option value="all">All workouts</option>
            {workouts.map((w) => (
              <option key={w.id} value={w.id}>
                {formatWorkoutLabel(w)}
              </option>
            ))}
          </select>
        </div>
      </div>

      {mode.kind === 'create' && (
        <ExerciseForm
          workouts={workouts}
          defaultWorkoutId={defaultWorkoutId}
          saving={saving}
          submitError={formError}
          serverErrors={fieldErrors}
          onSubmit={handleSubmit}
          onCancel={closeForm}
        />
      )}

      {loading ? (
        <div className="exercise-state" role="status">
          <span className="exercise-spinner" aria-hidden="true" />
          Loading exercises…
        </div>
      ) : loadError ? (
        <div className="exercise-state exercise-state--error" role="alert">
          <p>{loadError}</p>
          <button type="button" className="exercise-btn" onClick={retryLoad}>
            Try again
          </button>
        </div>
      ) : noWorkouts ? (
        <div className="exercise-state">
          <p>You don’t have any workouts yet.</p>
          <p>Create a workout first, then come back to log exercises under it.</p>
        </div>
      ) : filtered.length === 0 ? (
        <div className="exercise-state">
          {logs.length === 0 ? (
            <>
              <p>No exercises logged yet.</p>
              <button
                type="button"
                className="exercise-btn exercise-btn--primary"
                onClick={openCreate}
              >
                Log your first exercise
              </button>
            </>
          ) : (
            <>
              <p>No exercises match your filters.</p>
              <button type="button" className="exercise-btn" onClick={clearFilters}>
                Clear filters
              </button>
            </>
          )}
        </div>
      ) : (
        <ul className="exercise-list">
          {filtered.map((exercise) => (
            <li key={exercise.id}>
              {editing?.id === exercise.id ? (
                <ExerciseForm
                  exercise={exercise}
                  workouts={workouts}
                  defaultWorkoutId={exercise.workoutId}
                  saving={saving}
                  submitError={formError}
                  serverErrors={fieldErrors}
                  onSubmit={handleSubmit}
                  onCancel={closeForm}
                />
              ) : (
                <ExerciseItem
                  exercise={exercise}
                  busy={deletingId !== null || saving}
                  onEdit={openEdit}
                  onDelete={handleDelete}
                />
              )}
            </li>
          ))}
        </ul>
      )}
    </section>
  )
}
