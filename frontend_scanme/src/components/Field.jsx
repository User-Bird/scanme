import { input } from '../ui'

export default function Field({ label, error, ...props }) {
    return (
        <label className="block">
            <span className="text-sm text-slate-600">{label}</span>
            <input className={input} {...props} />
            {error && <span className="text-red-600 text-xs">{error}</span>}
        </label>
    )
}