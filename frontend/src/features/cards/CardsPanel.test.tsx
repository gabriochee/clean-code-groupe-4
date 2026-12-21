import { beforeEach, describe, expect, it, vi } from 'vitest'
import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import type { Card } from '../../api/types'
import { getMetrics } from '../evaluation/api'
import { createCard, getCards } from './api'
import { CardsPanel } from './CardsPanel'

vi.mock('./api', () => ({
  getCards: vi.fn(),
  createCard: vi.fn(),
}))

vi.mock('../evaluation/api', () => ({
  getMetrics: vi.fn(),
}))

const ORDER_CARD: Card = {
  id: 'card-1',
  module: 'src/order/OrderService.ts',
  metric: 'CYCLOMATIC_COMPLEXITY',
  threshold: 10,
  tags: ['back', 'domain'],
  level: 'LEVEL_1',
  lastReviewDate: null,
}

describe('CardsPanel', () => {
  beforeEach(() => {
    vi.mocked(getCards).mockReset().mockResolvedValue([ORDER_CARD])
    vi.mocked(createCard).mockReset()
    vi.mocked(getMetrics).mockReset().mockResolvedValue([
      { code: 'TEST_COVERAGE', label: 'Couverture de test', unit: '%', comparison: 'AT_LEAST' },
    ])
  })

  it('displays the cards with their level', async () => {
    render(<CardsPanel refreshVersion={0} />)

    expect(await screen.findByText('src/order/OrderService.ts')).toBeInTheDocument()
    expect(screen.getByText(/LEVEL_1/)).toBeInTheDocument()
  })

  it('displays a message when there is no card', async () => {
    vi.mocked(getCards).mockResolvedValue([])

    render(<CardsPanel refreshVersion={0} />)

    expect(await screen.findByText('Aucune fiche.')).toBeInTheDocument()
  })

  it('reloads the cards filtered by the searched tags', async () => {
    render(<CardsPanel refreshVersion={0} />)

    await userEvent.type(screen.getByLabelText(/Filtrer par tags/), 'back, front')
    await userEvent.click(screen.getByRole('button', { name: 'Filtrer' }))

    expect(getCards).toHaveBeenLastCalledWith(['back', 'front'])
  })

  it('reloads the cards when the refresh version changes', async () => {
    const { rerender } = render(<CardsPanel refreshVersion={0} />)
    await screen.findByText('src/order/OrderService.ts')

    rerender(<CardsPanel refreshVersion={1} />)

    await vi.waitFor(() => expect(getCards).toHaveBeenCalledTimes(2))
  })

  it('creates a card with the entered data then reloads the list', async () => {
    vi.mocked(createCard).mockResolvedValue(ORDER_CARD)
    render(<CardsPanel refreshVersion={0} />)
    await screen.findByRole('option', { name: 'Couverture de test' })

    await fillAndSubmitForm()

    expect(createCard).toHaveBeenCalledWith({
      module: 'src/payment/PaymentService.ts',
      metric: 'TEST_COVERAGE',
      threshold: 80,
      tags: ['back', 'domain'],
    })
    await vi.waitFor(() => expect(getCards).toHaveBeenCalledTimes(2))
  })

  it('displays the error returned by the API', async () => {
    vi.mocked(createCard).mockRejectedValue(new Error('Threshold must be strictly positive'))
    render(<CardsPanel refreshVersion={0} />)
    await screen.findByRole('option', { name: 'Couverture de test' })

    await fillAndSubmitForm()

    expect(await screen.findByRole('alert')).toHaveTextContent('Threshold must be strictly positive')
  })
})

async function fillAndSubmitForm() {
  await userEvent.type(screen.getByLabelText('Module'), 'src/payment/PaymentService.ts')
  await userEvent.selectOptions(screen.getByLabelText('Métrique'), 'TEST_COVERAGE')
  await userEvent.type(screen.getByLabelText('Seuil'), '80')
  await userEvent.type(screen.getByLabelText(/^Tags/), 'back, domain')
  await userEvent.click(screen.getByRole('button', { name: 'Créer la fiche' }))
}
