import { render, screen } from '@testing-library/react'
import { describe, expect, it } from 'vitest'
import { EvaluationResult } from './EvaluationResult'
import type { Evaluation } from './types'

const MINOR_DEVIATION: Evaluation = {
  measuredValue: 12,
  threshold: 10,
  comparison: 'AT_MOST',
  deviationRate: 0.2,
  conformity: 'MINOR_DEVIATION',
}

describe('EvaluationResult', () => {
  it('shows the conformity, the measure against the threshold and the deviation', () => {
    render(<EvaluationResult evaluation={MINOR_DEVIATION} />)

    expect(screen.getByRole('status')).toBeInTheDocument()
    expect(screen.getByText('Écart mineur')).toBeInTheDocument()
    expect(screen.getByText(/Mesure 12 pour un seuil de au plus 10/)).toBeInTheDocument()
    expect(screen.getByText('Écart : 20.0 %')).toBeInTheDocument()
  })

  it('explains an at-least threshold', () => {
    render(
      <EvaluationResult
        evaluation={{ ...MINOR_DEVIATION, comparison: 'AT_LEAST', measuredValue: 8 }}
      />,
    )

    expect(screen.getByText(/seuil de au moins 10/)).toBeInTheDocument()
  })

  it.each([
    ['CONFORM', 'Conforme'],
    ['MAJOR_DEVIATION', 'Écart majeur'],
  ] as const)('labels the %s conformity', (conformity, label) => {
    render(<EvaluationResult evaluation={{ ...MINOR_DEVIATION, conformity }} />)

    expect(screen.getByText(label)).toBeInTheDocument()
  })
})
