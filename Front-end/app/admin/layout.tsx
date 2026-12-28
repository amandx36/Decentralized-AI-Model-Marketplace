import { redirect } from 'next/navigation'
import { serverFetch } from '@/lib/api'

export default async function AdminLayout({ children }: { children: React.ReactNode }) {
  const res = await serverFetch('/api/user/me')
  if (!res.ok) redirect('/login')
  const user = (await res.json()) as { roles?: string[] }
  if (!user.roles?.includes('ROLE_ADMIN')) redirect('/dashboard')
  return <>{children}</>
}