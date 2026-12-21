import type { Conformity, Evaluation } from './types'

const CONFORMITY_LABELS: Record<Conformity, string> = {
  CONFORM: 'Conforme',
  MINOR_DEVIATION: 'Écart mineur',
  MAJOR_DEVIATION: 'Écart majeur',
}

const CONFORMITY_STYLES: Record<Conformity, string> = {
  CONFORM: 'border-green-600 bg-green-50 text-green-900',
  MINOR_DEVIATION: 'border-amber-600 bg-amber-50 text-amber-900',
  MAJOR_DEVIATION: 'border-red-600 bg-red-50 text-red-900',
}

const COMPARISON_LABELS = {
  AT_LEAST: 'au moins',
  AT_MOST: 'au plus',
} as const

interface EvaluationResultProps {
  evaluation: Evaluation
}

export function EvaluationResult({ evaluation }: EvaluationResultProps) {
  const deviationPercentage = (evaluation.deviationRate * 100).toFixed(1)

  return (
    <div
      role="status"
      className={`rounded border p-3 text-left text-sm ${CONFORMITY_STYLES[evaluation.conformity]}`}
    >
      <p className="font-semibold">{CONFORMITY_LABELS[evaluation.conformity]}</p>
      <p>
        Mesure {evaluation.measuredValue} pour un seuil de{' '}
        {COMPARISON_LABELS[evaluation.comparison]} {evaluation.threshold}
      </p>
      <p>Écart : {deviationPercentage} %</p>
    </div>
  )
}
