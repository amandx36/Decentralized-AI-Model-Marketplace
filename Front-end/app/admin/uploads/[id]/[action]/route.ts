import { NextRequest, NextResponse } from 'next/server'
import { serverFetch } from '@/lib/api'

export async function POST(
  request: NextRequest,
  { params }: { params: Promise<{ id: string; action: string }> },
) {
  const { id, action } = await params
  if (action !== 'approve' && action !== 'reject') {
    return NextResponse.json({ message: 'Unknown action' }, { status: 404 })
  }
  const res = await serverFetch(`/api/admin/uploads/${encodeURIComponent(id)}/${action}`, {
    method: 'POST',
    body: await request.text(),
  })
  return new NextResponse(null, { status: res.status })
}