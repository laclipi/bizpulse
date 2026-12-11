import { useMemo, useState, type FormEvent } from 'react'
import { Mail, RefreshCw, Shield, Trash2, Users } from 'lucide-react'
import Card from '../../../components/ui/Card'
import Button from '../../../components/ui/Button'
import Input from '../../../components/ui/Input'
import { useAuth } from '../../auth/context/AuthContext'
import { useTeam } from '../hooks/useTeam'
import type { MembershipRole } from '../types/team.types'

function formatDate(value: string) {
  const date = new Date(value)

  if (Number.isNaN(date.getTime())) return '—'

  return new Intl.DateTimeFormat('en', {
    day: 'numeric',
    month: 'short',
    year: 'numeric',
  }).format(date)
}

function roleLabel(role: MembershipRole) {
  const labels: Record<MembershipRole, string> = {
    OWNER: 'Owner',
    ADMIN: 'Admin',
    EMPLOYEE: 'Employee',
  }

  return labels[role]
}

function roleStyles(role: MembershipRole) {
  const styles: Record<MembershipRole, string> = {
    OWNER: 'bg-purple-50 text-purple-700',
    ADMIN: 'bg-teal/10 text-teal',
    EMPLOYEE: 'bg-ink/5 text-ink/60',
  }

  return styles[role]
}

