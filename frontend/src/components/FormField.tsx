import type { InputHTMLAttributes } from 'react'

interface FormFieldProps extends InputHTMLAttributes<HTMLInputElement> {
  label: string
  name: string
  error?: string
}

/** Labeled input with an inline validation message (US-12). */
/** Pass `required` to mark the field with an asterisk. */
export default function FormField({ label, name, error, required, ...inputProps }: FormFieldProps) {
  const errorId = `${name}-error`
  return (
    <div className="form-field">
      <label htmlFor={name}>
        {label}
        {required && (
          <span className="required-mark" aria-hidden="true">
            {' '}
            *
          </span>
        )}
      </label>
      <input
        id={name}
        name={name}
        aria-required={required || undefined}
        aria-invalid={error ? true : undefined}
        aria-describedby={error ? errorId : undefined}
        {...inputProps}
      />
      {error && (
        <span id={errorId} className="field-error">
          {error}
        </span>
      )}
    </div>
  )
}
