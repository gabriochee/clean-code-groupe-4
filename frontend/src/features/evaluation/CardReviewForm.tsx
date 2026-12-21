import { useState, type SyntheticEvent } from 'react'
import type { Card } from '../../api/types'
import { evaluateMeasure, reviewCard } from './api'
import { EvaluationResult } from './EvaluationResult'
import type { Evaluation, ReviewOutcome } from './types'

interface CardReviewFormProps {
  card: Card
  onReviewed: (outcome: ReviewOutcome) => void
}

const INVALID_MEASURE_MESSAGE = 'Saisissez une mesure positive ou nulle.'

export function CardReviewForm({ card, onReviewed }: CardReviewFormProps) {
  const [measure, setMeasure] = useState('')
  const [forceConformity, setForceConformity] = useState(false)
  const [evaluation, setEvaluation] = useState<Evaluation | null>(null)
  const [errorMessage, setErrorMessage] = useState<string | null>(null)
  const [isSubmitting, setIsSubmitting] = useState(false)

  function changeMeasure(value: string) {
    setMeasure(value)
    setEvaluation(null)
  }

  async function runRequest(action: (measuredValue: number) => Promise<void>) {
    const measuredValue = parseMeasure(measure)
    if (measuredValue === null) {
      setErrorMessage(INVALID_MEASURE_MESSAGE)
      return
    }
    setErrorMessage(null)
    setIsSubmitting(true)
    try {
      await action(measuredValue)
    } catch (error) {
      setErrorMessage(error instanceof Error ? error.message : 'Erreur inattendue')
    } finally {
      setIsSubmitting(false)
    }
  }

  function preEvaluate() {
    return runRequest(async (measuredValue) => {
      setEvaluation(await evaluateMeasure(card.id, measuredValue))
    })
  }

  function submitReview(event: SyntheticEvent) {
    event.preventDefault()
    return runRequest(async (measuredValue) => {
      onReviewed(await reviewCard(card.id, measuredValue, forceConformity))
    })
  }

  return (
    <form
      onSubmit={submitReview}
      className="flex flex-col gap-3 rounded border border-gray-300 p-4 text-left"
    >
      <h3 className="font-semibold">{card.module}</h3>
      <p className="text-sm">
        {card.metric}, seuil {card.threshold}
      </p>

      <label className="flex flex-col gap-1 text-sm">
        Mesure
        <input
          type="number"
          min="0"
          step="any"
          value={measure}
          onChange={(event) => changeMeasure(event.target.value)}
          className="rounded border border-gray-400 px-2 py-1"
        />
      </label>

      <label className="flex items-center gap-2 text-sm">
        <input
          type="checkbox"
          checked={forceConformity}
          onChange={(event) => setForceConformity(event.target.checked)}
        />
        Dérogation (considérer la fiche comme conforme)
      </label>

      {evaluation && <EvaluationResult evaluation={evaluation} />}
      {errorMessage && (
        <p role="alert" className="text-sm text-red-700">
          {errorMessage}
        </p>
      )}

      <div className="flex gap-2">
        <button
          type="button"
          onClick={preEvaluate}
          disabled={isSubmitting}
          className="rounded border border-gray-400 px-3 py-1 disabled:opacity-50"
        >
          Pré-évaluer
        </button>
        <button
          type="submit"
          disabled={isSubmitting}
          className="rounded bg-blue-700 px-3 py-1 text-white disabled:opacity-50"
        >
          Valider la revue
        </button>
      </div>
    </form>
  )
}

function parseMeasure(value: string): number | null {
  const measure = Number(value)
  return value.trim() === '' || Number.isNaN(measure) || measure < 0 ? null : measure
}
