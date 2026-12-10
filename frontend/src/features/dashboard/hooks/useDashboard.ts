import { useEffect, useState } from 'react'
import { getDashboard } from '../services/dashboardService'
import type { DashboardResponse } from '../types/dashboard.types'

export const useDashboard = () => {
  const [data, setData] = useState<DashboardResponse | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    let cancelled = false

    const loadDashboard = async () => {
      try {
        setLoading(true)
        setError(null)

        const result = await getDashboard()

        if (!cancelled) {
          setData(result)
        }
      } catch {
        if (!cancelled) {
          setError('No se han podido cargar los datos del dashboard.')
        }
      } finally {
        if (!cancelled) {
          setLoading(false)
        }
      }
    }

    loadDashboard()

    return () => {
      cancelled = true
    }
  }, [])

  return { data, loading, error }
}