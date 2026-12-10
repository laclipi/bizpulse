
import { useCallback, useEffect, useState } from 'react'
import { createCustomer, getCustomers } from '../services/customerService'
import type { Customer, CreateCustomerRequest } from '../types/customer.types'

export function useCustomers() {
  const [customers, setCustomers] = useState<Customer[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  const fetchCustomers = useCallback(async () => {
    try {
      setLoading(true)
      setError(null)

      const data = await getCustomers()
      setCustomers(data)
    } catch {
      setError('No se han podido cargar los clientes.')
    } finally {
      setLoading(false)
    }
  }, [])

  const addCustomer = async (customer: CreateCustomerRequest) => {
    try {
      setError(null)

      const newCustomer = await createCustomer(customer)

      setCustomers((currentCustomers) => [...currentCustomers, newCustomer])

      return true
    } catch {
      setError('No se ha podido crear el cliente.')
      return false
    }
  }

  useEffect(() => {
    void fetchCustomers()
  }, [fetchCustomers])

  return {
    customers,
    loading,
    error,
    addCustomer,
    refreshCustomers: fetchCustomers,
  }
}
