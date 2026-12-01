import { useEffect, useState } from 'react'
import { createExerciseLog, createSleepLog, deleteExerciseLog, deleteSleepLog, getExerciseLogs, getSleepLog, updateExerciseLog, updateSleepLog } from '../utils/activities.js'
import './Activities.css'

const today = () => new Date().toLocaleDateString('en-CA')
const emptyExercise = { exerciseType: '', durationMinutes: '', caloriesBurned: '' }
const emptySleep = { hoursSlept: '', sleepQuality: 'Good' }

function Activities({ userId, active = true }) {
  const [date, setDate] = useState(today)
  const [exercises, setExercises] = useState([])
  const [sleep, setSleep] = useState(null)
  const [exercise, setExercise] = useState(emptyExercise)
  const [sleepForm, setSleepForm] = useState(emptySleep)
  const [editingExercise, setEditingExercise] = useState(null)
  const [editingSleep, setEditingSleep] = useState(false)
  const [loading, setLoading] = useState(false)
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')

  useEffect(() => {
    if (!userId || !active) return
    const controller = new AbortController()
    setLoading(true); setError('')
    Promise.all([getExerciseLogs(userId, date, controller.signal), getSleepLog(userId, date, controller.signal)])
      .then(([exerciseLogs, sleepLog]) => { if (!controller.signal.aborted) { setExercises(exerciseLogs); setSleep(sleepLog); setLoading(false) } })
      .catch((loadError) => { if (!controller.signal.aborted) { setError(loadError.message); setLoading(false) } })
    return () => controller.abort()
  }, [userId, date, active])

  function activityData() { return { userId, loggedDate: date, exerciseType: exercise.exerciseType, durationMinutes: Number(exercise.durationMinutes), caloriesBurned: exercise.caloriesBurned === '' ? null : Number(exercise.caloriesBurned) } }
  async function saveExercise(event) {
    event.preventDefault(); setBusy(true); setError(''); setNotice('')
    try {
      if (editingExercise) await updateExerciseLog(editingExercise.exerciseLogId, activityData())
      else await createExerciseLog(activityData())
      setExercises(await getExerciseLogs(userId, date)); setExercise(emptyExercise); setEditingExercise(null); setNotice('Exercise saved.')
    } catch (saveError) { setError(saveError.message) } finally { setBusy(false) }
  }
  function beginExerciseEdit(item) { setEditingExercise(item); setExercise({ exerciseType: item.exerciseType, durationMinutes: String(item.durationMinutes), caloriesBurned: item.caloriesBurned == null ? '' : String(item.caloriesBurned) }); setNotice('') }
  async function removeExercise(item) {
    setBusy(true); setError('')
    try { await deleteExerciseLog(item.exerciseLogId, userId); setExercises(exercises.filter((entry) => entry.exerciseLogId !== item.exerciseLogId)); setNotice('Exercise deleted.') } catch (removeError) { setError(removeError.message) } finally { setBusy(false) }
  }
  function sleepData() { return { userId, loggedDate: date, hoursSlept: Number(sleepForm.hoursSlept), sleepQuality: sleepForm.sleepQuality } }
  async function saveSleep(event) {
    event.preventDefault(); setBusy(true); setError(''); setNotice('')
    try {
      if (editingSleep && sleep) await updateSleepLog(sleep.sleepLogId, sleepData())
      else await createSleepLog(sleepData())
      const saved = await getSleepLog(userId, date); setSleep(saved); setEditingSleep(false); setNotice('Sleep saved.')
    } catch (saveError) { setError(saveError.message) } finally { setBusy(false) }
  }
  function startSleepEdit() { setSleepForm({ hoursSlept: String(sleep.hoursSlept), sleepQuality: sleep.sleepQuality }); setEditingSleep(true); setNotice('') }
  async function removeSleep() {
    setBusy(true); setError('')
    try { await deleteSleepLog(sleep.sleepLogId, userId); setSleep(null); setSleepForm(emptySleep); setNotice('Sleep deleted.') } catch (removeError) { setError(removeError.message) } finally { setBusy(false) }
  }

  if (!userId) return <p className="activity-message">Please log in to track exercise and sleep.</p>
  return <div className="home-section">
    <header className="activity-header"><div><h1 className="home-title">Exercise &amp; Sleep</h1><p className="activity-description">Record your daily movement and rest.</p></div><label className="activity-date">Date<input type="date" value={date} onChange={(event) => { setDate(event.target.value); setEditingExercise(null); setEditingSleep(false) }} /></label></header>
    {loading && <p className="activity-message" role="status">Loading activities…</p>}
    {error && <p className="activity-error" role="alert">{error}</p>}
    {notice && <p className="activity-success" role="status">{notice}</p>}
    <div className="activity-grid">
      <section className="activity-card"><h2>{editingExercise ? 'Edit exercise' : 'Log exercise'}</h2><form onSubmit={saveExercise} className="activity-form">
        <label>Exercise type<input value={exercise.exerciseType} onChange={(event) => setExercise({ ...exercise, exerciseType: event.target.value })} placeholder="Walking, cycling, yoga" maxLength="100" required /></label>
        <label>Duration (minutes)<input type="number" min="0.01" max="9999999" step="0.01" value={exercise.durationMinutes} onChange={(event) => setExercise({ ...exercise, durationMinutes: event.target.value })} required /></label>
        <label>Calories burned (optional)<input type="number" min="0" max="9999999" step="0.01" value={exercise.caloriesBurned} onChange={(event) => setExercise({ ...exercise, caloriesBurned: event.target.value })} /></label>
        <div><button className="home-primary-button" disabled={busy}>{busy ? 'Saving…' : editingExercise ? 'Update exercise' : 'Add exercise'}</button>{editingExercise && <button className="activity-secondary-button" type="button" onClick={() => { setEditingExercise(null); setExercise(emptyExercise) }}>Cancel</button>}</div>
      </form><h3>Logged for this day</h3>{exercises.length === 0 ? <p className="activity-message">No exercise logged.</p> : <ul className="activity-list">{exercises.map((item) => <li key={item.exerciseLogId}><span><strong>{item.exerciseType}</strong><br />{item.durationMinutes} minutes{item.caloriesBurned == null ? '' : ` · ${item.caloriesBurned} kcal`}</span><span><button className="activity-link" type="button" onClick={() => beginExerciseEdit(item)}>Edit</button><button className="activity-delete" type="button" disabled={busy} onClick={() => removeExercise(item)}>Delete</button></span></li>)}</ul>}</section>
      <section className="activity-card"><h2>{sleep ? (editingSleep ? 'Edit sleep' : 'Sleep for this day') : 'Log sleep'}</h2>{(!sleep || editingSleep) && <form onSubmit={saveSleep} className="activity-form">
        <label>Hours slept<input type="number" min="0.01" max="24" step="0.01" value={sleepForm.hoursSlept} onChange={(event) => setSleepForm({ ...sleepForm, hoursSlept: event.target.value })} required /></label>
        <label>Sleep quality<select value={sleepForm.sleepQuality} onChange={(event) => setSleepForm({ ...sleepForm, sleepQuality: event.target.value })}><option>Excellent</option><option>Good</option><option>Fair</option><option>Poor</option></select></label>
        <div><button className="home-primary-button" disabled={busy}>{busy ? 'Saving…' : sleep ? 'Update sleep' : 'Add sleep'}</button>{editingSleep && <button className="activity-secondary-button" type="button" onClick={() => setEditingSleep(false)}>Cancel</button>}</div>
      </form>}{sleep && !editingSleep && <div className="sleep-summary"><strong>{sleep.hoursSlept} hours</strong><span>{sleep.sleepQuality} quality</span><div><button className="activity-secondary-button" type="button" onClick={startSleepEdit}>Edit values</button><button className="activity-delete" type="button" disabled={busy} onClick={removeSleep}>Delete</button></div></div>}</section>
    </div>
  </div>
}
export default Activities
