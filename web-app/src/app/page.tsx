import { redirect } from 'next/navigation'
import { auth } from './auth'

export default function Home() {
  const isAuthenticated = auth()
  
  if (isAuthenticated) {
    redirect('/events')
  } else {
    redirect('/login')
  }
}
