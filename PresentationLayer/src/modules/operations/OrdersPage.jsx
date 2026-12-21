import { useState } from 'react'
import { useForm, useFieldArray, Controller } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { z } from 'zod'
import { Alert, Button, Chip, Dialog, DialogContent, DialogTitle, MenuItem, Stack, TextField, Typography } from '@mui/material'
import * as api from './operationsApi.js'
import { usePermissions } from '../../shared/hooks/usePermissions.js'
import { useFeedback } from '../../shared/hooks/useFeedback.js'
import { Feedback } from '../../shared/components/Feedback.jsx'
import { RecordsTable } from '../../shared/components/RecordsTable.jsx'
import { ProductPicker } from '../../shared/components/ProductPicker.jsx'
import { LocationPicker } from './LocationPicker.jsx'

const orderSchema = z.object({
  partnerId: z.coerce.number().positive('Select a partner'),
  orderNumber: z.string().trim().min(1, 'Order number is required').max(64),
  lines: z.array(z.object({
    product: z.object({ id: z.number() }).passthrough(),
    quantity: z.coerce.number().positive('Quantity must be positive'),
  })).min(1),
})

export function OrdersPage({ kind = 'purchase' }) {
  const purchase = kind === 'purchase'
  const { companyId, canOperate } = usePermissions()
  const [selected, setSelected] = useState(null)
  const [creating, setCreating] = useState(false)
  const useOrders = purchase ? api.useGetPurchasesQuery : api.useGetSalesQuery
  const useCreate = purchase ? api.useCreatePurchaseMutation : api.useCreateSalesMutation
  const usePartners = purchase ? api.useGetSuppliersQuery : api.useGetCustomersQuery
  const orders = useOrders(companyId, { skip: !companyId })
  const partners = usePartners(companyId, { skip: !companyId })
  const [create] = useCreate()
  if (!companyId) return <Alert severity="info">Select a company to continue.</Alert>
  return <Stack spacing={2}>
    <Stack direction="row" justifyContent="space-between"><Typography variant="h5" component="h1">{purchase ? 'Purchase orders' : 'Sales orders'}</Typography>
      {canOperate && <Button variant="contained" onClick={() => setCreating(true)}>Create order</Button>}
    </Stack>
    <RecordsTable rows={orders.data} loading={orders.isFetching} error={orders.error} columns={[
      { key: 'orderNumber', label: 'Order' },
      { key: 'partner', label: purchase ? 'Supplier' : 'Customer', render: (order) => partners.data?.find((p) => p.id === (purchase ? order.supplierId : order.customerId))?.name || '—' },
      { key: 'status', label: 'Status', render: (order) => <Chip size="small" label={order.status} /> },
      { key: 'createdAt', label: 'Created', render: (order) => new Date(order.createdAt).toLocaleDateString() },
      { key: 'actions', label: 'Actions', render: (order) => <Button onClick={() => setSelected(order.id)}>Details</Button> },
    ]} />
    <Dialog open={creating} onClose={() => setCreating(false)} fullWidth maxWidth="md">
      <DialogTitle>Create {purchase ? 'purchase' : 'sales'} order</DialogTitle>
      <DialogContent><OrderForm partners={partners.data || []} purchase={purchase} onSubmit={async (values) => {
        const result = await create({
          companyId, orderNumber: values.orderNumber,
          [purchase ? 'supplierId' : 'customerId']: values.partnerId,
          lines: values.lines.map((line) => ({ productId: line.product.id, [purchase ? 'orderedQuantity' : 'quantity']: line.quantity })),
        }).unwrap()
        setCreating(false)
        setSelected(result.id)
      }} /></DialogContent>
    </Dialog>
    <Dialog open={Boolean(selected)} onClose={() => setSelected(null)} fullWidth maxWidth="md">
      <DialogTitle>Order details <Button onClick={() => setSelected(null)}>Close</Button></DialogTitle>
      <DialogContent>{selected && <OrderDetails id={selected} purchase={purchase} companyId={companyId} canOperate={canOperate} />}</DialogContent>
    </Dialog>
  </Stack>
}

function OrderForm({ partners, purchase, onSubmit }) {
  const { control, register, handleSubmit, formState: { errors } } = useForm({
    resolver: zodResolver(orderSchema), defaultValues: { orderNumber: '', partnerId: '', lines: [{ product: null, quantity: '' }] },
  })
  const { fields, append, remove } = useFieldArray({ control, name: 'lines' })
  const feedback = useFeedback()
  return <Stack component="form" spacing={2} className="dialog-form" onSubmit={handleSubmit((values) => feedback.run(() => onSubmit(values)))}>
    <Feedback {...feedback} />
    <TextField label="Order number" {...register('orderNumber')} error={Boolean(errors.orderNumber)} helperText={errors.orderNumber?.message} />
    <Controller name="partnerId" control={control} render={({ field }) => <TextField {...field} select label={purchase ? 'Supplier' : 'Customer'}
      error={Boolean(errors.partnerId)} helperText={errors.partnerId?.message || 'Create partners under Management → Resources'}>
      {partners.filter((p) => p.active).map((partner) => <MenuItem key={partner.id} value={partner.id}>{partner.name}</MenuItem>)}
    </TextField>} />
    {fields.map((line, index) => <Stack key={line.id} spacing={1}>
      <Controller name={`lines.${index}.product`} control={control} render={({ field }) => <ProductPicker {...field}
        error={errors.lines?.[index]?.product ? 'Select a product' : ''} />} />
      <TextField label="Quantity" type="number" {...register(`lines.${index}.quantity`)}
        error={Boolean(errors.lines?.[index]?.quantity)} helperText={errors.lines?.[index]?.quantity?.message} />
      {fields.length > 1 && <Button color="error" onClick={() => remove(index)}>Remove line</Button>}
    </Stack>)}
    <Button onClick={() => append({ product: null, quantity: '' })}>Add line</Button>
    <Button type="submit" variant="contained" disabled={feedback.busy}>Create order</Button>
  </Stack>
}

