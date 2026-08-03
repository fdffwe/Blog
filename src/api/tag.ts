import request from '@/utils/request'
import { ApiResponse, Tag } from '@/types/api'

// 创建标签
export const createTag = (data: Omit<Tag, 'id' | 'createTime' | 'updateTime'>) => {
  return request.post<ApiResponse<number>>('/tag', data)
}

// 更新标签
export const updateTag = (data: Tag) => {
  return request.put<ApiResponse<void>>('/tag', data)
}

// 删除标签
export const deleteTag = (id: number) => {
  return request.delete<ApiResponse<void>>(`/tag/${id}`)
}

// 获取标签详情
export const getTagDetail = (id: number) => {
  return request.get<ApiResponse<Tag>>(`/tag/${id}`)
}

// 获取标签列表
export const getTagList = (status?: number) => {
  return request.get<ApiResponse<Tag[]>>('/tag/list', { params: { status } })
}