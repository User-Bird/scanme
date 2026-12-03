import { useEffect, useState } from 'react'
import { api } from '../api'
import { hhmm, dayLabel } from '../format'
import { panel } from '../ui'

const hours = (h) => (Number.isInteger(h) ? `${h} h` : `${h.toFixed(1)} h`)

export default function StudentAbsences() {
    const [data, setData] = useState(null)
    const [error, setError] = useState('')

    useEffect(() => {
        api('/api/student/absences').then(setData).catch((e) => setError(e.message))
    }, [])

    if (!data) return <p className="text-center text-slate-500">{error || 'Loading...'}</p>

    return (
        <div className="max-w-md mx-auto space-y-4">
            <div className={panel + ' text-center'}>
                <p className="text-sm text-slate-500">Total hours absent</p>
                <p className={'text-4xl font-bold ' + (data.totalAbsentHours > 0 ? 'text-red-600' : 'text-green-600')}>
                    {hours(data.totalAbsentHours)}
                </p>
            </div>

            {data.modules.length === 0 && (
                <p className="text-center text-slate-500">No modules for your group yet.</p>
            )}

            {data.modules.map((m) => (
                <div key={m.moduleId} className={panel + ' space-y-2'}>
                    <div className="flex items-center justify-between">
                        <h2 className="font-semibold">{m.moduleName}</h2>
                        <span className={'text-sm font-medium px-2 py-1 rounded-full ' +
                            (m.absentHours > 0 ? 'bg-red-100 text-red-700' : 'bg-green-100 text-green-700')}>
              {hours(m.absentHours)}
            </span>
                    </div>
                    {m.periods.length === 0 ? (
                        <p className="text-sm text-slate-500">No absences.</p>
                    ) : (
                        <ul className="text-sm space-y-1">
                            {m.periods.map((p, i) => (
                                <li key={i} className="flex justify-between border-t pt-1">
                                    <span>{p.date} {dayLabel(p.dayOfWeek)}</span>
                                    <span className="text-slate-500">{hhmm(p.startTime)} - {hhmm(p.endTime)}</span>
                                </li>
                            ))}
                        </ul>
                    )}
                </div>
            ))}
        </div>
    )
}