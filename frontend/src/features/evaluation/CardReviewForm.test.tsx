import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { afterEach, describe, expect, it, vi } from 'vitest'
import { ApiError } from '../../api/client'
import type { Card } from '../../api/types'
import { evaluateMeasure, reviewCard } from './api'
import { CardReviewForm } from './CardReviewForm'
import type { Evaluation, ReviewOutcome } from './types'

vi.mock('./api', () => ({ evaluateMeasure: vi.fn(), reviewCard: vi.fn() }))

const CARD: Card = {
  id: '3f1c2d4e-0000-4000-8000-000000000001',
  module: 'src/order/OrderService.ts',
  metric: 'CYCLOMATIC_COMPLEXITY',
  threshold: 10,
  level: 'LEVEL_1',
}

const MINOR_EVALUATION: Evaluation = {
  measuredValue: 12,
  threshold: 10,
  comparison: 'AT_MOST',
  deviationRate: 0.2,
  conformity: 'MINOR_DEVIATION',
}

const OUTCOME: ReviewOutcome = {
  card: CARD,
  evaluation: MINOR_EVALUATION,
  previousLevel: 'LEVEL_1',
  waived: false,
}

function renderForm(onReviewed = vi.fn()) {
  render(<CardReviewForm card={CARD} onReviewed={onReviewed} />)
  return { onReviewed, user: userEvent.setup() }
}

describe('CardReviewForm', () => {
  afterEach(() => {
    vi.resetAllMocks()
  })

  it('pre-evaluates a measure and shows the comparison without reviewing', async () => {
    vi.mocked(evaluateMeasure).mockResolvedValue(MINOR_EVALUATION)
    const { user, onReviewed } = renderForm()

    await user.type(screen.getByLabelText('Mesure'), '12')
    await user.click(screen.getByRole('button', { name: 'Pré-évaluer' }))

    expect(evaluateMeasure).toHaveBeenCalledWith(CARD.id, 12)
    expect(await screen.findByText('Écart mineur')).toBeInTheDocument()
    expect(reviewCard).not.toHaveBeenCalled()
    expect(onReviewed).not.toHaveBeenCalled()
  })

  it('submits the review and notifies the parent after success', async () => {
    vi.mocked(reviewCard).mockResolvedValue(OUTCOME)
    const { user, onReviewed } = renderForm()

    await user.type(screen.getByLabelText('Mesure'), '12')
    await user.click(screen.getByRole('button', { name: 'Valider la revue' }))

    expect(reviewCard).toHaveBeenCalledWith(CARD.id, 12, false)
    expect(onReviewed).toHaveBeenCalledWith(OUTCOME)
  })

  it('forces the conformity when the waiver is checked', async () => {
    vi.mocked(reviewCard).mockResolvedValue({ ...OUTCOME, waived: true })
    const { user } = renderForm()

    await user.type(screen.getByLabelText('Mesure'), '50')
    await user.click(screen.getByLabelText(/Dérogation/))
    await user.click(screen.getByRole('button', { name: 'Valider la revue' }))

    expect(reviewCard).toHaveBeenCalledWith(CARD.id, 50, true)
  })

  it('does not call the server without a valid measure', async () => {
    const { user, onReviewed } = renderForm()

    await user.click(screen.getByRole('button', { name: 'Valider la revue' }))

    expect(await screen.findByRole('alert')).toHaveTextContent('mesure positive ou nulle')
    expect(reviewCard).not.toHaveBeenCalled()
    expect(onReviewed).not.toHaveBeenCalled()
  })

  it('shows the server error and does not notify the parent', async () => {
    vi.mocked(reviewCard).mockRejectedValue(
      new ApiError(400, 'Card is not pending in this review session'),
    )
    const { user, onReviewed } = renderForm()

    await user.type(screen.getByLabelText('Mesure'), '12')
    await user.click(screen.getByRole('button', { name: 'Valider la revue' }))

    expect(await screen.findByRole('alert')).toHaveTextContent(
      'Card is not pending in this review session',
    )
    expect(onReviewed).not.toHaveBeenCalled()
  })

  it('hides a stale pre-evaluation when the measure changes', async () => {
    vi.mocked(evaluateMeasure).mockResolvedValue(MINOR_EVALUATION)
    const { user } = renderForm()
    await user.type(screen.getByLabelText('Mesure'), '12')
    await user.click(screen.getByRole('button', { name: 'Pré-évaluer' }))
    await screen.findByText('Écart mineur')

    await user.type(screen.getByLabelText('Mesure'), '5')

    expect(screen.queryByText('Écart mineur')).not.toBeInTheDocument()
  })
})
