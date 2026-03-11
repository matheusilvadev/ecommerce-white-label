'use client'

import { useEffect } from 'react'
import { useRouter } from 'next/navigation'
import { useAuth } from '@/providers/AuthProvider'
import Spinner from '@/components/ui/Spinner'

export default function BuyerLayout({ children }: { children: React.ReactNode }) {
  const { user, isLoading } = useAuth()
  const router              = useRouter()

  useEffect(() => {
    if (!isLoading && !user) {
      router.replace('/auth/login')
    }
  }, [user, isLoading, router])

  if (isLoading) {
    return (
      <div className="flex min-h-[calc(100vh-8rem)] items-center justify-center">
        <Spinner />
      </div>
    )
  }

  if (!user) return null

  return <>{children}</>
}
