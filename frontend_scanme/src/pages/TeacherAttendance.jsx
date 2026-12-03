import { useCallback, useEffect, useRef, useState } from 'react'
import { api } from '../api'
import { hhmm } from '../format'
import { input, panel } from '../ui'

const cellStyle = { 1: 'bg-green-500 text-white', 0: 'bg-red-500 text-white', '-1': 'bg-slate-200 text-slate-400' }
const cellText = { 1: '\u2713', 0: '\u2717', '-1': '\u2013' }

const pad = (n) => String(n).padStart(2, '0')
const isoLocal = (d) => `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`
const fmtDate = (d) => new Date(d + 'T00:00:00').toLocaleDateString('en-GB', { day: '2-digit', month: 'short' })

export default function TeacherAttendance() {
    const [assignments, setAssignments] = useState([])
    const [assignmentId, setAssignmentId] = useState('')
    const [weeks, setWeeks] = useState(8)
    const [table, setTable] = useState(null)
    const [error, setError] = useState('')
    const [editing, setEditing] = useState(null)      // {col, student} (student null = whole class)
    const [saving, setSaving] = useState(false)
    const scroller = useRef(null)
    const lastKey = useRef('')

    useEffect(() => {
        api('/api/teacher/profile')
            .then((p) => {
                setAssignments(p.assignments)
                if (p.assignments.length) setAssignmentId(String(p.assignments[0].id))
            })
            .catch((e) => setError(e.message))
    }, [])

    const load = useCallback(async () => {
        if (!assignmentId) return
        try {
            const from = isoLocal(new Date(Date.now() - weeks * 7 * 86400000))
            const data = await api(`/api/teacher/attendance?assignmentId=${assignmentId}&from=${from}`)
            setTable(data)
            setError('')
            const key = assignmentId + '|' + weeks
            if (lastKey.current !== key) {              // jump to the latest periods only when the view changes
                lastKey.current = key
                setTimeout(() => { if (scroller.current) scroller.current.scrollLeft = scroller.current.scrollWidth }, 0)
            }
        } catch (e) {
            setError(e.message)
        }
    }, [assignmentId, weeks])

    useEffect(() => { load() }, [load])

    async function apply(status) {
        const col = table.periods[editing.col]
        const ids = editing.student ? [editing.student.studentId] : table.students.map((s) => s.studentId)
        setSaving(true)
        try {
            await api('/api/teacher/attendance', {
                method: 'PUT',
                body: {
                    assignmentId: table.assignmentId,
                    slotId: col.slotId,
                    date: col.date,
                    changes: ids.map((studentId) => ({ studentId, status })),
                },
            })
            setEditing(null)
            await load()
        } catch (e) {
            setError(e.message)
            setEditing(null)
        } finally {
            setSaving(false)
        }
    }

    if (!assignments.length) {
        return <p className="text-center text-slate-500">{error || 'You have no subjects yet.'}</p>
    }

    // header: periods grouped by date
    const dateGroups = []
    table?.periods.forEach((p) => {
        const last = dateGroups[dateGroups.length - 1]
        if (last && last.date === p.date) last.count++
        else dateGroups.push({ date: p.date, count: 1 })
    })
    const editCol = editing && table ? table.periods[editing.col] : null

    return (
        <div className="space-y-3">
            <div className={panel + ' space-y-3'}>
                <div className="grid sm:grid-cols-2 gap-3">
                    <select className={input} value={assignmentId} onChange={(e) => { setTable(null); setAssignmentId(e.target.value) }}>
                        {assignments.map((a) => (
                            <option key={a.id} value={a.id}>
                                {a.moduleName} ({a.groupType === 'MASTER' ? 'M' : 'L'} S{a.semester})
                            </option>
                        ))}
                    </select>
                    <select className={input} value={weeks} onChange={(e) => setWeeks(Number(e.target.value))}>
                        <option value={4}>Last 4 weeks</option>
                        <option value={8}>Last 8 weeks</option>
                        <option value={16}>Last 16 weeks</option>
                        <option value={26}>Last 26 weeks</option>
                    </select>
                </div>
                {table && <p className="text-xs text-slate-500">{table.groupName}</p>}
                <p className="text-xs text-slate-500">
                    <span className="text-green-600 font-bold">{'\u2713'}</span> present{' '}
                    <span className="text-red-600 font-bold">{'\u2717'}</span> absent{' '}
                    <span className="text-slate-400 font-bold">{'\u2013'}</span> nothing recorded. Tap a cell to change it, or tap a time to change the whole class.
                </p>
                {error && <p className="text-red-600 text-sm">{error}</p>}
            </div>

            {!table ? (
                <p className="text-center text-slate-500">Loading...</p>
            ) : table.periods.length === 0 ? (
                <p className="text-center text-slate-500">No periods in this range yet.</p>
            ) : table.students.length === 0 ? (
                <p className="text-center text-slate-500">No students in this group yet.</p>
            ) : (
                <div ref={scroller} className="overflow-x-auto rounded-xl border bg-white">
                    <table className="w-full text-sm border-collapse">
                        <thead>
                        <tr>
                            <th rowSpan={2} className="sticky left-0 z-10 bg-white text-left px-3 py-2 min-w-[150px] border-r">Student</th>
                            {dateGroups.map((g) => (
                                <th key={g.date} colSpan={g.count} className="px-2 py-1 border-l text-center whitespace-nowrap">{fmtDate(g.date)}</th>
                            ))}
                        </tr>
                        <tr>
                            {table.periods.map((p, i) => (
                                <th key={i} className="border-l px-1 py-1 font-normal">
                                    <button onClick={() => setEditing({ col: i, student: null })}
                                            className="text-xs text-blue-600 underline">{hhmm(p.startTime)}</button>
                                </th>
                            ))}
                        </tr>
                        </thead>
                        <tbody>
                        {table.students.map((s) => (
                            <tr key={s.studentId} className="border-t">
                                <td className="sticky left-0 z-10 bg-white px-3 py-1 border-r whitespace-nowrap">{s.lastName} {s.firstName}</td>
                                {s.cells.map((c, i) => (
                                    <td key={i} className="border-l p-1 text-center">
                                        <button onClick={() => setEditing({ col: i, student: s })}
                                                className={`w-full min-w-[28px] h-9 rounded-lg font-bold ${cellStyle[c]}`}>{cellText[c]}</button>
                                    </td>
                                ))}
                            </tr>
                        ))}
                        </tbody>
                        <tfoot>
                        <tr className="border-t bg-slate-50">
                            <td className="sticky left-0 z-10 bg-slate-50 px-3 py-1 text-xs text-slate-500 border-r">Present</td>
                            {table.periods.map((_, i) => (
                                <td key={i} className="border-l text-center text-xs text-slate-500">
                                    {table.students.filter((s) => s.cells[i] === 1).length}/{table.students.length}
                                </td>
                            ))}
                        </tr>
                        </tfoot>
                    </table>
                </div>
            )}

            {editing && editCol && (
                <div className="fixed inset-0 bg-black/40 flex items-end sm:items-center justify-center z-50"
                     onClick={() => setEditing(null)}>
                    <div className="bg-white rounded-t-2xl sm:rounded-2xl p-5 w-full max-w-sm space-y-3"
                         onClick={(e) => e.stopPropagation()}>
                        <p className="font-semibold">
                            {editing.student ? `${editing.student.firstName} ${editing.student.lastName}` : 'Whole class'}
                        </p>
                        <p className="text-sm text-slate-500">
                            {fmtDate(editCol.date)}, {hhmm(editCol.startTime)} - {hhmm(editCol.endTime)}
                        </p>
                        <div className="grid grid-cols-3 gap-2">
                            <button disabled={saving} onClick={() => apply('PRESENT')}
                                    className="bg-green-500 text-white rounded-lg py-2 disabled:opacity-50">Present</button>
                            <button disabled={saving} onClick={() => apply('ABSENT')}
                                    className="bg-red-500 text-white rounded-lg py-2 disabled:opacity-50">Absent</button>
                            <button disabled={saving} onClick={() => apply('EMPTY')}
                                    className="bg-slate-200 text-slate-700 rounded-lg py-2 disabled:opacity-50">Clear</button>
                        </div>
                        <button className="w-full text-sm text-slate-500" onClick={() => setEditing(null)}>Cancel</button>
                    </div>
                </div>
            )}
        </div>
    )
}