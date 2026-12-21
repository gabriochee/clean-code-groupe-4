import { useState } from 'react'
import { CardsPanel } from './features/cards/CardsPanel'
import { ReviewSessionPanel } from './features/sessions/ReviewSessionPanel'

function App() {
  const [refreshVersion, setRefreshVersion] = useState(0)

  function handleReviewed() {
    setRefreshVersion((version) => version + 1)
  }

  return (
    <div className="min-h-screen bg-slate-50 text-slate-900">
      <header className="border-b border-slate-200 bg-white">
        <div className="mx-auto max-w-6xl px-6 py-5">
          <h1 className="text-2xl font-bold">
            Revue espacée
          </h1>
        </div>
      </header>

      <main className="mx-auto max-w-6xl space-y-6 px-6 py-8">
        <CardsPanel refreshVersion={refreshVersion} />
        <ReviewSessionPanel onReviewed={handleReviewed} />
      </main>
    </div>
  )
}

export default App
