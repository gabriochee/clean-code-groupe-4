import { request } from '../../api/client'
import type { ReviewSession } from './types'

export function startReviewSession(
  date?: string
): Promise<ReviewSession> {
  const options: RequestInit = {
    method: 'POST',
  }

  if (date !== undefined) {
    options.body = JSON.stringify({ date })
  }

  return request<ReviewSession>('/review-sessions', options)
}
