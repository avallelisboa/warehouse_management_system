import { useState } from 'react'
import { MenuItem, Stack, TextField } from '@mui/material'
import { useGetWarehousesQuery, useGetLocationsQuery } from './operationsApi.js'

export function LocationPicker({ companyId, value, onChange, label = 'Location' }) {
  const [warehouse, setWarehouse] = useState('')
  const warehouses = useGetWarehousesQuery(companyId, { skip: !companyId })
  const locations = useGetLocationsQuery(warehouse, { skip: !warehouse })
  return <Stack direction={{ xs: 'column', sm: 'row' }} spacing={2}>
    <TextField select fullWidth size="small" label={`${label} warehouse`} value={warehouse}
      error={Boolean(warehouses.error)} onChange={(event) => { setWarehouse(event.target.value); onChange('') }}>
      {(warehouses.data || []).filter((item) => item.active).map((item) => <MenuItem key={item.id} value={item.id}>{item.name}</MenuItem>)}
    </TextField>
    <TextField select fullWidth size="small" label={label} value={value || ''} disabled={!warehouse}
      error={Boolean(locations.error)} onChange={(event) => onChange(Number(event.target.value))}>
      {(locations.data || []).filter((item) => item.active).map((item) => <MenuItem key={item.id} value={item.id}>{item.name}</MenuItem>)}
    </TextField>
  </Stack>
}
