import api from '../../../lib/api'
import type {
  TeamMember,
  AddMemberRequest,
  UpdateMemberRoleRequest,
} from '../types/team.types'

export const getTeamMembers = async (): Promise<TeamMember[]> => {
  const response = await api.get<TeamMember[]>('/businesses/members')

  return response.data
}

export const addTeamMember = async (
  request: AddMemberRequest,
): Promise<TeamMember> => {
  const response = await api.post<TeamMember>('/businesses/members', request)

  return response.data
}

export const updateTeamMemberRole = async (
  membershipId: number,
  request: UpdateMemberRoleRequest,
): Promise<TeamMember> => {
  const response = await api.patch<TeamMember>(
    `/businesses/members/${membershipId}/role`,
    request,
  )

  return response.data
}

export const removeTeamMember = async (membershipId: number): Promise<void> => {
  await api.delete(`/businesses/members/${membershipId}`)
}