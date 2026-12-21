import { baseApi } from '../../shared/api/baseApi.js'

export const usersApi = baseApi.injectEndpoints({
  endpoints: (build) => ({
    getUsers: build.query({
      query: (params) => ({ url: '/users', params }),
      providesTags: ['Users'],
    }),
    getUser: build.query({
      query: (id) => `/users/${id}`,
      providesTags: (_result, _error, id) => [{ type: 'Users', id }],
    }),
    createUser: build.mutation({
      query: (body) => ({ url: '/users', method: 'POST', body }),
      invalidatesTags: ['Users'],
    }),
    updateUser: build.mutation({
      query: ({ id, ...body }) => ({ url: `/users/${id}`, method: 'PUT', body }),
      invalidatesTags: (_result, _error, { id }) => ['Users', { type: 'Users', id }],
    }),
    deactivateUser: build.mutation({
      query: ({ id, version }) => ({ url: `/users/${id}/deactivate`, method: 'PATCH', body: { version } }),
      invalidatesTags: ['Users'],
    }),
    changePassword: build.mutation({
      query: ({ id, ...body }) => ({ url: `/users/${id}/password/change`, method: 'PATCH', body }),
    }),
    resetPassword: build.mutation({
      query: ({ id, ...body }) => ({ url: `/users/${id}/password/reset`, method: 'PATCH', body }),
      invalidatesTags: ['Users'],
    }),
  }),
})

export const {
  useGetUsersQuery,
  useGetUserQuery,
  useCreateUserMutation,
  useUpdateUserMutation,
  useDeactivateUserMutation,
  useChangePasswordMutation,
  useResetPasswordMutation,
} = usersApi
