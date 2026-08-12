import request from '@/utils/request'
import { Comment, CommentCreateParams } from '@/types/api'

// 新增评论
export const addComment = (data: CommentCreateParams) => {
  return request.post<Comment, Comment>('/comments', data)
}

// 获取某文章的评论列表
export const getCommentsByArticleId = (articleId: number) => {
  return request.get<Comment[], Comment[]>(`/comments/article/${articleId}`)
}

// 删除评论（管理员可删任意评论，普通用户仅可删自己发表的评论）
// 返回实际删除的评论数（含子回复）
export const deleteComment = (id: number) => {
  return request.delete<number, number>(`/comments/${id}`)
}
