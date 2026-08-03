import request from '@/utils/request'
import { ApiResponse, LoginParams, LoginResponse, RegisterParams, UserInfo } from '@/types/api'

// 用户登录
export const login = (data: LoginParams) => {
  return request.post<ApiResponse<LoginResponse>>('/user/login', data)
}

// 用户注册
export const register = (data: RegisterParams) => {
  return request.post<ApiResponse<void>>('/user/register', data)
}

// 获取当前用户信息
export const getCurrentUser = () => {
  return request.get<ApiResponse<UserInfo>>('/user/info')
}

// 退出登录
export const logout = () => {
  return request.post<ApiResponse<void>>('/user/logout')
}