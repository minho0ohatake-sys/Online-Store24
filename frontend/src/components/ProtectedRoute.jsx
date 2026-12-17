import { Navigate, useLocation } from 'react-router-dom'
import { useAuth } from '../context/AuthContext.jsx'

/**
 * Bảo vệ route cần đăng nhập.
 * @param {string} [role] - vai trò bắt buộc, ví dụ "ADMIN". Bỏ trống = mọi tài khoản đã đăng nhập.
 */
export default function ProtectedRoute({ role, children }) {
  const { user, token, initializing } = useAuth()
  const location = useLocation()

  // Đang kiểm tra token với /auth/me khi tải lại trang
  if (initializing) {
    return (
      <div className="d-flex justify-content-center align-items-center py-5">
        <span className="spinner-border" role="status" aria-hidden="true" />
        <span className="visually-hidden">Đang kiểm tra phiên đăng nhập…</span>
      </div>
    )
  }

  // Chưa đăng nhập → chuyển tới trang đăng nhập, nhớ trang muốn vào
  if (!token || !user) {
    return (
      <Navigate
        to="/login"
        replace
        state={{ from: location.pathname + location.search }}
      />
    )
  }

  // Sai vai trò → trang 403
  if (role && !user.roles?.includes(role)) {
    return <Navigate to="/403" replace state={{ from: location.pathname }} />
  }

  return children
}
