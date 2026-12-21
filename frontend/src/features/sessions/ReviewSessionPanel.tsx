import { useState } from 'react'
import type { FormEvent } from 'react'
import { startReviewSession } from './api'
import type { ReviewSession } from './types'
import { CardReviewForm } from '../evaluation/CardReviewForm'
import type { ReviewOutcome } from '../evaluation/types'

interface ReviewSessionPanelProps {
  onReviewed: () => void
}

export function ReviewSessionPanel({
  onReviewed,
}: ReviewSessionPanelProps) {
  const [date, setDate] = useState('')
  const [session, setSession] = useState<ReviewSession | null>(null)
  const [isLoading, setIsLoading] = useState(false)
  const [error, setError] = useState<string | null>(null)

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setIsLoading(true)
    setError(null)

    try {
      const result = await startReviewSession(date || undefined)
      setSession(result)
    } catch (error) {
      setError(
        error instanceof Error
          ? error.message
          : 'Impossible de démarrer la session.'
      )
    } finally {
      setIsLoading(false)
    }
  }

  function handleReviewed(date: string, outcome: ReviewOutcome) {
    setSession((current) => {
      if (!current || current.date !== date) {
        return current
      }

      return {
        ...current,
        cards: current.cards.filter(
          (card) => card.id !== outcome.card.id
        ),
      }
    })

    onReviewed()
  }

  return (
    <section className="space-y-6 rounded-xl border border-slate-200 bg-white p-6">
      <h2 className="text-xl font-semibold text-slate-900">
        Session de révision
      </h2>

      <form onSubmit={handleSubmit} className="flex flex-wrap items-end gap-4">
        <div className="flex flex-col gap-2">
          <label htmlFor="review-date">Date (facultative)</label>
          <input
            id="review-date"
            type="date"
            value={date}
            onChange={(event) => setDate(event.target.value)}
            disabled={isLoading}
            className="rounded-lg border border-slate-300 p-2"
          />
        </div>

        <button
          type="submit"
          disabled={isLoading}
          className="rounded-lg bg-blue-600 px-4 py-2 text-white hover:bg-blue-700 disabled:opacity-50"
        >
          {isLoading ? 'Chargement...' : 'Démarrer la session'}
        </button>
      </form>

      {error && (
        <p role="alert" className="text-red-600">
          {error}
        </p>
      )}

      {session && (
        <div className="space-y-4">
          <p>Session du {session.date}</p>

          {session.cards.length === 0 ? (
            <p>Aucune fiche à réviser.</p>
          ) : (
            <ul className="space-y-3" key={session.date}>
              {session.cards.map((card) => (
                <li key={card.id} className="space-y-2">
                  <p>Niveau : {card.level}</p>

                  <CardReviewForm
                    card={card}
                    onReviewed={(outcome) =>
                      handleReviewed(session.date, outcome)
                    }
                  />
                </li>
              ))}
            </ul>
          )}
        </div>
      )}
    </section>
  )
}
