import { useMemo, useState } from 'react'
import { Link, Navigate, useLocation, useNavigate } from 'react-router-dom'
import { useAuth } from '../../context/AuthContext.jsx'
import { getApiErrorMessage, getApiFieldErrors } from '../../utils/apiError.js'
import { getSafeRedirect, homeForRole } from '../../utils/authRedirect.js'

const EMPTY_FORM = {
  fullName: '',
  username: '',
  email: '',
  phone: '',
  password: '',
  confirmPassword: '',
}

const USERNAME_PATTERN = /^[a-zA-Z0-9._-]+$/
const EMAIL_PATTERN = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
const PHONE_PATTERN = /^(0[0-9]{9}|\+84[0-9]{9})$/

// Chuẩn hóa SĐT giống backend: bỏ khoảng trắng/dấu, +84 giữ nguyên, 84... → 0...
function normalizePhone(raw) {
  const value = raw.trim().replace(/[\s.\-()]/g, '')
  if (value.startsWith('+84')) return value
  if (value.startsWith('84') && value.length === 11) return `0${value.slice(2)}`
  return value
}

function validateRegister(form) {
  const errors = {}

  const fullName = form.fullName.trim()
  if (!fullName) {
    errors.fullName = 'Vui lòng nhập họ tên.'
  } else if (fullName.length > 100) {
    errors.fullName = 'Họ tên tối đa 100 ký tự.'
  }

  const username = form.username.trim()
  if (!username) {
    errors.username = 'Vui lòng nhập tên đăng nhập.'
  } else if (username.length < 4 || username.length > 50) {
    errors.username = 'Tên đăng nhập phải từ 4 đến 50 ký tự.'
  } else if (!USERNAME_PATTERN.test(username)) {
    errors.username = 'Tên đăng nhập chỉ gồm chữ, số, dấu chấm, gạch dưới, gạch ngang.'
  }

  const email = form.email.trim()
  if (email && !EMAIL_PATTERN.test(email)) {
    errors.email = 'Email không hợp lệ.'
  } else if (email.length > 100) {
    errors.email = 'Email tối đa 100 ký tự.'
  }

  const phone = normalizePhone(form.phone)
  if (phone && !PHONE_PATTERN.test(phone)) {
    errors.phone = 'Số điện thoại không hợp lệ (ví dụ: 0901234567).'
  }

  if (!form.password) {
    errors.password = 'Vui lòng nhập mật khẩu.'
  } else if (form.password.length < 6 || form.password.length > 100) {
    errors.password = 'Mật khẩu phải từ 6 đến 100 ký tự.'
  }

  if (!form.confirmPassword) {
    errors.confirmPassword = 'Vui lòng nhập lại mật khẩu.'
  } else if (form.confirmPassword !== form.password) {
    errors.confirmPassword = 'Mật khẩu nhập lại không khớp.'
  }

  return errors
}

