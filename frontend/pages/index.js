import { useEffect, useState } from 'react'

export default function Home() {
  const [users, setUsers] = useState([])
  const [loading, setLoading] = useState(false)

  useEffect(() => { fetchUsers() }, [])

  async function fetchUsers() {
    setLoading(true)
    try {
      const base = process.env.NEXT_PUBLIC_API_BASE_URL || ''
      const res = await fetch(`${base}/api/users`)
      const data = await res.json()
      setUsers(data || [])
    } catch (e) {
      console.error('fetchUsers error', e)
    }
    setLoading(false)
  }

  async function addTestUser() {
    try {
      const base = process.env.NEXT_PUBLIC_API_BASE_URL || ''
      const res = await fetch(`${base}/api/users`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ name: 'FrontendUser', age: 25, role: 'USER', email: 'frontend.user@11.com' })
      })
      if (res.ok) {
        await fetchUsers()
      } else {
        console.error('addTestUser failed', res.status)
      }
    } catch (e) {
      console.error('addTestUser error', e)
    }
  }

  return (
    <div style={{ padding: 20, fontFamily: 'Arial, sans-serif' }}>
      <h1>Users</h1>
      {loading ? (
        <p>Loading...</p>
      ) : Array.isArray(users) ? (
        <ul>
          {users.map((u) => (
            <li key={u.id}>{u.name} ({u.age}) — {u.role} — {u.email}</li>
          ))}
        </ul>
      ) : users && users.content ? (
        <ul>
          {users.content.map((u) => (
            <li key={u.id}>{u.name} ({u.age}) — {u.role} — {u.email}</li>
          ))}
        </ul>
      ) : (
        <p>No data</p>
      )}

      <button onClick={addTestUser} style={{ marginTop: 12, padding: '8px 12px' }}>Add test user</button>
    </div>
  )
}
