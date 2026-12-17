import axiosClient from './axiosClient.js'

// Gọi API danh sách sản phẩm (public) — trả về PageResponse: { content, page, size, totalElements, totalPages }
export async function getProducts(params = {}) {
  const { data } = await axiosClient.get('/products', { params })
  return data
}
