import { Wallet, Receipt, ShoppingBag, Users, ChartNoAxesCombined, Sparkles } from 'lucide-react'
import { Bar, BarChart, CartesianGrid, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts'
import Card from '../../../components/ui/Card'
import { useDashboard } from '../hooks/useDashboard'

const currencyFormatter = new Intl.NumberFormat('es-ES', {
  style: 'currency',
  currency: 'EUR',
  maximumFractionDigits: 2,
})

const formatCurrency = (value: number | undefined) =>
  value === undefined ? '—' : currencyFormatter.format(value)

const formatDate = (date: string) =>
  new Intl.DateTimeFormat('es-ES', {
    day: '2-digit',
    month: '2-digit',
  }).format(new Date(`${date}T00:00:00`))

function DashboardPage() {
  const { data, loading, error } = useDashboard()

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
      label: 'Customers',
      value: data?.summary.totalCustomers.toLocaleString('es-ES') ?? '—',
      description: 'Registered customers',
      icon: Users,
      accent: 'bg-ink/5 text-ink',
    },
  ]

  const period =
    data?.from && data?.to ? `${formatDate(data.from)} – ${formatDate(data.to)}` : 'Current period'

  return (
    <div className="mx-auto max-w-[1500px] space-y-8">
      {/* Welcome section */}
      <section className="relative overflow-hidden rounded-2xl bg-ink px-8 py-9 text-white">
        <div className="pointer-events-none absolute -right-12 -top-24 h-72 w-72 rounded-full border-[40px] border-teal/10" />
        <div className="pointer-events-none absolute -bottom-32 right-48 h-64 w-64 rounded-full bg-teal/10 blur-3xl" />

        <div className="relative max-w-2xl">
          <div className="mb-5 inline-flex items-center gap-2 rounded-full border border-white/15 bg-white/5 px-3 py-1.5 text-xs font-medium text-teal-300">
            <Sparkles size={14} />
            YOUR BUSINESS AT A GLANCE
          </div>

          <h2 className="text-3xl font-semibold tracking-tight sm:text-4xl">
            Make sense of your business.
          </h2>

          <p className="mt-3 max-w-lg text-sm leading-6 text-white/55">
            Your operations, finances and performance — all in one place. Here is your business
            overview.
          </p>
        </div>

        <div className="relative mt-8 flex items-center gap-2 text-sm font-medium text-white/70">
          <span className="h-2 w-2 rounded-full bg-teal" />
          {loading ? 'Loading your business data...' : 'Your workspace is ready'}
        </div>
      </section>

      {/* Error state */}
      {error && (
        <div
          role="alert"
          className="rounded-xl border border-coral/20 bg-coral/5 px-5 py-4 text-sm text-coral"
        >
          {error}
        </div>
      )}

      {/* KPI section */}
      <section>
        <div className="mb-5 flex items-end justify-between">
          <div>
            <p className="text-xs font-semibold uppercase tracking-[0.16em] text-teal">
              Performance
            </p>
            <h3 className="mt-1 text-xl font-semibold tracking-tight text-ink">
              Business overview
            </h3>
          </div>
          <span className="text-xs text-ink/45">{period}</span>
        </div>

        <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
          {metrics.map(({ label, value, description, icon: Icon, accent }) => (
            <Card key={label} className="relative overflow-hidden">
              <div className="flex items-start justify-between">
                <p className="text-sm font-medium text-ink/55">{label}</p>
                <div className={`rounded-xl p-2.5 ${accent}`}>
                  <Icon size={19} strokeWidth={1.8} />
                </div>
              </div>

              <p className="mt-5 text-3xl font-semibold tracking-tight text-ink">
                {loading ? '...' : value}
              </p>

              <p className="mt-2 text-xs text-ink/45">{description}</p>
            </Card>
          ))}
        </div>
      </section>

      {/* Activity section */}
      <section className="grid gap-5 xl:grid-cols-[1.7fr_1fr]">
        <Card padding="lg" className="min-h-[320px]">
          <div className="flex items-start justify-between">
            <div>
              <p className="text-xs font-semibold uppercase tracking-[0.16em] text-teal">
                Analytics
              </p>
              <h3 className="mt-1 text-lg font-semibold text-ink">Revenue & expenses</h3>
              <p className="mt-1 text-sm text-ink/45">
                Track your financial performance over time.
              </p>
            </div>

            <div className="rounded-xl bg-teal/10 p-2.5 text-teal">
              <ChartNoAxesCombined size={20} />
            </div>
          </div>

          <div className="mt-6 min-h-[220px]">
            {loading ? (
              <div className="flex h-[220px] items-center justify-center text-sm text-ink/45">
                Loading financial data...
              </div>
            ) : error ? (
              <div className="flex h-[220px] items-center justify-center text-sm text-ink/45">
                Financial data is temporarily unavailable.
              </div>
            ) : data?.dailyData.length ? (
              <ResponsiveContainer width="100%" height={220}>
                <BarChart data={data.dailyData} barGap={4}>
                  <CartesianGrid strokeDasharray="3 3" vertical={false} stroke="#172B3A15" />
                  <XAxis
                    dataKey="date"
                    tickFormatter={formatDate}
                    tick={{ fontSize: 11, fill: '#172B3A80' }}
                    axisLine={false}
                    tickLine={false}
                    minTickGap={24}
                  />
                  <YAxis
                    tickFormatter={(value) => `${value} €`}
                    tick={{ fontSize: 11, fill: '#172B3A80' }}
                    axisLine={false}
                    tickLine={false}
                    width={65}
                  />
                  <Tooltip
                    formatter={(value) => formatCurrency(Number(value ?? 0))}
                    labelFormatter={(label) => formatDate(String(label))}
                    contentStyle={{
                      borderRadius: '12px',
                      border: '1px solid #172B3A15',
                      fontSize: '12px',
                    }}
                  />
                  <Bar dataKey="revenue" name="Revenue" fill="#159D91" radius={[4, 4, 0, 0]} />
                  <Bar dataKey="expenses" name="Expenses" fill="#E5A94D" radius={[4, 4, 0, 0]} />
                </BarChart>
              </ResponsiveContainer>
            ) : (
              <div className="flex h-[220px] flex-col items-center justify-center text-center">
                <div className="mb-3 rounded-2xl bg-canvas p-4 text-ink/35">
                  <ChartNoAxesCombined size={28} strokeWidth={1.5} />
                </div>
                <p className="text-sm font-medium text-ink">No financial data yet</p>
                <p className="mt-1 max-w-xs text-xs leading-5 text-ink/45">
                  Your revenue and expenses will appear here as your business activity grows.
                </p>
              </div>
            )}
          </div>

          <div className="mt-3 flex flex-wrap items-center gap-5 text-xs text-ink/55">
            <span className="flex items-center gap-2">
              <span className="h-2.5 w-2.5 rounded-sm bg-teal" />
              Revenue
            </span>
            <span className="flex items-center gap-2">
              <span className="h-2.5 w-2.5 rounded-sm bg-amber" />
              Expenses
            </span>
          </div>
        </Card>

        <Card padding="lg" className="flex flex-col">
          <div>
            <p className="text-xs font-semibold uppercase tracking-[0.16em] text-teal">Activity</p>
            <h3 className="mt-1 text-lg font-semibold text-ink">Recent activity</h3>
            <p className="mt-1 text-sm text-ink/45">Keep an eye on what is happening.</p>
          </div>

          <div className="flex flex-1 flex-col items-center justify-center py-10 text-center">
            <div className="mb-3 rounded-2xl bg-canvas p-4 text-ink/35">
              <ShoppingBag size={26} strokeWidth={1.5} />
            </div>
            <p className="text-sm font-medium text-ink">Activity feed coming soon</p>
            <p className="mt-1 max-w-xs text-xs leading-5 text-ink/45">
              Recent sales and business updates will appear here once we connect the activity feed.
            </p>
          </div>
        </Card>
      </section>
    </div>
  )
}

export default DashboardPage
