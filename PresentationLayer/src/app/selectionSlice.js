import { createSlice } from '@reduxjs/toolkit'

const selection = createSlice({
  name: 'selection',
  initialState: { companyId: '' },
  reducers: {
    selectCompany(state, action) { state.companyId = action.payload },
  },
})
export const { selectCompany } = selection.actions
export default selection.reducer
