import { Alert, LinearProgress, Paper, Table, TableBody, TableCell, TableContainer, TableHead, TableRow, Typography } from '@mui/material'

export function RecordsTable({ rows = [], columns, loading, error, rowKey = 'id' }) {
  if (error) return <Alert severity="error">{error?.data?.error || 'Could not load records.'}</Alert>
  return <Paper variant="outlined">
    {loading && <LinearProgress aria-label="Loading records" />}
    <TableContainer><Table size="small"><TableHead><TableRow>
      {columns.map((column) => <TableCell key={column.key}>{column.label}</TableCell>)}
    </TableRow></TableHead><TableBody>
      {rows.map((row, index) => <TableRow key={row[rowKey] ?? index}>
        {columns.map((column) => <TableCell key={column.key}>{column.render ? column.render(row) : row[column.key]}</TableCell>)}
      </TableRow>)}
    </TableBody></Table></TableContainer>
    {!loading && !rows.length && <Typography className="empty-state" color="text.secondary">No records found.</Typography>}
  </Paper>
}
