// Quản lý token + user trong localStorage và tên event khi phiên hết hạn
export const TOKEN_KEY = 'store24_token'
export const USER_KEY = 'store24_user'
export const AUTH_UNAUTHORIZED_EVENT = 'store24:auth-unauthorized'

export function getToken() {
  try {
    return localStorage.getItem(TOKEN_KEY)
  } catch {
    return null
  }
}

export function setToken(token) {
  try {
    localStorage.setItem(TOKEN_KEY, token)
  } catch {
    // Bỏ qua nếu trình duyệt chặn localStorage
  }
}

export function getStoredUser() {
  try {
    const raw = localStorage.getItem(USER_KEY)
    return raw ? JSON.parse(raw) : null
  } catch {
    return null
  }
}

export function setStoredUser(user) {
  try {
    localStorage.setItem(USER_KEY, JSON.stringify(user))
  } catch {
    // Bỏ qua nếu trình duyệt chặn localStorage
  }
}

export function setAuthStorage(token, user) {
  setToken(token)
  setStoredUser(user)
}

export function clearAuthStorage() {
  try {
    localStorage.removeItem(TOKEN_KEY)
    localStorage.removeItem(USER_KEY)
  } catch {
    // Bỏ qua
  }
}
