import { describe, expect, it, vi } from 'vitest'
import { render, screen } from '@testing-library/react'
import App from './App'

vi.mock('./features/cards/api', () => ({
  getCards: vi.fn().mockResolvedValue([]),
  createCard: vi.fn(),
}))

vi.mock('./features/evaluation/api', () => ({
  getMetrics: vi.fn().mockResolvedValue([]),
  evaluateMeasure: vi.fn(),
  reviewCard: vi.fn(),
}))

describe('App', () => {
  it('displays both application panels', async () => {
    render(<App />)

    expect(
      screen.getByRole('heading', { name: 'Fiches de revue' })
    ).toBeInTheDocument()

    expect(
      screen.getByRole('heading', { name: 'Session de révision' })
    ).toBeInTheDocument()

    expect(
      await screen.findByText('Aucune fiche.')
    ).toBeInTheDocument()
  })
})
