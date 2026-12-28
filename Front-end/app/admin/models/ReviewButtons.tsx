'use client'
import { useRouter } from 'next/navigation'

export default function ReviewButtons({ id }: { id: string }) {
  const router = useRouter()

  async function review(action: 'approve' | 'reject') {
    const reason = action === 'reject' ? window.prompt('Reject reason?') : ''
    if (action === 'reject' && !reason?.trim()) return

    const res = await fetch(`/api/admin/uploads/${id}/${action}`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ reason }),
    })
    if (!res.ok) alert(`Failed (${res.status})`)
    router.refresh()
  }

  return (
    <>
      <button onClick={() => review('approve')}>Approve</button>{' '}
      <button onClick={() => review('reject')}>Reject</button>
    </>
  )
}