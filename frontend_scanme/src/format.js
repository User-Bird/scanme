export const hhmm = (t) => (t ? String(t).slice(0, 5) : '')
export const dayLabel = (d) => d.charAt(0) + d.slice(1).toLowerCase()