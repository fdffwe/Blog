// API响应数据类型
export interface ApiResponse<T = any> {
  code: number
  message: string
  data: T
}

// 分页数据类型
export interface PageData<T> {
  records: T[]
  total: number
  size: number
  current: number
}

// 用户信息类型
export interface UserInfo {
  id: number
  username: string
  nickname: string
  avatar?: string
  role: number
  status: number
}

// 登录参数类型
export interface LoginParams {
  username: string
  password: string
}

// 登录响应类型
export interface LoginResponse {
  token: string
  userInfo: UserInfo
}

// 注册参数类型
export interface RegisterParams {
  username: string
  password: string
  nickname: string
}

// 文章相关类型
export interface Post {
  id: number
  title: string
  content: string
  summary?: string
  coverImage?: string
  authorId: number
  categoryId?: number
  viewCount: number
  likeCount: number
  commentCount: number
  status: number
  isTop: number
  allowComment: number
  createTime: string
  updateTime: string
  authorName?: string
}

export interface PostParams {
  title: string
  content: string
  summary?: string
  coverImage?: string
  categoryId?: number
  status?: number
  isTop?: number
  allowComment?: number
}

// 分类相关类型
export interface Category {
  id: number
  name: string
  description?: string
  icon?: string
  sortOrder: number
  status: number
  createTime: string
  updateTime: string
}

// 标签相关类型
export interface Tag {
  id: number
  name: string
  description?: string
  color?: string
  sortOrder: number
  status: number
  createTime: string
  updateTime: string
}