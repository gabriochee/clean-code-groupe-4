import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { startReviewSession } from './api'

describe('startReviewSession', () => {
  const fetchMock = vi.fn<typeof fetch>()

  beforeEach(() => {
    fetchMock.mockReset()
    vi.stubGlobal('fetch', fetchMock)
  })

  afterEach(() => {
    vi.unstubAllGlobals()
  })

  it('starts a session without specifying a date', async () => {
    const session = {
      date: '2026-12-20',
      cards: [],
    }

    fetchMock.mockResolvedValueOnce(
      new Response(JSON.stringify(session), { status: 201 })
    )

    const result = await startReviewSession()

    expect(fetchMock).toHaveBeenCalledWith(
      expect.stringMatching(/\/review-sessions$/),
      { method: 'POST' }
    )

    expect(result).toEqual(session)
  })

  it('sends the requested date', async () => {
    fetchMock.mockResolvedValueOnce(
      new Response(
        JSON.stringify({ date: '2026-12-20', cards: [] }),
        { status: 201 }
      )
    )

    await startReviewSession('2026-12-20')

    expect(fetchMock).toHaveBeenCalledWith(
      expect.stringMatching(/\/review-sessions$/),
      expect.objectContaining({
        method: 'POST',
        body: JSON.stringify({ date: '2026-12-20' }),
      })
    )
  })

  it('propagates the error when a session already exists', async () => {
    fetchMock.mockResolvedValueOnce(
      new Response(
        JSON.stringify({ message: 'Session already exists' }),
        { status: 409 }
      )
    )

    await expect(startReviewSession()).rejects.toMatchObject({
      status: 409,
      message: 'Session already exists',
    })
  })
})
