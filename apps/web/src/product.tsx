import { useState } from 'react'
import { Package } from 'lucide-react'
import type { Product } from './api'

export function ProductImage({ product }: { product: Product }) {
	const [failed, setFailed] = useState(false)
	return (
		<div className="product-image">
			{product.imageUrl && !failed
				? <img src={product.imageUrl} alt={product.name} loading="lazy" onError={() => setFailed(true)} />
				: <Package aria-label="Нет изображения" />}
		</div>
	)
}
