import { baseApi } from '../../shared/api/baseApi.js'

export const catalogApi=baseApi.injectEndpoints({endpoints:(build)=>({
 getCategories:build.query({query:(active)=>({url:'/catalog/categories',params:active==null?{}:{active}}),providesTags:['Catalog']}),
 createCategory:build.mutation({query:(body)=>({url:'/catalog/categories',method:'POST',body}),invalidatesTags:['Catalog']}),
 getUnits:build.query({query:(active)=>({url:'/catalog/units',params:active==null?{}:{active}}),providesTags:['Catalog']}),
 createUnit:build.mutation({query:(body)=>({url:'/catalog/units',method:'POST',body}),invalidatesTags:['Catalog']}),
 getProducts:build.query({query:(params)=>({url:'/catalog/products',params}),providesTags:['Catalog']}),
 createProduct:build.mutation({query:(body)=>({url:'/catalog/products',method:'POST',body}),invalidatesTags:['Catalog']}),
})})
export const {useGetCategoriesQuery,useCreateCategoryMutation,useGetUnitsQuery,useCreateUnitMutation,useGetProductsQuery,useCreateProductMutation}=catalogApi
