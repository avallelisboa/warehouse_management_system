import { Alert, Card, CardContent, Grid, Stack, Typography } from '@mui/material'
import { useGetDashboardQuery } from '../operations/operationsApi.js'
import { usePermissions } from '../../shared/hooks/usePermissions.js'
import { RecordsTable } from '../../shared/components/RecordsTable.jsx'

export function DashboardPage() {
  const { companyId } = usePermissions()
  const { data, isFetching, error } = useGetDashboardQuery(companyId, { skip: !companyId })
  if (!companyId) return <Alert severity="info">Select a company to view its dashboard.</Alert>
  if (error) return <Alert severity="error">Could not load the dashboard.</Alert>
  const cards = [['Warehouses', data?.warehouseCount], ['Shared products', data?.productCount],
    ['Suppliers', data?.supplierCount], ['Customers', data?.customerCount], ['Purchase orders', data?.purchaseCount], ['Sales orders', data?.salesCount]]
  return <Stack spacing={3}>
    <Typography variant="h5" component="h1">Dashboard</Typography>
    <Grid container spacing={2}>{cards.map(([label, value]) => <Grid key={label} size={{ xs: 12, sm: 6, md: 4 }}>
      <Card variant="outlined"><CardContent><Typography color="text.secondary">{label}</Typography><Typography variant="h4">{value ?? '—'}</Typography></CardContent></Card>
    </Grid>)}</Grid>
    <Typography variant="h6">Low-stock balances</Typography>
    <RecordsTable rows={data?.lowStock?.map((row, index) => ({ ...row, id: index }))} loading={isFetching} columns={[
      { key: 'sku', label: 'SKU' }, { key: 'productName', label: 'Product' }, { key: 'quantity', label: 'Quantity' }, { key: 'threshold', label: 'Threshold' },
    ]} />
    <Typography variant="h6">Recent movements</Typography>
    <RecordsTable rows={data?.recentMovements} loading={isFetching} columns={[
      { key: 'type', label: 'Type' }, { key: 'productId', label: 'Product ID' }, { key: 'quantity', label: 'Signed quantity' },
      { key: 'createdAt', label: 'Date', render: (row) => new Date(row.createdAt).toLocaleString() },
    ]} />
  </Stack>
}
