
export interface DashboardDailyData {
  date: string
  revenue: number
  expenses: number
  profit: number
}

export interface DashboardSummary {
  totalRevenue: number
  totalExpenses: number
  netProfit: number
  averageTicket: number
  totalSales: number
  totalCustomers: number
}

export interface DashboardResponse {
  from: string
  to: string
  summary: DashboardSummary
  dailyData: DashboardDailyData[]
}
