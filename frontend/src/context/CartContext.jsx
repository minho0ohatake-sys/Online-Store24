import {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useMemo,
  useState,
} from 'react'

export const CART_STORAGE_KEY = 'store24_cart'

function readCartFromStorage() {
  try {
    const raw = localStorage.getItem(CART_STORAGE_KEY)
    const parsed = raw ? JSON.parse(raw) : []
    return Array.isArray(parsed) ? parsed : []
  } catch {
    return []
  }
}

const CartContext = createContext(null)

/**
 * Bước 3: khung giỏ hàng tối giản — chỉ đọc localStorage để tính số mặt hàng cho badge ở Header.
 * Bước 7 sẽ bổ sung addItem / updateQuantity / removeItem / validate tồn kho / lưu localStorage.
 */
export function CartProvider({ children }) {
  const [items, setItems] = useState(() => readCartFromStorage())

  const refresh = useCallback(() => {
    setItems(readCartFromStorage())
  }, [])

  // Đồng bộ khi tab khác thay đổi giỏ hàng
  useEffect(() => {
    const handleStorage = (event) => {
      if (event.key === CART_STORAGE_KEY || event.key === null) {
        refresh()
      }
    }
    window.addEventListener('storage', handleStorage)
    return () => window.removeEventListener('storage', handleStorage)
  }, [refresh])

  // Badge = số mặt hàng khác nhau trong giỏ (không tính tổng số lượng)
  const count = useMemo(() => {
    const ids = new Set(
      items
        .map((item) => item?.productId ?? item?.id)
        .filter((id) => id !== undefined && id !== null),
    )
    return ids.size
  }, [items])

  const value = useMemo(
    () => ({ items, count, refresh }),
    [items, count, refresh],
  )

  return <CartContext.Provider value={value}>{children}</CartContext.Provider>
}

export function useCart() {
  const context = useContext(CartContext)
  if (!context) {
    throw new Error('useCart phải được dùng bên trong CartProvider')
  }
  return context
}
