
export type SaleStatus = 'COMPLETED' | 'CANCELLED'

export interface Sale {
  id: number
  customerId: number | null
  customerName: string | null
  amount: number
  saleDate: string
  status: SaleStatus
  createdAt: string
}

export interface CreateSaleRequest {
  customerId?: number | null
  amount: number
  saleDate: string
}