function OrderDetails({ id, purchase, companyId, canOperate }) {
  const useOrder = purchase ? api.useGetPurchaseQuery : api.useGetSaleQuery
  const useStatus = purchase ? api.useUpdatePurchaseStatusMutation : api.useUpdateSalesStatusMutation
  const { data: order, isFetching, error } = useOrder(id)
  const [updateStatus] = useStatus()
  const feedback = useFeedback()
  if (error) return <Alert severity="error">Could not load the order.</Alert>
  if (!order) return <Typography>Loading order…</Typography>
  const closed = ['RECEIVED', 'DISPATCHED', 'CANCELLED'].includes(order.status)
  const completedKey = purchase ? 'receivedQuantity' : 'dispatchedQuantity'
  const quantityKey = purchase ? 'orderedQuantity' : 'quantity'
  const untouched = order.lines.every((line) => Number(line[completedKey]) === 0)
  return <Stack spacing={2}>
    <Typography variant="h6">{order.orderNumber} · {order.status}</Typography>
    <Feedback {...feedback} />
    <RecordsTable rows={order.lines} loading={isFetching} columns={[
      { key: 'productId', label: 'Product ID' },
      { key: quantityKey, label: 'Ordered' },
      { key: completedKey, label: purchase ? 'Received' : 'Dispatched' },
      { key: 'remaining', label: 'Outstanding', render: (line) => Number(line[quantityKey]) - Number(line[completedKey]) },
    ]} />
    {canOperate && !closed && <>
      <Stack direction="row" spacing={2}>
        {order.status === 'DRAFT' && untouched && <Button disabled={feedback.busy}
          onClick={() => feedback.run(() => updateStatus({ id, version: order.version, status: 'CONFIRMED' }).unwrap())}>Confirm order</Button>}
        {untouched && <Button color="error" disabled={feedback.busy}
          onClick={() => { if (window.confirm('Cancel this unfulfilled order?')) feedback.run(() => updateStatus({ id, version: order.version, status: 'CANCELLED' }).unwrap()) }}>Cancel order</Button>}
      </Stack>
      <FulfillmentForm key={`${id}-${order.version}`} order={order} purchase={purchase} companyId={companyId} />
    </>}
  </Stack>
}

function FulfillmentForm({ order, purchase, companyId }) {
  const quantityKey = purchase ? 'orderedQuantity' : 'quantity'
  const completedKey = purchase ? 'receivedQuantity' : 'dispatchedQuantity'
  const remaining = order.lines.filter((line) => Number(line[quantityKey]) > Number(line[completedKey]))
  const schema = z.object({
    locationId: z.coerce.number().positive('Select a location'),
    quantities: z.array(z.coerce.number().min(0)).refine((values) => values.some((q) => q > 0), 'Enter at least one positive quantity'),
  })
  const { control, register, handleSubmit, formState: { errors } } = useForm({
    resolver: zodResolver(schema), defaultValues: { locationId: '', quantities: remaining.map(() => '0') },
  })
  const useFulfill = purchase ? api.useReceivePurchaseMutation : api.useDispatchSalesMutation
  const [fulfill] = useFulfill()
  const feedback = useFeedback()
  return <Stack component="form" spacing={2} onSubmit={handleSubmit((values) => feedback.run(() => fulfill({
    id: order.id, version: order.version, locationId: values.locationId,
    lines: remaining.map((line, index) => ({ lineId: line.id, quantity: values.quantities[index] })).filter((line) => line.quantity > 0),
  }).unwrap(), purchase ? 'Goods received' : 'Goods dispatched'))}>
    <Typography variant="h6">{purchase ? 'Receive goods' : 'Dispatch goods'}</Typography>
    <Feedback {...feedback} />
    <Controller name="locationId" control={control} render={({ field }) => <LocationPicker companyId={companyId} value={field.value} onChange={field.onChange} />} />
    {errors.locationId && <Alert severity="error">{errors.locationId.message}</Alert>}
    {remaining.map((line, index) => <TextField key={line.id} type="number"
      label={`Product ${line.productId} — outstanding ${Number(line[quantityKey]) - Number(line[completedKey])}`}
      {...register(`quantities.${index}`)} error={Boolean(errors.quantities?.[index])}
      helperText={errors.quantities?.[index]?.message} />)}
    {errors.quantities?.message && <Alert severity="error">{errors.quantities.message}</Alert>}
    <Button variant="contained" type="submit" disabled={feedback.busy}>{purchase ? 'Receive goods' : 'Dispatch goods'}</Button>
  </Stack>
}
