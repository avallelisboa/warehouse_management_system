import { useState } from 'react'
import {
  Button, Dialog, DialogActions, DialogContent, DialogTitle,
  MenuItem, Stack, Table, TableBody, TableCell, TableHead, TablePagination,
  TableRow, TextField, Typography,
} from '@mui/material'
import { useCreateUserMutation, useDeactivateUserMutation, useGetUsersQuery } from './usersApi.js'

export function UsersPage() {
  const [page, setPage] = useState(0)
  const [size, setSize] = useState(20)
  const [search, setSearch] = useState('')
  const [open, setOpen] = useState(false)
  const [form, setForm] = useState({
    username: '', email: '', displayName: '', password: '', systemRole: 'USER', mustChangePassword: true,
  })
  const { data, isLoading } = useGetUsersQuery({ page, size, search, sortBy: 'username', sortDirection: 'asc' })
  const [createUser] = useCreateUserMutation()
  const [deactivateUser] = useDeactivateUserMutation()

  const create = async (event) => {
    event.preventDefault()
    await createUser(form)
    setOpen(false)
  }

  const setField = (field) => (event) => {
    setForm((current) => ({ ...current, [field]: event.target.value }))
  }

  return (
    <Stack spacing={2}>
      <Stack direction="row" justifyContent="space-between" alignItems="center">
        <Typography variant="h5" component="h1">Users</Typography>
        <Button variant="contained" onClick={() => setOpen(true)}>Create user</Button>
      </Stack>
      <TextField size="small" label="Search" value={search} onChange={(event) => setSearch(event.target.value)} />
      <Table size="small">
        <TableHead>
          <TableRow>
            <TableCell>Username</TableCell>
            <TableCell>Display name</TableCell>
            <TableCell>Email</TableCell>
            <TableCell>Status</TableCell>
            <TableCell align="right">Actions</TableCell>
          </TableRow>
        </TableHead>
        <TableBody>
          {!isLoading && data?.content?.map((user) => (
            <TableRow key={user.id}>
              <TableCell>{user.username}</TableCell>
              <TableCell>{user.displayName}</TableCell>
              <TableCell>{user.email}</TableCell>
              <TableCell>{user.active ? 'Active' : 'Inactive'}</TableCell>
              <TableCell align="right">
                {user.active && (
                  <Button size="small" color="error" onClick={() => deactivateUser({ id: user.id, version: user.version })}>Deactivate</Button>
                )}
              </TableCell>
            </TableRow>
          ))}
        </TableBody>
      </Table>
      <TablePagination
        component="div"
        count={data?.totalElements ?? 0}
        page={page}
        onPageChange={(_event, nextPage) => setPage(nextPage)}
        rowsPerPage={size}
        onRowsPerPageChange={(event) => {
          setSize(Number(event.target.value))
          setPage(0)
        }}
      />

      <Dialog open={open} onClose={() => setOpen(false)}>
        <form onSubmit={create}>
          <DialogTitle>Create user</DialogTitle>
          <DialogContent>
            <Stack spacing={2} sx={{ pt: 1, minWidth: 360 }}>
              <TextField label="Username" value={form.username} onChange={setField('username')} required />
              <TextField label="Email" value={form.email} onChange={setField('email')} required />
              <TextField label="Display name" value={form.displayName} onChange={setField('displayName')} required />
              <TextField label="Temporary password" type="password" value={form.password} onChange={setField('password')} required />
              <TextField select label="System role" value={form.systemRole} onChange={setField('systemRole')}>
                <MenuItem value="USER">User</MenuItem>
                <MenuItem value="SYSTEM_ADMIN">System administrator</MenuItem>
              </TextField>
            </Stack>
          </DialogContent>
          <DialogActions>
            <Button type="submit" variant="contained">Create</Button>
          </DialogActions>
        </form>
      </Dialog>
    </Stack>
  )
}
