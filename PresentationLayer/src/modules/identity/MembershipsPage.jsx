import { useState } from 'react'
import {
  Button, MenuItem, Stack, Table, TableBody, TableCell, TableHead, TableRow,
  TextField, Typography,
} from '@mui/material'
import {
  useAssignMembershipMutation,
  useGetCompanyMembershipsQuery,
  useUpdateMembershipMutation,
} from './membershipsApi.js'

export function MembershipsPage() {
  const [userId, setUserId] = useState('')
  const [companyId, setCompanyId] = useState('')
  const [role, setRole] = useState('MEMBER')
  const [assignMembership, state] = useAssignMembershipMutation()
  const [updateMembership] = useUpdateMembershipMutation()
  const { data: memberships } = useGetCompanyMembershipsQuery(Number(companyId), {
    skip: !companyId,
  })

  const submit = async (event) => {
    event.preventDefault()
    await assignMembership({
      userId: Number(userId),
      companyId: Number(companyId),
      role,
    })
  }

  return (
    <form onSubmit={submit}>
      <Stack spacing={2} sx={{ maxWidth: 420 }}>
        <Typography variant="h5" component="h1">Company memberships</Typography>
        <TextField label="User ID" value={userId} onChange={(event) => setUserId(event.target.value)} required />
        <TextField label="Company ID" value={companyId} onChange={(event) => setCompanyId(event.target.value)} required />
        <TextField select label="Membership role" value={role} onChange={(event) => setRole(event.target.value)}>
          <MenuItem value="OWNER">Owner</MenuItem>
          <MenuItem value="ADMIN">Administrator</MenuItem>
          <MenuItem value="MEMBER">Member</MenuItem>
          <MenuItem value="VIEWER">Viewer</MenuItem>
        </TextField>
        <Button type="submit" variant="contained" disabled={state.isLoading}>Assign membership</Button>

        {memberships?.length > 0 && (
          <>
            <Typography variant="h6">Existing memberships</Typography>
            <Table size="small">
              <TableHead>
                <TableRow>
                  <TableCell>User ID</TableCell>
                  <TableCell>Role</TableCell>
                  <TableCell>Status</TableCell>
                  <TableCell align="right">Actions</TableCell>
                </TableRow>
              </TableHead>
              <TableBody>
                {memberships.map((membership) => (
                  <TableRow key={membership.id}>
                    <TableCell>{membership.userId}</TableCell>
                    <TableCell>{membership.role}</TableCell>
                    <TableCell>{membership.active ? 'Active' : 'Inactive'}</TableCell>
                    <TableCell align="right">
                      <Button
                        size="small"
                        onClick={() => updateMembership({
                          id: membership.id,
                          version: membership.version,
                          role: membership.role,
                          active: !membership.active,
                        })}
                      >
                        {membership.active ? 'Deactivate' : 'Activate'}
                      </Button>
                    </TableCell>
                  </TableRow>
                ))}
              </TableBody>
            </Table>
          </>
        )}
      </Stack>
    </form>
  )
}
