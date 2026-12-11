
export interface ExpenseCategory {
  id: number
  code: string
  name: string
}

export interface Expense {
  id: number
  categoryId: number
  categoryCode: string
  categoryName: string
  description: string
  amount: number
  expenseDate: string
  createdAt: string
}

export interface CreateExpenseRequest {
  categoryId: number
  description: string
  amount: number
  expenseDate: string
}
