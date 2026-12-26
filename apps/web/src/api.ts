import { MutationCache, QueryCache, QueryClient } from '@tanstack/react-query'
import axios from 'axios'

export type User = { id: string; email: string; role: 'CUSTOMER' | 'ADMIN' }
export type ProductInput = { name: string; description: string; priceMinor: number; imageUrl: string | null }
export type Product = ProductInput & { id: string }
export type AuthMode = 'sign-in' | 'sign-up' | 'init'
type Credentials = { email: string; password: string }

const http = axios.create({ baseURL: '/api', withCredentials: true, timeout: 15000 })
export const sessionKey = ['me'] as const
export const productsKey = ['products'] as const

export function status(error: unknown) {
	return axios.isAxiosError(error) ? error.response?.status : undefined
}

export function errorMessage(error: unknown) {
	switch (status(error)) {
		case 400: return 'Проверьте введённые данные.'
		case 401: return 'Сессия истекла. Войдите снова.'
		case 403: return 'Недостаточно прав для этого действия.'
		case 404: return 'Товар больше недоступен.'
		default: return 'Не удалось выполнить запрос. Проверьте соединение и попробуйте снова.'
	}
}

export function setSession(user: User | null) {
	queryClient.setQueryData(sessionKey, user)
	queryClient.removeQueries({ queryKey: productsKey })
}

function checkSession(error: unknown) {
	if (status(error) === 401 && queryClient.getQueryData(sessionKey)) setSession(null)
}

export const queryClient = new QueryClient({
	queryCache: new QueryCache({ onError: checkSession }),
	mutationCache: new MutationCache({ onError: checkSession }),
	defaultOptions: {
		queries: {
			retry: (attempt, error) => attempt < 1 && (status(error) ?? 500) >= 500,
			staleTime: 30_000,
		},
	},
})

export const api = {
	async me(signal: AbortSignal) {
		try {
			return (await http.get<User>('/me', { signal })).data
		} catch (error) {
			if (status(error) === 401) return null
			throw error
		}
	},
	async authenticate(mode: AuthMode, credentials: Credentials) {
		if (mode === 'init') await http.post('/init', credentials)
		const route = mode === 'sign-up' ? '/auth/sign-up' : '/auth/sign-in'
		return (await http.post<User>(route, credentials)).data
	},
	async signOut() {
		await http.post('/auth/sign-out')
	},
	async products(signal: AbortSignal) {
		return (await http.get<Product[]>('/products', { signal })).data
	},
	async product(id: string, signal: AbortSignal) {
		return (await http.get<Product>('/products/' + id, { signal })).data
	},
	async save(input: ProductInput, id?: string) {
		return id ? (await http.patch<Product>('/products/' + id, input)).data
			: (await http.post<Product>('/products', input)).data
	},
	async remove(id: string) {
		await http.delete('/products/' + id)
	},
}
