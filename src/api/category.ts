import request from '@/utils/request'
import { Category } from '@/types/api'

// 创建分类
export const createCategory = (data: Omit<Category, 'id' | 'createTime' | 'updateTime'>) => {
  return request.post<number, number>('/category', data)
}

// 更新分类
export const updateCategory = (data: Category) => {
  return request.put<void, void>('/category', data)
}

// 删除分类
export const deleteCategory = (id: number) => {
  return request.delete<void, void>(`/category/${id}`)
}

// 获取分类详情
export const getCategoryDetail = (id: number) => {
  return request.get<Category, Category>(`/category/${id}`)
}

// 获取分类列表
export const getCategoryList = (status?: number) => {
  return request.get<Category[], Category[]>('/category/list', { params: { status } })
}
