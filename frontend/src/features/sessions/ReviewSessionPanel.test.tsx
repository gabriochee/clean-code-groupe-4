import { beforeEach, describe, expect, it, vi } from 'vitest'
import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { ReviewSessionPanel } from './ReviewSessionPanel'
import { startReviewSession } from './api'
import { reviewCard } from '../evaluation/api'
import type { Card } from '../../api/types'

vi.mock('./api', () => ({
  startReviewSession: vi.fn(),
}))

vi.mock('../evaluation/api', () => ({
  evaluateMeasure: vi.fn(),
  reviewCard: vi.fn(),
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

    render(<ReviewSessionPanel onReviewed={vi.fn()} />)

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

    render(<ReviewSessionPanel onReviewed={vi.fn()} />)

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

    render(<ReviewSessionPanel onReviewed={vi.fn()} />)

    await userEvent.click(
      screen.getByRole('button', { name: 'Démarrer la session' })
    )

    expect(await screen.findByRole('alert'))
      .toHaveTextContent('Une session existe déjà.')
  })

  it('removes a card after a successful review', async () => {
    const card: Card = {
      id: 'card-1',
      module: 'src/OrderService.java',
      metric: 'TEST_COVERAGE',
      threshold: 80,
      level: 'LEVEL_1',
    }

    vi.mocked(startReviewSession).mockResolvedValue({
      date: '2026-12-21',
      cards: [card],
    })

    vi.mocked(reviewCard).mockResolvedValue({
      card: { ...card, level: 'LEVEL_2' },
      evaluation: {
        measuredValue: 90,
        threshold: 80,
        comparison: 'AT_LEAST',
        deviationRate: 0,
        conformity: 'CONFORM',
      },
      previousLevel: 'LEVEL_1',
      waived: false,
    })

    const onReviewed = vi.fn()
    render(<ReviewSessionPanel onReviewed={onReviewed} />)

    const user = userEvent.setup()

    await user.click(
      screen.getByRole('button', { name: 'Démarrer la session' })
    )

    await user.type(await screen.findByLabelText('Mesure'), '90')

    await user.click(
      screen.getByRole('button', { name: 'Valider la revue' })
    )

    expect(
      await screen.findByText('Aucune fiche à réviser.')
    ).toBeInTheDocument()

    expect(onReviewed).toHaveBeenCalledTimes(1)
  })
})