function TeamPage() {
  const { businesses, activeBusinessId } = useAuth()
  const {
    members,
    loading,
    error,
    setError,
    addMember,
    changeMemberRole,
    deleteMember,
    fetchMembers,
  } = useTeam()

  const [email, setEmail] = useState('')
  const [adding, setAdding] = useState(false)
  const [processingId, setProcessingId] = useState<number | null>(null)

  const activeBusiness = businesses.find((business) => business.businessId === activeBusinessId)

  const role = activeBusiness?.role
  const canAddMembers = role === 'OWNER' || role === 'ADMIN'
  const canManageMembers = role === 'OWNER'

  const memberCount = useMemo(() => members.length, [members])

  const handleAddMember = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault()

    const normalizedEmail = email.trim().toLowerCase()

    if (!normalizedEmail) return

    setAdding(true)

    const success = await addMember({ email: normalizedEmail })

    if (success) {
      setEmail('')
    }

    setAdding(false)
  }

  const handleRoleChange = async (membershipId: number, newRole: 'ADMIN' | 'EMPLOYEE') => {
    setProcessingId(membershipId)

    await changeMemberRole(membershipId, { role: newRole })

    setProcessingId(null)
  }

  const handleRemoveMember = async (membershipId: number, memberName: string) => {
    const confirmed = window.confirm(
      `Remove ${memberName} from this business? Their user account will not be deleted.`,
    )

    if (!confirmed) return

    setProcessingId(membershipId)

    await deleteMember(membershipId)

    setProcessingId(null)
  }

  return (
    <div className="mx-auto max-w-7xl space-y-6">
      <div className="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <div className="flex items-center gap-2 text-sm text-ink/50">
            <Users size={16} />
            <span>Workspace</span>
            <span>/</span>
            <span>Team</span>
          </div>

          <h1 className="mt-2 text-2xl font-bold tracking-tight text-ink">Team management</h1>

          <p className="mt-1 text-sm text-ink/55">
            Manage the people who have access to your business.
          </p>
        </div>

        <Button
          variant="secondary"
          size="sm"
          onClick={() => void fetchMembers()}
          disabled={loading}
        >
          <RefreshCw size={15} />
          Refresh
        </Button>
      </div>

      {error && (
        <div
          role="alert"
          className="flex items-center justify-between gap-3 rounded-lg border border-coral/20 bg-coral/5 px-4 py-3"
        >
          <p className="text-sm text-coral">{error}</p>
          <button
            type="button"
            onClick={() => setError(null)}
            className="text-sm font-medium text-coral hover:underline"
          >
            Dismiss
          </button>
        </div>
      )}

      <div className="grid gap-5 lg:grid-cols-[minmax(0,1fr)_320px]">
        <Card padding="sm" className="overflow-hidden">
          <div className="flex items-center justify-between border-b border-ink/10 px-5 py-4">
            <div>
              <h2 className="font-semibold text-ink">Business members</h2>
              <p className="mt-1 text-xs text-ink/50">
                {memberCount} {memberCount === 1 ? 'member' : 'members'}
              </p>
            </div>

            <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-teal/10 text-teal">
              <Users size={19} />
            </div>
          </div>

          {loading ? (
            <div className="px-5 py-12 text-center text-sm text-ink/50">
              Loading team members...
            </div>
          ) : members.length === 0 ? (
            <div className="px-5 py-12 text-center">
              <Users className="mx-auto text-ink/25" size={32} />
              <p className="mt-3 font-medium text-ink">No team members found</p>
              <p className="mt-1 text-sm text-ink/50">Team members will appear here.</p>
            </div>
          ) : (
            <div className="overflow-x-auto">
              <table className="w-full text-left text-sm">
                <thead className="bg-canvas text-xs uppercase tracking-wide text-ink/45">
                  <tr>
                    <th className="px-5 py-3 font-semibold">Member</th>
                    <th className="px-5 py-3 font-semibold">Role</th>
                    <th className="px-5 py-3 font-semibold">Joined</th>
                    {canManageMembers && (
                      <th className="px-5 py-3 text-right font-semibold">Actions</th>
                    )}
                  </tr>
                </thead>

                <tbody className="divide-y divide-ink/10">
                  {members.map((member) => (
                    <tr key={member.membershipId} className="hover:bg-canvas/60">
                      <td className="px-5 py-4">
                        <div className="font-medium text-ink">{member.name}</div>
                        <div className="mt-1 flex items-center gap-1.5 text-xs text-ink/50">
                          <Mail size={12} />
                          {member.email}
                        </div>
                      </td>

                      <td className="px-5 py-4">
                        <span
                          className={`inline-flex rounded-full px-2.5 py-1 text-xs font-semibold ${roleStyles(member.role)}`}
                        >
                          {roleLabel(member.role)}
                        </span>
                      </td>

                      <td className="whitespace-nowrap px-5 py-4 text-xs text-ink/55">
                        {formatDate(member.joinedAt)}
                      </td>

                      {canManageMembers && (
                        <td className="px-5 py-4">
                          {member.role !== 'OWNER' && (
                            <div className="flex items-center justify-end gap-2">
                              <select
                                aria-label={`Role for ${member.name}`}
                                value={member.role}
                                disabled={processingId === member.membershipId}
                                onChange={(event) =>
                                  void handleRoleChange(
                                    member.membershipId,
                                    event.target.value as 'ADMIN' | 'EMPLOYEE',
                                  )
                                }
                                className="rounded-lg border border-ink/15 bg-white px-2 py-1.5 text-xs text-ink focus:border-teal focus:outline-none"
                              >
                                <option value="EMPLOYEE">Employee</option>
                                <option value="ADMIN">Admin</option>
                              </select>

                              <button
                                type="button"
                                title={`Remove ${member.name}`}
                                aria-label={`Remove ${member.name}`}
                                disabled={processingId === member.membershipId}
                                onClick={() =>
                                  void handleRemoveMember(member.membershipId, member.name)
                                }
                                className="rounded-lg p-2 text-ink/40 transition-colors hover:bg-coral/10 hover:text-coral disabled:opacity-40"
                              >
                                <Trash2 size={16} />
                              </button>
                            </div>
                          )}
                        </td>
                      )}
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </Card>

        <div className="space-y-5">
          {canAddMembers && (
            <Card>
              <div className="flex items-center gap-2">
                <div className="flex h-9 w-9 items-center justify-center rounded-lg bg-teal/10 text-teal">
                  <Mail size={17} />
                </div>
                <h2 className="font-semibold text-ink">Add a member</h2>
              </div>

              <p className="mt-3 text-sm leading-6 text-ink/55">
                Add an existing BizPulse user to this business using their email address. They will
                be assigned the Employee role.
              </p>

              <form onSubmit={handleAddMember} className="mt-5 space-y-4">
                <Input
                  label="Email address"
                  name="email"
                  type="email"
                  placeholder="name@example.com"
                  value={email}
                  onChange={(event) => setEmail(event.target.value)}
                  required
                />

                <Button type="submit" className="w-full" disabled={adding || !email.trim()}>
                  {adding ? 'Adding member...' : 'Add member'}
                </Button>
              </form>
            </Card>
          )}

          <Card>
            <div className="flex items-center gap-2">
              <Shield size={18} className="text-teal" />
              <h2 className="font-semibold text-ink">Access roles</h2>
            </div>

            <div className="mt-4 space-y-4">
              <div>
                <p className="text-sm font-semibold text-ink">Owner</p>
                <p className="mt-1 text-xs leading-5 text-ink/55">
                  Full access, including role management and member removal.
                </p>
              </div>

              <div>
                <p className="text-sm font-semibold text-ink">Admin</p>
                <p className="mt-1 text-xs leading-5 text-ink/55">
                  Can view the team and add existing members.
                </p>
              </div>

              <div>
                <p className="text-sm font-semibold text-ink">Employee</p>
                <p className="mt-1 text-xs leading-5 text-ink/55">
                  Can view the team but cannot manage membership.
                </p>
              </div>
            </div>
          </Card>
        </div>
      </div>
    </div>
  )
}

export default TeamPage
