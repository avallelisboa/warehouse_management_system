import { useState } from 'react'
import {
  Button, Dialog, DialogActions, DialogContent, DialogTitle,
  Stack, TextField,
} from '@mui/material'
import { useChangePasswordMutation } from '../identity/usersApi.js'

export function ChangePasswordDialog({ open, onClose, user }) {
  const [currentPassword, setCurrentPassword] = useState('')
  const [newPassword, setNewPassword] = useState('')
  const [changePassword, state] = useChangePasswordMutation()

  const submit = async (event) => {
    event.preventDefault()
    await changePassword({
      id: user.id,
      version: user.version ?? 0,
      currentPassword,
      newPassword,
    })
    setCurrentPassword('')
    setNewPassword('')
    onClose()
  }

  return (
    <Dialog open={open} onClose={onClose}>
      <form onSubmit={submit}>
        <DialogTitle>Change password</DialogTitle>
        <DialogContent>
          <Stack spacing={2} sx={{ pt: 1, minWidth: 360 }}>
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
          <Button onClick={onClose}>Cancel</Button>
          <Button type="submit" variant="contained" disabled={state.isLoading}>Change password</Button>
        </DialogActions>
      </form>
    </Dialog>
  )
}
