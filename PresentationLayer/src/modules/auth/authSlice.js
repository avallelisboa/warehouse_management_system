import { createSlice } from '@reduxjs/toolkit'

const authSlice = createSlice({
  name: 'auth',
  initialState: {
    user: null,
  },
  reducers: {
    setAuthenticatedUser(state, action) {
      state.user = action.payload
    },
    clearAuthenticatedUser(state) {
      state.user = null
    },
  },
})

export const { setAuthenticatedUser, clearAuthenticatedUser } = authSlice.actions
export default authSlice.reducer
