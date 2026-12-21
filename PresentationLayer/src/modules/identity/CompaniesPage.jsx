import { useState } from 'react'
import { Button, Dialog, DialogContent, DialogTitle, Stack, TablePagination, TextField, Typography } from '@mui/material'
import { useCreateCompanyMutation, useUpdateCompanyMutation, useGetCompaniesQuery } from './companiesApi.js'
import { RecordForm } from '../../shared/components/RecordForm.jsx'
import { RecordsTable } from '../../shared/components/RecordsTable.jsx'

export function CompaniesPage() {
  const [page, setPage] = useState(0)
  const [search, setSearch] = useState('')
  const [editing, setEditing] = useState(null)
  const companies = useGetCompaniesQuery({ page, size: 20, search, sortBy: 'name', sortDirection: 'asc' })
  const [create] = useCreateCompanyMutation()
  const [update] = useUpdateCompanyMutation()
  return <Stack spacing={2}>
    <Typography variant="h5" component="h1">Companies</Typography>
    <Button variant="contained" onClick={() => setEditing({})}>Create company</Button>
    <TextField label="Search companies" value={search} onChange={(event) => { setSearch(event.target.value); setPage(0) }} />
    <RecordsTable rows={companies.data?.content} error={companies.error} loading={companies.isFetching} columns={[
      { key: 'code', label: 'Code' }, { key: 'name', label: 'Name' },
      { key: 'active', label: 'Status', render: (row) => row.active ? 'Active' : 'Inactive' },
      { key: 'actions', label: 'Actions', render: (row) => <Button onClick={() => setEditing(row)}>Edit</Button> },
    ]} />
    <TablePagination component="div" count={companies.data?.totalElements || 0} page={page} rowsPerPage={20}
      rowsPerPageOptions={[20]} onPageChange={(_event, next) => setPage(next)} />
    <Dialog open={Boolean(editing)} onClose={() => setEditing(null)} fullWidth>
      <DialogTitle>{editing?.id ? 'Edit company' : 'Create company'}</DialogTitle><DialogContent>
        {editing && <RecordForm key={editing.id || 'new'} initial={editing} fields={[
          { name: 'code', label: 'Code' }, { name: 'name', label: 'Name' },
          ...(editing.id ? [{ name: 'active', label: 'Status', options: [{ value: 'true', label: 'Active' }, { value: 'false', label: 'Inactive' }] }] : []),
        ]} onSubmit={async (values) => {
          await (editing.id ? update({ ...editing, ...values, active: values.active === 'true' }) : create(values)).unwrap()
          setEditing(null)
        }} />}
      </DialogContent>
    </Dialog>
  </Stack>
}
