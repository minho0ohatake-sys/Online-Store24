// Chỉ nhận đường dẫn nội bộ để tránh open redirect
export function getSafeRedirect(location) {
  const fromState = location.state?.from
  const fromQuery = new URLSearchParams(location.search).get('redirect')
  const candidate = fromState || fromQuery

  if (
    candidate &&
    candidate.startsWith('/') &&
    !candidate.startsWith('//') &&
    !candidate.startsWith('/login') &&
    !candidate.startsWith('/register')
  ) {
    return candidate
  }
  return null
}

export function homeForRole(user) {
  return user?.roles?.includes('ADMIN') ? '/admin' : '/'
}
