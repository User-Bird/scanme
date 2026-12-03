import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { api } from '../api'
import { useAuth } from '../AuthContext'
import { card, input, button, tabOn, tabOff } from '../ui'

export default function Login() {
    const { login } = useAuth()
    const nav = useNavigate()
    const [role, setRole] = useState('student')
    const [email, setEmail] = useState('')
    const [password, setPassword] = useState('')
    const [error, setError] = useState('')
    const [loading, setLoading] = useState(false)

    async function submit(e) {
        e.preventDefault()
        setError('')
        setLoading(true)
        try {
            const data = await api(`/api/auth/${role}/login`, { method: 'POST', body: { email, password } })
            login(data)
            nav(data.role === 'TEACHER' ? '/teacher' : '/student', { replace: true })
        } catch (err) {
            setError(err.message)
        } finally {
            setLoading(false)
        }
    }

    return (
        <div className="min-h-screen flex items-center justify-center p-4 bg-slate-50">
            <div className={card}>
                <h1 className="text-2xl font-bold mb-4 text-center">scanme</h1>
                <div className="grid grid-cols-2 gap-2 mb-4">
                    <button type="button" onClick={() => setRole('student')} className={role === 'student' ? tabOn : tabOff}>Student</button>
                    <button type="button" onClick={() => setRole('teacher')} className={role === 'teacher' ? tabOn : tabOff}>Teacher</button>
                </div>
                <form onSubmit={submit} className="space-y-3">
                    <input className={input} type="email" placeholder="Email" value={email}
                           onChange={(e) => setEmail(e.target.value)} required />
                    <input className={input} type="password" placeholder="Password" value={password}
                           onChange={(e) => setPassword(e.target.value)} required />
                    {error && <p className="text-red-600 text-sm">{error}</p>}
                    <button className={button} disabled={loading}>{loading ? 'Please wait...' : 'Log in'}</button>
                </form>
                <p className="text-sm text-center mt-4">
                    {role === 'student' ? (
                        <>New student? <Link className="text-blue-600" to="/register/student">Create an account</Link></>
                    ) : (
                        <>New teacher? <Link className="text-blue-600" to="/register/teacher">Create an account</Link></>
                    )}
                </p>
            </div>
        </div>
    )
}