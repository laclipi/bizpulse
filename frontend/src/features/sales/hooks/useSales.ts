
import { useCallback, useEffect, useState } from 'react'
import {
  cancelSale,
  createSale,
  getSales,
} from '../services/saleService'
import type { CreateSaleRequest, Sale } from '../types/sale.types'

export function useSales() {
  const [sales, setSales] = useState<Sale[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  const fetchSales = useCallback(async () => {
    try {
      setLoading(true)
      setError(null)

      const data = await getSales()
      setSales(data)
    } catch {
      setError('No se han podido cargar las ventas.')
    } finally {
      setLoading(false)
    }
  }, [])

  const addSale = async (sale: CreateSaleRequest) => {
    try {
      setError(null)

      const newSale = await createSale(sale)
      setSales((currentSales) => [...currentSales, newSale])

      return true
    } catch {
      setError('No se ha podido crear la venta.')
      return false
    }
  }

  const cancelExistingSale = async (id: number) => {
    try {
      setError(null)

      const updatedSale = await cancelSale(id)

      setSales((currentSales) =>
        currentSales.map((sale) =>
          sale.id === id ? updatedSale : sale,
        ),
      )

      return true
    } catch {
      setError('No se ha podido cancelar la venta.')
      return false
    }
  }

  useEffect(() => {
    void fetchSales()
  }, [fetchSales])

  return {
    sales,
    loading,
    error,
    addSale,
    cancelExistingSale,
    refreshSales: fetchSales,
  }
}
