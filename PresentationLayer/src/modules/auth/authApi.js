import { baseApi } from '../../shared/api/baseApi.js'

export const authApi = baseApi.injectEndpoints({
  endpoints: (build) => ({
    csrf: build.query({
      query: () => '/auth/csrf',
    }),
    login: build.mutation({
      query: ({ username, password }) => ({
        url: '/auth/login',
        method: 'POST',
        headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
        body: new URLSearchParams({ username, password }),
      }),
    }),
    logout: build.mutation({
      query: () => ({ url: '/auth/logout', method: 'POST' }),
    }),
    me: build.query({
      query: () => '/auth/me',
      providesTags: ['Auth'],
    }),
  }),
  overrideExisting: false,
})

export const {
  useCsrfQuery,
  useLoginMutation,
  useLogoutMutation,
  useMeQuery,
} = authApi
