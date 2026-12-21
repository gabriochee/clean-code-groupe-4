import { afterEach, describe, expect, it, vi } from 'vitest'
import { ApiError, request } from './client'

function stubFetch(response: Response) {
  const fetchStub = vi.fn<typeof fetch>().mockResolvedValue(response)
  vi.stubGlobal('fetch', fetchStub)
  return fetchStub
}

describe('request', () => {
  afterEach(() => {
    vi.unstubAllGlobals()
  })

  it('returns the JSON body of a successful response', async () => {
    stubFetch(Response.json([{ id: '1' }]))

    expect(await request('/cards')).toEqual([{ id: '1' }])
  })

  it('declares a JSON content type when a body is sent', async () => {
    const fetchStub = stubFetch(Response.json({}, { status: 201 }))

    await request('/cards', { method: 'POST', body: '{}' })

    const headers = new Headers(fetchStub.mock.calls[0][1]?.headers)
    expect(headers.get('Content-Type')).toBe('application/json')
  })

  it('exposes the status and the message sent by the server', async () => {
    stubFetch(Response.json({ message: 'Tag must not be blank' }, { status: 400 }))

    await expect(request('/cards')).rejects.toEqual(new ApiError(400, 'Tag must not be blank'))
  })

  it.each([
    ['an empty body', null],
    ['a body that is not JSON', '<html></html>'],
    ['a JSON body without message', '{}'],
  ])('uses a fallback message for %s', async (_description, body) => {
    stubFetch(new Response(body, { status: 404 }))

    await expect(request('/cards/1')).rejects.toMatchObject({
      status: 404,
      message: 'Request failed with status 404',
    })
  })
})
