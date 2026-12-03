import { useEffect, useState } from 'react'
import { api } from '../api'
import Field from '../components/Field'
import PasswordForm from '../components/PasswordForm'
import { button, panel } from '../ui'
import { hhmm, dayLabel } from '../format'

export default function TeacherProfile() {
    const [form, setForm] = useState(null)
    const [assignments, setAssignments] = useState([])
    const [error, setError] = useState('')
    const [fields, setFields] = useState({})
    const [ok, setOk] = useState('')
    const [saving, setSaving] = useState(false)

    useEffect(() => {
        api('/api/teacher/profile')
            .then((p) => {
                setForm({ firstName: p.firstName, lastName: p.lastName, email: p.email, phone: p.phone ?? '' })
                setAssignments(p.assignments)
            })
            .catch((e) => setError(e.message))
    }, [])

    if (!form) return <p className="text-center text-slate-500">{error || 'Loading...'}</p>

    const set = (k) => (e) => setForm({ ...form, [k]: e.target.value })

    async function save(e) {
        e.preventDefault()
        setError('')
        setFields({})
        setOk('')
        setSaving(true)
        try {
            await api('/api/teacher/profile', { method: 'PUT', body: { ...form, phone: form.phone || null } })
            setOk('Saved')
        } catch (err) {
            setError(err.message)
            setFields(err.fieldErrors || {})
        } finally {
            setSaving(false)
        }
    }

    return (
        <div className="space-y-4 max-w-md mx-auto">
            <form onSubmit={save} className={panel + ' space-y-3'}>
                <h1 className="text-xl font-bold">My profile</h1>
                <Field label="First name" value={form.firstName} onChange={set('firstName')} error={fields.firstName} required />
                <Field label="Last name" value={form.lastName} onChange={set('lastName')} error={fields.lastName} required />
                <Field label="Email" type="email" value={form.email} onChange={set('email')} error={fields.email} required />
                <Field label="Phone" value={form.phone} onChange={set('phone')} />
                {error && <p className="text-red-600 text-sm">{error}</p>}
                {ok && <p className="text-green-600 text-sm">{ok}</p>}
                <button className={button} disabled={saving}>{saving ? 'Please wait...' : 'Save'}</button>
            </form>

            <div className={panel + ' space-y-3'}>
                <h2 className="font-semibold">What I teach</h2>
                {assignments.map((a) => (
                    <div key={a.id} className="border border-slate-200 rounded-xl p-3">
                        <p className="font-medium">{a.moduleName}</p>
                        <p className="text-sm text-slate-500">
                            {a.groupType === 'MASTER' ? 'Master' : 'Licence'} - {a.specialty} - year {a.studyYear}
                        </p>
                        <ul className="text-sm mt-2 space-y-1">
                            {a.slots.map((s) => (
                                <li key={s.id}>{dayLabel(s.dayOfWeek)} {hhmm(s.startTime)} - {hhmm(s.endTime)}</li>
                            ))}
                        </ul>
                    </div>
                ))}
                <p className="text-xs text-slate-400">Subjects and periods cannot be changed after registration.</p>
            </div>

            <PasswordForm endpoint="/api/teacher/password" />
        </div>
    )
}