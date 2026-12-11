
import api from '../../../lib/api'
import type { CreateSaleRequest, Sale } from '../types/sale.types'

export const getSales = async (): Promise<Sale[]> => {
  const response = await api.get<Sale[]>('/sales')

  return response.data
}

export const getSaleById = async (id: number): Promise<Sale> => {
  const response = await api.get<Sale>(`/sales/${id}`)

  return response.data
}

export const createSale = async (sale: CreateSaleRequest): Promise<Sale> => {
  const response = await api.post<Sale>('/sales', sale)

  return response.data
}

export const cancelSale = async (id: number): Promise<Sale> => {
  const response = await api.patch<Sale>(`/sales/${id}/cancel`)

  return response.data
}
