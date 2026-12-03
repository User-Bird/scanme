import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { api } from '../api'
import { useAuth } from '../AuthContext'
import Field from '../components/Field'
import { card, cardWide, input, button } from '../ui'

const DAYS = [
    ['MONDAY', 'Monday'], ['TUESDAY', 'Tuesday'], ['WEDNESDAY', 'Wednesday'],
    ['THURSDAY', 'Thursday'], ['FRIDAY', 'Friday'], ['SATURDAY', 'Saturday'], ['SUNDAY', 'Sunday'],
]

// every period is exactly 2 hours, so the user only picks the start time
// every period is exactly 2 hours, so the user only picks the start time
function addTwoHours(t) {
    const [h, m] = t.split(':').map(Number)
    return `${String(h + 2).padStart(2, '0')}:${String(m).padStart(2, '0')}`
}

const TIMES = []
for (let h = 8; h <= 16; h++) {
    TIMES.push(`${String(h).padStart(2, '0')}:00`)
    if (h < 16) TIMES.push(`${String(h).padStart(2, '0')}:30`)
}

const newAssignment = () => ({
    moduleId: '', groupNameId: '',
    slots: [
        { dayOfWeek: 'MONDAY', startTime: '08:00' },
        { dayOfWeek: 'MONDAY', startTime: '10:00' },
    ],
})

