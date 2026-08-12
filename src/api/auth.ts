import request from '@/utils/request'
import { LoginParams, LoginResponse, RegisterParams, UserInfo, ProfileDTO } from '@/types/api'

// 用户登录
export const login = (data: LoginParams) => {
  return request.post<LoginResponse, LoginResponse>('/user/login', data)
}

// 用户注册
export const register = (data: RegisterParams) => {
  return request.post<void, void>('/user/register', data)
}

// 获取当前用户信息
export const getCurrentUser = () => {
  return request.get<UserInfo, UserInfo>('/user/info')
}

// 退出登录
export const logout = () => {
  return request.post<void, void>('/user/logout')
}

// 修改个人资料（昵称、密码）
export const updateProfile = (data: ProfileDTO) => {
  return request.put<void, void>('/user/profile', data)
}
