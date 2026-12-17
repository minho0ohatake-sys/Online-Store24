// Chuẩn hóa lỗi trả về từ backend (ApiError: { message, errors: [{ field, message }] })
export function getApiErrorMessage(error, fallback = 'Có lỗi xảy ra, vui lòng thử lại.') {
  if (error?.code === 'ECONNABORTED') {
    return 'Yêu cầu quá thời gian chờ. Vui lòng thử lại.'
  }
  const data = error?.response?.data
  if (data?.errors?.length) {
    return data.errors.map((item) => item.message).filter(Boolean).join('; ')
  }
  if (data?.message) {
    return data.message
  }
  if (!error?.response) {
    return 'Không kết nối được máy chủ. Vui lòng kiểm tra backend.'
  }
  return fallback
}

export function getApiFieldErrors(error) {
  const errors = error?.response?.data?.errors
  if (!Array.isArray(errors)) {
    return {}
  }
  return errors.reduce((result, item) => {
    if (item?.field && item?.message && !result[item.field]) {
      result[item.field] = item.message
    }
    return result
  }, {})
}
