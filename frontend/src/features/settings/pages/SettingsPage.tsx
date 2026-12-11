import { useEffect, useState, type FormEvent } from 'react'
import { Building2, Puzzle, Check, X } from 'lucide-react'
import { useAuth } from '../../auth/context/AuthContext'
import { useSettings } from '../hooks/useSettings'
import Card from '../../../components/ui/Card'
import Button from '../../../components/ui/Button'
import Input from '../../../components/ui/Input'

function SettingsPage() {
  const { businesses, activeBusinessId } = useAuth()
  const { business, modules, loading, error, saving, saveBusiness, toggleModule } = useSettings()

  const [businessName, setBusinessName] = useState('')
  const [updatingModule, setUpdatingModule] = useState<string | null>(null)
  const [successMessage, setSuccessMessage] = useState('')

  const membership = businesses.find((item) => item.businessId === activeBusinessId)

  const isOwner = membership?.role === 'OWNER'

  useEffect(() => {
    if (business) {
      setBusinessName(business.businessName)
    }
  }, [business])

  const handleSaveBusiness = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault()
    setSuccessMessage('')

    const success = await saveBusiness({ name: businessName.trim() })

    if (success) {
      setSuccessMessage('Business details updated successfully.')
    }
  }

  const handleToggleModule = async (moduleCode: string, enabled: boolean) => {
    setUpdatingModule(moduleCode)
    setSuccessMessage('')

    const success = await toggleModule(moduleCode, enabled)

    if (success) {
      setSuccessMessage('Module status updated successfully.')
    }

    setUpdatingModule(null)
  }

  if (loading) {
    return (
      <div className="flex min-h-64 items-center justify-center">
        <p className="text-sm text-ink/50">Loading settings...</p>
      </div>
    )
  }

  if (!business) {
    return (
      <div className="rounded-xl border border-coral/20 bg-coral/5 p-6">
        <p className="text-sm text-coral">Could not load business settings. Please try again.</p>
      </div>
    )
  }

  return (
    <div className="space-y-8">
      <div>
        <p className="text-sm font-medium text-teal">Workspace</p>
        <h1 className="mt-1 text-2xl font-bold tracking-tight text-ink">Settings</h1>
        <p className="mt-2 text-sm text-ink/55">
          Manage your business information and enabled modules.
        </p>
      </div>

      {error && (
        <div
          role="alert"
          className="rounded-lg border border-coral/20 bg-coral/5 px-4 py-3 text-sm text-coral"
        >
          {error}
        </div>
      )}

      {successMessage && (
        <div
          role="status"
          className="rounded-lg border border-teal/20 bg-teal/5 px-4 py-3 text-sm text-teal"
        >
          {successMessage}
        </div>
      )}

      <Card padding="lg">
        <div className="mb-6 flex items-center gap-3">
          <div className="rounded-xl bg-teal/10 p-3 text-teal">
            <Building2 size={21} />
          </div>
          <div>
            <h2 className="font-semibold text-ink">Business information</h2>
            <p className="text-sm text-ink/50">Your business details and workspace identity.</p>
          </div>
        </div>

        <form onSubmit={handleSaveBusiness} className="max-w-xl space-y-5">
          <Input
            label="Business name"
            name="businessName"
            value={businessName}
            onChange={(event) => setBusinessName(event.target.value)}
            maxLength={150}
            disabled={!isOwner || saving}
            hint="Maximum 150 characters."
          />

          {isOwner ? (
            <Button
              type="submit"
              disabled={
                saving || !businessName.trim() || businessName.trim() === business.businessName
              }
            >
              {saving ? 'Saving...' : 'Save changes'}
            </Button>
          ) : (
            <p className="text-xs text-ink/50">
              Only the business owner can edit this information.
            </p>
          )}
        </form>
      </Card>

      <Card padding="lg">
        <div className="mb-6 flex items-center gap-3">
          <div className="rounded-xl bg-teal/10 p-3 text-teal">
            <Puzzle size={21} />
          </div>
          <div>
            <h2 className="font-semibold text-ink">Business modules</h2>
            <p className="text-sm text-ink/50">
              Enable or disable the features available in your workspace.
            </p>
          </div>
        </div>

        <div className="space-y-4">
          {modules.map((module) => (
            <div
              key={module.id}
              className="flex flex-col gap-4 rounded-xl border border-ink/10 p-4 sm:flex-row sm:items-center sm:justify-between"
            >
              <div className="min-w-0">
                <div className="flex flex-wrap items-center gap-2">
                  <h3 className="font-medium text-ink">{module.name}</h3>
                  <span
                    className={`rounded-full px-2.5 py-1 text-[10px] font-semibold uppercase tracking-wide ${
                      module.enabled ? 'bg-teal/10 text-teal' : 'bg-ink/5 text-ink/45'
                    }`}
                  >
                    {module.enabled ? 'Enabled' : 'Disabled'}
                  </span>
                </div>
                <p className="mt-1 text-sm text-ink/55">{module.description}</p>
              </div>

              {isOwner ? (
                <Button
                  variant={module.enabled ? 'secondary' : 'primary'}
                  size="sm"
                  disabled={updatingModule === module.code}
                  onClick={() => void handleToggleModule(module.code, !module.enabled)}
                  className="shrink-0"
                >
                  {updatingModule === module.code
                    ? 'Updating...'
                    : module.enabled
                      ? 'Disable'
                      : 'Enable'}
                </Button>
              ) : (
                <span className="flex shrink-0 items-center gap-1 text-xs text-ink/45">
                  {module.enabled ? <Check size={14} /> : <X size={14} />}
                  {module.enabled ? 'Active' : 'Inactive'}
                </span>
              )}
            </div>
          ))}

          {modules.length === 0 && (
            <p className="py-6 text-center text-sm text-ink/50">No modules available.</p>
          )}
        </div>

        {!isOwner && (
          <p className="mt-5 text-xs text-ink/50">
            Only the business owner can change module settings.
          </p>
        )}
      </Card>
    </div>
  )
}

export default SettingsPage
