import { Navigate, Outlet } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import Spinner from './Spinner'

export default function ProtectedRoute() {
  const { isAuthenticated, initializing } = useAuth()

  // Wait for the localStorage rehydration check before deciding to redirect -
  // otherwise a logged-in user gets bounced to /login for one render on refresh.
  if (initializing) {
    return <Spinner center />
  }

  if (!isAuthenticated) {
    return <Navigate to="/login" replace />
  }

  return <Outlet />
}
