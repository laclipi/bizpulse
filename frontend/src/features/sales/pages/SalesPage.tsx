import { useMemo, useState } from 'react'
import type { FormEvent } from 'react'
import {
  CalendarDays,
  CheckCircle2,
  CircleDollarSign,
  Plus,
  Search,
  ShoppingCart,
  X,
  XCircle,
} from 'lucide-react'
import Card from '../../../components/ui/Card'
import Button from '../../../components/ui/Button'
import Input from '../../../components/ui/Input'
import { useSales } from '../hooks/useSales'
import { useCustomers } from '../../customers/hooks/useCustomers'
import type { CreateSaleRequest, Sale } from '../types/sale.types'

const getToday = () => {
  const today = new Date()
  const offset = today.getTimezoneOffset()

  return new Date(today.getTime() - offset * 60_000).toISOString().slice(0, 10)
}

const formatDate = (date: string) =>
  new Intl.DateTimeFormat('es-ES', {
    day: '2-digit',
    month: 'short',
    year: 'numeric',
  }).format(new Date(`${date}T00:00:00`))

const formatCurrency = (amount: number) =>
  new Intl.NumberFormat('es-ES', {
    style: 'currency',
    currency: 'EUR',
  }).format(amount)

function SalesPage() {
  const { sales, loading, error, addSale, cancelExistingSale } = useSales()
  const { customers, loading: customersLoading } = useCustomers()

  const [search, setSearch] = useState('')
  const [showForm, setShowForm] = useState(false)
  const [saving, setSaving] = useState(false)
  const [cancellingId, setCancellingId] = useState<number | null>(null)
  const [selectedSaleId, setSelectedSaleId] = useState<number | null>(null)

  const [formData, setFormData] = useState<CreateSaleRequest>({
    customerId: null,
    amount: 0,
    saleDate: getToday(),
  })

  const selectedSale = sales.find((sale) => sale.id === selectedSaleId)

  const filteredSales = useMemo(() => {
    const query = search.trim().toLowerCase()

    if (!query) return sales

    return sales.filter((sale) =>
      [
        sale.customerName ?? 'venta sin cliente',
        sale.status,
        String(sale.amount),
        formatDate(sale.saleDate),
      ].some((value) => value.toLowerCase().includes(query)),
    )
  }, [sales, search])

  const completedSales = sales.filter((sale) => sale.status === 'COMPLETED')
  const totalRevenue = completedSales.reduce((total, sale) => total + sale.amount, 0)

  const handleSubmit = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault()
    setSaving(true)

    const success = await addSale({
      customerId: formData.customerId || null,
      amount: Number(formData.amount),
      saleDate: formData.saleDate,
    })

    setSaving(false)

    if (success) {
      setFormData({
        customerId: null,
        amount: 0,
        saleDate: getToday(),
      })
      setShowForm(false)
    }
  }

  const handleCancel = async (sale: Sale) => {
    if (sale.status !== 'COMPLETED') return

    const confirmed = window.confirm(`¿Quieres cancelar la venta #${sale.id}?`)

    if (!confirmed) return

    setCancellingId(sale.id)
    await cancelExistingSale(sale.id)
    setCancellingId(null)
  }

  return (
    <div className="mx-auto max-w-[1500px] space-y-8">
      {/* Page header */}
      <section className="flex flex-col gap-4 sm:flex-row sm:items-end sm:justify-between">
        <div>
          <p className="text-xs font-semibold uppercase tracking-[0.16em] text-teal">
            Revenue management
          </p>
          <h2 className="mt-1 text-2xl font-semibold tracking-tight text-ink sm:text-3xl">Sales</h2>
          <p className="mt-2 text-sm text-ink/50">
            Track your business sales and manage transactions.
          </p>
        </div>

        <Button onClick={() => setShowForm((current) => !current)}>
          {showForm ? <X size={17} /> : <Plus size={17} />}
          {showForm ? 'Close form' : 'New sale'}
        </Button>
      </section>

      {/* Error feedback */}
      {error && (
        <div
          role="alert"
          className="rounded-xl border border-coral/20 bg-coral/5 px-5 py-4 text-sm text-coral"
        >
          {error}
        </div>
      )}

      {/* Summary */}
      <div className="grid gap-4 sm:grid-cols-2">
        <Card padding="lg">
          <div className="flex items-center gap-3">
            <div className="rounded-xl bg-teal/10 p-3 text-teal">
              <CircleDollarSign size={21} />
            </div>
            <div>
              <p className="text-sm text-ink/50">Completed revenue</p>
              <p className="mt-1 text-2xl font-semibold text-ink">{formatCurrency(totalRevenue)}</p>
            </div>
          </div>
        </Card>

        <Card padding="lg">
          <div className="flex items-center gap-3">
            <div className="rounded-xl bg-teal/10 p-3 text-teal">
              <ShoppingCart size={21} />
            </div>
            <div>
              <p className="text-sm text-ink/50">Total sales</p>
              <p className="mt-1 text-2xl font-semibold text-ink">{sales.length}</p>
            </div>
          </div>
        </Card>
      </div>

      {/* New sale form */}
      {showForm && (
        <Card padding="lg">
          <div className="mb-6">
            <h3 className="text-lg font-semibold text-ink">New sale</h3>
            <p className="mt-1 text-sm text-ink/50">Register a sale for your business.</p>
          </div>

          <form onSubmit={handleSubmit} className="space-y-5">
            <div className="grid gap-5 sm:grid-cols-2">
              <div className="flex flex-col gap-1.5">
                <label htmlFor="sale-customer" className="text-sm font-medium text-ink">
                  Customer
                </label>
                <select
                  id="sale-customer"
                  value={formData.customerId ?? ''}
                  disabled={customersLoading}
                  onChange={(event) =>
                    setFormData({
                      ...formData,
                      customerId: event.target.value ? Number(event.target.value) : null,
                    })
                  }
                  className="w-full rounded-lg border border-ink/15 bg-white px-3 py-2.5 text-sm text-ink focus:border-teal focus:outline-none focus:ring-2 focus:ring-teal/15"
                >
                  <option value="">No customer associated</option>
                  {customers.map((customer) => (
                    <option key={customer.id} value={customer.id}>
                      {[customer.name, customer.surname].filter(Boolean).join(' ')}
                    </option>
                  ))}
                </select>
              </div>

              <Input
                label="Amount (€) *"
                name="amount"
                type="number"
                min="0.01"
                step="0.01"
                placeholder="0.00"
                value={String(formData.amount || '')}
                onChange={(event) =>
                  setFormData({
                    ...formData,
                    amount: Number(event.target.value),
                  })
                }
                required
              />

              <Input
                label="Sale date *"
                name="saleDate"
                type="date"
                value={formData.saleDate}
                onChange={(event) => setFormData({ ...formData, saleDate: event.target.value })}
                required
              />
            </div>

            <div className="flex flex-wrap justify-end gap-3 border-t border-ink/10 pt-5">
              <Button variant="secondary" onClick={() => setShowForm(false)}>
                Cancel
              </Button>

              <Button type="submit" disabled={saving || formData.amount <= 0}>
                {saving ? 'Saving...' : 'Save sale'}
              </Button>
            </div>
          </form>
        </Card>
      )}

      {/* Sales list */}
      <Card padding="lg">
        <div className="mb-6 flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
          <div>
            <h3 className="text-lg font-semibold text-ink">All sales</h3>
            <p className="mt-1 text-sm text-ink/45">
              {sales.length} registered {sales.length === 1 ? 'sale' : 'sales'}
            </p>
          </div>

          <div className="w-full sm:max-w-xs">
            <Input
              name="sale-search"
              placeholder="Search sales..."
              value={search}
              onChange={(event) => setSearch(event.target.value)}
              aria-label="Search sales"
            />
          </div>
        </div>

        {loading ? (
          <div className="flex min-h-48 items-center justify-center text-sm text-ink/45">
            Loading sales...
          </div>
        ) : filteredSales.length > 0 ? (
          <div className="overflow-x-auto">
            <table className="w-full min-w-[700px] text-left">
              <thead>
                <tr className="border-b border-ink/10 text-xs uppercase tracking-wider text-ink/40">
                  <th className="px-4 py-3 font-semibold">Sale</th>
                  <th className="px-4 py-3 font-semibold">Date</th>
                  <th className="px-4 py-3 font-semibold">Amount</th>
                  <th className="px-4 py-3 font-semibold">Status</th>
                  <th className="px-4 py-3 font-semibold">Actions</th>
                </tr>
              </thead>

              <tbody className="divide-y divide-ink/5">
                {filteredSales.map((sale) => (
                  <tr key={sale.id} className="transition-colors hover:bg-canvas/70">
                    <td className="px-4 py-4">
                      <div className="flex items-center gap-3">
                        <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-xl bg-teal/10 text-teal">
                          <ShoppingCart size={18} />
                        </div>
                        <div>
                          <p className="text-sm font-semibold text-ink">Sale #{sale.id}</p>
                          <p className="mt-0.5 text-xs text-ink/45">
                            {sale.customerName || 'No customer'}
                          </p>
                        </div>
                      </div>
                    </td>

                    <td className="px-4 py-4 text-sm text-ink/60">
                      <span className="flex items-center gap-2">
                        <CalendarDays size={14} className="text-ink/35" />
                        {formatDate(sale.saleDate)}
                      </span>
                    </td>

                    <td className="px-4 py-4 text-sm font-semibold text-ink">
                      {formatCurrency(sale.amount)}
                    </td>

                    <td className="px-4 py-4">
                      {sale.status === 'COMPLETED' ? (
                        <span className="inline-flex items-center gap-1.5 rounded-full bg-teal/10 px-2.5 py-1 text-xs font-medium text-teal">
                          <CheckCircle2 size={13} />
                          Completed
                        </span>
                      ) : (
                        <span className="inline-flex items-center gap-1.5 rounded-full bg-coral/10 px-2.5 py-1 text-xs font-medium text-coral">
                          <XCircle size={13} />
                          Cancelled
                        </span>
                      )}
                    </td>

                    <td className="px-4 py-4">
                      <div className="flex items-center gap-3">
                        <button
                          type="button"
                          onClick={() => setSelectedSaleId(sale.id)}
                          className="text-sm font-medium text-teal hover:underline"
                        >
                          Details
                        </button>

                        {sale.status === 'COMPLETED' && (
                          <button
                            type="button"
                            disabled={cancellingId === sale.id}
                            onClick={() => void handleCancel(sale)}
                            className="text-sm font-medium text-coral hover:underline disabled:opacity-50"
                          >
                            {cancellingId === sale.id ? 'Cancelling...' : 'Cancel'}
                          </button>
                        )}
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        ) : (
          <div className="flex min-h-64 flex-col items-center justify-center px-6 text-center">
            <div className="mb-4 rounded-2xl bg-canvas p-4 text-ink/35">
              {search ? <Search size={28} /> : <ShoppingCart size={28} />}
            </div>

            <h4 className="text-sm font-semibold text-ink">
              {search ? 'No sales found' : 'No sales yet'}
            </h4>

            <p className="mt-2 max-w-sm text-sm leading-6 text-ink/45">
              {search
                ? 'Try another search term.'
                : 'Start tracking your business revenue by registering your first sale.'}
            </p>

            {!search && (
              <Button className="mt-5" size="sm" onClick={() => setShowForm(true)}>
                <Plus size={16} />
                Add first sale
              </Button>
            )}
          </div>
        )}
      </Card>

      {/* Sale details */}
      {selectedSale && (
        <Card padding="lg">
          <div className="mb-5 flex items-center justify-between">
            <div>
              <p className="text-xs font-semibold uppercase tracking-wider text-teal">
                Sale details
              </p>
              <h3 className="mt-1 text-lg font-semibold text-ink">Sale #{selectedSale.id}</h3>
            </div>

            <button
              type="button"
              onClick={() => setSelectedSaleId(null)}
              aria-label="Close sale details"
              className="rounded-lg p-2 text-ink/45 transition-colors hover:bg-canvas hover:text-ink"
            >
              <X size={18} />
            </button>
          </div>

          <div className="grid gap-5 sm:grid-cols-3">
            <div>
              <p className="text-xs text-ink/45">Customer</p>
              <p className="mt-1 text-sm font-medium text-ink">
                {selectedSale.customerName || 'No customer associated'}
              </p>
            </div>

            <div>
              <p className="text-xs text-ink/45">Sale date</p>
              <p className="mt-1 text-sm font-medium text-ink">
                {formatDate(selectedSale.saleDate)}
              </p>
            </div>

            <div>
              <p className="text-xs text-ink/45">Amount</p>
              <p className="mt-1 text-sm font-semibold text-ink">
                {formatCurrency(selectedSale.amount)}
              </p>
            </div>
          </div>
        </Card>
      )}
    </div>
  )
}

export default SalesPage
