export function auth() {
  if (typeof window === 'undefined') return false
  return !!localStorage.getItem('token')
}
