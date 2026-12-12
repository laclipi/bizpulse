export interface Customer {
  id: number
  businessId: number
  name: string
  surname: string | null
  email: string | null
  phone: string | null
  address: string | null
  taxId: string | null
  notes: string | null
  createdAt: string
  updatedAt: string
}

export interface CreateCustomerRequest {
  name: string
  surname?: string | null
  email?: string | null
  phone?: string | null
  address?: string | null
  taxId?: string | null
  notes?: string | null
}

export interface UpdateCustomerRequest {
  name: string
  surname?: string | null
  email?: string | null
  phone?: string | null
  address?: string | null
  taxId?: string | null
  notes?: string | null
}