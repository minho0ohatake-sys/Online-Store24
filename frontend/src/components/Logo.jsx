import { Link } from 'react-router-dom'

// Logo thương hiệu dùng chung cho Header và Footer
export default function Logo({ className = '', onClick }) {
  return (
    <Link
      to="/"
      className={`store-logo ${className}`.trim()}
      aria-label="ONLINE STORE24 - Trang chủ"
      onClick={onClick}
    >
      <span className="store-logo-mark" aria-hidden="true">
        <i className="bi bi-headphones" />
      </span>
      <span className="store-logo-text">
        ONLINE <strong>STORE24</strong>
      </span>
    </Link>
  )
}
