import { request } from '../../api/client'
import type { Card, CardUserData } from '../../api/types'

export function getCards(tags: string[] = []): Promise<Card[]> {
  const query = new URLSearchParams(tags.map((tag) => ['tags', tag]))
  const queryString = query.size > 0 ? `?${query}` : ''
  return request<Card[]>(`/cards${queryString}`)
}

export function createCard(data: CardUserData): Promise<Card> {
  return request<Card>('/cards', {
    method: 'POST',
    body: JSON.stringify(data),
  })
}
