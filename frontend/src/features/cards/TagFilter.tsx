import { useState } from 'react'
import type { FormEvent } from 'react'
import { parseTags } from './tags'

interface TagFilterProps {
  onFilter: (tags: string[]) => void
}

export function TagFilter({ onFilter }: TagFilterProps) {
  const [input, setInput] = useState('')

  function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    onFilter(parseTags(input))
  }

  return (
    <form onSubmit={handleSubmit} className="flex flex-wrap items-end gap-4">
      <div className="flex flex-col gap-2">
        <label htmlFor="tag-filter">Filtrer par tags (séparés par des virgules)</label>
        <input
          id="tag-filter"
          value={input}
          onChange={(event) => setInput(event.target.value)}
          className="rounded-lg border border-slate-300 p-2"
        />
      </div>
      <button type="submit" className="rounded-lg border border-slate-300 px-4 py-2">
        Filtrer
      </button>
    </form>
  )
}
