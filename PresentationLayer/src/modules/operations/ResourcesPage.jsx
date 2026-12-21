import { useState } from 'react'
import { Alert, Button, Dialog, DialogContent, DialogTitle, MenuItem, Stack, Tab, Tabs, TextField, Typography } from '@mui/material'
import { usePermissions } from '../../shared/hooks/usePermissions.js'
import { RecordForm } from '../../shared/components/RecordForm.jsx'
import { RecordsTable } from '../../shared/components/RecordsTable.jsx'
import * as api from './operationsApi.js'

const resourceFields = [
  { name: 'code', label: 'Code' }, { name: 'name', label: 'Name' },
]
export function ResourcesPage() {
  const [tab, setTab] = useState(0)
  const { companyId } = usePermissions()
  return <Stack spacing={2}>
    <Typography variant="h5" component="h1">Resources</Typography>
    <Tabs value={tab} onChange={(_event, value) => setTab(value)}>
      <Tab label="Warehouses" /><Tab label="Suppliers" /><Tab label="Customers" />
    </Tabs>
    {!companyId ? <Alert severity="info">Select a company to continue.</Alert>
      : tab === 0 ? <Warehouses companyId={companyId} />
        : <Partners key={tab} companyId={companyId} supplier={tab === 1} />}
  </Stack>
}

function Warehouses({ companyId }) {
  const { canManage } = usePermissions()
  const [selected, setSelected] = useState('')
  const [editing, setEditing] = useState(null)
  const warehouses = api.useGetWarehousesQuery(companyId)
  const locations = api.useGetLocationsQuery(selected, { skip: !selected })
  const [create] = api.useCreateWarehouseMutation()
  const [update] = api.useUpdateWarehouseMutation()
  const [createLocation] = api.useCreateLocationMutation()
  return <Stack spacing={2}>
    {canManage && <RecordForm fields={[...resourceFields, { name: 'address', label: 'Address', required: false }]}
      submitLabel="Create warehouse" onSubmit={(values) => create({ ...values, companyId }).unwrap()} />}
    <RecordsTable rows={warehouses.data} loading={warehouses.isFetching} error={warehouses.error} columns={[
      { key: 'code', label: 'Code' }, { key: 'name', label: 'Warehouse' }, { key: 'address', label: 'Address' },
      { key: 'active', label: 'Status', render: (row) => row.active ? 'Active' : 'Inactive' },
      { key: 'actions', label: 'Actions', render: (row) => canManage && <Button onClick={() => setEditing(row)}>Edit</Button> },
    ]} />
    <Typography variant="h6">Storage locations</Typography>
    <TextField select size="small" label="Warehouse" value={selected} onChange={(event) => setSelected(event.target.value)}>
      {warehouses.data?.map((warehouse) => <MenuItem key={warehouse.id} value={warehouse.id}>{warehouse.name}</MenuItem>)}
    </TextField>
    {selected && <>
      {canManage && <RecordForm key={selected} fields={resourceFields} submitLabel="Create location"
        onSubmit={(values) => createLocation({ warehouseId: selected, ...values }).unwrap()} />}
      <RecordsTable rows={locations.data} error={locations.error} loading={locations.isFetching}
        columns={[{ key: 'code', label: 'Code' }, { key: 'name', label: 'Location' }]} />
    </>}
    <Dialog open={Boolean(editing)} onClose={() => setEditing(null)} fullWidth>
      <DialogTitle>Edit warehouse</DialogTitle><DialogContent>
        {editing && <RecordForm key={editing.id} initial={editing}
          fields={[...resourceFields, { name: 'address', label: 'Address', required: false },
            { name: 'active', label: 'Status', options: [{ value: 'true', label: 'Active' }, { value: 'false', label: 'Inactive' }] }]}
          onSubmit={async (values) => { await update({ ...editing, ...values, active: values.active === 'true' }).unwrap(); setEditing(null) }} />}
      </DialogContent>
    </Dialog>
  </Stack>
}

function Partners({ companyId, supplier }) {
  const { canManage } = usePermissions()
  const usePartners = supplier ? api.useGetSuppliersQuery : api.useGetCustomersQuery
  const useCreate = supplier ? api.useCreateSupplierMutation : api.useCreateCustomerMutation
  const partners = usePartners(companyId)
  const [create] = useCreate()
  return <Stack spacing={2}>
    {canManage && <RecordForm fields={[...resourceFields, { name: 'email', label: 'Email', required: false, type: 'email' },
      { name: 'phone', label: 'Phone', required: false }]} submitLabel={`Create ${supplier ? 'supplier' : 'customer'}`}
      onSubmit={(values) => create({ ...values, companyId }).unwrap()} />}
    <RecordsTable rows={partners.data} error={partners.error} loading={partners.isFetching} columns={[
      { key: 'code', label: 'Code' }, { key: 'name', label: 'Name' }, { key: 'email', label: 'Email' }, { key: 'phone', label: 'Phone' },
    ]} />
  </Stack>
}
