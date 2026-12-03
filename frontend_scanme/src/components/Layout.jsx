import { NavLink, Outlet, useLocation } from 'react-router-dom'
import { useAuth } from '../AuthContext'

export default function Layout({ items }) {
    const { auth, logout } = useAuth()
    const wide = useLocation().pathname.endsWith('/attendance')
    return (
        <div className="min-h-screen bg-slate-50 flex flex-col">
            <header className="bg-white shadow-sm px-4 py-3 flex items-center justify-between">
        <span className="font-bold text-lg">
          scanme <span className="text-xs font-normal text-slate-500">
            {auth?.role === 'TEACHER' ? 'Teacher' : 'Student'}
          </span>
        </span>
                <button onClick={logout} className="text-sm text-slate-600 hover:text-red-600">Log out</button>
            </header>

            <main className={`flex-1 w-full mx-auto p-4 pb-24 ${wide ? 'max-w-none' : 'max-w-4xl'}`}>
                <Outlet />
            </main>

            <nav className="fixed bottom-0 inset-x-0 bg-white border-t flex">
                {items.map((i) => (
                    <NavLink key={i.to} to={i.to} end={i.end}
                             className={({ isActive }) =>
                                 'flex-1 text-center py-3 text-sm font-medium border-t-2 ' +
                                 (isActive ? 'text-blue-600 border-blue-600' : 'text-slate-500 border-transparent')}>
                        {i.label}
                    </NavLink>
                ))}
            </nav>
        </div>
    )
}