export default function RegisterTeacher() {
    const { login } = useAuth()
    const nav = useNavigate()

    const [step, setStep] = useState(1)
    const [code, setCode] = useState('')
    const [groups, setGroups] = useState([])
    const [modules, setModules] = useState([])
    const [form, setForm] = useState({ firstName: '', lastName: '', email: '', password: '', phone: '' })
    const [assignments, setAssignments] = useState([newAssignment()])
    const [error, setError] = useState('')
    const [fields, setFields] = useState({})
    const [loading, setLoading] = useState(false)

    const setField = (k) => (e) => setForm({ ...form, [k]: e.target.value })

    const updateAssignment = (i, patch) =>
        setAssignments(assignments.map((a, idx) => (idx === i ? { ...a, ...patch } : a)))

    const updateSlot = (i, j, patch) =>
        updateAssignment(i, { slots: assignments[i].slots.map((s, k) => (k === j ? { ...s, ...patch } : s)) })

    function addSlot(i) {
        const list = assignments[i].slots
        const last = list[list.length - 1]
        let next = { dayOfWeek: 'MONDAY', startTime: '08:00' }
        if (last) {
            const after = addTwoHours(last.startTime)
            next = { dayOfWeek: last.dayOfWeek, startTime: TIMES.includes(after) ? after : '08:00' }
        }
        updateAssignment(i, { slots: [...list, next] })
    }

    const removeSlot = (i, j) => {
        if (assignments[i].slots.length <= 2) return
        updateAssignment(i, { slots: assignments[i].slots.filter((_, k) => k !== j) })
    }
    const removeAssignment = (i) => setAssignments(assignments.filter((_, idx) => idx !== i))

    async function verifyCode(e) {
        e.preventDefault()
        setError('')
        setLoading(true)
        try {
            await api('/api/auth/teacher/verify-code', { method: 'POST', body: { code } })
            const [g, m] = await Promise.all([api('/api/groups'), api('/api/modules')])
            setGroups(g)
            setModules(m)
            setStep(2)
        } catch (err) {
            setError(err.message)
        } finally {
            setLoading(false)
        }
    }

    function validate() {
        for (const [i, a] of assignments.entries()) {
            if (!a.moduleId || !a.groupNameId) return `Choose a module and a group for subject #${i + 1}`
            if (a.slots.length < 2) return `Subject #${i + 1} needs at least 2 weekly periods`
            for (const s of a.slots) {
                if (!s.startTime) return 'Fill in every start time'
                if (!TIMES.includes(s.startTime)) return 'Periods must be between 08:00 and 18:00'
            }
        }
        return ''
    }

    async function submit(e) {
        e.preventDefault()
        setError('')
        setFields({})
        const problem = validate()
        if (problem) { setError(problem); return }
        setLoading(true)
        try {
            const data = await api('/api/auth/teacher/register', {
                method: 'POST',
                body: {
                    accessCode: code,
                    ...form,
                    phone: form.phone || null,
                    assignments: assignments.map((a) => ({
                        moduleId: Number(a.moduleId),
                        groupNameId: Number(a.groupNameId),
                        slots: a.slots.map((s) => ({
                            dayOfWeek: s.dayOfWeek,
                            startTime: s.startTime,
                            endTime: addTwoHours(s.startTime),
                        })),
                    })),
                },
            })
            login(data)
            nav('/teacher', { replace: true })
        } catch (err) {
            setError(err.message)
            setFields(err.fieldErrors || {})
        } finally {
            setLoading(false)
        }
    }

    // ---------- step 1: the access code ----------
    if (step === 1) {
        return (
            <div className="min-h-screen flex items-center justify-center p-4 bg-slate-50">
                <div className={card}>
                    <h1 className="text-2xl font-bold mb-2 text-center">Teacher access</h1>
                    <p className="text-sm text-slate-600 mb-4 text-center">Enter the 4-digit teacher code to continue.</p>
                    <form onSubmit={verifyCode} className="space-y-3">
                        <input className={input + ' text-center tracking-widest text-xl'} inputMode="numeric"
                               maxLength={4} placeholder="----" value={code}
                               onChange={(e) => setCode(e.target.value)} required />
                        {error && <p className="text-red-600 text-sm">{error}</p>}
                        <button className={button} disabled={loading}>{loading ? 'Please wait...' : 'Continue'}</button>
                    </form>
                    <p className="text-sm text-center mt-4">
                        <Link className="text-blue-600" to="/login">Back to login</Link>
                    </p>
                </div>
            </div>
        )
    }

    // ---------- step 2: the real form ----------
    const known = ['firstName', 'lastName', 'email', 'password']
    return (
        <div className="min-h-screen flex items-center justify-center p-4 bg-slate-50">
            <div className={cardWide}>
                <h1 className="text-2xl font-bold mb-4 text-center">Teacher account</h1>
                <form onSubmit={submit} className="space-y-4">
                    <div className="grid sm:grid-cols-2 gap-3">
                        <Field label="First name" value={form.firstName} onChange={setField('firstName')} error={fields.firstName} required />
                        <Field label="Last name" value={form.lastName} onChange={setField('lastName')} error={fields.lastName} required />
                        <Field label="Email" type="email" value={form.email} onChange={setField('email')} error={fields.email} required />
                        <Field label="Phone (optional)" value={form.phone} onChange={setField('phone')} />
                    </div>
                    <Field label="Password (8+ characters)" type="password" value={form.password}
                           onChange={setField('password')} error={fields.password} required />

                    <h2 className="font-semibold pt-2">What you teach</h2>
                    {assignments.map((a, i) => (
                        <div key={i} className="border border-slate-200 rounded-xl p-3 space-y-3">
                            <div className="flex items-center justify-between">
                                <span className="text-sm font-medium">Subject #{i + 1}</span>
                                {assignments.length > 1 && (
                                    <button type="button" className="text-sm text-red-600" onClick={() => removeAssignment(i)}>Remove</button>
                                )}
                            </div>
                            <div className="grid sm:grid-cols-2 gap-3">
                                <select className={input} value={a.moduleId}
                                        onChange={(e) => updateAssignment(i, { moduleId: e.target.value })} required>
                                    <option value="">Module</option>
                                    {modules.map((m) => <option key={m.id} value={m.id}>{m.name}</option>)}
                                </select>
                                <select className={input} value={a.groupNameId}
                                        onChange={(e) => updateAssignment(i, { groupNameId: e.target.value })} required>
                                    <option value="">Group</option>
                                    {['LICENCE', 'MASTER'].map((t) => (
                                        <optgroup key={t} label={t === 'LICENCE' ? 'Licence' : 'Master'}>
                                            {groups.filter((g) => g.type === t).map((g) => (
                                                <option key={g.id} value={g.id}>{g.specialty} - year {g.studyYear}</option>
                                            ))}
                                        </optgroup>
                                    ))}
                                </select>
                            </div>

                            <p className="text-xs text-slate-500">Weekly periods (at least 2, each lasts exactly 2 hours)</p>
                            {a.slots.map((s, j) => (
                                <div key={j} className="flex flex-wrap items-center gap-2">
                                    <select className={input + ' !w-auto'} value={s.dayOfWeek}
                                            onChange={(e) => updateSlot(i, j, { dayOfWeek: e.target.value })}>
                                        {DAYS.map(([v, label]) => <option key={v} value={v}>{label}</option>)}
                                    </select>
                                    <select className={input + ' !w-auto'} value={s.startTime}
                                            onChange={(e) => updateSlot(i, j, { startTime: e.target.value })}>
                                        {TIMES.map((t) => (
                                            <option key={t} value={t}>{t} to {addTwoHours(t)}</option>
                                        ))}
                                    </select>
                                    {a.slots.length > 2 && (
                                        <button type="button" className="text-sm text-red-600" onClick={() => removeSlot(i, j)}>x</button>
                                    )}
                                </div>
                            ))}
                            <button type="button" className="text-sm text-blue-600" onClick={() => addSlot(i)}>
                                + Add next 2-hour period
                            </button>
                        </div>
                    ))}
                    <button type="button" className="text-sm text-blue-600"
                            onClick={() => setAssignments([...assignments, newAssignment()])}>
                        + Add another subject
                    </button>

                    {error && <p className="text-red-600 text-sm">{error}</p>}
                    {Object.entries(fields).filter(([k]) => !known.includes(k)).map(([k, v]) => (
                        <p key={k} className="text-red-600 text-xs">{k}: {v}</p>
                    ))}
                    <button className={button} disabled={loading || assignments.some((a) => a.slots.length < 2)}>
                        {loading ? 'Please wait...' : 'Create account'}
                    </button>
                </form>
            </div>
        </div>
    )
}