import request from '@/utils/request'
import { ApiResponse, Category } from '@/types/api'

// 创建分类
export const createCategory = (data: Omit<Category, 'id' | 'createTime' | 'updateTime'>) => {
  return request.post<ApiResponse<number>>('/category', data)
}

// 更新分类
export const updateCategory = (data: Category) => {
  return request.put<ApiResponse<void>>('/category', data)
}

// 删除分类
export const deleteCategory = (id: number) => {
  return request.delete<ApiResponse<void>>(`/category/${id}`)
}

// 获取分类详情
export const getCategoryDetail = (id: number) => {
  return request.get<ApiResponse<Category>>(`/category/${id}`)
}

// 获取分类列表
export const getCategoryList = (status?: number) => {
  return request.get<ApiResponse<Category[]>>('/category/list', { params: { status } })
}