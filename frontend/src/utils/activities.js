import { request } from './api.js'

export function getExerciseLogs(userId, date, signal) {
  const params = new URLSearchParams({ userId: String(userId), date })
  return request(`/exercise-logs?${params}`, { signal })
}
export function createExerciseLog(data, signal) {
  return request('/exercise-logs', { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(data), signal })
}
export function updateExerciseLog(id, data, signal) {
  return request(`/exercise-logs/${id}`, { method: 'PATCH', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(data), signal })
}
export function deleteExerciseLog(id, userId, signal) {
  return request(`/exercise-logs/${id}?userId=${encodeURIComponent(userId)}`, { method: 'DELETE', signal })
}
export async function getSleepLog(userId, date, signal) {
  try {
    const params = new URLSearchParams({ userId: String(userId), date })
    return await request(`/sleep-logs?${params}`, { signal })
  } catch (error) {
    if (error.status === 404) return null
    throw error
  }
}
export function createSleepLog(data, signal) {
  return request('/sleep-logs', { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(data), signal })
}
export function updateSleepLog(id, data, signal) {
  return request(`/sleep-logs/${id}`, { method: 'PATCH', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(data), signal })
}
export function deleteSleepLog(id, userId, signal) {
  return request(`/sleep-logs/${id}?userId=${encodeURIComponent(userId)}`, { method: 'DELETE', signal })
}
