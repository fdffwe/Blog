import request from '@/utils/request'
import { Post, PostParams, PageData } from '@/types/api'

// 创建文章
export const createPost = (data: PostParams) => {
  return request.post<number, number>('/post', data)
}

// 更新文章
export const updatePost = (data: PostParams & { id: number }) => {
  return request.put<void, void>('/post', data)
}

// 删除文章
export const deletePost = (id: number) => {
  return request.delete<void, void>(`/post/${id}`)
}

// 获取文章详情
export const getPostDetail = (id: number) => {
  return request.get<Post, Post>(`/post/${id}`)
}

// 获取文章列表（分页，返回 records + total）
// authorId：按作者筛选（如「我的文章」）；非管理员查看全局列表时后端只返回已发布的公开文章
export const getPostList = (params?: {
  page?: number
  size?: number
  status?: number
  authorId?: number
}) => {
  return request.get<PageData<Post>, PageData<Post>>('/post/list', { params })
}
