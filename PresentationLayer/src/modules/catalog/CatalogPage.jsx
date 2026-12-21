import { useState } from 'react'
import { z } from 'zod'
import { Button, Dialog, DialogContent, DialogTitle, MenuItem, Stack, Tab, TablePagination, Tabs, TextField, Typography } from '@mui/material'
import * as api from './catalogApi.js'
import { usePermissions } from '../../shared/hooks/usePermissions.js'
import { RecordForm } from '../../shared/components/RecordForm.jsx'
import { RecordsTable } from '../../shared/components/RecordsTable.jsx'

const statusField = { name: 'active', label: 'Status', options: [{ value: 'true', label: 'Active' }, { value: 'false', label: 'Inactive' }] }
export function CatalogPage() {
  const [tab, setTab] = useState(0)
  return <Stack spacing={2}>
    <Typography variant="h5" component="h1">Shared catalog</Typography>
    <Tabs value={tab} onChange={(_event, value) => setTab(value)}><Tab label="Products" /><Tab label="Categories" /><Tab label="Units" /></Tabs>
    {tab === 0 ? <Products /> : <ReferenceData key={tab} category={tab === 1} />}
  </Stack>
}

function Products() {
  const { admin } = usePermissions()
  const [page, setPage] = useState(0)
  const [search, setSearch] = useState('')
  const [sortBy, setSortBy] = useState('name')
  const [editing, setEditing] = useState(null)
  const products = api.useGetProductsQuery({ page, size: 20, search, sortBy, sortDirection: 'asc' })
  const categories = api.useGetCategoriesQuery()
  const units = api.useGetUnitsQuery()
  const [create] = api.useCreateProductMutation()
  const [update] = api.useUpdateProductMutation()
  const fields = [
    { name: 'sku', label: 'SKU' }, { name: 'name', label: 'Name' }, { name: 'description', label: 'Description', required: false },
    { name: 'unitId', label: 'Unit', options: units.data?.map((unit) => ({ value: unit.id, label: unit.name })) || [] },
    { name: 'categoryId', label: 'Category', required: false, options: [{ value: '', label: 'None' }, ...(categories.data?.map((category) => ({ value: category.id, label: category.name })) || [])] },
    { name: 'lowStockThreshold', label: 'Low-stock threshold', type: 'number', defaultValue: 0, schema: z.coerce.number().min(0) },
  ]
  return <Stack spacing={2}>
    <Stack direction="row" spacing={2}>
      <TextField fullWidth label="Search products" size="small" value={search} onChange={(event) => { setSearch(event.target.value); setPage(0) }} />
      <TextField select label="Sort" size="small" value={sortBy} onChange={(event) => { setSortBy(event.target.value); setPage(0) }}>
        <MenuItem value="name">Name</MenuItem><MenuItem value="sku">SKU</MenuItem>
      </TextField>
      {admin && <Button onClick={() => setEditing({ active: true })}>Create product</Button>}
    </Stack>
    <RecordsTable rows={products.data?.content} loading={products.isFetching} error={products.error} columns={[
      { key: 'sku', label: 'SKU' }, { key: 'name', label: 'Name' },
      { key: 'unitId', label: 'Unit', render: (row) => units.data?.find((unit) => unit.id === row.unitId)?.code },
      { key: 'barcodes', label: 'Barcodes', render: (row) => row.barcodes?.map((barcode) => barcode.barcode).join(', ') },
      { key: 'active', label: 'Status', render: (row) => row.active ? 'Active' : 'Inactive' },
      { key: 'actions', label: 'Actions', render: (row) => admin && <Button onClick={() => setEditing(row)}>Edit</Button> },
    ]} />
    <TablePagination component="div" count={products.data?.totalElements || 0} page={page}
      rowsPerPage={20} rowsPerPageOptions={[20]} onPageChange={(_event, next) => setPage(next)} />
    <Dialog open={Boolean(editing)} onClose={() => setEditing(null)} fullWidth>
      <DialogTitle>{editing?.id ? 'Edit product' : 'Create product'}</DialogTitle><DialogContent>
        {editing && <RecordForm key={editing.id || 'new'} initial={editing}
          fields={[...fields, ...(editing.id ? [statusField] : [{ name: 'barcodes', label: 'Barcodes (comma separated)', required: false }])]}
          onSubmit={async (values) => {
            const body = { ...editing, ...values, unitId: Number(values.unitId), categoryId: values.categoryId ? Number(values.categoryId) : null,
              active: values.active === 'true', lowStockThreshold: Number(values.lowStockThreshold) }
            if (editing.id) await update(body).unwrap()
            else await create({ ...body, barcodes: values.barcodes.split(',').map((value) => value.trim()).filter(Boolean) }).unwrap()
            setEditing(null)
          }} />}
      </DialogContent>
    </Dialog>
  </Stack>
}

function ReferenceData({ category }) {
  const { admin } = usePermissions()
  const [editing, setEditing] = useState(null)
  const useRecords = category ? api.useGetCategoriesQuery : api.useGetUnitsQuery
  const useCreate = category ? api.useCreateCategoryMutation : api.useCreateUnitMutation
  const useUpdate = category ? api.useUpdateCategoryMutation : api.useUpdateUnitMutation
  const records = useRecords()
  const [create] = useCreate()
  const [update] = useUpdate()
  return <Stack spacing={2}>
    {admin && <Button onClick={() => setEditing({ active: true })}>Create {category ? 'category' : 'unit'}</Button>}
    <RecordsTable rows={records.data} loading={records.isFetching} error={records.error} columns={[
      { key: 'code', label: 'Code' }, { key: 'name', label: 'Name' },
      { key: 'active', label: 'Status', render: (row) => row.active ? 'Active' : 'Inactive' },
      { key: 'actions', label: 'Actions', render: (row) => admin && <Button onClick={() => setEditing(row)}>Edit</Button> },
    ]} />
    <Dialog open={Boolean(editing)} onClose={() => setEditing(null)} fullWidth>
      <DialogTitle>{editing?.id ? 'Edit' : 'Create'} {category ? 'category' : 'unit'}</DialogTitle>
      <DialogContent>{editing && <RecordForm key={editing.id || 'new'} initial={editing}
        fields={[{ name: 'code', label: 'Code' }, { name: 'name', label: 'Name' },
          ...(!category ? [{ name: 'decimalPlaces', label: 'Decimal places', type: 'number', defaultValue: 0, schema: z.coerce.number().int().min(0).max(6) }] : []),
          ...(editing.id ? [statusField] : [])]}
        onSubmit={async (values) => {
          const body = { ...editing, ...values, active: values.active === 'true', decimalPlaces: Number(values.decimalPlaces || 0) }
          await (editing.id ? update(body) : create(body)).unwrap()
          setEditing(null)
        }} />}</DialogContent>
    </Dialog>
  </Stack>
}
