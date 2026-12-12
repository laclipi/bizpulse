
import api from '../../../lib/api'
import type {
  CreateExpenseRequest,
  Expense,
  ExpenseCategory,
} from '../types/expense.types'

export const getExpenses = async (): Promise<Expense[]> => {
  const response = await api.get<Expense[]>('/expenses')

  return response.data
}

export const getExpenseById = async (id: number): Promise<Expense> => {
  const response = await api.get<Expense>(`/expenses/${id}`)

  return response.data
}

export const getExpenseCategories = async (): Promise<ExpenseCategory[]> => {
  const response = await api.get<ExpenseCategory[]>('/expense-categories')

  return response.data
}

export const createExpense = async (
  expense: CreateExpenseRequest,
): Promise<Expense> => {
  const response = await api.post<Expense>('/expenses', expense)

  return response.data
}

export const updateExpense = async (
  id: number,
  expense: CreateExpenseRequest,
): Promise<Expense> => {
  const response = await api.put<Expense>(`/expenses/${id}`, expense)

  return response.data
}

export const deleteExpense = async (id: number): Promise<void> => {
  await api.delete(`/expenses/${id}`)
}
