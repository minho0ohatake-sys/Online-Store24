import { Link } from 'react-router-dom'
import { useAuth } from '../../context/AuthContext.jsx'

// Trang tạm của Bước 2 để kiểm tra ProtectedRoute + thông tin tài khoản.
// Trang hồ sơ/đơn hàng thật sẽ được làm ở các bước sau.
export default function AccountPage() {
  const { user } = useAuth()
  const isAdmin = Boolean(user.roles?.includes('ADMIN'))

  return (
    <section className="container py-5">
      <div className="row justify-content-center">
        <div className="col-12 col-lg-8">
          <div className="card border-0 shadow-sm">
            <div className="card-body p-4">
              <span className="badge text-bg-dark mb-2">Khu vực tài khoản</span>
              <h1 className="h4 fw-bold">Xin chào, {user.fullName || user.username}</h1>
              <p className="text-secondary small">
                Đây là trang tạm để kiểm tra route bảo vệ và phiên đăng nhập. Trang hồ sơ, đơn hàng thật sẽ được
                làm ở các bước sau.
              </p>

              <dl className="row small mb-0">
                <dt className="col-sm-3 text-secondary fw-normal">Mã tài khoản</dt>
                <dd className="col-sm-9">{user.id}</dd>

                <dt className="col-sm-3 text-secondary fw-normal">Tên đăng nhập</dt>
                <dd className="col-sm-9">{user.username}</dd>

                <dt className="col-sm-3 text-secondary fw-normal">Họ tên</dt>
                <dd className="col-sm-9">{user.fullName || '—'}</dd>

                <dt className="col-sm-3 text-secondary fw-normal">Email</dt>
                <dd className="col-sm-9">{user.email || '—'}</dd>

                <dt className="col-sm-3 text-secondary fw-normal">Số điện thoại</dt>
                <dd className="col-sm-9">{user.phone || '—'}</dd>

                <dt className="col-sm-3 text-secondary fw-normal">Vai trò</dt>
                <dd className="col-sm-9">
                  {user.roles?.map((role) => (
                    <span key={role} className="badge text-bg-secondary me-1">
                      {role}
                    </span>
                  ))}
                </dd>
              </dl>

              <div className="d-flex flex-wrap gap-2 mt-4">
                <Link to="/" className="btn btn-outline-dark btn-sm">
                  <i className="bi bi-arrow-left me-1" />
                  Về trang chủ
                </Link>
                {isAdmin && (
                  <Link to="/admin" className="btn btn-dark btn-sm">
                    <i className="bi bi-speedometer2 me-1" />
                    Khu vực quản trị
                  </Link>
                )}
              </div>
            </div>
          </div>
        </div>
      </div>
    </section>
  )
}
