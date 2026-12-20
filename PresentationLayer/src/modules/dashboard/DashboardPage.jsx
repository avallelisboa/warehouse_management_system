import { Card, CardContent, Grid, Stack, Table, TableBody, TableCell, TableHead, TableRow, Typography } from '@mui/material'
import { useGetDashboardQuery } from '../operations/operationsApi.js'

export function DashboardPage(){
 const {data,isLoading}=useGetDashboardQuery()
 if(isLoading)return <Typography>Loading dashboard...</Typography>
 const cards=[['Companies',data?.companyCount],['Warehouses',data?.warehouseCount],['Products',data?.productCount],['Stock quantity',data?.stockQuantity],['Purchases',data?.purchaseCount],['Sales',data?.salesCount]]
 return <Stack spacing={3}><Typography variant="h5">Dashboard</Typography><Grid container spacing={2}>{cards.map(([label,value])=><Grid key={label} size={{xs:12,sm:6,md:4}}><Card><CardContent><Typography color="text.secondary">{label}</Typography><Typography variant="h4">{value??0}</Typography></CardContent></Card></Grid>)}</Grid>
 <Stack direction={{xs:'column',md:'row'}} spacing={2}><Card sx={{flex:1}}><CardContent><Typography variant="h6">Low stock</Typography><Table size="small"><TableHead><TableRow><TableCell>SKU</TableCell><TableCell>Product</TableCell><TableCell>Quantity</TableCell><TableCell>Threshold</TableCell></TableRow></TableHead><TableBody>{data?.lowStock?.map(x=><TableRow key={x.productId}><TableCell>{x.sku}</TableCell><TableCell>{x.productName}</TableCell><TableCell>{x.quantity}</TableCell><TableCell>{x.threshold}</TableCell></TableRow>)}</TableBody></Table></CardContent></Card>
 <Card sx={{flex:1}}><CardContent><Typography variant="h6">Recent movements</Typography><Table size="small"><TableHead><TableRow><TableCell>Type</TableCell><TableCell>Product</TableCell><TableCell>Quantity</TableCell></TableRow></TableHead><TableBody>{data?.recentMovements?.map(x=><TableRow key={x.id}><TableCell>{x.type}</TableCell><TableCell>{x.productId}</TableCell><TableCell>{x.quantity}</TableCell></TableRow>)}</TableBody></Table></CardContent></Card></Stack></Stack>
}
