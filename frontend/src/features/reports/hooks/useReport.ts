
import { useCallback, useEffect, useState } from 'react'
import { getReport } from '../services/reportService'
import type { ReportResponse } from '../types/report.types'

export const useReport = (from: string, to: string) => {
  const [data, setData] = useState<ReportResponse | null>(null)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState<string | null>(null)

  const loadReport = useCallback(async () => {
    try {
      setLoading(true)
      setError(null)

      const result = await getReport(from, to)
      setData(result)
    } catch {
      setError('No se han podido cargar los informes financieros.')
      setData(null)
    } finally {
      setLoading(false)
    }
  }, [from, to])

  useEffect(() => {
    loadReport()
  }, [loadReport])

  return { data, loading, error, reload: loadReport }
}
