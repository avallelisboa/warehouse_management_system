import { configureStore } from '@reduxjs/toolkit'
import { baseApi } from '../shared/api/baseApi.js'
import authReducer from '../modules/auth/authSlice.js'

export const store = configureStore({
  reducer: {
    auth: authReducer,
    [baseApi.reducerPath]: baseApi.reducer,
  },
  middleware: (getDefaultMiddleware) =>
    getDefaultMiddleware().concat(baseApi.middleware),
})
