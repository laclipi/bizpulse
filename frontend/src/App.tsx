import { BrowserRouter, Routes, Route } from 'react-router-dom'
import AppLayout from './components/layout/AppLayout'
import DashboardPage from './features/dashboard/pages/DashboardPage'

function PlaceholderPage({ title }: { title: string }) {
  return (
    <div className="space-y-2">
      <p className="text-sm font-medium text-teal">WORKSPACE</p>
      <h2 className="text-2xl font-semibold text-ink">{title}</h2>
      <p className="text-sm text-ink/55">This section is being prepared.</p>
    </div>
  )
}

function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route element={<AppLayout />}>
          <Route path="/" element={<DashboardPage />} />
          <Route path="/customers" element={<PlaceholderPage title="Customers" />} />
          <Route path="/sales" element={<PlaceholderPage title="Sales" />} />
          <Route path="/expenses" element={<PlaceholderPage title="Expenses" />} />
          <Route path="/settings" element={<PlaceholderPage title="Settings" />} />
        </Route>
      </Routes>
    </BrowserRouter>
  )
}

export default App
