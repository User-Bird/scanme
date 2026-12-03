import { createContext, useContext, useState } from 'react'
import { getAuth, setAuth, clearAuth } from './api'

const Ctx = createContext(null)

export function AuthProvider({ children }) {
    const [auth, setState] = useState(getAuth())
    const login = (data) => { setAuth(data); setState(data) }
    const logout = () => { clearAuth(); setState(null) }
    return <Ctx.Provider value={{ auth, login, logout }}>{children}</Ctx.Provider>
}

export const useAuth = () => useContext(Ctx)