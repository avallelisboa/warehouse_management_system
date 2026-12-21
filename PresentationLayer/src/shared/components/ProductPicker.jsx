import { useEffect, useState } from 'react'
import { Autocomplete, TextField } from '@mui/material'
import { useGetProductsQuery } from '../../modules/catalog/catalogApi.js'

export function ProductPicker({ value, onChange, error, label = 'Product' }) {
  const [input, setInput] = useState('')
  const [search, setSearch] = useState('')
  useEffect(() => {
    const timer = setTimeout(() => setSearch(input), 250)
    return () => clearTimeout(timer)
  }, [input])
  const products = useGetProductsQuery({ page: 0, size: 30, search, active: true })
  return <Autocomplete options={products.data?.content || []} value={value || null}
    onChange={(_event, product) => onChange(product)} onInputChange={(_event, text) => setInput(text)}
    isOptionEqualToValue={(a, b) => a.id === b.id} getOptionLabel={(product) => `${product.sku} — ${product.name}`}
    filterOptions={(options) => options} loading={products.isFetching}
    renderInput={(params) => <TextField {...params} label={label} size="small" error={Boolean(error || products.error)}
      helperText={error || (products.error ? 'Cannot load products' : 'Search by SKU or name')} />} />
}
