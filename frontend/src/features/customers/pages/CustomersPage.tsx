import { useMemo, useState } from 'react'
import type { FormEvent } from 'react'
import { Mail, Phone, Plus, Search, Users, X, Pencil, Trash2 } from 'lucide-react'
import Card from '../../../components/ui/Card'
import Button from '../../../components/ui/Button'
import Input from '../../../components/ui/Input'
import { useCustomers } from '../hooks/useCustomers'
import type {
  CreateCustomerRequest,
  UpdateCustomerRequest,
  Customer,
} from '../types/customer.types'

const emptyForm: CreateCustomerRequest = {
  name: '',
  surname: '',
  email: '',
  phone: '',
  address: '',
  taxId: '',
  notes: '',
}

const formatDate = (date: string) =>
  new Intl.DateTimeFormat('es-ES', {
    day: '2-digit',
    month: 'short',
    year: 'numeric',
  }).format(new Date(date))

function CustomersPage() {
  const { customers, loading, error, addCustomer, editCustomer, removeCustomer } = useCustomers()

  const [search, setSearch] = useState('')
  const [showForm, setShowForm] = useState(false)
  const [formData, setFormData] = useState<CreateCustomerRequest>(emptyForm)
  const [editingCustomer, setEditingCustomer] = useState<Customer | null>(null)
  const [saving, setSaving] = useState(false)

  const filteredCustomers = useMemo(() => {
    const query = search.trim().toLowerCase()

    if (!query) return customers

    return customers.filter((customer) =>
      [customer.name, customer.surname, customer.email, customer.phone]
        .filter(Boolean)
        .some((value) => value!.toLowerCase().includes(query)),
    )
  }, [customers, search])

  const resetForm = () => {
    setFormData(emptyForm)
    setEditingCustomer(null)
    setShowForm(false)
  }

  const handleEdit = (customer: Customer) => {
    setEditingCustomer(customer)
    setFormData({
      name: customer.name,
      surname: customer.surname ?? '',
      email: customer.email ?? '',
      phone: customer.phone ?? '',
      address: customer.address ?? '',
      taxId: customer.taxId ?? '',
      notes: customer.notes ?? '',
    })
    setShowForm(true)
  }

  const handleSubmit = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault()

    setSaving(true)

    const customerData = {
      name: formData.name.trim(),
      surname: formData.surname?.trim() || null,
      email: formData.email?.trim() || null,
      phone: formData.phone?.trim() || null,
      address: formData.address?.trim() || null,
      taxId: formData.taxId?.trim() || null,
      notes: formData.notes?.trim() || null,
    }

    let success: boolean

    if (editingCustomer) {
      success = await editCustomer(editingCustomer.id, customerData as UpdateCustomerRequest)
    } else {
      success = await addCustomer(customerData)
    }

    setSaving(false)

    if (success) {
      resetForm()
    }
  }

  const handleDelete = async (customer: Customer) => {
    const customerName = [customer.name, customer.surname].filter(Boolean).join(' ')

    const confirmed = window.confirm(
      `Are you sure you want to delete ${customerName}? This action cannot be undone.`,
    )

    if (!confirmed) return

    await removeCustomer(customer.id)

    if (editingCustomer?.id === customer.id) {
      resetForm()
    }
  }

  return (
    <div className="mx-auto max-w-[1500px] space-y-8">
      {/* Page header */}
      <section className="flex flex-col gap-4 sm:flex-row sm:items-end sm:justify-between">
        <div>
          <p className="text-xs font-semibold uppercase tracking-[0.16em] text-teal">
            Relationship management
          </p>
          <h2 className="mt-1 text-2xl font-semibold tracking-tight text-ink sm:text-3xl">
            Customers
          </h2>
          <p className="mt-2 text-sm text-ink/50">
            Manage your customer information and keep everything organized.
          </p>
        </div>

        <Button
          onClick={() => {
            if (showForm) {
              resetForm()
            } else {
              setEditingCustomer(null)
              setFormData(emptyForm)
              setShowForm(true)
            }
          }}
        >
          {showForm ? <X size={17} /> : <Plus size={17} />}
          {showForm ? 'Close form' : 'New customer'}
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

      {/* Customer form */}
      {showForm && (
        <Card padding="lg">
          <div className="mb-6">
            <h3 className="text-lg font-semibold text-ink">
              {editingCustomer ? 'Edit customer' : 'New customer'}
            </h3>
            <p className="mt-1 text-sm text-ink/50">
              {editingCustomer
                ? 'Update the contact information for this customer.'
                : 'Add the contact information for your new customer.'}
            </p>
          </div>

          <form onSubmit={handleSubmit} className="space-y-5">
            <div className="grid gap-5 sm:grid-cols-2">
              <Input
                label="First name *"
                name="name"
                placeholder="e.g. Laura"
                value={formData.name}
                onChange={(event) => setFormData({ ...formData, name: event.target.value })}
                maxLength={120}
                required
              />

              <Input
                label="Surname"
                name="surname"
                placeholder="e.g. García"
                value={formData.surname ?? ''}
                onChange={(event) => setFormData({ ...formData, surname: event.target.value })}
                maxLength={120}
              />

              <Input
                label="Email"
                name="email"
                type="email"
                placeholder="customer@example.com"
                value={formData.email ?? ''}
                onChange={(event) => setFormData({ ...formData, email: event.target.value })}
                maxLength={255}
              />

              <Input
                label="Phone"
                name="phone"
                type="tel"
                placeholder="+34 600 000 000"
                value={formData.phone ?? ''}
                onChange={(event) => setFormData({ ...formData, phone: event.target.value })}
                maxLength={30}
              />

              <Input
                label="Tax ID"
                name="taxId"
                placeholder="NIF / CIF"
                value={formData.taxId ?? ''}
                onChange={(event) => setFormData({ ...formData, taxId: event.target.value })}
                maxLength={30}
              />

              <Input
                label="Address"
                name="address"
                placeholder="Street, city..."
                value={formData.address ?? ''}
                onChange={(event) => setFormData({ ...formData, address: event.target.value })}
                maxLength={255}
              />
            </div>

            <div className="flex flex-col gap-1.5">
              <label htmlFor="customer-notes" className="text-sm font-medium text-ink">
                Notes
              </label>
              <textarea
                id="customer-notes"
                name="notes"
                rows={3}
                placeholder="Additional information about this customer..."
                value={formData.notes ?? ''}
                onChange={(event) => setFormData({ ...formData, notes: event.target.value })}
                className="w-full resize-y rounded-lg border border-ink/15 bg-white px-3 py-2.5 text-sm text-ink placeholder:text-ink/40 transition-colors focus:border-teal focus:outline-none focus:ring-2 focus:ring-teal/15"
              />
            </div>

            <div className="flex flex-wrap justify-end gap-3 border-t border-ink/10 pt-5">
              <Button variant="secondary" onClick={resetForm}>
                Cancel
              </Button>

              <Button type="submit" disabled={saving}>
                {saving ? 'Saving...' : editingCustomer ? 'Update customer' : 'Save customer'}
              </Button>
            </div>
          </form>
        </Card>
      )}

      {/* Customer list */}
      <Card padding="lg">
        <div className="mb-6 flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
          <div>
            <h3 className="text-lg font-semibold text-ink">All customers</h3>
            <p className="mt-1 text-sm text-ink/45">
              {customers.length} registered {customers.length === 1 ? 'customer' : 'customers'}
            </p>
          </div>

          <div className="w-full sm:max-w-xs">
            <Input
              name="customer-search"
              placeholder="Search customers..."
              value={search}
              onChange={(event) => setSearch(event.target.value)}
              aria-label="Search customers"
            />
          </div>
        </div>

        {loading ? (
          <div className="flex min-h-48 items-center justify-center text-sm text-ink/45">
            Loading customers...
          </div>
        ) : filteredCustomers.length > 0 ? (
          <div className="overflow-x-auto">
            <table className="w-full min-w-[750px] text-left">
              <thead>
                <tr className="border-b border-ink/10 text-xs uppercase tracking-wider text-ink/40">
                  <th className="px-4 py-3 font-semibold">Customer</th>
                  <th className="px-4 py-3 font-semibold">Contact</th>
                  <th className="px-4 py-3 font-semibold">Phone</th>
                  <th className="px-4 py-3 font-semibold">Created</th>
                  <th className="px-4 py-3 text-right font-semibold">Actions</th>
                </tr>
              </thead>

              <tbody className="divide-y divide-ink/5">
                {filteredCustomers.map((customer) => (
                  <tr key={customer.id} className="transition-colors hover:bg-canvas/70">
                    <td className="px-4 py-4">
                      <div className="flex items-center gap-3">
                        <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-xl bg-teal/10 text-teal">
                          <Users size={18} />
                        </div>
                        <div>
                          <p className="text-sm font-semibold text-ink">
                            {[customer.name, customer.surname].filter(Boolean).join(' ')}
                          </p>
                          <p className="mt-0.5 text-xs text-ink/40">
                            {customer.taxId || 'No tax ID'}
                          </p>
                        </div>
                      </div>
                    </td>

                    <td className="px-4 py-4">
                      {customer.email ? (
                        <span className="flex items-center gap-2 text-sm text-ink/65">
                          <Mail size={14} className="shrink-0 text-ink/35" />
                          {customer.email}
                        </span>
                      ) : (
                        <span className="text-sm text-ink/35">No email</span>
                      )}
                    </td>

                    <td className="px-4 py-4">
                      {customer.phone ? (
                        <span className="flex items-center gap-2 text-sm text-ink/65">
                          <Phone size={14} className="shrink-0 text-ink/35" />
                          {customer.phone}
                        </span>
                      ) : (
                        <span className="text-sm text-ink/35">No phone</span>
                      )}
                    </td>

                    <td className="px-4 py-4 text-sm text-ink/50">
                      {formatDate(customer.createdAt)}
                    </td>

                    <td className="px-4 py-4">
                      <div className="flex items-center justify-end gap-2">
                        <button
                          type="button"
                          onClick={() => handleEdit(customer)}
                          aria-label={`Edit ${customer.name}`}
                          title="Edit customer"
                          className="rounded-lg p-2 text-ink/45 transition-colors hover:bg-teal/10 hover:text-teal"
                        >
                          <Pencil size={16} />
                        </button>

                        <button
                          type="button"
                          onClick={() => handleDelete(customer)}
                          aria-label={`Delete ${customer.name}`}
                          title="Delete customer"
                          className="rounded-lg p-2 text-ink/45 transition-colors hover:bg-coral/10 hover:text-coral"
                        >
                          <Trash2 size={16} />
                        </button>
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
              {search ? <Search size={28} /> : <Users size={28} />}
            </div>

            <h4 className="text-sm font-semibold text-ink">
              {search ? 'No customers found' : 'No customers yet'}
            </h4>

            <p className="mt-2 max-w-sm text-sm leading-6 text-ink/45">
              {search
                ? 'Try another search term.'
                : 'Start building your customer database by adding your first customer.'}
            </p>

            {!search && (
              <Button className="mt-5" size="sm" onClick={() => setShowForm(true)}>
                <Plus size={16} />
                Add first customer
              </Button>
            )}
          </div>
        )}
      </Card>
    </div>
  )
}

export default CustomersPage
