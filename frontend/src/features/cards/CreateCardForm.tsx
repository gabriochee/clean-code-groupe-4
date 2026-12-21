import { useState } from 'react'
import type { FormEvent } from 'react'
import type { CardUserData, Metric, MetricCode } from '../../api/types'
import { parseTags } from './tags'

interface CreateCardFormProps {
  metrics: Metric[]
  onCreate: (data: CardUserData) => Promise<void>
}

export function CreateCardForm({ metrics, onCreate }: CreateCardFormProps) {
  const [module, setModule] = useState('')
  const [metric, setMetric] = useState('')
  const [threshold, setThreshold] = useState('')
  const [tags, setTags] = useState('')
  const [isSubmitting, setIsSubmitting] = useState(false)

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setIsSubmitting(true)
    try {
      await onCreate({
        module,
        metric: metric as MetricCode,
        threshold: Number(threshold),
        tags: parseTags(tags),
      })
      resetFields()
    } finally {
      setIsSubmitting(false)
    }
  }

  function resetFields() {
    setModule('')
    setThreshold('')
    setTags('')
  }

  return (
    <form onSubmit={handleSubmit} className="grid gap-4 sm:grid-cols-2">
      <div className="flex flex-col gap-2">
        <label htmlFor="card-module">Module</label>
        <input
          id="card-module"
          value={module}
          onChange={(event) => setModule(event.target.value)}
          placeholder="src/order/OrderService.ts"
          required
          className="rounded-lg border border-slate-300 p-2"
        />
      </div>

      <div className="flex flex-col gap-2">
        <label htmlFor="card-metric">Métrique</label>
        <select
          id="card-metric"
          value={metric}
          onChange={(event) => setMetric(event.target.value)}
          required
          className="rounded-lg border border-slate-300 p-2"
        >
          <option value="">Choisir une métrique</option>
          {metrics.map((option) => (
            <option key={option.code} value={option.code}>
              {option.label}
            </option>
          ))}
        </select>
      </div>

      <div className="flex flex-col gap-2">
        <label htmlFor="card-threshold">Seuil</label>
        <input
          id="card-threshold"
          type="number"
          min="0"
          step="any"
          value={threshold}
          onChange={(event) => setThreshold(event.target.value)}
          required
          className="rounded-lg border border-slate-300 p-2"
        />
      </div>

      <div className="flex flex-col gap-2">
        <label htmlFor="card-tags">Tags (séparés par des virgules)</label>
        <input
          id="card-tags"
          value={tags}
          onChange={(event) => setTags(event.target.value)}
          placeholder="back, domain"
          className="rounded-lg border border-slate-300 p-2"
        />
      </div>

      <button
        type="submit"
        disabled={isSubmitting}
        className="rounded-lg bg-blue-600 px-4 py-2 text-white hover:bg-blue-700 disabled:opacity-50 sm:col-span-2"
      >
        {isSubmitting ? 'Création...' : 'Créer la fiche'}
      </button>
    </form>
  )
}
