import { Wallet, Receipt, ShoppingBag, Users, ChartNoAxesCombined, Sparkles } from 'lucide-react'
import Card from '../../../components/ui/Card'

const metrics = [
  {
    label: 'Total revenue',
    value: '—',
    description: 'Completed sales',
    icon: Wallet,
    accent: 'bg-teal/10 text-teal',
  },
  {
    label: 'Total expenses',
    value: '—',
    description: 'Recorded expenses',
    icon: Receipt,
    accent: 'bg-amber/15 text-ink',
  },
  {
    label: 'Net profit',
    value: '—',
    description: 'Revenue minus expenses',
    icon: ChartNoAxesCombined,
    accent: 'bg-coral/10 text-coral',
  },
  {
    label: 'Customers',
    value: '—',
    description: 'Registered customers',
    icon: Users,
    accent: 'bg-ink/5 text-ink',
  },
]

function DashboardPage() {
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
          Your workspace is ready
        </div>
      </section>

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
          <span className="text-xs text-ink/45">Current period</span>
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

              <p className="mt-5 text-3xl font-semibold tracking-tight text-ink">{value}</p>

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

          <div className="flex min-h-[190px] flex-col items-center justify-center text-center">
            <div className="mb-3 rounded-2xl bg-canvas p-4 text-ink/35">
              <ChartNoAxesCombined size={28} strokeWidth={1.5} />
            </div>
            <p className="text-sm font-medium text-ink">Your financial overview will appear here</p>
            <p className="mt-1 max-w-xs text-xs leading-5 text-ink/45">
              Once your business activity is connected, you will see your revenue and expenses
              visualised here.
            </p>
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
            <p className="text-sm font-medium text-ink">Nothing to show yet</p>
            <p className="mt-1 max-w-xs text-xs leading-5 text-ink/45">
              Your latest sales and business updates will appear here.
            </p>
          </div>
        </Card>
      </section>
    </div>
  )
}

export default DashboardPage
