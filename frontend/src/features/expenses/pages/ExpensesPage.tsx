import { useMemo, useState } from 'react'
import type { FormEvent } from 'react'
import {
  CalendarDays,
  CircleDollarSign,
  Plus,
  Search,
  Receipt,
  Tag,
  X,
  Pencil,
  Trash2,
} from 'lucide-react'
import Card from '../../../components/ui/Card'
import Button from '../../../components/ui/Button'
import Input from '../../../components/ui/Input'
import { useExpenses } from '../hooks/useExpenses'
import type { CreateExpenseRequest } from '../types/expense.types'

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

const emptyForm: CreateExpenseRequest = {
  categoryId: 0,
  description: '',
  amount: 0,
  expenseDate: getToday(),
}

function ExpensesPage() {
  const { expenses, categories, loading, error, addExpense, editExpense, removeExpense } =
    useExpenses()

  const [search, setSearch] = useState('')
  const [showForm, setShowForm] = useState(false)
  const [saving, setSaving] = useState(false)
  const [selectedExpenseId, setSelectedExpenseId] = useState<number | null>(null)
  const [editingExpenseId, setEditingExpenseId] = useState<number | null>(null)

  const [formData, setFormData] = useState<CreateExpenseRequest>(emptyForm)

  const selectedExpense = expenses.find((expense) => expense.id === selectedExpenseId)

  const filteredExpenses = useMemo(() => {
    const query = search.trim().toLowerCase()

    if (!query) return expenses

    return expenses.filter((expense) =>
      [
        expense.description,
        expense.categoryName,
        expense.categoryCode,
        String(expense.amount),
        formatDate(expense.expenseDate),
      ].some((value) => value.toLowerCase().includes(query)),
    )
  }, [expenses, search])

  const totalExpenses = expenses.reduce((total, expense) => total + expense.amount, 0)

  const resetForm = () => {
    setFormData({
      ...emptyForm,
      expenseDate: getToday(),
    })
    setEditingExpenseId(null)
    setShowForm(false)
  }

  const handleEdit = () => {
    if (!selectedExpense) return

    setFormData({
      categoryId: selectedExpense.categoryId,
      description: selectedExpense.description,
      amount: selectedExpense.amount,
      expenseDate: selectedExpense.expenseDate,
    })

    setEditingExpenseId(selectedExpense.id)
    setShowForm(true)
    setSelectedExpenseId(null)
  }

  const handleDelete = async () => {
    if (!selectedExpense) return

    const confirmed = window.confirm(
      `¿Seguro que quieres eliminar el gasto "${selectedExpense.description}"?`,
    )

    if (!confirmed) return

    setSaving(true)
    const success = await removeExpense(selectedExpense.id)
    setSaving(false)

    if (success) {
      setSelectedExpenseId(null)
    }
  }

  const handleSubmit = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault()

    if (
      !formData.categoryId ||
      !formData.description.trim() ||
      formData.amount <= 0 ||
      !formData.expenseDate
    ) {
      return
    }

    setSaving(true)

    const request: CreateExpenseRequest = {
      categoryId: Number(formData.categoryId),
      description: formData.description.trim(),
      amount: Number(formData.amount),
      expenseDate: formData.expenseDate,
    }

    const success =
      editingExpenseId !== null
        ? await editExpense(editingExpenseId, request)
        : await addExpense(request)

    setSaving(false)

    if (success) {
      resetForm()
    }
  }

  return (
    <div className="mx-auto max-w-[1500px] space-y-8">
      {/* Page header */}
      <section className="flex flex-col gap-4 sm:flex-row sm:items-end sm:justify-between">
        <div>
          <p className="text-xs font-semibold uppercase tracking-[0.16em] text-coral">
            Expense management
          </p>
          <h2 className="mt-1 text-2xl font-semibold tracking-tight text-ink sm:text-3xl">
            Expenses
          </h2>
          <p className="mt-2 text-sm text-ink/50">
            Track your business expenses and manage spending.
          </p>
        </div>

        <Button
          onClick={() => {
            if (showForm) {
              resetForm()
            } else {
              setFormData({ ...emptyForm, expenseDate: getToday() })
              setEditingExpenseId(null)
              setShowForm(true)
            }
          }}
        >
          {showForm ? <X size={17} /> : <Plus size={17} />}
          {showForm ? 'Close form' : 'New expense'}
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
            <div className="rounded-xl bg-coral/10 p-3 text-coral">
              <CircleDollarSign size={21} />
            </div>
            <div>
              <p className="text-sm text-ink/50">Total expenses</p>
              <p className="mt-1 text-2xl font-semibold text-ink">
                {formatCurrency(totalExpenses)}
              </p>
            </div>
          </div>
        </Card>

        <Card padding="lg">
          <div className="flex items-center gap-3">
            <div className="rounded-xl bg-coral/10 p-3 text-coral">
              <Receipt size={21} />
            </div>
            <div>
              <p className="text-sm text-ink/50">Registered expenses</p>
              <p className="mt-1 text-2xl font-semibold text-ink">{expenses.length}</p>
            </div>
          </div>
        </Card>
      </div>

      {/* Create / edit expense form */}
      {showForm && (
        <Card padding="lg">
          <div className="mb-6">
            <h3 className="text-lg font-semibold text-ink">
              {editingExpenseId !== null ? 'Edit expense' : 'New expense'}
            </h3>
            <p className="mt-1 text-sm text-ink/50">
              {editingExpenseId !== null
                ? 'Update the expense information.'
                : 'Register a new expense for your business.'}
            </p>
          </div>

          <form onSubmit={handleSubmit} className="space-y-5">
            <div className="grid gap-5 sm:grid-cols-2">
              <div className="flex flex-col gap-1.5">
                <label htmlFor="expense-category" className="text-sm font-medium text-ink">
                  Category *
                </label>

                <select
                  id="expense-category"
                  value={formData.categoryId || ''}
                  disabled={categories.length === 0}
                  onChange={(event) =>
                    setFormData({
                      ...formData,
                      categoryId: Number(event.target.value),
                    })
                  }
                  required
                  className="w-full rounded-lg border border-ink/15 bg-white px-3 py-2.5 text-sm text-ink focus:border-teal focus:outline-none focus:ring-2 focus:ring-teal/15"
                >
                  <option value="" disabled>
                    Select a category
                  </option>

                  {categories.map((category) => (
                    <option key={category.id} value={category.id}>
                      {category.name}
                    </option>
                  ))}
                </select>
              </div>

              <Input
                label="Description *"
                name="description"
                type="text"
                maxLength={255}
                placeholder="e.g. Office rent"
                value={formData.description}
                onChange={(event) =>
                  setFormData({
                    ...formData,
                    description: event.target.value,
                  })
                }
                required
              />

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
                label="Expense date *"
                name="expenseDate"
                type="date"
                value={formData.expenseDate}
                onChange={(event) =>
                  setFormData({
                    ...formData,
                    expenseDate: event.target.value,
                  })
                }
                required
              />
            </div>

            <div className="flex flex-wrap justify-end gap-3 border-t border-ink/10 pt-5">
              <Button variant="secondary" onClick={resetForm}>
                Cancel
              </Button>

              <Button
                type="submit"
                disabled={
                  saving ||
                  !formData.categoryId ||
                  !formData.description.trim() ||
                  formData.amount <= 0 ||
                  !formData.expenseDate
                }
              >
                {saving ? 'Saving...' : editingExpenseId !== null ? 'Save changes' : 'Save expense'}
              </Button>
            </div>
          </form>
        </Card>
      )}

      {/* Expenses list */}
      <Card padding="lg">
        <div className="mb-6 flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
          <div>
            <h3 className="text-lg font-semibold text-ink">All expenses</h3>
            <p className="mt-1 text-sm text-ink/45">
              {expenses.length} registered {expenses.length === 1 ? 'expense' : 'expenses'}
            </p>
          </div>

          <div className="w-full sm:max-w-xs">
            <Input
              name="expense-search"
              placeholder="Search expenses..."
              value={search}
              onChange={(event) => setSearch(event.target.value)}
              aria-label="Search expenses"
            />
          </div>
        </div>

        {loading ? (
          <div className="flex min-h-48 items-center justify-center text-sm text-ink/45">
            Loading expenses...
          </div>
        ) : filteredExpenses.length > 0 ? (
          <div className="overflow-x-auto">
            <table className="w-full min-w-[700px] text-left">
              <thead>
                <tr className="border-b border-ink/10 text-xs uppercase tracking-wider text-ink/40">
                  <th className="px-4 py-3 font-semibold">Expense</th>
                  <th className="px-4 py-3 font-semibold">Category</th>
                  <th className="px-4 py-3 font-semibold">Date</th>
                  <th className="px-4 py-3 font-semibold">Amount</th>
                  <th className="px-4 py-3 font-semibold">Actions</th>
                </tr>
              </thead>

              <tbody className="divide-y divide-ink/5">
                {filteredExpenses.map((expense) => (
                  <tr key={expense.id} className="transition-colors hover:bg-canvas/70">
                    <td className="px-4 py-4">
                      <div className="flex items-center gap-3">
                        <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-xl bg-coral/10 text-coral">
                          <Receipt size={18} />
                        </div>
                        <div>
                          <p className="text-sm font-semibold text-ink">{expense.description}</p>
                          <p className="mt-0.5 text-xs text-ink/45">Expense #{expense.id}</p>
                        </div>
                      </div>
                    </td>

                    <td className="px-4 py-4">
                      <span className="inline-flex items-center gap-1.5 rounded-full bg-canvas px-2.5 py-1 text-xs font-medium text-ink/65">
                        <Tag size={12} />
                        {expense.categoryName}
                      </span>
                    </td>

                    <td className="px-4 py-4 text-sm text-ink/60">
                      <span className="flex items-center gap-2">
                        <CalendarDays size={14} className="text-ink/35" />
                        {formatDate(expense.expenseDate)}
                      </span>
                    </td>

                    <td className="px-4 py-4 text-sm font-semibold text-coral">
                      {formatCurrency(expense.amount)}
                    </td>

                    <td className="px-4 py-4">
                      <button
                        type="button"
                        onClick={() => setSelectedExpenseId(expense.id)}
                        className="text-sm font-medium text-teal hover:underline"
                      >
                        Details
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        ) : (
          <div className="flex min-h-64 flex-col items-center justify-center px-6 text-center">
            <div className="mb-4 rounded-2xl bg-canvas p-4 text-ink/35">
              {search ? <Search size={28} /> : <Receipt size={28} />}
            </div>

            <h4 className="text-sm font-semibold text-ink">
              {search ? 'No expenses found' : 'No expenses yet'}
            </h4>

            <p className="mt-2 max-w-sm text-sm leading-6 text-ink/45">
              {search
                ? 'Try another search term.'
                : 'Start tracking your business spending by registering your first expense.'}
            </p>

            {!search && (
              <Button className="mt-5" size="sm" onClick={() => setShowForm(true)}>
                <Plus size={16} />
                Add first expense
              </Button>
            )}
          </div>
        )}
      </Card>

      {/* Expense details */}
      {selectedExpense && (
        <Card padding="lg">
          <div className="mb-5 flex items-center justify-between">
            <div>
              <p className="text-xs font-semibold uppercase tracking-wider text-coral">
                Expense details
              </p>
              <h3 className="mt-1 text-lg font-semibold text-ink">Expense #{selectedExpense.id}</h3>
            </div>

            <button
              type="button"
              onClick={() => setSelectedExpenseId(null)}
              aria-label="Close expense details"
              className="rounded-lg p-2 text-ink/45 transition-colors hover:bg-canvas hover:text-ink"
            >
              <X size={18} />
            </button>
          </div>

          <div className="grid gap-5 sm:grid-cols-2 lg:grid-cols-4">
            <div>
              <p className="text-xs text-ink/45">Description</p>
              <p className="mt-1 text-sm font-medium text-ink">{selectedExpense.description}</p>
            </div>

            <div>
              <p className="text-xs text-ink/45">Category</p>
              <p className="mt-1 text-sm font-medium text-ink">{selectedExpense.categoryName}</p>
            </div>

            <div>
              <p className="text-xs text-ink/45">Expense date</p>
              <p className="mt-1 text-sm font-medium text-ink">
                {formatDate(selectedExpense.expenseDate)}
              </p>
            </div>

            <div>
              <p className="text-xs text-ink/45">Amount</p>
              <p className="mt-1 text-sm font-semibold text-coral">
                {formatCurrency(selectedExpense.amount)}
              </p>
            </div>
          </div>

          <div className="mt-6 flex flex-wrap justify-end gap-3 border-t border-ink/10 pt-5">
            <Button variant="secondary" disabled={saving} onClick={handleEdit}>
              <Pencil size={16} />
              Edit
            </Button>

            <Button variant="secondary" disabled={saving} onClick={handleDelete}>
              <Trash2 size={16} />
              {saving ? 'Deleting...' : 'Delete'}
            </Button>
          </div>
        </Card>
      )}
    </div>
  )
}

export default ExpensesPage
