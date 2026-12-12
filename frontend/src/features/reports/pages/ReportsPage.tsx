import { useState } from 'react'
import {
  Wallet,
  Receipt,
  ChartNoAxesCombined,
  ShoppingBag,
  Download,
  FileBarChart,
} from 'lucide-react'
import {
  Bar,
  BarChart,
  CartesianGrid,
  Cell,
  Legend,
  Pie,
  PieChart,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from 'recharts'
import Card from '../../../components/ui/Card'
import Input from '../../../components/ui/Input'
import Button from '../../../components/ui/Button'
import { useReport } from '../hooks/useReport'
import { exportReport } from '../services/reportService'

const currencyFormatter = new Intl.NumberFormat('es-ES', {
  style: 'currency',
  currency: 'EUR',
  maximumFractionDigits: 2,
})

const formatCurrency = (value: number | undefined) =>
  value === undefined ? '—' : currencyFormatter.format(value)

const getDefaultDates = () => {
  const now = new Date()
  const firstDay = new Date(now.getFullYear(), now.getMonth(), 1)

  const format = (date: Date) => {
    const year = date.getFullYear()
    const month = String(date.getMonth() + 1).padStart(2, '0')
    const day = String(date.getDate()).padStart(2, '0')
    return `${year}-${month}-${day}`
  }

  return {
    from: format(firstDay),
    to: format(now),
  }
}

function ReportsPage() {
  const defaults = getDefaultDates()
  const [from, setFrom] = useState(defaults.from)
  const [to, setTo] = useState(defaults.to)
  const [appliedFrom, setAppliedFrom] = useState(defaults.from)
  const [appliedTo, setAppliedTo] = useState(defaults.to)
  const [exporting, setExporting] = useState(false)
  const [exportError, setExportError] = useState<string | null>(null)

  const { data, loading, error } = useReport(appliedFrom, appliedTo)

  const applyFilters = () => {
    if (!from || !to || from > to) return

    setAppliedFrom(from)
    setAppliedTo(to)
  }

  const handleExport = async () => {
    try {
      setExporting(true)
      setExportError(null)

      const blob = await exportReport(appliedFrom, appliedTo)
      const url = window.URL.createObjectURL(blob)
      const link = document.createElement('a')

      link.href = url
      link.download = 'bizpulse-reports.csv'
      document.body.appendChild(link)
      link.click()
      link.remove()
      window.URL.revokeObjectURL(url)
    } catch {
      setExportError('No se ha podido exportar el informe.')
    } finally {
      setExporting(false)
    }
  }

  const monthlyData =
    data?.monthlyData.map((item) => ({
      ...item,
      monthLabel: new Intl.DateTimeFormat('es-ES', {
        month: 'short',
        year: '2-digit',
      }).format(new Date(item.year, item.month - 1, 1)),
    })) ?? []

  const categoryColors = ['#159D91', '#E5A94D', '#E87965', '#64748B', '#8B7DB8']

  const metrics = [
    {
      label: 'Total revenue',
      value: formatCurrency(data?.summary.totalRevenue),
      description: 'Completed sales',
      icon: Wallet,
      accent: 'bg-teal/10 text-teal',
    },
    {
      label: 'Total expenses',
      value: formatCurrency(data?.summary.totalExpenses),
      description: 'Recorded expenses',
      icon: Receipt,
      accent: 'bg-amber/15 text-ink',
    },
    {
      label: 'Net profit',
      value: formatCurrency(data?.summary.netProfit),
      description: 'Revenue minus expenses',
      icon: ChartNoAxesCombined,
      accent: 'bg-coral/10 text-coral',
    },
    {
      label: 'Average ticket',
      value: formatCurrency(data?.summary.averageTicket),
      description: 'Average completed sale',
      icon: ShoppingBag,
      accent: 'bg-ink/5 text-ink',
    },
    {
      label: 'Completed sales',
      value: data?.summary.totalSales.toLocaleString('es-ES') ?? '—',
      description: 'Sales included in the report',
      icon: FileBarChart,
      accent: 'bg-teal/10 text-teal',
    },
  ]

  return (
    <div className="mx-auto max-w-[1500px] space-y-8">
      <section>
        <p className="text-xs font-semibold uppercase tracking-[0.16em] text-teal">
          Financial analysis
        </p>
        <h2 className="mt-1 text-2xl font-semibold tracking-tight text-ink">Reports</h2>
        <p className="mt-2 text-sm text-ink/50">
          Understand your revenue, expenses and financial performance.
        </p>
      </section>

      <Card padding="lg">
        <div className="flex flex-col gap-5 lg:flex-row lg:items-end lg:justify-between">
          <div>
            <h3 className="text-base font-semibold text-ink">Reporting period</h3>
            <p className="mt-1 text-sm text-ink/45">Select the dates you want to analyse.</p>
          </div>

          <div className="grid gap-3 sm:grid-cols-2 lg:w-[440px]">
            <Input
              label="From"
              type="date"
              value={from}
              max={to}
              onChange={(event) => setFrom(event.target.value)}
            />
            <Input
              label="To"
              type="date"
              value={to}
              min={from}
              onChange={(event) => setTo(event.target.value)}
            />
          </div>

          <Button onClick={applyFilters} disabled={!from || !to || from > to || loading}>
            Apply filters
          </Button>
        </div>
      </Card>

      {error && (
        <div
          role="alert"
          className="rounded-xl border border-coral/20 bg-coral/5 px-5 py-4 text-sm text-coral"
        >
          {error}
        </div>
      )}

      {exportError && (
        <div
          role="alert"
          className="rounded-xl border border-coral/20 bg-coral/5 px-5 py-4 text-sm text-coral"
        >
          {exportError}
        </div>
      )}

      <section>
        <div className="mb-5 flex flex-wrap items-end justify-between gap-3">
          <div>
            <p className="text-xs font-semibold uppercase tracking-[0.16em] text-teal">
              Performance
            </p>
            <h3 className="mt-1 text-xl font-semibold tracking-tight text-ink">
              Financial summary
            </h3>
          </div>

          <Button
            variant="secondary"
            onClick={handleExport}
            disabled={!data || loading || exporting}
          >
            <Download size={16} />
            {exporting ? 'Exporting...' : 'Export CSV'}
          </Button>
        </div>

        <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-5">
          {metrics.map(({ label, value, description, icon: Icon, accent }) => (
            <Card key={label} className="relative overflow-hidden">
              <div className="flex items-start justify-between gap-2">
                <p className="text-sm font-medium text-ink/55">{label}</p>
                <div className={`rounded-xl p-2.5 ${accent}`}>
                  <Icon size={19} strokeWidth={1.8} />
                </div>
              </div>

              <p className="mt-5 text-2xl font-semibold tracking-tight text-ink">
                {loading ? '...' : value}
              </p>

              <p className="mt-2 text-xs text-ink/45">{description}</p>
            </Card>
          ))}
        </div>
      </section>

      <section className="grid gap-5 xl:grid-cols-2">
        <Card padding="lg">
          <div className="mb-6">
            <h3 className="text-base font-semibold text-ink">Monthly performance</h3>
            <p className="mt-1 text-sm text-ink/45">Revenue, expenses and net profit over time.</p>
          </div>

          {loading ? (
            <div className="flex h-[300px] items-center justify-center text-sm text-ink/45">
              Loading chart...
            </div>
          ) : monthlyData.length === 0 ? (
            <div className="flex h-[300px] items-center justify-center text-sm text-ink/45">
              No monthly data available for this period.
            </div>
          ) : (
            <ResponsiveContainer width="100%" height={300}>
              <BarChart data={monthlyData} margin={{ top: 8, right: 8, left: 8, bottom: 8 }}>
                <CartesianGrid strokeDasharray="3 3" vertical={false} stroke="#E8ECEF" />
                <XAxis
                  dataKey="monthLabel"
                  tickLine={false}
                  axisLine={false}
                  tick={{ fontSize: 12, fill: '#8A929B' }}
                />
                <YAxis
                  tickLine={false}
                  axisLine={false}
                  width={85}
                  tick={{ fontSize: 11, fill: '#8A929B' }}
                  tickFormatter={(value: number) => `${(value / 1000).toLocaleString('es-ES')}k`}
                />
                <Tooltip
                  formatter={(value) => formatCurrency(Number(value))}
                  contentStyle={{
                    borderRadius: '12px',
                    border: '1px solid #E8ECEF',
                    fontSize: '12px',
                  }}
                />
                <Legend wrapperStyle={{ fontSize: '12px' }} />
                <Bar dataKey="revenue" name="Revenue" fill="#159D91" radius={[4, 4, 0, 0]} />
                <Bar dataKey="expenses" name="Expenses" fill="#E5A94D" radius={[4, 4, 0, 0]} />
                <Bar dataKey="netProfit" name="Net profit" fill="#E87965" radius={[4, 4, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          )}
        </Card>

        <Card padding="lg">
          <div className="mb-6">
            <h3 className="text-base font-semibold text-ink">Expenses by category</h3>
            <p className="mt-1 text-sm text-ink/45">Distribution of recorded expenses.</p>
          </div>

          {loading ? (
            <div className="flex h-[300px] items-center justify-center text-sm text-ink/45">
              Loading chart...
            </div>
          ) : !data?.expensesByCategory.length ? (
            <div className="flex h-[300px] items-center justify-center text-sm text-ink/45">
              No expenses recorded for this period.
            </div>
          ) : (
            <div className="grid items-center gap-5 md:grid-cols-2">
              <ResponsiveContainer width="100%" height={260}>
                <PieChart>
                  <Pie
                    data={data.expensesByCategory}
                    dataKey="amount"
                    nameKey="category"
                    cx="50%"
                    cy="50%"
                    innerRadius={62}
                    outerRadius={95}
                    paddingAngle={3}
                  >
                    {data.expensesByCategory.map((item, index) => (
                      <Cell
                        key={item.category}
                        fill={categoryColors[index % categoryColors.length]}
                      />
                    ))}
                  </Pie>
                  <Tooltip
                    formatter={(value) => formatCurrency(Number(value))}
                    contentStyle={{
                      borderRadius: '12px',
                      border: '1px solid #E8ECEF',
                      fontSize: '12px',
                    }}
                  />
                </PieChart>
              </ResponsiveContainer>

              <div className="space-y-4">
                {data.expensesByCategory.map((item, index) => (
                  <div key={item.category} className="flex items-center justify-between gap-3">
                    <div className="flex min-w-0 items-center gap-2">
                      <span
                        className="h-3 w-3 shrink-0 rounded-full"
                        style={{
                          backgroundColor: categoryColors[index % categoryColors.length],
                        }}
                      />
                      <span className="truncate text-sm text-ink/65">{item.category}</span>
                    </div>
                    <div className="shrink-0 text-right">
                      <p className="text-sm font-semibold text-ink">
                        {formatCurrency(item.amount)}
                      </p>
                      <p className="text-xs text-ink/40">
                        {item.percentage.toLocaleString('es-ES', {
                          maximumFractionDigits: 1,
                        })}
                        %
                      </p>
                    </div>
                  </div>
                ))}
              </div>
            </div>
          )}
        </Card>
      </section>
    </div>
  )
}

export default ReportsPage
