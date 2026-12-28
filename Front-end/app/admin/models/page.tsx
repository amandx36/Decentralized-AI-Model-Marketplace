import { serverFetch } from '@/lib/api'
import ReviewButtons from './ReviewButtons'

type Upload = { uploadId: string; modelName: string; fileName: string; category: string; price: number }

export default async function AdminModels() {
  const res = await serverFetch('/api/admin/uploads')
  if (!res.ok) return <main>Could not load uploads ({res.status})</main>
  const uploads = (await res.json()) as Upload[]

  return (
    <main style={{ padding: 24 }}>
      <h1>Pending review ({uploads.length})</h1>
      {uploads.map((m) => (
        <div key={m.uploadId} style={{ padding: '12px 0' }}>
          <p>{m.modelName} | {m.fileName} | {m.category} | {m.price} ETH</p>
          <ReviewButtons id={m.uploadId} />
        </div>
      ))}
    </main>
  )
}