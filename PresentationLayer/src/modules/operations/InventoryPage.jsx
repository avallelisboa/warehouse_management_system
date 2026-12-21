import { useState } from 'react'
import { Controller, useForm, useWatch } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { z } from 'zod'
import { Alert, Button, MenuItem, Stack, TextField, Typography } from '@mui/material'
import * as api from './operationsApi.js'
import { usePermissions } from '../../shared/hooks/usePermissions.js'
import { useFeedback } from '../../shared/hooks/useFeedback.js'
import { Feedback } from '../../shared/components/Feedback.jsx'
import { RecordsTable } from '../../shared/components/RecordsTable.jsx'
import { ProductPicker } from '../../shared/components/ProductPicker.jsx'
import { LocationPicker } from './LocationPicker.jsx'

const movementColumns = [
  { key: 'createdAt', label: 'Date', render: (row) => new Date(row.createdAt).toLocaleString() },
  { key: 'locationId', label: 'Location ID' }, { key: 'productId', label: 'Product ID' },
  { key: 'type', label: 'Movement' }, { key: 'quantity', label: 'Signed quantity' },
  { key: 'referenceType', label: 'Source' }, { key: 'referenceId', label: 'Order ID' }, { key: 'note', label: 'Note' },
]

export function InventoryPage({ reports = false }) {
  const { companyId, canOperate, admin } = usePermissions()
  const [location, setLocation] = useState('')
  const [allCompanies, setAllCompanies] = useState(false)
  const balances = api.useGetBalancesQuery(location, { skip: !location })
  const movements = api.useGetMovementsQuery({ companyId: allCompanies ? undefined : companyId, limit: reports ? 500 : 50 }, { skip: !companyId })
  const apiUrl = import.meta.env.VITE_API_BASE_URL || '/api'
  if (!companyId) return <Alert severity="info">Select a company to continue.</Alert>
  return <Stack spacing={2}>
    <Typography variant="h5" component="h1">{reports ? 'Inventory and movement reports' : 'Inventory'}</Typography>
    <LocationPicker companyId={companyId} value={location} onChange={setLocation} />
    {location && <>
      <RecordsTable rows={balances.data} error={balances.error} loading={balances.isFetching}
        columns={[{ key: 'productId', label: 'Product ID' }, { key: 'quantity', label: 'Available stock' }]} />
      {reports && <Button component="a" href={`${apiUrl}/reports/stock.csv?locationId=${location}`} download>Export stock CSV</Button>}
    </>}
    {!reports && canOperate && <StockForm companyId={companyId} />}
    <Typography variant="h6">Movement history</Typography>
    {reports && admin && <TextField select size="small" label="Report scope" value={allCompanies ? 'all' : 'company'}
      onChange={(event) => setAllCompanies(event.target.value === 'all')}>
      <MenuItem value="company">Selected company</MenuItem><MenuItem value="all">All companies</MenuItem>
    </TextField>}
    <RecordsTable rows={movements.data} error={movements.error} loading={movements.isFetching} columns={movementColumns} />
    <Typography color="text.secondary">Latest {reports ? 500 : 50} movements. Quantities are expressed in each product’s unit.</Typography>
    {reports && <Button component="a" href={`${apiUrl}/reports/movements.csv?limit=500${allCompanies ? '' : `&companyId=${companyId}`}`} download>Export movements CSV</Button>}
  </Stack>
}

const stockSchema = z.object({
  type: z.enum(['receive', 'dispatch', 'adjust', 'transfer']),
  locationId: z.coerce.number().positive('Select a source location'),
  targetId: z.coerce.number(),
  product: z.object({ id: z.number() }).passthrough(),
  quantity: z.coerce.number().refine((quantity) => quantity !== 0, 'Quantity must not be zero'),
  note: z.string().trim().min(1, 'A reason or reference note is required'),
}).superRefine((values, context) => {
  if (values.type !== 'adjust' && values.quantity < 0) context.addIssue({ code: 'custom', path: ['quantity'], message: 'Quantity must be positive' })
  if (values.type === 'transfer' && (!values.targetId || values.targetId === values.locationId)) context.addIssue({ code: 'custom', path: ['targetId'], message: 'Select a different target location' })
})

function StockForm({ companyId }) {
  const { control, register, handleSubmit, reset, formState: { errors } } = useForm({
    resolver: zodResolver(stockSchema),
    defaultValues: { type: 'receive', locationId: '', targetId: '', product: null, quantity: '', note: '' },
  })
  const type = useWatch({ control, name: 'type' })
  const [receive] = api.useReceiveStockMutation()
  const [dispatch] = api.useDispatchStockMutation()
  const [adjust] = api.useAdjustStockMutation()
  const [transfer] = api.useTransferStockMutation()
  const feedback = useFeedback()
  return <Stack component="form" spacing={2} onSubmit={handleSubmit(async (values) => {
    const body = { locationId: values.locationId, productId: values.product.id, quantity: values.quantity, note: values.note }
    const actions = {
      receive: () => receive(body).unwrap(), dispatch: () => dispatch(body).unwrap(),
      adjust: () => adjust({ ...body, quantityDelta: values.quantity }).unwrap(),
      transfer: () => transfer({ ...body, fromLocationId: values.locationId, toLocationId: values.targetId }).unwrap(),
    }
    if (await feedback.run(actions[values.type], 'Stock updated')) reset({ ...values, quantity: '', note: '' })
  })}>
    <Typography variant="h6">Stock operation</Typography><Feedback {...feedback} />
    <Alert severity="info">Use order details for purchase receipts and sales dispatches. Manual operations do not fulfill orders.</Alert>
    <Controller name="type" control={control} render={({ field }) => <TextField {...field} select label="Operation">
      <MenuItem value="receive">Manual receipt</MenuItem><MenuItem value="dispatch">Manual dispatch</MenuItem>
      <MenuItem value="adjust">Count adjustment (signed delta)</MenuItem><MenuItem value="transfer">Transfer</MenuItem>
    </TextField>} />
    <Controller name="locationId" control={control} render={({ field }) => <LocationPicker companyId={companyId} value={field.value} onChange={field.onChange} label="Source location" />} />
    {errors.locationId && <Alert severity="error">{errors.locationId.message}</Alert>}
    {type === 'transfer' && <Controller name="targetId" control={control} render={({ field }) => <LocationPicker companyId={companyId} value={field.value} onChange={field.onChange} label="Target location" />} />}
    {errors.targetId && <Alert severity="error">{errors.targetId.message}</Alert>}
    <Controller name="product" control={control} render={({ field }) => <ProductPicker {...field} error={errors.product ? 'Select a product' : ''} />} />
    <TextField label={type === 'adjust' ? 'Quantity delta' : 'Quantity'} type="number" {...register('quantity')} error={Boolean(errors.quantity)} helperText={errors.quantity?.message} />
    <TextField label="Reason / note" {...register('note')} error={Boolean(errors.note)} helperText={errors.note?.message} />
    <Button variant="contained" type="submit" disabled={feedback.busy}>Apply stock operation</Button>
  </Stack>
}
