
export interface ReportSummary {
  totalRevenue: number
  totalExpenses: number
  netProfit: number
  averageTicket: number
  totalSales: number
}

export interface ReportMonthly {
  year: number
  month: number
  revenue: number
  expenses: number
  netProfit: number
  totalSales: number
}

export interface ReportExpenseCategory {
  category: string
  amount: number
  percentage: number
}

export interface ReportResponse {
  from: string
  to: string
  summary: ReportSummary
  monthlyData: ReportMonthly[]
  expensesByCategory: ReportExpenseCategory[]
}
