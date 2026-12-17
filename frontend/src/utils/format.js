const vndFormatter = new Intl.NumberFormat('vi-VN')

// Định dạng tiền Việt Nam: 1990000 -> "1.990.000 đ"
export function formatVND(value) {
  const number = Number(value)
  if (!Number.isFinite(number)) {
    return '—'
  }
  return `${vndFormatter.format(number)} đ`
}

export function formatNumber(value) {
  const number = Number(value)
  return Number.isFinite(number) ? vndFormatter.format(number) : '0'
}
