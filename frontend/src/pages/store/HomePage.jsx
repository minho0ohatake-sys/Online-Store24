import { useCallback, useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { getProducts } from '../../api/productApi.js'
import ProductCard from '../../components/ProductCard.jsx'
import RatingStars from '../../components/RatingStars.jsx'
import { getApiErrorMessage } from '../../utils/apiError.js'
import { formatVND } from '../../utils/format.js'

const HERO_LIMIT = 4
const LATEST_LIMIT = 8
const AUTOPLAY_MS = 6500

const SERVICES = [
  { icon: 'bi-truck', title: 'Giao hàng toàn quốc', desc: 'Miễn phí đơn từ 5 triệu' },
  { icon: 'bi-credit-card-2-front', title: 'Thanh toán linh hoạt', desc: 'COD hoặc VNPay' },
  { icon: 'bi-arrow-repeat', title: 'Đổi trả trong 7 ngày', desc: 'Sản phẩm lỗi do NSX' },
  { icon: 'bi-headset', title: 'Hỗ trợ 24/7', desc: 'Hotline 1900 0000' },
]

function priceInfo(product) {
  const price = Number(product.price) || 0
  const salePrice = product.salePrice != null ? Number(product.salePrice) : null
  const hasSale = salePrice != null && salePrice < price && price > 0
  return {
    hasSale,
    effectivePrice: hasSale ? salePrice : price,
    discountPercent: hasSale ? Math.round((1 - salePrice / price) * 100) : 0,
  }
}

function HomeSkeleton() {
  return (
    <div aria-hidden="true">
      <section className="home-hero">
        <div className="container">
          <div className="row align-items-center g-5 placeholder-glow">
            <div className="col-12 col-lg-6 order-2 order-lg-1">
              <div className="placeholder col-4 mb-3 rounded-pill" />
              <div className="placeholder col-10 mb-2" style={{ height: 56 }} />
              <div className="placeholder col-7 mb-3" style={{ height: 56 }} />
              <div className="placeholder col-11 mb-2" />
              <div className="placeholder col-9 mb-4" />
              <div className="placeholder col-5 py-4" />
            </div>
            <div className="col-12 col-lg-6 order-1 order-lg-2">
              <div className="home-hero-image-wrap placeholder" style={{ width: '100%', aspectRatio: '1 / 1' }} />
            </div>
          </div>
        </div>
      </section>

      <section className="container py-5">
        <div className="text-center mb-4">
          <div className="placeholder col-4 mx-auto mb-2" style={{ height: 28 }} />
          <div className="placeholder col-6 mx-auto" />
        </div>
        <div className="row g-3 g-md-4 placeholder-glow">
          {Array.from({ length: LATEST_LIMIT }).map((_, index) => (
            <div key={index} className="col-6 col-md-4 col-lg-3">
              <div className="product-skeleton">
                <div className="product-skeleton-media placeholder" />
                <div className="placeholder col-5 mb-2" />
                <div className="placeholder col-10 mb-2" />
                <div className="placeholder col-7" />
              </div>
            </div>
          ))}
        </div>
      </section>
    </div>
  )
}

export default function HomePage() {
  const [status, setStatus] = useState('loading')
  const [error, setError] = useState('')
  const [heroProducts, setHeroProducts] = useState([])
  const [latestProducts, setLatestProducts] = useState([])
  const [slide, setSlide] = useState(0)

  const loadData = useCallback(async () => {
    setStatus('loading')
    setError('')
    try {
      const [featuredRes, latestRes] = await Promise.all([
        getProducts({ featured: true, page: 0, size: HERO_LIMIT, sort: 'newest' }),
        getProducts({ page: 0, size: LATEST_LIMIT, sort: 'newest' }),
      ])
      const featured = featuredRes.content ?? []
      const latest = latestRes.content ?? []
      setHeroProducts(featured.length > 0 ? featured : latest.slice(0, HERO_LIMIT))
      setLatestProducts(latest)
      setSlide(0)
      setStatus('success')
    } catch (err) {
      setError(getApiErrorMessage(err, 'Không tải được dữ liệu trang chủ. Vui lòng thử lại.'))
      setStatus('error')
    }
  }, [])

  useEffect(() => {
    loadData()
  }, [loadData])

  // Tự động chuyển slide sản phẩm nổi bật
  useEffect(() => {
    if (status !== 'success' || heroProducts.length <= 1) {
      return undefined
    }
    const timer = window.setInterval(() => {
      setSlide((prev) => (prev + 1) % heroProducts.length)
    }, AUTOPLAY_MS)
    return () => window.clearInterval(timer)
  }, [status, heroProducts.length])

  if (status === 'loading') {
    return <HomeSkeleton />
  }

  if (status === 'error') {
    return (
      <section className="container py-5">
        <div className="row justify-content-center">
          <div className="col-12 col-lg-8">
            <div className="alert alert-danger d-flex flex-column flex-md-row align-items-md-center justify-content-between gap-3">
              <div>
                <i className="bi bi-exclamation-triangle me-2" />
                {error}
              </div>
              <button type="button" className="btn btn-dark btn-sm text-nowrap" onClick={loadData}>
                <i className="bi bi-arrow-clockwise me-1" />
                Thử lại
              </button>
            </div>
          </div>
        </div>
      </section>
    )
  }

  const heroCount = heroProducts.length
  const activeSlide = heroProducts[slide] ?? heroProducts[0]
  const activePrice = activeSlide ? priceInfo(activeSlide) : null

  return (
    <>
      {activeSlide && (
        <section className="home-hero" aria-label="Sản phẩm nổi bật">
          <div className="container">
            <div className="row align-items-center g-4 g-lg-5">
              <div className="col-12 col-lg-6 order-2 order-lg-1">
                <div className="home-hero-content">
                  <span className="home-hero-eyebrow">
                    <i className="bi bi-stars me-1" />
                    Sản phẩm nổi bật
                  </span>

                  <h1 className="home-hero-title">{activeSlide.productName}</h1>

                  <p className="home-hero-desc">{activeSlide.productDescription}</p>

                  <div className="home-hero-rating">
                    <RatingStars value={activeSlide.ratingAvg} size="md" />
                    <span className="small text-secondary">
                      {activeSlide.reviewCount > 0
                        ? `${Number(activeSlide.ratingAvg).toFixed(1)} · ${activeSlide.reviewCount} đánh giá`
                        : 'Chưa có đánh giá'}
                    </span>
                    <span className="text-secondary small">·</span>
                    <span className="small text-secondary">{activeSlide.productVendor}</span>
                  </div>

                  <div className="home-hero-price-row">
                    {activePrice.hasSale && (
                      <span className="home-hero-price-old">{formatVND(activeSlide.price)}</span>
                    )}
                    <span className="home-hero-price">{formatVND(activePrice.effectivePrice)}</span>
                    {activePrice.hasSale && activePrice.discountPercent > 0 && (
                      <span className="badge text-bg-danger">-{activePrice.discountPercent}%</span>
                    )}
                  </div>

                  <div className="d-flex flex-wrap align-items-center gap-3 mt-4">
                    <Link to={`/products/${activeSlide.id}`} className="btn btn-dark btn-lg px-4 home-hero-cta">
                      Mua ngay
                      <i className="bi bi-arrow-right ms-2" />
                    </Link>
                    <Link to="/products" className="home-hero-link">
                      Xem tất cả sản phẩm
                    </Link>
                  </div>
                </div>
              </div>

              <div className="col-12 col-lg-6 order-1 order-lg-2">
                <div className="home-hero-media">
                  <div className="home-hero-image-wrap">
                    <img
                      key={activeSlide.id}
                      src={activeSlide.imageUrl}
                      alt={activeSlide.productName}
                      className="home-hero-image"
                    />
                    {activePrice.hasSale && activePrice.discountPercent > 0 && (
                      <span className="home-hero-badge">-{activePrice.discountPercent}%</span>
                    )}
                  </div>

                  {heroCount > 1 && (
                    <>
                      <button
                        type="button"
                        className="hero-arrow hero-arrow-prev"
                        onClick={() => setSlide((prev) => (prev - 1 + heroCount) % heroCount)}
                        aria-label="Sản phẩm nổi bật trước"
                      >
                        <i className="bi bi-chevron-left" />
                      </button>
                      <button
                        type="button"
                        className="hero-arrow hero-arrow-next"
                        onClick={() => setSlide((prev) => (prev + 1) % heroCount)}
                        aria-label="Sản phẩm nổi bật tiếp theo"
                      >
                        <i className="bi bi-chevron-right" />
                      </button>
                    </>
                  )}
                </div>

                {heroCount > 1 && (
                  <div className="hero-dots" role="tablist" aria-label="Chọn sản phẩm nổi bật">
                    {heroProducts.map((product, index) => (
                      <button
                        key={product.id}
                        type="button"
                        role="tab"
                        aria-selected={index === slide}
                        aria-label={`Xem ${product.productName}`}
                        className={`hero-dot${index === slide ? ' active' : ''}`}
                        onClick={() => setSlide(index)}
                      />
                    ))}
                  </div>
                )}
              </div>
            </div>
          </div>
        </section>
      )}

      {/* Dịch vụ */}
      <section className="home-services" aria-label="Dịch vụ cửa hàng">
        <div className="container">
          <div className="row g-3 g-lg-4">
            {SERVICES.map((service) => (
              <div key={service.title} className="col-6 col-lg-3">
                <div className="home-service">
                  <span className="home-service-icon" aria-hidden="true">
                    <i className={`bi ${service.icon}`} />
                  </span>
                  <div>
                    <div className="home-service-title">{service.title}</div>
                    <div className="home-service-desc">{service.desc}</div>
                  </div>
                </div>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* Sản phẩm mới */}
      <section className="home-latest" aria-labelledby="latest-heading">
        <div className="container">
          <div className="text-center mb-4 mb-md-5">
            <div className="home-section-kicker">Mới lên kệ</div>
            <h2 id="latest-heading" className="home-section-title">
              Sản phẩm mới
            </h2>
            <p className="home-section-subtitle mb-0">
              Tai nghe và loa chính hãng dành cho bạn
            </p>
          </div>

          {latestProducts.length === 0 ? (
            <div className="alert alert-info text-center mb-0">Chưa có sản phẩm nào để hiển thị.</div>
          ) : (
            <div className="row g-3 g-md-4">
              {latestProducts.map((product) => (
                <div key={product.id} className="col-6 col-md-4 col-lg-3">
                  <ProductCard product={product} />
                </div>
              ))}
            </div>
          )}

          <div className="text-center mt-4 mt-md-5">
            <Link to="/products" className="btn btn-dark px-4 py-2 home-view-all">
              Xem tất cả
              <i className="bi bi-arrow-right ms-2" />
            </Link>
          </div>
        </div>
      </section>
    </>
  )
}
