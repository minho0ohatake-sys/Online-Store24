import { Link } from 'react-router-dom'
import RatingStars from './RatingStars.jsx'
import { formatVND } from '../utils/format.js'

// Thẻ sản phẩm dùng ở trang chủ (và tái sử dụng ở danh mục / sản phẩm liên quan)
export default function ProductCard({ product }) {
  const price = Number(product.price) || 0
  const salePrice = product.salePrice != null ? Number(product.salePrice) : null
  const hasSale = salePrice != null && salePrice < price && price > 0
  const effectivePrice = hasSale ? salePrice : price
  const discountPercent = hasSale ? Math.round((1 - salePrice / price) * 100) : 0
  const outOfStock = Number(product.quantityInStock) <= 0
  const reviewCount = product.reviewCount ?? 0

  return (
    <article className="product-card h-100" data-product-id={product.id}>
      <Link
        to={`/products/${product.id}`}
        className="product-card-link"
        aria-label={`Xem chi tiết ${product.productName}`}
      >
        <div className="product-card-media">
          {product.imageUrl ? (
            <img
              src={product.imageUrl}
              alt={product.productName}
              decoding="async"
            />
          ) : (
            <span className="product-card-noimg" aria-hidden="true">
              <i className="bi bi-headphones" />
            </span>
          )}

          {hasSale && discountPercent > 0 && (
            <span className="product-badge-sale">-{discountPercent}%</span>
          )}
          {outOfStock && <span className="product-badge-out">Hết hàng</span>}
        </div>

        <div className="product-card-body">
          <div className="product-vendor">{product.productVendor}</div>
          <h3 className="product-name" title={product.productName}>
            {product.productName}
          </h3>

          <div className="product-rating">
            <RatingStars value={product.ratingAvg} />
            <span className="product-review-count">({reviewCount})</span>
          </div>

          <div className="product-price-row">
            {hasSale && <span className="product-price-old">{formatVND(price)}</span>}
            <span className="product-price">{formatVND(effectivePrice)}</span>
          </div>
        </div>
      </Link>
    </article>
  )
}
