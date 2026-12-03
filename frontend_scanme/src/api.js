const KEY = 'scanme_auth'   // stores {token, role, id}

export function getAuth() {
    try { return JSON.parse(localStorage.getItem(KEY)) } catch { return null }
}
export function setAuth(a) { localStorage.setItem(KEY, JSON.stringify(a)) }
export function clearAuth() { localStorage.removeItem(KEY) }

export class ApiError extends Error {
    constructor(status, message, fieldErrors) {
        super(message)
        this.status = status
        this.fieldErrors = fieldErrors
    }
}

function defaultMessage(status) {
    if (status === 401) return 'Please log in again'
    if (status === 403) return "You don't have access to this"
    if (status >= 500) return 'Server error, try again'
    return 'Something went wrong'
}

export async function api(path, { method = 'GET', body } = {}) {
    const auth = getAuth()
    const headers = {}
    if (body !== undefined) headers['Content-Type'] = 'application/json'
    if (auth?.token) headers.Authorization = `Bearer ${auth.token}`

    const res = await fetch(path, {
        method,
        headers,
        body: body !== undefined ? JSON.stringify(body) : undefined,
    })

    let data = null
    const text = await res.text()
    if (text) { try { data = JSON.parse(text) } catch { /* not JSON */ } }

    // expired or broken token on a protected call: back to login
    if (res.status === 401 && auth?.token && !path.startsWith('/api/auth/')) {
        clearAuth()
        window.location.href = '/login'
        throw new ApiError(401, 'Session expired')
    }
    if (!res.ok) throw new ApiError(res.status, data?.message || defaultMessage(res.status), data?.fieldErrors)
    return data
}