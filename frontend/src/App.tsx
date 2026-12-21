import { ReviewSessionPanel } from './features/sessions/ReviewSessionPanel'

function App() {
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
        <ReviewSessionPanel />
      </main>
    </div>
  )
}

export default App
