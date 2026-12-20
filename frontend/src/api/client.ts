const DEFAULT_API_BASE_URL = 'http://localhost:8080'
const API_BASE_URL: string = import.meta.env.VITE_API_BASE_URL ?? DEFAULT_API_BASE_URL

export class ApiError extends Error {
  readonly status: number

  constructor(status: number, message: string) {
    super(message)
    this.name = 'ApiError'
    this.status = status
  }
}

export async function request<T>(path: string, init: RequestInit = {}): Promise<T> {
  const response = await fetch(`${API_BASE_URL}${path}`, withJsonContentType(init))

  if (!response.ok) {
    throw new ApiError(response.status, await readErrorMessage(response))
  }
  return response.json()
}

function withJsonContentType(init: RequestInit): RequestInit {
  if (!init.body) {
    return init
  }
  const headers = new Headers(init.headers)
  headers.set('Content-Type', 'application/json')
  return { ...init, headers }
}

async function readErrorMessage(response: Response): Promise<string> {
  const fallbackMessage = `Request failed with status ${response.status}`
  try {
    const error: { message?: string } | null = await response.json()
    return error?.message || fallbackMessage
  } catch {
    return fallbackMessage
  }
}
