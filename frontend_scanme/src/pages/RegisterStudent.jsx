import { useEffect, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { api } from '../api'
import { useAuth } from '../AuthContext'
import { card, input, button } from '../ui'

function Field({ label, error, ...props }) {
    return (
        <label className="block">
            <span className="text-sm text-slate-600">{label}</span>
            <input className={input} {...props} />
            {error && <span className="text-red-600 text-xs">{error}</span>}
        </label>
    )
}

export default function RegisterStudent() {
    const { login } = useAuth()
    const nav = useNavigate()
    const [groups, setGroups] = useState([])
    const [form, setForm] = useState({
        firstName: '', lastName: '', email: '', password: '', massarCode: '', age: '', groupNameId: '',
    })
    const [error, setError] = useState('')
    const [fields, setFields] = useState({})
    const [loading, setLoading] = useState(false)

    useEffect(() => {
        api('/api/groups').then(setGroups).catch((e) => setError(e.message))
    }, [])

    const set = (k) => (e) => setForm({ ...form, [k]: e.target.value })

    async function submit(e) {
        e.preventDefault()
        setError('')
        setFields({})
        setLoading(true)
        try {
            const data = await api('/api/auth/student/register', {
                method: 'POST',
                body: {
                    ...form,
                    age: form.age ? Number(form.age) : null,
                    groupNameId: Number(form.groupNameId),
                },
            })
            login(data)
            nav('/student', { replace: true })
        } catch (err) {
            setError(err.message)
            setFields(err.fieldErrors || {})
        } finally {
            setLoading(false)
        }
    }

    return (
        <div className="min-h-screen flex items-center justify-center p-4 bg-slate-50">
            <div className={card}>
                <h1 className="text-2xl font-bold mb-4 text-center">Student account</h1>
                <form onSubmit={submit} className="space-y-3">
                    <Field label="First name" value={form.firstName} onChange={set('firstName')} error={fields.firstName} required />
                    <Field label="Last name" value={form.lastName} onChange={set('lastName')} error={fields.lastName} required />
                    <Field label="Email" type="email" value={form.email} onChange={set('email')} error={fields.email} required />
                    <Field label="Password (8+ characters)" type="password" value={form.password} onChange={set('password')} error={fields.password} required />
                    <Field label="Massar code" value={form.massarCode} onChange={set('massarCode')} error={fields.massarCode} required />
                    <Field label="Age" type="number" value={form.age} onChange={set('age')} error={fields.age} />
                    <label className="block">
                        <span className="text-sm text-slate-600">Your group</span>
                        <select className={input} value={form.groupNameId} onChange={set('groupNameId')} required>
                            <option value="">Choose your group</option>
                            {['LICENCE', 'MASTER'].map((t) => (
                                <optgroup key={t} label={t === 'LICENCE' ? 'Licence' : 'Master'}>
                                    {groups.filter((g) => g.type === t).map((g) => (
                                        <option key={g.id} value={g.id}>{g.specialty} - year {g.studyYear}</option>
                                    ))}
                                </optgroup>
                            ))}
                        </select>
                        {fields.groupNameId && <span className="text-red-600 text-xs">{fields.groupNameId}</span>}
                    </label>
                    {error && <p className="text-red-600 text-sm">{error}</p>}
                    <button className={button} disabled={loading}>{loading ? 'Please wait...' : 'Create account'}</button>
                </form>
                <p className="text-sm text-center mt-4">
                    Already have an account? <Link className="text-blue-600" to="/login">Log in</Link>
                </p>
            </div>
        </div>
    )
}