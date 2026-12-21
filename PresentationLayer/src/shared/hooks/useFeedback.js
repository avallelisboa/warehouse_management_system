import { useState } from 'react'

export function useFeedback() {
  const [error, setError] = useState('')
  const [message, setMessage] = useState('')
  const [busy, setBusy] = useState(false)
  async function run(action, success = 'Saved successfully') {
    setBusy(true)
    setError('')
    setMessage('')
    try {
      const result = await action()
      setMessage(success)
      return result ?? true
    } catch (failure) {
      setError(failure?.data?.error || failure?.message || 'Request failed. Refresh and try again.')
      return false
    } finally {
      setBusy(false)
    }
  }
  return { error, message, busy, run }
}
