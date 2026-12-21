import { Alert } from '@mui/material'

export function Feedback({ error, message }) {
  return <>{error && <Alert severity="error">{error}</Alert>}{message && <Alert severity="success">{message}</Alert>}</>
}
