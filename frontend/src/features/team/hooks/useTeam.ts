
import { useCallback, useEffect, useState } from 'react'
import {
  getTeamMembers,
  addTeamMember,
  updateTeamMemberRole,
  removeTeamMember,
} from '../services/teamService'
import type {
  TeamMember,
  AddMemberRequest,
  UpdateMemberRoleRequest,
} from '../types/team.types'

export function useTeam() {
  const [members, setMembers] = useState<TeamMember[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  const fetchMembers = useCallback(async () => {
    setLoading(true)
    setError(null)

    try {
      const data = await getTeamMembers()
      setMembers(data)
    } catch {
      setError('Could not load team members.')
    } finally {
      setLoading(false)
    }
  }, [])

  const addMember = async (request: AddMemberRequest): Promise<boolean> => {
    setError(null)

    try {
      const newMember = await addTeamMember(request)
      setMembers((current) => [...current, newMember])
      return true
    } catch {
      setError('Could not add the member. Check the email and try again.')
      return false
    }
  }

  const changeMemberRole = async (
    membershipId: number,
    request: UpdateMemberRoleRequest,
  ): Promise<boolean> => {
    setError(null)

    try {
      const updatedMember = await updateTeamMemberRole(membershipId, request)

      setMembers((current) =>
        current.map((member) =>
          member.membershipId === membershipId ? updatedMember : member,
        ),
      )

      return true
    } catch {
      setError('Could not update the member role.')
      return false
    }
  }

  const deleteMember = async (membershipId: number): Promise<boolean> => {
    setError(null)

    try {
      await removeTeamMember(membershipId)

      setMembers((current) =>
        current.filter((member) => member.membershipId !== membershipId),
      )

      return true
    } catch {
      setError('Could not remove the team member.')
      return false
    }
  }

useEffect(() => {
  const loadMembers = async () => {
    await fetchMembers()
  }

  void loadMembers()
}, [fetchMembers])

  return {
    members,
    loading,
    error,
    setError,
    fetchMembers,
    addMember,
    changeMemberRole,
    deleteMember,
  }
}
