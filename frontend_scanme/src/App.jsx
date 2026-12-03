import { Navigate, Route, Routes } from 'react-router-dom'
import { useAuth } from './AuthContext'
import Login from './pages/Login'
import RegisterStudent from './pages/RegisterStudent'
import Dashboard from './pages/Dashboard'

function Guard({ role, children }) {
  const { auth } = useAuth()
  if (!auth) return <Navigate to="/login" replace />
  if (auth.role !== role) return <Navigate to="/" replace />
  return children
}

function Home() {
  const { auth } = useAuth()
  if (!auth) return <Navigate to="/login" replace />
  return <Navigate to={auth.role === 'TEACHER' ? '/teacher' : '/student'} replace />
}

export default function App() {
  return (
      <Routes>
        <Route path="/" element={<Home />} />
        <Route path="/login" element={<Login />} />
        <Route path="/register/student" element={<RegisterStudent />} />
        <Route path="/student" element={<Guard role="STUDENT"><Dashboard title="Student area" /></Guard>} />
        <Route path="/teacher" element={<Guard role="TEACHER"><Dashboard title="Teacher area" /></Guard>} />
      </Routes>
  )
}