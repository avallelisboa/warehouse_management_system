import { createApi, fetchBaseQuery } from '@reduxjs/toolkit/query/react'

export const baseApi = createApi({
  reducerPath: 'api',
  tagTypes: ['Auth', 'Companies', 'Users', 'Memberships', 'Catalog', 'Warehouses', 'Inventory', 'Partners', 'Purchases', 'Sales'],
  baseQuery: fetchBaseQuery({
    baseUrl: import.meta.env.VITE_API_BASE_URL || '/api',
    credentials: 'include',
    prepareHeaders: (headers) => {
      const match = document.cookie.match(/(?:^|; )XSRF-TOKEN=([^;]*)/) 
      if (match) {
        headers.set('X-XSRF-TOKEN', decodeURIComponent(match[1]))
      }
      return headers
    },
  }),
  endpoints: () => ({}),
})
