import {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useMemo,
  useState,
} from 'react'
import { getMeApi, loginApi, logoutApi, registerApi } from '../api/authApi.js'
import {
  AUTH_UNAUTHORIZED_EVENT,
  clearAuthStorage,
  getStoredUser,
  getToken,
  setAuthStorage,
  setStoredUser,
} from '../utils/storage.js'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [token, setToken] = useState(() => getToken())
  const [user, setUser] = useState(() => getStoredUser())
  // Nếu có token trong localStorage thì cần gọi /auth/me để xác thực lại trước khi render route bảo vệ
  const [initializing, setInitializing] = useState(() => Boolean(getToken()))

  const clearSession = useCallback(() => {
    clearAuthStorage()
    setToken(null)
    setUser(null)
  }, [])

  // Lắng nghe sự kiện 401 từ axios interceptor
  useEffect(() => {
    const handleUnauthorized = () => {
      setToken(null)
      setUser(null)
    }
    window.addEventListener(AUTH_UNAUTHORIZED_EVENT, handleUnauthorized)
    return () => window.removeEventListener(AUTH_UNAUTHORIZED_EVENT, handleUnauthorized)
  }, [])

  // Khôi phục phiên khi tải lại trang
  useEffect(() => {
    let cancelled = false
    const storedToken = getToken()

    if (!storedToken) {
      setInitializing(false)
      return undefined
    }

    const restoreSession = async () => {
      try {
        const me = await getMeApi()
        if (cancelled) return
        setStoredUser(me)
        setUser(me)
        setToken(storedToken)
      } catch {
        if (!cancelled) clearSession()
      } finally {
        if (!cancelled) setInitializing(false)
      }
    }

    restoreSession()
    return () => {
      cancelled = true
    }
  }, [clearSession])

  const login = useCallback(async (username, password) => {
    const data = await loginApi({ username: username.trim(), password })
    setAuthStorage(data.token, data.user)
    setToken(data.token)
    setUser(data.user)
    return data.user
  }, [])

  const register = useCallback(async (payload) => registerApi(payload), [])

  const logout = useCallback(async () => {
    try {
      if (getToken()) {
        await logoutApi()
      }
    } catch {
      // Token có thể đã hết hạn — vẫn xóa phiên phía client
    } finally {
      clearSession()
    }
  }, [clearSession])

  const value = useMemo(
    () => ({
      user,
      token,
      initializing,
      isAuthenticated: Boolean(token && user),
      login,
      register,
      logout,
    }),
    [user, token, initializing, login, register, logout],
  )

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth() {
  const context = useContext(AuthContext)
  if (!context) {
    throw new Error('useAuth phải được dùng bên trong AuthProvider')
  }
  return context
}
