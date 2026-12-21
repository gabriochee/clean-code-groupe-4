import { describe, expect, it } from 'vitest'
import { parseTags } from './tags'

describe('parseTags', () => {
  it('splits on commas and trims each tag', () => {
    expect(parseTags(' back, domain ,front')).toEqual(['back', 'domain', 'front'])
  })

  it('ignores empty tags', () => {
    expect(parseTags(' , back,, ')).toEqual(['back'])
  })

  it('returns no tag for an empty input', () => {
    expect(parseTags('')).toEqual([])
  })
})
