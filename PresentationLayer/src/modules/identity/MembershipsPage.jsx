import { useState } from 'react'
import { Alert, Button, Dialog, DialogContent, DialogTitle, Stack, TextField, Typography } from '@mui/material'
import { useAssignMembershipMutation, useGetCompanyMembershipsQuery, useUpdateMembershipMutation } from './membershipsApi.js'
import { useGetUsersQuery } from './usersApi.js'
import { usePermissions } from '../../shared/hooks/usePermissions.js'
import { RecordForm } from '../../shared/components/RecordForm.jsx'
import { RecordsTable } from '../../shared/components/RecordsTable.jsx'

const roleField = { name: 'role', label: 'Company role', options: ['OWNER', 'ADMIN', 'MEMBER', 'VIEWER'].map((role) => ({ value: role, label: role })) }
export function MembershipsPage() {
  const { companyId } = usePermissions()
  const [search, setSearch] = useState('')
  const [editing, setEditing] = useState(null)
  const users = useGetUsersQuery({ page: 0, size: 100, search })
  const memberships = useGetCompanyMembershipsQuery(companyId, { skip: !companyId })
  const [assign] = useAssignMembershipMutation()
  const [update] = useUpdateMembershipMutation()
  if (!companyId) return <Alert severity="info">Select a company to manage memberships.</Alert>
  return <Stack spacing={2}>
    <Typography variant="h5" component="h1">Roles and memberships</Typography>
    <Alert severity="info">OWNER / ADMIN manage resources. MEMBER can operate stock and orders. VIEWER is read-only. Catalog and user administration require a system administrator.</Alert>
    <TextField label="Search users for assignment" value={search} onChange={(event) => setSearch(event.target.value)} />
    <RecordForm fields={[
      { name: 'userId', label: 'User', options: users.data?.content?.map((user) => ({ value: user.id, label: `${user.username} — ${user.displayName}` })) || [] },
      { ...roleField, defaultValue: 'MEMBER' },
    ]} submitLabel="Assign membership" onSubmit={(values) => assign({ companyId, userId: Number(values.userId), role: values.role }).unwrap()} />
    <RecordsTable rows={memberships.data} error={memberships.error} loading={memberships.isFetching} columns={[
      { key: 'userId', label: 'User', render: (row) => users.data?.content?.find((user) => user.id === row.userId)?.username || `User ${row.userId}` },
      { key: 'role', label: 'Role' }, { key: 'active', label: 'Status', render: (row) => row.active ? 'Active' : 'Inactive' },
      { key: 'actions', label: 'Actions', render: (row) => <Button onClick={() => setEditing(row)}>Edit</Button> },
    ]} />
    <Dialog open={Boolean(editing)} onClose={() => setEditing(null)} fullWidth>
      <DialogTitle>Edit membership</DialogTitle><DialogContent>
        {editing && <RecordForm key={editing.id} initial={editing} fields={[roleField,
          { name: 'active', label: 'Status', options: [{ value: 'true', label: 'Active' }, { value: 'false', label: 'Inactive' }] }]}
          onSubmit={async (values) => { await update({ ...editing, ...values, active: values.active === 'true' }).unwrap(); setEditing(null) }} />}
      </DialogContent>
    </Dialog>
  </Stack>
}
