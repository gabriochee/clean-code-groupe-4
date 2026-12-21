import { useEffect, useState } from 'react'
import type { Card, CardUserData, Metric } from '../../api/types'
import { getMetrics } from '../evaluation/api'
import { createCard, getCards } from './api'
import { CardList } from './CardList'
import { CreateCardForm } from './CreateCardForm'
import { errorMessage } from './errorMessage'
import { TagFilter } from './TagFilter'

interface CardsPanelProps {
  refreshVersion: number
}

export function CardsPanel({ refreshVersion }: CardsPanelProps) {
  const [cards, setCards] = useState<Card[]>([])
  const [metrics, setMetrics] = useState<Metric[]>([])
  const [searchedTags, setSearchedTags] = useState<string[]>([])
  const [error, setError] = useState<string | null>(null)
  const [reloadCount, setReloadCount] = useState(0)

  useEffect(() => {
    let isCurrentRequest = true
    getCards(searchedTags)
      .then((loadedCards) => {
        if (isCurrentRequest) {
          setCards(loadedCards)
        }
      })
      .catch((loadError) => setError(errorMessage(loadError, 'Impossible de charger les fiches.')))
    return () => {
      isCurrentRequest = false
    }
  }, [searchedTags, refreshVersion, reloadCount])

  useEffect(() => {
    getMetrics()
      .then(setMetrics)
      .catch((loadError) => setError(errorMessage(loadError, 'Impossible de charger les métriques.')))
  }, [])

  async function handleCreate(data: CardUserData) {
    setError(null)
    try {
      await createCard(data)
      setReloadCount((count) => count + 1)
    } catch (createError) {
      setError(errorMessage(createError, 'Impossible de créer la fiche.'))
    }
  }

  return (
    <section className="space-y-6 rounded-xl border border-slate-200 bg-white p-6">
      <h2 className="text-xl font-semibold text-slate-900">Fiches de revue</h2>

      <CreateCardForm metrics={metrics} onCreate={handleCreate} />

      {error && (
        <p role="alert" className="text-red-600">
          {error}
        </p>
      )}

      <TagFilter onFilter={setSearchedTags} />
      <CardList cards={cards} />
    </section>
  )
}
