import { Link } from 'react-router-dom'

export default function NotFoundPage() {
  return (
    <section className="container py-5 text-center">
      <div className="display-1 fw-bold">404</div>
      <h1 className="h4 fw-bold mt-2">Trang bạn tìm không tồn tại</h1>
      <p className="text-secondary">Đường dẫn có thể đã thay đổi hoặc không còn sử dụng.</p>
      <Link to="/" className="btn btn-dark mt-2">
        Về trang chủ
      </Link>
    </section>
  )
}
