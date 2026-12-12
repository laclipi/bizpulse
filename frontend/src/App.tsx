import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom'
import { AuthProvider, useAuth } from './features/auth/context/AuthContext'
import AppLayout from './components/layout/AppLayout'
import DashboardPage from './features/dashboard/pages/DashboardPage'
import LoginPage from './features/auth/pages/LoginPage'
import CustomersPage from './features/customers/pages/CustomersPage'
import SalesPage from './features/sales/pages/SalesPage'
import ExpensesPage from './features/expenses/pages/ExpensesPage'
import TeamPage from './features/team/pages/TeamPage'
import SettingsPage from './features/settings/pages/SettingsPage'
import ReportsPage from './features/reports/pages/ReportsPage'

function ProtectedRoutes() {
  const { user, loading } = useAuth()

  if (loading) {
    return (
      <div className="flex min-h-screen items-center justify-center bg-canvas">
        <p className="text-sm text-ink/60">Cargando BizPulse...</p>
      </div>
    )
  }

  return (
    <Routes>
      <Route path="/login" element={user ? <Navigate to="/" replace /> : <LoginPage />} />

      <Route element={user ? <AppLayout /> : <Navigate to="/login" replace />}>
        <Route path="/" element={<DashboardPage />} />
        <Route path="/customers" element={<CustomersPage />} />
        <Route path="/sales" element={<SalesPage />} />
        <Route path="/expenses" element={<ExpensesPage />} />
        <Route path="/reports" element={<ReportsPage />} />
        <Route path="/team" element={<TeamPage />} />
        <Route path="/settings" element={<SettingsPage />} />
      </Route>

      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  )
}

function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <ProtectedRoutes />
      </AuthProvider>
    </BrowserRouter>
  )
}

export default App
