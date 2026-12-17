import { Route, Routes } from 'react-router-dom'
import ProtectedRoute from './components/ProtectedRoute.jsx'
import StoreLayout from './layouts/StoreLayout.jsx'
import HomePage from './pages/store/HomePage.jsx'
import AccountPage from './pages/store/AccountPage.jsx'
import ComingSoonPage from './pages/store/ComingSoonPage.jsx'
import LoginPage from './pages/auth/LoginPage.jsx'
import RegisterPage from './pages/auth/RegisterPage.jsx'
import AdminPlaceholderPage from './pages/admin/AdminPlaceholderPage.jsx'
import ForbiddenPage from './pages/ForbiddenPage.jsx'
import NotFoundPage from './pages/NotFoundPage.jsx'

export default function App() {
  return (
    <Routes>
      {/* Auth: không dùng StoreLayout (Header/Footer) */}
      <Route path="/login" element={<LoginPage />} />
      <Route path="/register" element={<RegisterPage />} />

      {/* Admin: sẽ có layout AdminLTE riêng ở Bước 11 */}
      <Route
        path="/admin"
        element={
          <ProtectedRoute role="ADMIN">
            <AdminPlaceholderPage />
          </ProtectedRoute>
        }
      />

      {/* Store: dùng chung Header + Footer */}
      <Route element={<StoreLayout />}>
        <Route path="/" element={<HomePage />} />
        <Route
          path="/products"
          element={
            <ComingSoonPage
              title="Danh mục sản phẩm"
              step="Bước 5"
              description="Trang danh mục với bộ lọc, tìm kiếm, sắp xếp và phân trang sẽ được làm ở Bước 5."
            />
          }
        />
        <Route
          path="/products/:id"
          element={
            <ComingSoonPage
              title="Chi tiết sản phẩm"
              step="Bước 6"
              description="Thư viện ảnh, mô tả, đánh giá và sản phẩm liên quan sẽ được làm ở Bước 6."
            />
          }
        />
        <Route
          path="/cart"
          element={
            <ComingSoonPage
              title="Giỏ hàng"
              step="Bước 7"
              description="Trang giỏ hàng với thêm/giảm/xóa sản phẩm và tổng tiền sẽ được làm ở Bước 7."
            />
          }
        />
        <Route
          path="/account"
          element={
            <ProtectedRoute>
              <AccountPage />
            </ProtectedRoute>
          }
        />
        <Route path="/403" element={<ForbiddenPage />} />
        <Route path="*" element={<NotFoundPage />} />
      </Route>
    </Routes>
  )
}
