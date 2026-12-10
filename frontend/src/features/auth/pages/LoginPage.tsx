import { useState, type FormEvent } from 'react'
import { Navigate, useNavigate } from 'react-router-dom'
import { ArrowRight, Activity, LockKeyhole } from 'lucide-react'
import Button from '../../../components/ui/Button'
import Input from '../../../components/ui/Input'
import { useAuth } from '../context/AuthContext'

function LoginPage() {
  const { user, login, loading } = useAuth()
  const navigate = useNavigate()

  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [submitting, setSubmitting] = useState(false)

  if (loading) {
    return (
      <div className="flex min-h-screen items-center justify-center bg-canvas">
        <p className="text-sm text-ink/60">Comprobando sesión...</p>
      </div>
    )
  }

  if (user) {
    return <Navigate to="/" replace />
  }

  const handleSubmit = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault()
    setError('')
    setSubmitting(true)

    try {
      await login({ email, password })
      navigate('/', { replace: true })
    } catch {
      setError('No se ha podido iniciar sesión. Comprueba tus credenciales.')
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <main className="flex min-h-screen bg-canvas">
      {/* Panel de identidad */}
      <section className="relative hidden w-1/2 flex-col justify-between overflow-hidden bg-ink p-12 text-white lg:flex">
        <div className="relative z-10 flex items-center gap-3">
          <div className="flex size-10 items-center justify-center rounded-xl bg-teal">
            <Activity size={22} />
          </div>
          <span className="text-xl font-semibold tracking-tight">BizPulse</span>
        </div>

        <div className="relative z-10 max-w-lg">
          <p className="mb-4 text-sm font-medium uppercase tracking-[0.2em] text-teal">
            Business management
          </p>
          <h1 className="text-4xl leading-tight font-semibold tracking-tight xl:text-5xl">
            Tu negocio.
            <br />
            Tus datos.
            <br />
            <span className="text-teal">Tus decisiones.</span>
          </h1>
          <p className="mt-6 max-w-md text-base leading-relaxed text-white/65">
            Gestiona las operaciones de tu negocio y convierte tus datos en decisiones más
            inteligentes.
          </p>
        </div>

        <p className="relative z-10 text-xs text-white/40">BizPulse · Business insights platform</p>

        {/* Elementos decorativos */}
        <div className="absolute -right-32 -bottom-40 size-96 rounded-full border border-white/10" />
        <div className="absolute -right-16 -bottom-24 size-64 rounded-full border border-teal/20" />
      </section>

      {/* Formulario */}
      <section className="flex flex-1 items-center justify-center px-6 py-12">
        <div className="w-full max-w-md">
          <div className="mb-10 lg:hidden">
            <div className="flex items-center gap-3">
              <div className="flex size-10 items-center justify-center rounded-xl bg-teal text-white">
                <Activity size={22} />
              </div>
              <span className="text-xl font-semibold text-ink">BizPulse</span>
            </div>
          </div>

          <div className="mb-8">
            <div className="mb-4 flex size-11 items-center justify-center rounded-xl bg-teal/10 text-teal">
              <LockKeyhole size={21} />
            </div>
            <h2 className="text-3xl font-semibold tracking-tight text-ink">Bienvenido de nuevo</h2>
            <p className="mt-2 text-sm text-ink/55">
              Introduce tus credenciales para acceder a tu cuenta.
            </p>
          </div>

          <form onSubmit={handleSubmit} className="space-y-5">
            <Input
              label="Correo electrónico"
              name="email"
              type="email"
              placeholder="nombre@empresa.com"
              autoComplete="email"
              value={email}
              onChange={(event) => setEmail(event.target.value)}
              required
            />

            <Input
              label="Contraseña"
              name="password"
              type="password"
              placeholder="Tu contraseña"
              autoComplete="current-password"
              value={password}
              onChange={(event) => setPassword(event.target.value)}
              required
            />

            {error && (
              <div
                role="alert"
                className="rounded-lg border border-coral/20 bg-coral/10 px-4 py-3 text-sm text-coral"
              >
                {error}
              </div>
            )}

            <Button type="submit" size="lg" className="w-full" disabled={submitting}>
              {submitting ? 'Iniciando sesión...' : 'Iniciar sesión'}
              {!submitting && <ArrowRight size={18} />}
            </Button>
          </form>

          <p className="mt-8 text-center text-xs text-ink/40">
            © {new Date().getFullYear()} BizPulse. Todos los derechos reservados.
          </p>
        </div>
      </section>
    </main>
  )
}

export default LoginPage
