
import api from '../../../lib/api'
import type {
  BusinessSettings,
  BusinessModule,
  UpdateBusinessRequest,
  UpdateModuleStatusRequest,
} from '../types/settings.types'

export const getBusinessSettings = async (
  businessId: number,
): Promise<BusinessSettings> => {
  const response = await api.get<BusinessSettings>(
    `/businesses/${businessId}`,
  )

  return response.data
}

export const updateBusinessSettings = async (
  businessId: number,
  request: UpdateBusinessRequest,
): Promise<BusinessSettings> => {
  const response = await api.patch<BusinessSettings>(
    `/businesses/${businessId}`,
    request,
  )

  return response.data
}

export const getBusinessModules = async (
  businessId: number,
): Promise<BusinessModule[]> => {
  const response = await api.get<BusinessModule[]>(
    `/businesses/${businessId}/modules`,
  )

  return response.data
}

export const updateBusinessModule = async (
  businessId: number,
  moduleCode: string,
  request: UpdateModuleStatusRequest,
): Promise<BusinessModule> => {
  const response = await api.patch<BusinessModule>(
    `/businesses/${businessId}/modules/${moduleCode}`,
    request,
  )

  return response.data
}
