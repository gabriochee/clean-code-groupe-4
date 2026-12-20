import { beforeEach, describe, expect, it, vi } from 'vitest'
import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { ReviewSessionPanel } from './ReviewSessionPanel'
import { startReviewSession } from './api'

vi.mock('./api', () => ({
  startReviewSession: vi.fn(),
}))

describe('ReviewSessionPanel', () => {
  beforeEach(() => {
    vi.mocked(startReviewSession).mockReset()
  })

  it('displays the cards returned by the session', async () => {
    vi.mocked(startReviewSession).mockResolvedValue({
      date: '2026-12-20',
      cards: [
        {
          id: 'card-1',
          module: 'src/OrderService.java',
          metric: 'TEST_COVERAGE',
          threshold: 80,
          level: 'LEVEL_1',
        },
      ],
    })

    render(<ReviewSessionPanel />)

    await userEvent.click(
      screen.getByRole('button', { name: 'Démarrer la session' })
    )

    expect(
      await screen.findByText('src/OrderService.java')
    ).toBeInTheDocument()
  })

  it('displays a message when no cards are due', async () => {
    vi.mocked(startReviewSession).mockResolvedValue({
      date: '2026-12-20',
      cards: [],
    })

    render(<ReviewSessionPanel />)

    await userEvent.click(
      screen.getByRole('button', { name: 'Démarrer la session' })
    )

    expect(
      await screen.findByText('Aucune fiche à réviser.')
    ).toBeInTheDocument()
  })

  it('displays an API error', async () => {
    vi.mocked(startReviewSession).mockRejectedValue(
      new Error('Une session existe déjà.')
    )

    render(<ReviewSessionPanel />)

    await userEvent.click(
      screen.getByRole('button', { name: 'Démarrer la session' })
    )

    expect(await screen.findByRole('alert'))
      .toHaveTextContent('Une session existe déjà.')
  })
})
