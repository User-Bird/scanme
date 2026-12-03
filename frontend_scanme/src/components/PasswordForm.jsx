import { useState } from 'react'
import { api } from '../api'
import Field from './Field'
import { button, panel } from '../ui'

export default function PasswordForm({ endpoint }) {
    const [current, setCurrent] = useState('')
    const [next, setNext] = useState('')
    const [error, setError] = useState('')
    const [ok, setOk] = useState('')
    const [saving, setSaving] = useState(false)

    async function submit(e) {
        e.preventDefault()
        setError('')
        setOk('')
        setSaving(true)
        try {
            await api(endpoint, { method: 'PUT', body: { currentPassword: current, newPassword: next } })
            setOk('Password changed')
            setCurrent('')
            setNext('')
        } catch (err) {
            setError(err.fieldErrors?.newPassword || err.message)
        } finally {
            setSaving(false)
        }
    }

    return (
        <form onSubmit={submit} className={panel + ' space-y-3'}>
            <h2 className="font-semibold">Change password</h2>
            <Field label="Current password" type="password" value={current} onChange={(e) => setCurrent(e.target.value)} required />
            <Field label="New password (8+ characters)" type="password" value={next} onChange={(e) => setNext(e.target.value)} required />
            {error && <p className="text-red-600 text-sm">{error}</p>}
            {ok && <p className="text-green-600 text-sm">{ok}</p>}
            <button className={button} disabled={saving}>{saving ? 'Please wait...' : 'Change password'}</button>
        </form>
    )
}