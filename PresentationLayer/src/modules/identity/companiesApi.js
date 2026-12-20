import { baseApi } from '../../shared/api/baseApi.js'

export const companiesApi = baseApi.injectEndpoints({
  endpoints: (build) => ({
    getCompanies: build.query({
      query: (params) => ({ url: '/companies', params }),
      providesTags: ['Companies'],
    }),
    getCompany: build.query({
      query: (id) => `/companies/${id}`,
      providesTags: (_result, _error, id) => [{ type: 'Companies', id }],
    }),
    createCompany: build.mutation({
      query: (body) => ({ url: '/companies', method: 'POST', body }),
      invalidatesTags: ['Companies'],
    }),
    updateCompany: build.mutation({
      query: ({ id, ...body }) => ({ url: `/companies/${id}`, method: 'PUT', body }),
      invalidatesTags: (_result, _error, { id }) => ['Companies', { type: 'Companies', id }],
    }),
    deactivateCompany: build.mutation({
      query: ({ id, version }) => ({ url: `/companies/${id}/deactivate`, method: 'PATCH', body: { version } }),
      invalidatesTags: ['Companies'],
    }),
  }),
})

export const {
  useGetCompaniesQuery,
  useGetCompanyQuery,
  useCreateCompanyMutation,
  useUpdateCompanyMutation,
  useDeactivateCompanyMutation,
} = companiesApi
