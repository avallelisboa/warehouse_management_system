import { useState } from 'react'
import {
  Button, Dialog, DialogActions, DialogContent, DialogTitle,
  Stack, TextField,
} from '@mui/material'
import { useChangePasswordMutation } from '../identity/usersApi.js'
import { useFeedback } from '../../shared/hooks/useFeedback.js'
import { Feedback } from '../../shared/components/Feedback.jsx'

export function ChangePasswordDialog({ open, onClose, user }) {
  const [currentPassword, setCurrentPassword] = useState('')
  const [newPassword, setNewPassword] = useState('')
  const [changePassword, state] = useChangePasswordMutation()
  const feedback = useFeedback()

  const submit = async (event) => {
    event.preventDefault()
    const result = await feedback.run(() => changePassword({
      id: user.id,
      version: user.version ?? 0,
      currentPassword,
      newPassword,
    }).unwrap())
    if (!result) return
    setCurrentPassword('')
    setNewPassword('')
    onClose()
    window.location.reload()
  }

  return (
    <Dialog open={open} onClose={user?.mustChangePassword ? undefined : onClose}>
      <form onSubmit={submit}>
        <DialogTitle>Change password</DialogTitle>
        <DialogContent>
          <Stack spacing={2} sx={{ pt: 1, minWidth: 360 }}>
            <Feedback {...feedback} />
            <TextField
              label="Current password"
              type="password"
              value={currentPassword}
              onChange={(event) => setCurrentPassword(event.target.value)}
              required
            />
            <TextField
              label="New password"
              type="password"
              value={newPassword}
              onChange={(event) => setNewPassword(event.target.value)}
              required
            />
          </Stack>
        </DialogContent>
        <DialogActions>
          {!user?.mustChangePassword && <Button onClick={onClose}>Cancel</Button>}
          <Button type="submit" variant="contained" disabled={state.isLoading}>Change password</Button>
        </DialogActions>
      </form>
    </Dialog>
  )
}
