
import { useCallback, useEffect, useState } from 'react'
import {
  createExpense,
  getExpenseCategories,
  getExpenses,
} from '../services/expenseService'
import type {
  CreateExpenseRequest,
  Expense,
  ExpenseCategory,
} from '../types/expense.types'

export function useExpenses() {
  const [expenses, setExpenses] = useState<Expense[]>([])
  const [categories, setCategories] = useState<ExpenseCategory[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  const fetchExpenses = useCallback(async () => {
    try {
      setLoading(true)
      setError(null)

      const [expensesData, categoriesData] = await Promise.all([
        getExpenses(),
        getExpenseCategories(),
      ])

      setExpenses(expensesData)
      setCategories(categoriesData)
    } catch {
      setError('No se han podido cargar los gastos.')
    } finally {
      setLoading(false)
    }
  }, [])

  const addExpense = async (expense: CreateExpenseRequest) => {
    try {
      setError(null)

      const newExpense = await createExpense(expense)

      setExpenses((currentExpenses) => [
        ...currentExpenses,
        newExpense,
      ])

      return true
    } catch {
      setError('No se ha podido crear el gasto.')
      return false
    }
  }

  useEffect(() => {
    void fetchExpenses()
  }, [fetchExpenses])

  return {
    expenses,
    categories,
    loading,
    error,
    addExpense,
    refreshExpenses: fetchExpenses,
  }
}
