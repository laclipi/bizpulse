import { createContext, useContext, useEffect, useState, type ReactNode } from 'react'
import { getCurrentUser, getMyBusinesses, login as loginService } from '../services/authService'
import type { BusinessMembership, CurrentUser, LoginRequest } from '../types/auth.types'

interface AuthContextType {
  user: CurrentUser | null
  businesses: BusinessMembership[]
  activeBusinessId: number | null
  loading: boolean
  login: (credentials: LoginRequest) => Promise<void>
  logout: () => void
  selectBusiness: (businessId: number) => void
}

const AuthContext = createContext<AuthContextType | undefined>(undefined)

interface AuthProviderProps {
  children: ReactNode
}

export function AuthProvider({ children }: AuthProviderProps) {
  const [user, setUser] = useState<CurrentUser | null>(null)
  const [businesses, setBusinesses] = useState<BusinessMembership[]>([])
  const [activeBusinessId, setActiveBusinessId] = useState<number | null>(() => {
    const storedId = localStorage.getItem('activeBusinessId')
    return storedId ? Number(storedId) : null
  })
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    const restoreSession = async () => {
      const accessToken = localStorage.getItem('accessToken')

      if (!accessToken) {
        setLoading(false)
        return
      }

      try {
        const [currentUser, userBusinesses] = await Promise.all([
          getCurrentUser(),
          getMyBusinesses(),
        ])

        setUser(currentUser)
        setBusinesses(userBusinesses)

        const storedId = Number(localStorage.getItem('activeBusinessId'))
        const validBusiness = userBusinesses.find((business) => business.businessId === storedId)

        const selectedId = validBusiness?.businessId ?? userBusinesses[0]?.businessId ?? null

        setActiveBusinessId(selectedId)

        if (selectedId !== null) {
          localStorage.setItem('activeBusinessId', String(selectedId))
        } else {
          localStorage.removeItem('activeBusinessId')
        }
      } catch {
        localStorage.removeItem('accessToken')
        localStorage.removeItem('activeBusinessId')
        setUser(null)
        setBusinesses([])
        setActiveBusinessId(null)
      } finally {
        setLoading(false)
      }
    }

    restoreSession()
  }, [])

  const login = async (credentials: LoginRequest) => {
    const response = await loginService(credentials)

    localStorage.setItem('accessToken', response.accessToken)

    const [currentUser, userBusinesses] = await Promise.all([getCurrentUser(), getMyBusinesses()])

    setUser(currentUser)
    setBusinesses(userBusinesses)

    const firstBusinessId = userBusinesses[0]?.businessId ?? null

    setActiveBusinessId(firstBusinessId)

    if (firstBusinessId !== null) {
      localStorage.setItem('activeBusinessId', String(firstBusinessId))
    } else {
      localStorage.removeItem('activeBusinessId')
    }
  }

  const logout = () => {
    localStorage.removeItem('accessToken')
    localStorage.removeItem('activeBusinessId')
    setUser(null)
    setBusinesses([])
    setActiveBusinessId(null)
  }

  const selectBusiness = (businessId: number) => {
    const exists = businesses.some((business) => business.businessId === businessId)

    if (!exists) {
      throw new Error('You do not have access to this business.')
    }

    localStorage.setItem('activeBusinessId', String(businessId))
    setActiveBusinessId(businessId)
  }

  return (
    <AuthContext.Provider
      value={{
        user,
        businesses,
        activeBusinessId,
        loading,
        login,
        logout,
        selectBusiness,
      }}
    >
      {children}
    </AuthContext.Provider>
  )
}

export function useAuth() {
  const context = useContext(AuthContext)

  if (!context) {
    throw new Error('useAuth must be used within an AuthProvider')
  }

  return context
}
