import { useState } from 'react'
import {
  Button, Dialog, DialogActions, DialogContent, DialogTitle,
  Stack, Table, TableBody, TableCell, TableHead, TablePagination, TableRow,
  TextField, Typography,
} from '@mui/material'
import { useCreateCompanyMutation, useDeactivateCompanyMutation, useGetCompaniesQuery } from './companiesApi.js'

export function CompaniesPage() {
  const [page, setPage] = useState(0)
  const [size, setSize] = useState(20)
  const [search, setSearch] = useState('')
  const [open, setOpen] = useState(false)
  const [code, setCode] = useState('')
  const [name, setName] = useState('')
  const { data, isLoading } = useGetCompaniesQuery({ page, size, search, sortBy: 'name', sortDirection: 'asc' })
  const [createCompany] = useCreateCompanyMutation()
  const [deactivateCompany] = useDeactivateCompanyMutation()

  const create = async (event) => {
    event.preventDefault()
    await createCompany({ code, name })
    setCode('')
    setName('')
    setOpen(false)
  }

  return (
    <Stack spacing={2}>
      <Stack direction="row" justifyContent="space-between" alignItems="center">
        <Typography variant="h5" component="h1">Companies</Typography>
        <Button variant="contained" onClick={() => setOpen(true)}>Create company</Button>
      </Stack>
      <TextField
        size="small"
        label="Search"
        value={search}
        onChange={(event) => setSearch(event.target.value)}
      />
      <Table size="small">
        <TableHead>
          <TableRow>
            <TableCell>Code</TableCell>
            <TableCell>Name</TableCell>
            <TableCell>Status</TableCell>
            <TableCell align="right">Actions</TableCell>
          </TableRow>
        </TableHead>
        <TableBody>
          {!isLoading && data?.content?.map((company) => (
            <TableRow key={company.id}>
              <TableCell>{company.code}</TableCell>
              <TableCell>{company.name}</TableCell>
              <TableCell>{company.active ? 'Active' : 'Inactive'}</TableCell>
              <TableCell align="right">
                {company.active && (
                  <Button
                    size="small"
                    color="error"
                    onClick={() => deactivateCompany({ id: company.id, version: company.version })}
                  >Deactivate</Button>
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
        <BoxForm create={create} code={code} setCode={setCode} name={name} setName={setName} />
      </Dialog>
    </Stack>
  )
}

function BoxForm({ create, code, setCode, name, setName }) {
  return (
    <form onSubmit={create}>
      <DialogTitle>Create company</DialogTitle>
      <DialogContent>
        <Stack spacing={2} sx={{ pt: 1, minWidth: 320 }}>
          <TextField label="Code" value={code} onChange={(event) => setCode(event.target.value)} required />
          <TextField label="Name" value={name} onChange={(event) => setName(event.target.value)} required />
        </Stack>
      </DialogContent>
      <DialogActions>
        <Button type="submit" variant="contained">Create</Button>
      </DialogActions>
    </form>
  )
}
