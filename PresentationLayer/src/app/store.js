import { configureStore } from '@reduxjs/toolkit'
import { baseApi } from '../shared/api/baseApi.js'
import authReducer from '../modules/auth/authSlice.js'
import selectionReducer from './selectionSlice.js'

export const store = configureStore({
  reducer: {
    auth: authReducer,
    selection: selectionReducer,
    [baseApi.reducerPath]: baseApi.reducer,
  },
  middleware: (getDefaultMiddleware) =>
    getDefaultMiddleware().concat(baseApi.middleware),
})
