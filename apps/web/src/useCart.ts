import { useState } from 'react'
import type { Product } from './api'

type Quantities = Record<string, number>

function readCart(key: string): Quantities {
	try {
		const stored: Quantities = JSON.parse(localStorage.getItem(key) ?? '{}')
		return Object.fromEntries(Object.entries(stored).filter(([, value]) =>
			typeof value === 'number' && Number.isSafeInteger(value) && value > 0))
	} catch {
		return {}
	}
}

export function useCart(userId: string, products: Product[]) {
	const key = 'minimarket:cart:' + userId
	const [quantities, setQuantities] = useState(() => readCart(key))
	const items = products.filter(product => quantities[product.id] > 0)
	const count = items.reduce((sum, product) => sum + quantities[product.id], 0)
	const total = items.reduce((sum, product) => sum + product.priceMinor * quantities[product.id], 0)

	function change(id: string, quantity: number) {
		const next = { ...quantities }
		if (quantity > 0) next[id] = quantity
		else delete next[id]
		setQuantities(next)
		try {
			localStorage.setItem(key, JSON.stringify(next))
		} catch {
			// The cart remains usable in memory when browser storage is unavailable.
		}
	}

	return { items, count, total, quantities, change }
}
