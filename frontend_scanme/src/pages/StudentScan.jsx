import { useRef, useState } from 'react'
import { Scanner } from '@yudiel/react-qr-scanner'
import { api } from '../api'
import { hhmm } from '../format'
import { button, panel } from '../ui'

const cameraErrors = {
    'insecure-context': 'The camera only works on https:// pages (or localhost).',
    'permission-denied': 'Camera access is blocked. Allow it in your browser settings, then reload.',
    'no-camera': 'No camera was found on this device.',
    'in-use': 'Another app is using the camera.',
}

export default function StudentScan() {
    const [state, setState] = useState('ready')   // ready | sending | success
    const [notice, setNotice] = useState(null)    // {type: 'ok' | 'error', text}
    const [cameraError, setCameraError] = useState('')
    const busy = useRef(false)

    async function onScan(codes) {
        const token = codes?.[0]?.rawValue
        if (!token || busy.current) return
        busy.current = true
        setNotice(null)
        setState('sending')
        try {
            const r = await api('/api/student/scan', { method: 'POST', body: { token } })
            setNotice({ type: 'ok', text: `${r.message}: ${r.moduleName} (${hhmm(r.startTime)} - ${hhmm(r.endTime)})` })
            setState('success')
        } catch (err) {
            setNotice({ type: 'error', text: err.message })
            setTimeout(() => {          // go back to scanning after a short pause
                busy.current = false
                setState('ready')
            }, 2500)
        }
    }

    function again() {
        busy.current = false
        setNotice(null)
        setState('ready')
    }

    return (
        <div className="max-w-md mx-auto space-y-4">
            <div className={panel + ' space-y-3'}>
                <h1 className="text-xl font-bold text-center">Scan the code</h1>

                {state === 'success' ? (
                    <div className="text-center space-y-3 py-6">
                        <div className="text-6xl text-green-600">&#10003;</div>
                        <p className="font-medium text-green-700">{notice?.text}</p>
                        <button className={button} onClick={again}>Scan another code</button>
                    </div>
                ) : cameraError ? (
                    <p className="text-red-600 text-center py-6">{cameraError}</p>
                ) : (
                    <div className="rounded-xl overflow-hidden">
                        <Scanner
                            onScan={onScan}
                            onError={(e) => setCameraError(cameraErrors[e.kind] || e.message)}
                            paused={state !== 'ready'}
                            formats={['qr_code']}
                            constraints={{ facingMode: 'environment' }}
                        />
                    </div>
                )}

                {notice?.type === 'error' && (
                    <p className="bg-red-50 text-red-700 rounded-lg p-3 text-center">{notice.text}</p>
                )}
                {state === 'sending' && <p className="text-center text-slate-500">Checking...</p>}
                {state === 'ready' && !cameraError && (
                    <p className="text-center text-sm text-slate-500">Point the camera at the QR code on the teacher's screen.</p>
                )}
            </div>
        </div>
    )
}