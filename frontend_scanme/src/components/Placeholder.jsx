export default function Placeholder({ title, note }) {
    return (
        <div className="bg-white rounded-2xl shadow p-6 text-center">
            <h1 className="text-xl font-bold mb-2">{title}</h1>
            <p className="text-slate-500 text-sm">{note}</p>
        </div>
    )
}