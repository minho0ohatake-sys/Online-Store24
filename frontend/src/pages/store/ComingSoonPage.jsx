import { Link } from 'react-router-dom'

// Trang tạm cho các đường dẫn sẽ làm ở bước sau (ví dụ /products, /cart)
export default function ComingSoonPage({ title, step, description }) {
  return (
    <section className="container py-5">
      <div className="mx-auto text-center" style={{ maxWidth: 640 }}>
        <span className="badge text-bg-dark mb-3">{step}</span>
        <h1 className="h2 fw-bold mb-2">{title}</h1>
        <p className="text-secondary mb-4">{description}</p>
        <Link to="/" className="btn btn-dark">
          <i className="bi bi-arrow-left me-1" />
          Về trang chủ
        </Link>
      </div>
    </section>
  )
}
