import { describe, expect, it } from 'vitest'
import { render, screen } from '@testing-library/react'
import App from './App'

describe('App', () => {
  it('displays the review session panel', () => {
    render(<App />)

    expect(
      screen.getByRole('heading', {
        name: 'Session de révision',
      })
    ).toBeInTheDocument()
  })
})
