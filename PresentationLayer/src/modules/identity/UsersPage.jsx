import { useState } from 'react'
import { z } from 'zod'
import { Button, Dialog, DialogContent, DialogTitle, Stack, TablePagination, TextField, Typography } from '@mui/material'
import { useCreateUserMutation, useUpdateUserMutation, useResetPasswordMutation, useGetUsersQuery } from './usersApi.js'
import { RecordForm } from '../../shared/components/RecordForm.jsx'
import { RecordsTable } from '../../shared/components/RecordsTable.jsx'

const passwordField = { name: 'password', label: 'Temporary password', type: 'password', schema: z.string().min(12).max(72) }
export function UsersPage() {
  const [page, setPage] = useState(0)
  const [search, setSearch] = useState('')
  const [editing, setEditing] = useState(null)
  const [resetting, setResetting] = useState(null)
  const users = useGetUsersQuery({ page, size: 20, search, sortBy: 'username', sortDirection: 'asc' })
  const [create] = useCreateUserMutation()
  const [update] = useUpdateUserMutation()
  const [resetPassword] = useResetPasswordMutation()
  return <Stack spacing={2}>
    <Typography variant="h5" component="h1">Users</Typography>
    <Button variant="contained" onClick={() => setEditing({ systemRole: 'USER' })}>Create user</Button>
    <TextField label="Search users" value={search} onChange={(event) => { setSearch(event.target.value); setPage(0) }} />
    <RecordsTable rows={users.data?.content} loading={users.isFetching} error={users.error} columns={[
      { key: 'username', label: 'Username' }, { key: 'displayName', label: 'Name' }, { key: 'email', label: 'Email' },
      { key: 'systemRole', label: 'Role' }, { key: 'active', label: 'Status', render: (row) => row.active ? 'Active' : 'Inactive' },
      { key: 'actions', label: 'Actions', render: (row) => <><Button onClick={() => setEditing(row)}>Edit</Button><Button onClick={() => setResetting(row)}>Reset password</Button></> },
    ]} />
    <TablePagination component="div" count={users.data?.totalElements || 0} page={page} rowsPerPage={20}
      rowsPerPageOptions={[20]} onPageChange={(_event, next) => setPage(next)} />
    <Dialog open={Boolean(editing)} onClose={() => setEditing(null)} fullWidth>
      <DialogTitle>{editing?.id ? 'Edit user' : 'Create user'}</DialogTitle><DialogContent>
        {editing && <RecordForm key={editing.id || 'new'} initial={editing} fields={[
          { name: 'username', label: 'Username' }, { name: 'email', label: 'Email', type: 'email' }, { name: 'displayName', label: 'Display name' },
          { name: 'systemRole', label: 'System role', options: [{ value: 'USER', label: 'User' }, { value: 'SYSTEM_ADMIN', label: 'System administrator' }] },
          ...(editing.id ? [{ name: 'active', label: 'Status', options: [{ value: 'true', label: 'Active' }, { value: 'false', label: 'Inactive' }] }] : [passwordField]),
        ]} onSubmit={async (values) => {
          await (editing.id ? update({ ...editing, ...values, active: values.active === 'true' })
            : create({ ...values, mustChangePassword: true })).unwrap()
          setEditing(null)
        }} />}
      </DialogContent>
    </Dialog>
    <Dialog open={Boolean(resetting)} onClose={() => setResetting(null)} fullWidth>
      <DialogTitle>Reset password for {resetting?.username}</DialogTitle><DialogContent>
        {resetting && <RecordForm fields={[passwordField]} submitLabel="Reset password" onSubmit={async (values) => {
          await resetPassword({ id: resetting.id, version: resetting.version, newPassword: values.password, mustChangePassword: true }).unwrap()
          setResetting(null)
        }} />}
      </DialogContent>
    </Dialog>
  </Stack>
}
