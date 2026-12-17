import { useEffect } from 'react'
import { Outlet, useLocation } from 'react-router-dom'
import Header from '../components/Header.jsx'
import Footer from '../components/Footer.jsx'

// Khung chung cho toàn bộ trang store: Header + nội dung + Footer
export default function StoreLayout() {
  const { pathname } = useLocation()

  // Đổi trang thì cuộn lên đầu
  useEffect(() => {
    window.scrollTo(0, 0)
  }, [pathname])

  return (
    <div className="store-shell d-flex flex-column min-vh-100">
      <Header />
      <main className="store-main flex-grow-1">
        <Outlet />
      </main>
      <Footer />
    </div>
  )
}
