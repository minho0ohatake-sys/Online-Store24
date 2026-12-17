// Hiển thị số sao đánh giá (dùng ở trang chủ, danh mục, chi tiết, review)
export default function RatingStars({ value = 0, size = 'sm', showValue = false }) {
  const rating = Math.max(0, Math.min(5, Number(value) || 0))

  const iconClass = (star) => {
    if (rating >= star - 0.25) return 'bi-star-fill'
    if (rating >= star - 0.75) return 'bi-star-half'
    return 'bi-star'
  }

  return (
    <span
      className={`rating-stars rating-stars-${size}`}
      role="img"
      aria-label={`Đánh giá ${rating.toFixed(1)} trên 5 sao`}
    >
      {[1, 2, 3, 4, 5].map((star) => (
        <i key={star} className={`bi ${iconClass(star)}`} aria-hidden="true" />
      ))}
      {showValue && <span className="rating-value">{rating.toFixed(1)}</span>}
    </span>
  )
}