export default function RegisterPage() {
  const { user, initializing, register, login } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()

  const [form, setForm] = useState(EMPTY_FORM)
  const [errors, setErrors] = useState({})
  const [serverError, setServerError] = useState('')
  const [submitting, setSubmitting] = useState(false)
  const [showPassword, setShowPassword] = useState(false)

  const redirectTarget = useMemo(() => getSafeRedirect(location), [location])

  // Đã đăng nhập sẵn → không cần ở trang đăng ký
  if (!initializing && user) {
    return <Navigate to={redirectTarget || homeForRole(user)} replace />
  }

  const handleChange = (event) => {
    const { name, value } = event.target
    setForm((prev) => ({ ...prev, [name]: value }))
    setErrors((prev) => ({ ...prev, [name]: undefined }))
    setServerError('')
  }

  const handleSubmit = async (event) => {
    event.preventDefault()
    const nextErrors = validateRegister(form)
    if (Object.keys(nextErrors).length > 0) {
      setErrors(nextErrors)
      return
    }

    const payload = {
      fullName: form.fullName.trim(),
      username: form.username.trim(),
      email: form.email.trim() || null,
      phone: normalizePhone(form.phone) || null,
      password: form.password,
    }

    setSubmitting(true)
    setServerError('')
    try {
      await register(payload)
    } catch (error) {
      const fieldErrors = getApiFieldErrors(error)
      setErrors(fieldErrors)
      setServerError(
        Object.keys(fieldErrors).length > 0
          ? ''
          : getApiErrorMessage(error, 'Đăng ký thất bại. Vui lòng thử lại.'),
      )
      setSubmitting(false)
      return
    }

    // Đăng ký xong tự đăng nhập để vào thẳng trang chủ
    try {
      const loggedUser = await login(payload.username, payload.password)
      navigate(redirectTarget || homeForRole(loggedUser), { replace: true })
    } catch {
      navigate('/login', {
        replace: true,
        state: { notice: 'Đăng ký thành công. Vui lòng đăng nhập để tiếp tục.' },
      })
    } finally {
      setSubmitting(false)
    }
  }

  const errorClass = (field) => (errors[field] ? 'is-invalid' : '')

  return (
    <main className="auth-page">
      <div className="container">
        <div className="row justify-content-center">
          <div className="col-12 col-md-9 col-lg-7 col-xl-6">
            <div className="text-center mb-4">
              <Link to="/" className="auth-logo">
                ONLINE STORE24
              </Link>
              <p className="text-secondary small mb-0 mt-1">Tạo tài khoản khách hàng miễn phí</p>
            </div>

            <div className="card auth-card border-0">
              <div className="card-body p-4 p-md-5">
                <h1 className="h4 fw-bold mb-2">Đăng ký</h1>
                <p className="text-secondary small mb-4">
                  Điền thông tin bên dưới để tạo tài khoản. Email và số điện thoại có thể bỏ trống.
                </p>

                {serverError && (
                  <div className="alert alert-danger py-2 small" role="alert">
                    <i className="bi bi-exclamation-circle me-1" />
                    {serverError}
                  </div>
                )}

                <form onSubmit={handleSubmit} noValidate>
                  <div className="mb-3">
                    <label htmlFor="fullName" className="form-label fw-medium">
                      Họ và tên <span className="text-danger">*</span>
                    </label>
                    <input
                      id="fullName"
                      name="fullName"
                      type="text"
                      className={`form-control ${errorClass('fullName')}`}
                      placeholder="Ví dụ: Nguyễn Văn A"
                      autoComplete="name"
                      maxLength={100}
                      value={form.fullName}
                      onChange={handleChange}
                      disabled={submitting}
                      aria-invalid={Boolean(errors.fullName)}
                    />
                    {errors.fullName && <div className="invalid-feedback">{errors.fullName}</div>}
                  </div>

                  <div className="mb-3">
                    <label htmlFor="username" className="form-label fw-medium">
                      Tên đăng nhập <span className="text-danger">*</span>
                    </label>
                    <input
                      id="username"
                      name="username"
                      type="text"
                      className={`form-control ${errorClass('username')}`}
                      placeholder="Từ 4 đến 50 ký tự, ví dụ: nguyenvana"
                      autoComplete="username"
                      maxLength={50}
                      value={form.username}
                      onChange={handleChange}
                      disabled={submitting}
                      aria-invalid={Boolean(errors.username)}
                    />
                    {errors.username && <div className="invalid-feedback">{errors.username}</div>}
                  </div>

                  <div className="row g-3 mb-3">
                    <div className="col-12 col-md-6">
                      <label htmlFor="email" className="form-label fw-medium">
                        Email
                      </label>
                      <input
                        id="email"
                        name="email"
                        type="email"
                        className={`form-control ${errorClass('email')}`}
                        placeholder="ban@example.com"
                        autoComplete="email"
                        maxLength={100}
                        value={form.email}
                        onChange={handleChange}
                        disabled={submitting}
                        aria-invalid={Boolean(errors.email)}
                      />
                      {errors.email && <div className="invalid-feedback">{errors.email}</div>}
                    </div>
                    <div className="col-12 col-md-6">
                      <label htmlFor="phone" className="form-label fw-medium">
                        Số điện thoại
                      </label>
                      <input
                        id="phone"
                        name="phone"
                        type="tel"
                        className={`form-control ${errorClass('phone')}`}
                        placeholder="0901234567"
                        autoComplete="tel"
                        maxLength={20}
                        value={form.phone}
                        onChange={handleChange}
                        disabled={submitting}
                        aria-invalid={Boolean(errors.phone)}
                      />
                      {errors.phone && <div className="invalid-feedback">{errors.phone}</div>}
                    </div>
                  </div>

                  <div className="row g-3 mb-3">
                    <div className="col-12 col-md-6">
                      <label htmlFor="password" className="form-label fw-medium">
                        Mật khẩu <span className="text-danger">*</span>
                      </label>
                      <div className="input-group has-validation">
                        <input
                          id="password"
                          name="password"
                          type={showPassword ? 'text' : 'password'}
                          className={`form-control ${errorClass('password')}`}
                          placeholder="Tối thiểu 6 ký tự"
                          autoComplete="new-password"
                          maxLength={100}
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
                    <div className="col-12 col-md-6">
                      <label htmlFor="confirmPassword" className="form-label fw-medium">
                        Nhập lại mật khẩu <span className="text-danger">*</span>
                      </label>
                      <input
                        id="confirmPassword"
                        name="confirmPassword"
                        type={showPassword ? 'text' : 'password'}
                        className={`form-control ${errorClass('confirmPassword')}`}
                        placeholder="Nhập lại mật khẩu"
                        autoComplete="new-password"
                        maxLength={100}
                        value={form.confirmPassword}
                        onChange={handleChange}
                        disabled={submitting}
                        aria-invalid={Boolean(errors.confirmPassword)}
                      />
                      {errors.confirmPassword && (
                        <div className="invalid-feedback">{errors.confirmPassword}</div>
                      )}
                    </div>
                  </div>

                  <button type="submit" className="btn btn-dark w-100 py-2 mt-2" disabled={submitting}>
                    {submitting ? (
                      <>
                        <span className="spinner-border spinner-border-sm me-2" aria-hidden="true" />
                        Đang tạo tài khoản…
                      </>
                    ) : (
                      'Đăng ký'
                    )}
                  </button>
                </form>

                <p className="text-center small text-secondary mb-0 mt-4">
                  Đã có tài khoản?{' '}
                  <Link to="/login" state={location.state} className="fw-semibold link-dark">
                    Đăng nhập
                  </Link>
                </p>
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
