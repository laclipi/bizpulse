
export interface BusinessSettings {
  businessId: number
  businessName: string
}

export interface BusinessModule {
  id: number
  code: string
  name: string
  description: string
  enabled: boolean
  activatedAt: string | null
}

export interface UpdateBusinessRequest {
  name: string
}

export interface UpdateModuleStatusRequest {
  enabled: boolean
}
