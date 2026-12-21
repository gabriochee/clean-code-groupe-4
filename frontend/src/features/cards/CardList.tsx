import type { Card } from '../../api/types'

interface CardListProps {
  cards: Card[]
}

export function CardList({ cards }: CardListProps) {
  if (cards.length === 0) {
    return <p>Aucune fiche.</p>
  }

  return (
    <ul className="space-y-3">
      {cards.map((card) => (
        <li key={card.id} className="rounded-lg border border-slate-200 p-4">
          <p className="font-semibold">{card.module}</p>
          <p>
            {card.metric} · seuil {card.threshold} · {card.level}
          </p>
          {card.tags && card.tags.length > 0 && (
            <p className="text-sm text-slate-500">{card.tags.join(', ')}</p>
          )}
        </li>
      ))}
    </ul>
  )
}
