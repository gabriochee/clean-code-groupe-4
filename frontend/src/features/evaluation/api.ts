import { request } from '../../api/client'
import type { Metric } from '../../api/types'
import type { Evaluation, ReviewOutcome } from './types'

export function getMetrics(): Promise<Metric[]> {
  return request<Metric[]>('/metrics')
}

export function evaluateMeasure(
  cardId: string,
  measuredValue: number,
): Promise<Evaluation> {
  return request<Evaluation>(`/cards/${cardId}/evaluation`, {
    method: 'POST',
    body: JSON.stringify({ measuredValue }),
  })
}

export function reviewCard(
  cardId: string,
  measuredValue: number,
  forceConformity = false,
): Promise<ReviewOutcome> {
  return request<ReviewOutcome>(`/cards/${cardId}/review`, {
    method: 'PATCH',
    body: JSON.stringify({ measuredValue, forceConformity }),
  })
}
