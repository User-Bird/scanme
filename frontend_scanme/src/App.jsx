import { Navigate, Route, Routes } from 'react-router-dom'
import { useAuth } from './AuthContext'
import Layout from './components/Layout'
import Placeholder from './components/Placeholder'
import Login from './pages/Login'
import RegisterStudent from './pages/RegisterStudent'
import RegisterTeacher from './pages/RegisterTeacher'
import StudentProfile from './pages/StudentProfile'
import StudentScan from './pages/StudentScan'
import TeacherProfile from './pages/TeacherProfile'
import StudentAbsences from './pages/StudentAbsences'
import TeacherMain from './pages/TeacherMain'

const studentMenu = [
    { to: '/student/profile', label: 'Profile' },
    { to: '/student', label: 'Scan', end: true },
    { to: '/student/absences', label: 'Absences' },
]
const teacherMenu = [
    { to: '/teacher', label: 'Main', end: true },
    { to: '/teacher/attendance', label: 'Attendance' },
    { to: '/teacher/profile', label: 'Profile' },
]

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
            <Route path="/register/teacher" element={<RegisterTeacher />} />

            <Route path="/student" element={<Guard role="STUDENT"><Layout items={studentMenu} /></Guard>}>
                <Route index element={<StudentScan />} />
                <Route path="profile" element={<StudentProfile />} />
                <Route path="absences" element={<StudentAbsences />} />
            </Route>

            <Route path="/teacher" element={<Guard role="TEACHER"><Layout items={teacherMenu} /></Guard>}>
                <Route index element={<TeacherMain />} />
                <Route path="attendance" element={<Placeholder title="Attendance" note="The table comes in F9." />} />
                <Route path="profile" element={<TeacherProfile />} />
            </Route>

            <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
    )
}