import { ReactNode } from 'react'
import { cn } from '@/lib/utils'

interface AlertProps {
  variant?: 'default' | 'destructive' | 'success'
  children: ReactNode
  className?: string
}

export function Alert({ variant = 'default', children, className }: AlertProps) {
  const variants = {
    default: 'bg-gray-100 text-gray-900',
    destructive: 'bg-red-100 text-red-900',
    success: 'bg-green-100 text-green-900',
  }

  return (
    <div
      className={cn(
        'rounded-md border px-4 py-3 text-sm',
        variants[variant],
        className
      )}
    >
      {children}
    </div>
  )
}
