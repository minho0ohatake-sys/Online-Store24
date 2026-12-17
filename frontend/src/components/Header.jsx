import { useEffect, useRef, useState } from 'react'
import { Link, NavLink, useLocation, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext.jsx'
import { useCart } from '../context/CartContext.jsx'
import Logo from './Logo.jsx'

const navClass = ({ isActive }) => `store-nav-link${isActive ? ' active' : ''}`

export default function Header() {
  const { user, logout } = useAuth()
  const { count } = useCart()
  const navigate = useNavigate()
  const location = useLocation()

  const [mobileOpen, setMobileOpen] = useState(false)
  const [userMenuOpen, setUserMenuOpen] = useState(false)
  const userMenuRef = useRef(null)

  const isAdmin = Boolean(user?.roles?.includes('ADMIN'))
  const displayName = user?.fullName || user?.username || ''

  // Đổi trang thì đóng menu (bỏ qua lần mount đầu để không đóng menu ngay sau khi người dùng bấm)
  const lastLocationRef = useRef(`${location.pathname}${location.search}`)
  useEffect(() => {
    const current = `${location.pathname}${location.search}`
    if (lastLocationRef.current !== current) {
      lastLocationRef.current = current
      setMobileOpen(false)
      setUserMenuOpen(false)
    }
  }, [location.pathname, location.search])

  // Đóng dropdown user khi click ra ngoài hoặc bấm Escape
  useEffect(() => {
    if (!userMenuOpen) return undefined

    const handlePointerDown = (event) => {
      if (userMenuRef.current && !userMenuRef.current.contains(event.target)) {
        setUserMenuOpen(false)
      }
    }
    const handleKeyDown = (event) => {
      if (event.key === 'Escape') setUserMenuOpen(false)
    }

    document.addEventListener('mousedown', handlePointerDown)
    document.addEventListener('keydown', handleKeyDown)
    return () => {
      document.removeEventListener('mousedown', handlePointerDown)
      document.removeEventListener('keydown', handleKeyDown)
    }
  }, [userMenuOpen])

  const handleLogout = async () => {
    setUserMenuOpen(false)
    setMobileOpen(false)
    await logout()
    navigate('/login', { replace: true })
  }

  const closeMobile = () => setMobileOpen(false)

  return (
    <header className="store-header">
      <div className="container">
        <div className="store-header-row d-flex align-items-center justify-content-between gap-3">
          <Logo onClick={closeMobile} />

          {/* Menu chính — desktop */}
          <nav className="store-nav d-none d-lg-flex align-items-center gap-4" aria-label="Điều hướng chính">
            <NavLink to="/" end className={navClass}>
              Trang chủ
            </NavLink>
            <NavLink to="/products" className={navClass}>
              Sản phẩm
            </NavLink>
          </nav>

          {/* Cụm hành động bên phải */}
          <div className="d-flex align-items-center gap-1 gap-sm-2">
            {/* Tài khoản — desktop */}
            {user ? (
              <div className="position-relative d-none d-lg-block" ref={userMenuRef}>
                <button
                  type="button"
                  className="store-icon-btn store-user-btn"
                  onClick={() => setUserMenuOpen((prev) => !prev)}
                  aria-haspopup="menu"
                  aria-expanded={userMenuOpen}
                  aria-label="Menu tài khoản"
                >
                  <i className="bi bi-person" />
                  <span className="store-user-name d-none d-xl-inline">{displayName}</span>
                  <i className="bi bi-chevron-down store-user-caret d-none d-xl-inline" />
                </button>

                {userMenuOpen && (
                  <div className="store-user-menu" role="menu" aria-label="Tài khoản">
                    <div className="px-3 py-2 border-bottom">
                      <div className="small text-secondary">Xin chào,</div>
                      <div className="fw-semibold text-truncate" title={displayName}>
                        {displayName}
                      </div>
                      <div className="small text-secondary text-truncate">{user.username}</div>
                    </div>
                    <Link to="/account" className="store-user-menu-item" role="menuitem">
                      <i className="bi bi-person me-2" />
                      Tài khoản của tôi
                    </Link>
                    {isAdmin && (
                      <Link to="/admin" className="store-user-menu-item" role="menuitem">
                        <i className="bi bi-speedometer2 me-2" />
                        Trang quản trị
                      </Link>
                    )}
                    <button
                      type="button"
                      className="store-user-menu-item store-user-menu-danger"
                      role="menuitem"
                      onClick={handleLogout}
                    >
                      <i className="bi bi-box-arrow-right me-2" />
                      Đăng xuất
                    </button>
                  </div>
                )}
              </div>
            ) : (
              <div className="d-none d-lg-flex align-items-center gap-2">
                <Link to="/login" className="store-login-link">
                  <i className="bi bi-person me-1" />
                  Đăng nhập
                </Link>
                <Link to="/register" className="btn btn-dark btn-sm px-3">
                  Đăng ký
                </Link>
              </div>
            )}

            {/* Giỏ hàng + badge số mặt hàng */}
            <Link
              to="/cart"
              className="store-icon-btn position-relative"
              aria-label={`Giỏ hàng, ${count} sản phẩm`}
              title="Giỏ hàng"
            >
              <i className="bi bi-cart3" />
              {count > 0 && (
                <span className="cart-badge" aria-hidden="true">
                  {count > 99 ? '99+' : count}
                </span>
              )}
            </Link>

            {/* Nút menu mobile */}
            <button
              type="button"
              className="store-icon-btn d-lg-none"
              onClick={() => setMobileOpen((prev) => !prev)}
              aria-label={mobileOpen ? 'Đóng menu' : 'Mở menu'}
              aria-expanded={mobileOpen}
              aria-controls="store-mobile-menu"
            >
              <i className={`bi ${mobileOpen ? 'bi-x-lg' : 'bi-list'}`} />
            </button>
          </div>
        </div>

        {/* Menu mobile */}
        {mobileOpen && (
          <div id="store-mobile-menu" className="store-mobile-menu d-lg-none">
            <nav className="d-flex flex-column" aria-label="Điều hướng di động">
              <NavLink to="/" end className={navClass} onClick={closeMobile}>
                Trang chủ
              </NavLink>
              <NavLink to="/products" className={navClass} onClick={closeMobile}>
                Sản phẩm
              </NavLink>
            </nav>

            <div className="store-mobile-actions border-top pt-3 mt-3">
              {user ? (
                <>
                  <div className="small text-secondary mb-2">
                    Xin chào, <strong className="text-dark">{displayName}</strong>
                  </div>
                  <Link to="/account" className="btn btn-outline-dark btn-sm" onClick={closeMobile}>
                    <i className="bi bi-person me-1" />
                    Tài khoản của tôi
                  </Link>
                  {isAdmin && (
                    <Link to="/admin" className="btn btn-outline-dark btn-sm" onClick={closeMobile}>
                      <i className="bi bi-speedometer2 me-1" />
                      Trang quản trị
                    </Link>
                  )}
                  <button type="button" className="btn btn-dark btn-sm" onClick={handleLogout}>
                    <i className="bi bi-box-arrow-right me-1" />
                    Đăng xuất
                  </button>
                </>
              ) : (
                <>
                  <Link to="/login" className="btn btn-outline-dark btn-sm" onClick={closeMobile}>
                    <i className="bi bi-person me-1" />
                    Đăng nhập
                  </Link>
                  <Link to="/register" className="btn btn-dark btn-sm" onClick={closeMobile}>
                    Đăng ký
                  </Link>
                </>
              )}
            </div>
          </div>
        )}
      </div>
    </header>
  )
}
