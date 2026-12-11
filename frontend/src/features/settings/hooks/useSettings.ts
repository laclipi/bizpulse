
import { useCallback, useEffect, useState } from 'react'
import {
  getBusinessSettings,
  updateBusinessSettings,
  getBusinessModules,
  updateBusinessModule,
} from '../services/settingsService'
import type {
  BusinessSettings,
  BusinessModule,
  UpdateBusinessRequest,
} from '../types/settings.types'

export function useSettings() {
  const [business, setBusiness] = useState<BusinessSettings | null>(null)
  const [modules, setModules] = useState<BusinessModule[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)
  const [saving, setSaving] = useState(false)

  const businessId = Number(localStorage.getItem('activeBusinessId'))

  const fetchSettings = useCallback(async () => {
    if (!Number.isInteger(businessId) || businessId <= 0) {
      setError('No active business selected.')
      setLoading(false)
      return
    }

    setLoading(true)
    setError(null)

    try {
      const [businessData, modulesData] = await Promise.all([
        getBusinessSettings(businessId),
        getBusinessModules(businessId),
      ])

      setBusiness(businessData)
      setModules(modulesData)
    } catch {
      setError('Could not load business settings.')
    } finally {
      setLoading(false)
    }
  }, [businessId])

  const saveBusiness = async (
    request: UpdateBusinessRequest,
  ): Promise<boolean> => {
    setSaving(true)
    setError(null)

    try {
      const updatedBusiness = await updateBusinessSettings(
        businessId,
        request,
      )
      setBusiness(updatedBusiness)
      return true
    } catch {
      setError('Could not update business details.')
      return false
    } finally {
      setSaving(false)
    }
  }

  const toggleModule = async (
    moduleCode: string,
    enabled: boolean,
  ): Promise<boolean> => {
    setError(null)

    try {
      const updatedModule = await updateBusinessModule(
        businessId,
        moduleCode,
        { enabled },
      )

      setModules((current) =>
        current.map((module) =>
          module.code === moduleCode ? updatedModule : module,
        ),
      )

      return true
    } catch {
      setError('Could not update module status.')
      return false
    }
  }

  useEffect(() => {
    void fetchSettings()
  }, [fetchSettings])

  return {
    business,
    modules,
    loading,
    error,
    saving,
    setError,
    fetchSettings,
    saveBusiness,
    toggleModule,
  }
}
