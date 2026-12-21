import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { createCard, getCards } from './api'

describe('cards api', () => {
  const fetchMock = vi.fn<typeof fetch>()

  beforeEach(() => {
    fetchMock.mockReset()
    fetchMock.mockImplementation(async () => Response.json([]))
    vi.stubGlobal('fetch', fetchMock)
  })

  afterEach(() => {
    vi.unstubAllGlobals()
  })

  it('gets all cards when no tag is given', async () => {
    await getCards()

    expect(fetchMock.mock.calls[0][0]).toMatch(/\/cards$/)
  })

  it('repeats the tags parameter for each searched tag', async () => {
    await getCards(['back', 'domain'])

    expect(fetchMock.mock.calls[0][0]).toMatch(/\/cards\?tags=back&tags=domain$/)
  })

  it('posts the card data and returns the created card', async () => {
    const created = { id: '1', module: 'src/A.ts', metric: 'TEST_COVERAGE', threshold: 80, level: 'LEVEL_1' }
    fetchMock.mockResolvedValueOnce(Response.json(created, { status: 201 }))

    const result = await createCard({ module: 'src/A.ts', metric: 'TEST_COVERAGE', threshold: 80, tags: ['back'] })

    const [url, init] = fetchMock.mock.calls[0]
    expect(url).toMatch(/\/cards$/)
    expect(init?.method).toBe('POST')
    expect(init?.body).toBe(
      JSON.stringify({ module: 'src/A.ts', metric: 'TEST_COVERAGE', threshold: 80, tags: ['back'] }),
    )
    expect(result).toEqual(created)
  })
})
