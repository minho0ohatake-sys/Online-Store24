import { useMemo, useState } from 'react'
import { Link, Navigate, useLocation, useNavigate } from 'react-router-dom'
import { useAuth } from '../../context/AuthContext.jsx'
import { getApiErrorMessage, getApiFieldErrors } from '../../utils/apiError.js'
import { getSafeRedirect, homeForRole } from '../../utils/authRedirect.js'

export default function LoginPage() {
  const { user, initializing, login } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()

  const [form, setForm] = useState({ username: '', password: '' })
  const [errors, setErrors] = useState({})
  const [serverError, setServerError] = useState('')
  const [submitting, setSubmitting] = useState(false)
  const [showPassword, setShowPassword] = useState(false)

  const redirectTarget = useMemo(() => getSafeRedirect(location), [location])
  const notice = location.state?.notice

  // Đã đăng nhập sẵn → chuyển hướng luôn
  if (!initializing && user) {
    return <Navigate to={redirectTarget || homeForRole(user)} replace />
  }

  const handleChange = (event) => {
    const { name, value } = event.target
    setForm((prev) => ({ ...prev, [name]: value }))
    setErrors((prev) => ({ ...prev, [name]: undefined }))
    setServerError('')
  }

  const validate = () => {
    const nextErrors = {}
    if (!form.username.trim()) {
      nextErrors.username = 'Vui lòng nhập tên đăng nhập.'
    }
    if (!form.password) {
      nextErrors.password = 'Vui lòng nhập mật khẩu.'
    }
    return nextErrors
  }

  const handleSubmit = async (event) => {
    event.preventDefault()
    const nextErrors = validate()
    if (Object.keys(nextErrors).length > 0) {
      setErrors(nextErrors)
      return
    }

    setSubmitting(true)
    setServerError('')
    try {
      const loggedUser = await login(form.username, form.password)
      navigate(redirectTarget || homeForRole(loggedUser), { replace: true })
    } catch (error) {
      const fieldErrors = getApiFieldErrors(error)
      setErrors(fieldErrors)
      setServerError(
        Object.keys(fieldErrors).length > 0
          ? ''
          : getApiErrorMessage(error, 'Đăng nhập thất bại. Vui lòng thử lại.'),
      )
    } finally {
      setSubmitting(false)
    }
  }

  const fillDemo = (username, password) => {
    setForm({ username, password })
    setErrors({})
    setServerError('')
  }

  return (
    <main className="auth-page">
      <div className="container">
        <div className="row justify-content-center">
          <div className="col-12 col-md-8 col-lg-6 col-xl-5">
            <div className="text-center mb-4">
              <Link to="/" className="auth-logo">
                ONLINE STORE24
              </Link>
              <p className="text-secondary small mb-0 mt-1">Đăng nhập để mua sắm và theo dõi đơn hàng</p>
            </div>

            <div className="card auth-card border-0">
              <div className="card-body p-4 p-md-5">
                <h1 className="h4 fw-bold mb-2">Đăng nhập</h1>
                <p className="text-secondary small mb-4">
                  Nhập tên đăng nhập và mật khẩu của bạn.
                </p>

                {notice && (
                  <div className="alert alert-success py-2 small" role="status">
                    <i className="bi bi-check-circle me-1" />
                    {notice}
                  </div>
                )}

                {serverError && (
                  <div className="alert alert-danger py-2 small" role="alert">
                    <i className="bi bi-exclamation-circle me-1" />
                    {serverError}
                  </div>
                )}

                <form onSubmit={handleSubmit} noValidate>
                  <div className="mb-3">
                    <label htmlFor="username" className="form-label fw-medium">
                      Tên đăng nhập
                    </label>
                    <div className="input-group has-validation">
                      <span className="input-group-text bg-white">
                        <i className="bi bi-person" />
                      </span>
                      <input
                        id="username"
                        name="username"
                        type="text"
                        className={`form-control ${errors.username ? 'is-invalid' : ''}`}
                        placeholder="Ví dụ: customer"
                        autoComplete="username"
                        value={form.username}
                        onChange={handleChange}
                        disabled={submitting}
                        aria-invalid={Boolean(errors.username)}
                      />
                      {errors.username && (
                        <div className="invalid-feedback">{errors.username}</div>
                      )}
                    </div>
                  </div>

                  <div className="mb-4">
                    <label htmlFor="password" className="form-label fw-medium">
                      Mật khẩu
                    </label>
                    <div className="input-group has-validation">
                      <span className="input-group-text bg-white">
                        <i className="bi bi-lock" />
                      </span>
                      <input
                        id="password"
                        name="password"
                        type={showPassword ? 'text' : 'password'}
                        className={`form-control ${errors.password ? 'is-invalid' : ''}`}
                        placeholder="Nhập mật khẩu"
                        autoComplete="current-password"
                        value={form.password}
                        onChange={handleChange}
                        disabled={submitting}
                        aria-invalid={Boolean(errors.password)}
                      />
                      <button
                        type="button"
                        className="btn btn-outline-secondary"
                        onClick={() => setShowPassword((prev) => !prev)}
                        aria-label={showPassword ? 'Ẩn mật khẩu' : 'Hiện mật khẩu'}
                        tabIndex={-1}
                      >
                        <i className={`bi ${showPassword ? 'bi-eye-slash' : 'bi-eye'}`} />
                      </button>
                      {errors.password && (
                        <div className="invalid-feedback">{errors.password}</div>
                      )}
                    </div>
                  </div>

                  <button type="submit" className="btn btn-dark w-100 py-2" disabled={submitting}>
                    {submitting ? (
                      <>
                        <span className="spinner-border spinner-border-sm me-2" aria-hidden="true" />
                        Đang đăng nhập…
                      </>
                    ) : (
                      'Đăng nhập'
                    )}
                  </button>
                </form>

                <p className="text-center small text-secondary mb-0 mt-4">
                  Chưa có tài khoản?{' '}
                  <Link to="/register" state={location.state} className="fw-semibold link-dark">
                    Đăng ký ngay
                  </Link>
                </p>

                <div className="border-top pt-3 mt-4">
                  <div className="small text-secondary mb-2">Tài khoản demo (bấm để điền nhanh):</div>
                  <div className="d-flex flex-wrap gap-2">
                    <button
                      type="button"
                      className="btn btn-outline-secondary btn-sm"
                      onClick={() => fillDemo('admin', 'Admin@123')}
                      disabled={submitting}
                    >
                      admin / Admin@123
                    </button>
                    <button
                      type="button"
                      className="btn btn-outline-secondary btn-sm"
                      onClick={() => fillDemo('customer', 'Customer@123')}
                      disabled={submitting}
                    >
                      customer / Customer@123
                    </button>
                  </div>
                </div>
              </div>
            </div>

            <div className="text-center mt-3">
              <Link to="/" className="small link-secondary">
                <i className="bi bi-arrow-left me-1" />
                Về trang chủ
              </Link>
            </div>
          </div>
        </div>
      </div>
    </main>
  )
}
