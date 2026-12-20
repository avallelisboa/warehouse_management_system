import { baseApi } from '../../shared/api/baseApi.js'

export const membershipsApi = baseApi.injectEndpoints({
  endpoints: (build) => ({
    getUserMemberships: build.query({
      query: (userId) => `/memberships/users/${userId}`,
      providesTags: (_result, _error, userId) => [{ type: 'Memberships', id: `user-${userId}` }],
    }),
    getCompanyMemberships: build.query({
      query: (companyId) => `/memberships/companies/${companyId}`,
      providesTags: (_result, _error, companyId) => [{ type: 'Memberships', id: `company-${companyId}` }],
    }),
    assignMembership: build.mutation({
      query: (body) => ({ url: '/memberships', method: 'POST', body }),
      invalidatesTags: ['Memberships'],
    }),
    updateMembership: build.mutation({
      query: ({ id, ...body }) => ({ url: `/memberships/${id}`, method: 'PATCH', body }),
      invalidatesTags: ['Memberships'],
    }),
  }),
})

export const {
  useGetUserMembershipsQuery,
  useGetCompanyMembershipsQuery,
  useAssignMembershipMutation,
  useUpdateMembershipMutation,
} = membershipsApi
