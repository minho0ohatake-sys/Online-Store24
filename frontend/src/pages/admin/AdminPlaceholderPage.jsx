import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../../context/AuthContext.jsx'

// Trang tạm của Bước 2 để kiểm tra phân quyền ADMIN.
// Layout AdminLTE thật sẽ được làm ở Bước 11.
export default function AdminPlaceholderPage() {
  const { user, logout } = useAuth()
  const navigate = useNavigate()

  const handleLogout = async () => {
    await logout()
    navigate('/login', { replace: true })
  }

  return (
    <main className="container py-5">
      <div className="row justify-content-center">
        <div className="col-12 col-lg-8">
          <div className="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-4">
            <Link to="/" className="auth-logo fs-4">
              ONLINE STORE24
            </Link>
            <div className="d-flex gap-2">
              <Link to="/" className="btn btn-outline-dark btn-sm">
                Về cửa hàng
              </Link>
              <button type="button" className="btn btn-outline-dark btn-sm" onClick={handleLogout}>
                <i className="bi bi-box-arrow-right me-1" />
                Đăng xuất
              </button>
            </div>
          </div>

          <div className="card border-0 shadow-sm">
            <div className="card-body p-4">
              <span className="badge text-bg-dark mb-2">Quyền ADMIN</span>
              <h1 className="h4 fw-bold">Khu vực quản trị</h1>
              <p className="text-secondary small mb-3">
                Bạn đang đăng nhập bằng tài khoản quản trị <strong>{user.username}</strong>. Đây là trang tạm của
                Bước 2 để kiểm tra phân quyền — giao diện AdminLTE và các trang quản lý thật sẽ làm từ Bước 11.
              </p>
              <ul className="small text-secondary mb-0">
                <li>Tài khoản khách hàng truy cập đường dẫn này sẽ bị chuyển sang trang 403.</li>
                <li>Chưa đăng nhập sẽ bị chuyển về trang đăng nhập.</li>
                <li>Sau khi đăng nhập bằng admin, hệ thống tự chuyển về trang này.</li>
              </ul>
            </div>
          </div>
        </div>
      </div>
    </main>
  )
}
