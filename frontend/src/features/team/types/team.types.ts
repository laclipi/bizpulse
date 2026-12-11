export type MembershipRole = 'OWNER' | 'ADMIN' | 'EMPLOYEE'

export interface TeamMember {
  membershipId: number
  userId: number
  name: string
  email: string
  role: MembershipRole
  joinedAt: string
}

export interface AddMemberRequest {
  email: string
}

export interface UpdateMemberRoleRequest {
  role: 'ADMIN' | 'EMPLOYEE'
}