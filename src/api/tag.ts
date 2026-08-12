import request from '@/utils/request'
import { Tag } from '@/types/api'

// 创建标签
export const createTag = (data: Omit<Tag, 'id' | 'createTime' | 'updateTime'>) => {
  return request.post<number, number>('/tag', data)
}

// 更新标签
export const updateTag = (data: Tag) => {
  return request.put<void, void>('/tag', data)
}

// 删除标签
export const deleteTag = (id: number) => {
  return request.delete<void, void>(`/tag/${id}`)
}

// 获取标签详情
export const getTagDetail = (id: number) => {
  return request.get<Tag, Tag>(`/tag/${id}`)
}

// 获取标签列表
export const getTagList = (status?: number) => {
  return request.get<Tag[], Tag[]>('/tag/list', { params: { status } })
}
