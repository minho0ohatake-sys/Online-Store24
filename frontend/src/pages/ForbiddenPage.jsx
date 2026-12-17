import { Link, useLocation } from 'react-router-dom'
import { useAuth } from '../context/AuthContext.jsx'

export default function ForbiddenPage() {
  const location = useLocation()
  const { user } = useAuth()
  const attemptedPath = location.state?.from

  return (
    <section className="container py-5 text-center">
      <div className="mx-auto" style={{ maxWidth: 520 }}>
        <div className="display-1 fw-bold">403</div>
        <h1 className="h4 fw-bold mt-2">Bạn không có quyền truy cập</h1>
        <p className="text-secondary">
          {attemptedPath ? (
            <>
              Tài khoản của bạn không được phép vào <code>{attemptedPath}</code>.
            </>
          ) : (
            'Tài khoản của bạn không được phép truy cập trang này.'
          )}
        </p>
        <div className="d-flex flex-wrap justify-content-center gap-2 mt-4">
          <Link to="/" className="btn btn-dark">
            Về trang chủ
          </Link>
          {user && (
            <Link to="/account" className="btn btn-outline-dark">
              Về tài khoản của tôi
            </Link>
          )}
        </div>
      </div>
    </section>
  )
}
