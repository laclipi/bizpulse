import type { InputHTMLAttributes } from 'react'

interface InputProps extends InputHTMLAttributes<HTMLInputElement> {
  label?: string
  error?: string
  hint?: string
}

function Input({ label, error, hint, id, className = '', ...props }: InputProps) {
  const inputId = id ?? props.name

  return (
    <div className="flex flex-col gap-1.5">
      {label && (
        <label htmlFor={inputId} className="text-sm font-medium text-ink">
          {label}
        </label>
      )}

      <input
        id={inputId}
        className={`
          w-full rounded-lg border bg-white px-3 py-2.5 text-sm text-ink
          placeholder:text-ink/40 transition-colors
          focus:border-teal focus:outline-none focus:ring-2 focus:ring-teal/15
          disabled:cursor-not-allowed disabled:bg-ink/5 disabled:opacity-60
          ${error ? 'border-coral focus:border-coral focus:ring-coral/15' : 'border-ink/15'}
          ${className}
        `}
        aria-invalid={Boolean(error)}
        aria-describedby={error ? `${inputId}-error` : hint ? `${inputId}-hint` : undefined}
        {...props}
      />

      {error && (
        <p id={`${inputId}-error`} className="text-xs text-coral">
          {error}
        </p>
      )}

      {!error && hint && (
        <p id={`${inputId}-hint`} className="text-xs text-ink/50">
          {hint}
        </p>
      )}
    </div>
  )
}

export default Input
