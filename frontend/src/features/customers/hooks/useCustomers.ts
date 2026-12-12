
import { useCallback, useEffect, useState } from 'react'
import {
  createCustomer,
  deleteCustomer,
  getCustomers,
  updateCustomer,
} from '../services/customerService'
import type {
  Customer,
  CreateCustomerRequest,
  UpdateCustomerRequest,
} from '../types/customer.types'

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
      setCustomers((current) => [...current, newCustomer])

      return true
    } catch {
      setError('No se ha podido crear el cliente.')
      return false
    }
  }

  const editCustomer = async (
    id: number,
    customer: UpdateCustomerRequest,
  ) => {
    try {
      setError(null)

      const updatedCustomer = await updateCustomer(id, customer)

      setCustomers((current) =>
        current.map((item) => (item.id === id ? updatedCustomer : item)),
      )

      return true
    } catch {
      setError('No se ha podido actualizar el cliente.')
      return false
    }
  }

  const removeCustomer = async (id: number) => {
    try {
      setError(null)

      await deleteCustomer(id)

      setCustomers((current) => current.filter((item) => item.id !== id))

      return true
    } catch {
      setError('No se ha podido eliminar el cliente.')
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
    editCustomer,
    removeCustomer,
    refreshCustomers: fetchCustomers,
  }
}
