import { useCallback, useEffect, useMemo, useState } from 'react'
import {
  WORKOUT_OPTIONS,
  createExerciseLog,
  deleteExerciseLog,
  getExerciseLogs,
  updateExerciseLog,
} from '../api/exerciseLogService.ts'
import ExerciseForm from '../components/exercise/ExerciseForm.tsx'
import ExerciseItem from '../components/exercise/ExerciseItem.tsx'
import type { ExerciseLog, ExerciseLogInput } from '../types/exerciseLog.ts'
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

export default function ExerciseLogPage() {
  const [logs, setLogs] = useState<ExerciseLog[]>([])
  const [loading, setLoading] = useState(true)
  const [loadError, setLoadError] = useState<string | null>(null)

  const [mode, setMode] = useState<Mode>({ kind: 'idle' })
  const [saving, setSaving] = useState(false)
  const [formError, setFormError] = useState<string | null>(null)
  const [deletingId, setDeletingId] = useState<number | null>(null)
  const [notice, setNotice] = useState<Notice | null>(null)

  const [search, setSearch] = useState('')
  const [workoutFilter, setWorkoutFilter] = useState<'all' | number>('all')

  // `loading` starts true, so the first fetch needn't set it; retries do.
  const loadLogs = useCallback(async () => {
    try {
      setLogs(await getExerciseLogs())
    } catch (err) {
      setLoadError(errorMessage(err, 'Could not load your exercises.'))
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    void loadLogs()
  }, [loadLogs])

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
      volume: filtered.reduce((sum, l) => sum + l.sets * l.reps * l.weight, 0),
    }),
    [filtered],
  )

  const isFiltered = search.trim() !== '' || workoutFilter !== 'all'
  const editing =
    mode.kind === 'edit' ? logs.find((l) => l.id === mode.id) : undefined

  const closeForm = () => {
    setMode({ kind: 'idle' })
    setFormError(null)
  }

  const openCreate = () => {
    setFormError(null)
    setMode({ kind: 'create' })
  }

  const openEdit = (exercise: ExerciseLog) => {
    setFormError(null)
    setMode({ kind: 'edit', id: exercise.id })
  }

  const handleSubmit = async (input: ExerciseLogInput) => {
    setSaving(true)
    setFormError(null)
    try {
      if (mode.kind === 'edit') {
        const updated = await updateExerciseLog(mode.id, input)
        setLogs((prev) => prev.map((l) => (l.id === updated.id ? updated : l)))
        setNotice({ type: 'success', text: `Updated “${updated.exerciseName}”.` })
      } else {
        const created = await createExerciseLog(input)
        setLogs((prev) => [...prev, created])
        setNotice({ type: 'success', text: `Added “${created.exerciseName}”.` })
      }
      closeForm()
    } catch (err) {
      setFormError(errorMessage(err, 'Could not save the exercise. Please try again.'))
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
    void loadLogs()
  }

  const clearFilters = () => {
    setSearch('')
    setWorkoutFilter('all')
  }

  const defaultWorkoutId =
    workoutFilter === 'all' ? WORKOUT_OPTIONS[0].id : workoutFilter

  return (
    <section className="exercise-page">
      <header className="exercise-page__header">
        <div>
          <h1 className="exercise-page__title">Exercise Log</h1>
          <p className="exercise-page__subtitle">
            Track sets, reps and weight for every workout.
          </p>
        </div>
        <button
          type="button"
          className="exercise-btn exercise-btn--primary"
          onClick={openCreate}
          disabled={loading || mode.kind === 'create'}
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
            {summary.volume.toLocaleString()} <small>lb</small>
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
            {WORKOUT_OPTIONS.map((w) => (
              <option key={w.id} value={w.id}>
                {w.name}
              </option>
            ))}
          </select>
        </div>
      </div>

      {mode.kind === 'create' && (
        <ExerciseForm
          workouts={WORKOUT_OPTIONS}
          defaultWorkoutId={defaultWorkoutId}
          saving={saving}
          submitError={formError}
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
                  workouts={WORKOUT_OPTIONS}
                  defaultWorkoutId={exercise.workoutId}
                  saving={saving}
                  submitError={formError}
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
