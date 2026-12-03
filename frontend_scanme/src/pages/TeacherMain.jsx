import { useCallback, useEffect, useRef, useState } from 'react'
import { QRCodeSVG } from 'qrcode.react'
import { api } from '../api'
import { hhmm } from '../format'
import { button, panel } from '../ui'

function timeLeft(expiresAt, now) {
    const s = Math.max(0, Math.floor((new Date(expiresAt).getTime() - now) / 1000))
    return `${Math.floor(s / 60)}:${String(s % 60).padStart(2, '0')}`
}

export default function TeacherMain() {
    const [session, setSession] = useState(null)
    const [error, setError] = useState('')
    const [offline, setOffline] = useState(false)
    const [generating, setGenerating] = useState(false)
    const [flash, setFlash] = useState(false)
    const [now, setNow] = useState(Date.now())
    const prev = useRef({ sessionId: null, count: 0 })
    const flashTimer = useRef(null)
    const inFlight = useRef(false)

    // every new state from the server goes through here
    const apply = useCallback((next) => {
        if (next.sessionId && next.sessionId === prev.current.sessionId
            && next.presentCount > prev.current.count) {
            setFlash(true)                                   // someone just scanned
            clearTimeout(flashTimer.current)
            flashTimer.current = setTimeout(() => setFlash(false), 2500)
        }
        prev.current = { sessionId: next.sessionId, count: next.presentCount }
        setSession(next)
    }, [])

    useEffect(() => {
        let alive = true
        async function poll() {
            if (inFlight.current) return
            inFlight.current = true
            try {
                const data = await api('/api/teacher/session/current')
                if (alive) { apply(data); setOffline(false) }
            } catch {
                if (alive) setOffline(true)
            } finally {
                inFlight.current = false
            }
        }
        poll()
        const pollId = setInterval(poll, 1000)
        const tickId = setInterval(() => setNow(Date.now()), 1000)
        return () => {
            alive = false
            clearInterval(pollId)
            clearInterval(tickId)
            clearTimeout(flashTimer.current)
        }
    }, [apply])

    async function generate() {
        setError('')
        setGenerating(true)
        try {
            apply(await api('/api/teacher/session/generate', { method: 'POST' }))
        } catch (e) {
            setError(e.message)
        } finally {
            setGenerating(false)
        }
    }

    if (!session) {
        return <p className="text-center text-slate-500">{offline ? 'Cannot reach the server...' : 'Loading...'}</p>
    }

    const active = session.lessonRunning && session.status === 'ACTIVE' && session.token

    return (
        <div className="max-w-md mx-auto space-y-4">
            {offline && (
                <p className="bg-amber-50 text-amber-700 rounded-lg p-2 text-center text-sm">
                    Connection problem, retrying...
                </p>
            )}

            {!session.lessonRunning ? (
                <div className={panel + ' text-center space-y-2'}>
                    <h1 className="text-xl font-bold">No lesson right now</h1>
                    <p className="text-slate-500 text-sm">
                        The QR code is available during your scheduled periods. This page updates by itself when one starts.
                    </p>
                </div>
            ) : (
                <div className={panel + ' space-y-4'}>
                    <div className="text-center">
                        <h1 className="text-xl font-bold">{session.moduleName}</h1>
                        <p className="text-sm text-slate-500">{session.groupName}</p>
                        <p className="text-sm text-slate-500">{hhmm(session.startTime)} - {hhmm(session.endTime)}</p>
                    </div>

                    {active ? (
                        <>
                            <div className="bg-white p-2 rounded-xl border mx-auto" style={{ maxWidth: 380 }}>
                                <QRCodeSVG value={session.token} size={320} marginSize={2}
                                           style={{ width: '100%', height: 'auto', display: 'block' }} />
                            </div>
                            <div className={'rounded-xl p-3 text-center font-medium transition-colors ' +
                                (flash ? 'bg-green-500 text-white' : 'bg-slate-100 text-slate-700')}>
                                {flash
                                    ? `\u2713 Scanned (${session.presentCount}/${session.totalStudents}) - tell that student to move on`
                                    : `${session.presentCount} / ${session.totalStudents} present`}
                            </div>
                            <p className="text-center text-sm text-slate-500">
                                This QR code stops working in {timeLeft(session.expiresAt, now)}
                            </p>
                        </>
                    ) : (
                        <>
                            <p className="text-center text-sm text-slate-500">
                                The QR code is off. Click when you are in class.
                            </p>
                            <button className={button} onClick={generate} disabled={generating}>
                                {generating ? 'Please wait...' : 'Generate QR code'}
                            </button>
                            {error && <p className="text-red-600 text-sm text-center">{error}</p>}
                        </>
                    )}
                </div>
            )}
        </div>
    )
}