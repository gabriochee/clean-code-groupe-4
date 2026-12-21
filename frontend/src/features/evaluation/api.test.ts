import { afterEach, describe, expect, it, vi } from 'vitest'
import { request } from '../../api/client'
import { evaluateMeasure, getMetrics, reviewCard } from './api'

vi.mock('../../api/client', () => ({ request: vi.fn() }))

const CARD_ID = '3f1c2d4e-0000-4000-8000-000000000001'

describe('evaluation api', () => {
  afterEach(() => {
    vi.mocked(request).mockReset()
  })

  it('gets the metrics', async () => {
    vi.mocked(request).mockResolvedValue([])

    await getMetrics()

    expect(request).toHaveBeenCalledWith('/metrics')
  })

  it('posts the measure to evaluate it', async () => {
    vi.mocked(request).mockResolvedValue({ conformity: 'CONFORM' })

    await evaluateMeasure(CARD_ID, 12)

    expect(request).toHaveBeenCalledWith(`/cards/${CARD_ID}/evaluation`, {
      method: 'POST',
      body: JSON.stringify({ measuredValue: 12 }),
    })
  })

  it('patches the review without waiver by default', async () => {
    vi.mocked(request).mockResolvedValue({})

    await reviewCard(CARD_ID, 12)

    expect(request).toHaveBeenCalledWith(`/cards/${CARD_ID}/review`, {
      method: 'PATCH',
      body: JSON.stringify({ measuredValue: 12, forceConformity: false }),
    })
  })

  it('patches the review with a waiver when conformity is forced', async () => {
    vi.mocked(request).mockResolvedValue({})

    await reviewCard(CARD_ID, 12, true)

    expect(request).toHaveBeenCalledWith(`/cards/${CARD_ID}/review`, {
      method: 'PATCH',
      body: JSON.stringify({ measuredValue: 12, forceConformity: true }),
    })
  })
})
