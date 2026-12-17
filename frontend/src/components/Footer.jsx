import { Link } from 'react-router-dom'
import Logo from './Logo.jsx'

const shopLinks = [
  { label: 'Trang chủ', to: '/' },
  { label: 'Tất cả sản phẩm', to: '/products' },
  { label: 'Giỏ hàng', to: '/cart' },
  { label: 'Tài khoản của tôi', to: '/account' },
]

const serviceItems = ['Hỗ trợ khách hàng', 'Liên hệ', 'Vận chuyển', 'Bảo hành']

const supportItems = [
  'Câu hỏi thường gặp',
  'Hướng dẫn mua hàng',
  'Chính sách đổi trả',
  'Điều khoản sử dụng',
]

const socials = [
  { label: 'Facebook', icon: 'bi-facebook', href: 'https://www.facebook.com' },
  { label: 'Instagram', icon: 'bi-instagram', href: 'https://www.instagram.com' },
  { label: 'YouTube', icon: 'bi-youtube', href: 'https://www.youtube.com' },
  { label: 'TikTok', icon: 'bi-tiktok', href: 'https://www.tiktok.com' },
]

export default function Footer() {
  return (
    <footer className="store-footer">
      <div className="container">
        <div className="row g-4 py-5">
          <div className="col-6 col-md-3">
            <h2 className="store-footer-title">Mua sắm</h2>
            <ul className="list-unstyled store-footer-list mb-0">
              {shopLinks.map((link) => (
                <li key={link.to}>
                  <Link to={link.to} className="store-footer-link">
                    {link.label}
                  </Link>
                </li>
              ))}
            </ul>
          </div>

          <div className="col-6 col-md-2">
            <h2 className="store-footer-title">Dịch vụ</h2>
            <ul className="list-unstyled store-footer-list mb-0">
              {serviceItems.map((item) => (
                <li key={item} className="store-footer-muted">
                  {item}
                </li>
              ))}
            </ul>
          </div>

          <div className="col-6 col-md-2">
            <h2 className="store-footer-title">Hỗ trợ</h2>
            <ul className="list-unstyled store-footer-list mb-0">
              {supportItems.map((item) => (
                <li key={item} className="store-footer-muted">
                  {item}
                </li>
              ))}
            </ul>
          </div>

          <div className="col-12 col-md-5">
            <Logo />
            <p className="small text-secondary mt-3 mb-3">
              Tai nghe, loa chính hãng — giao hàng toàn quốc, thanh toán khi nhận hàng (COD) hoặc qua VNPay.
            </p>
            <div className="d-flex gap-2">
              {socials.map((social) => (
                <a
                  key={social.label}
                  href={social.href}
                  target="_blank"
                  rel="noopener noreferrer"
                  className="store-social"
                  aria-label={social.label}
                  title={social.label}
                >
                  <i className={`bi ${social.icon}`} />
                </a>
              ))}
            </div>
          </div>
        </div>

        <div className="store-footer-bottom border-top py-3 small text-secondary d-flex flex-wrap justify-content-between gap-2">
          <span>© 2026 ONLINE STORE24. Tất cả các quyền được bảo lưu.</span>
          <span>Hotline: 1900 0000 · Email: support@store24.vn</span>
        </div>
      </div>
    </footer>
  )
}
