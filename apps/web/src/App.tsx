import { lazy, Suspense } from 'react'
import { useQuery } from '@tanstack/react-query'
import { LoaderCircle } from 'lucide-react'
import { api, errorMessage, sessionKey } from './api'
import { Auth } from './Auth'
import { Button } from './components/ui/button'
import './market.css'

const Catalog = lazy(() => import('./Catalog'))
const loading = <div className="centered"><LoaderCircle className="animate-spin" aria-label="Загрузка" /></div>

export default function App() {
	const session = useQuery({ queryKey: sessionKey, queryFn: ({ signal }) => api.me(signal) })
	if (session.isPending) return loading
	if (session.data === undefined) return (
		<div className="centered">
			<p role="alert">{errorMessage(session.error)}</p>
			<Button onClick={() => session.refetch()}>Повторить</Button>
		</div>
	)
	if (!session.data) return <Auth />
	return <Suspense fallback={loading}><Catalog key={session.data.id} user={session.data} /></Suspense>
}
