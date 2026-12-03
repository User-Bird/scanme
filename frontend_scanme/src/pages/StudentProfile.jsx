import { useEffect, useState } from 'react'
import { api } from '../api'
import Field from '../components/Field'
import PasswordForm from '../components/PasswordForm'
import { button, panel } from '../ui'

export default function StudentProfile() {
    const [form, setForm] = useState(null)
    const [group, setGroup] = useState('')
    const [error, setError] = useState('')
    const [fields, setFields] = useState({})
    const [ok, setOk] = useState('')
    const [saving, setSaving] = useState(false)

    useEffect(() => {
        api('/api/student/profile')
            .then((p) => {
                setForm({
                    firstName: p.firstName, lastName: p.lastName, email: p.email,
                    massarCode: p.massarCode, age: p.age ?? '',
                })
                setGroup(`${p.groupType === 'MASTER' ? 'Master' : 'Licence'} - ${p.specialty} - year ${p.studyYear}`)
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
            await api('/api/student/profile', {
                method: 'PUT',
                body: { ...form, age: form.age === '' ? null : Number(form.age) },
            })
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
                <Field label="Massar code" value={form.massarCode} onChange={set('massarCode')} error={fields.massarCode} required />
                <Field label="Age" type="number" value={form.age} onChange={set('age')} error={fields.age} />
                <div>
                    <span className="text-sm text-slate-600">Group</span>
                    <p className="border border-slate-200 bg-slate-50 rounded-lg px-3 py-2 text-slate-600">{group}</p>
                </div>
                {error && <p className="text-red-600 text-sm">{error}</p>}
                {ok && <p className="text-green-600 text-sm">{ok}</p>}
                <button className={button} disabled={saving}>{saving ? 'Please wait...' : 'Save'}</button>
            </form>
            <PasswordForm endpoint="/api/student/password" />
        </div>
    )
}