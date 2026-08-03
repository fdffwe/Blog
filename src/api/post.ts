import request from '@/utils/request'
import { ApiResponse, Post, PostParams } from '@/types/api'

// 创建文章
export const createPost = (data: PostParams) => {
  return request.post<ApiResponse<number>>('/post', data)
}

// 更新文章
export const updatePost = (data: PostParams & { id: number }) => {
  return request.put<ApiResponse<void>>('/post', data)
}

// 删除文章
export const deletePost = (id: number) => {
  return request.delete<ApiResponse<void>>(`/post/${id}`)
}

// 获取文章详情
export const getPostDetail = (id: number) => {
  return request.get<ApiResponse<Post>>(`/post/${id}`)
}

// 获取文章列表
export const getPostList = (params?: {
  page?: number
  size?: number
  status?: number
}) => {
  return request.get<ApiResponse<Post[]>>('/post/list', { params })
}