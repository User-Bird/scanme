import { useAuth } from '../AuthContext'
import { button } from '../ui'

export default function Dashboard({ title }) {
    const { auth, logout } = useAuth()
    return (
        <div className="p-6 max-w-md mx-auto space-y-3">
            <h1 className="text-2xl font-bold">{title}</h1>
            <p>Logged in as {auth?.role} #{auth?.id}</p>
            <button className={button} onClick={logout}>Log out</button>
        </div>
    )
}