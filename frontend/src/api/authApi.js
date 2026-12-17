import axiosClient from './axiosClient.js'

// Đăng nhập: trả về { token, tokenType, expiresAt, user }
export async function loginApi(payload) {
  const { data } = await axiosClient.post('/auth/login', payload)
  return data
}

// Đăng ký: trả về UserResponse
export async function registerApi(payload) {
  const { data } = await axiosClient.post('/auth/register', payload)
  return data
}

// Thu hồi token hiện tại ở backend
export async function logoutApi() {
  await axiosClient.post('/auth/logout')
}

// Lấy thông tin tài khoản từ token đang lưu
export async function getMeApi() {
  const { data } = await axiosClient.get('/auth/me')
  return data
}
