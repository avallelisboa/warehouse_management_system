import { useEffect } from 'react'
import { useDispatch } from 'react-redux'
import { MenuItem, TextField } from '@mui/material'
import { useGetAccessibleCompaniesQuery } from '../modules/operations/operationsApi.js'
import { usePermissions } from '../shared/hooks/usePermissions.js'
import { baseApi } from '../shared/api/baseApi.js'
import { selectCompany } from '../app/selectionSlice.js'
import styles from './ApplicationLayout.module.scss'

export function CompanySelector() {
  const { companyId, user } = usePermissions()
  const dispatch = useDispatch()
  const companies = useGetAccessibleCompaniesQuery(undefined, { skip: !user || user.mustChangePassword })
  useEffect(() => {
    if (companies.data && !companies.data.some((company) => company.id === companyId)) {
      dispatch(selectCompany(companies.data[0]?.id || ''))
    }
  }, [companies.data, companyId, dispatch])
  return <TextField className={styles.company} select size="small" label="Company" value={companyId}
    error={Boolean(companies.error)} onChange={(event) => {
      dispatch(selectCompany(Number(event.target.value)))
      dispatch(baseApi.util.resetApiState())
    }}>
    {(companies.data || []).map((company) => <MenuItem key={company.id} value={company.id}>{company.name}</MenuItem>)}
  </TextField>
}
