import api from '../../../lib/api'
import type { Customer, CreateCustomerRequest } from '../types/customer.types'

export const getCustomers = async (): Promise<Customer[]> => {
  const response = await api.get<Customer[]>('/customers')

  return response.data
}

export const getCustomerById = async (id: number): Promise<Customer> => {
  const response = await api.get<Customer>(`/customers/${id}`)

  return response.data
}

export const createCustomer = async (
  customer: CreateCustomerRequest,
): Promise<Customer> => {
  const response = await api.post<Customer>('/customers', customer)

  return response.data
}