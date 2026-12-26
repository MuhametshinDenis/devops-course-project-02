import type { useCart } from './useCart'
import { Minus, Plus, ShoppingBag, Trash2 } from 'lucide-react'
import { Button } from './components/ui/button'
import { Sheet, SheetContent, SheetDescription, SheetHeader, SheetTitle } from './components/ui/sheet'
import { ProductImage } from './product'
import { price } from './price'

type Cart = ReturnType<typeof useCart>

export function CartSheet({ cart, open, onClose }: { cart: Cart; open: boolean; onClose: () => void }) {
	return (
		<Sheet open={open} onOpenChange={value => !value && onClose()}>
			<SheetContent className="cart-panel">
				<SheetHeader>
					<SheetTitle>Корзина</SheetTitle>
					<SheetDescription className="sr-only">Товары и итоговая стоимость</SheetDescription>
				</SheetHeader>
				{cart.count === 0 ? (
					<div className="empty"><ShoppingBag /><h2>Корзина пуста</h2>
						<Button variant="outline" onClick={onClose}>Перейти к каталогу</Button>
					</div>
				) : <>
					<div className="cart-list">
						{cart.items.map(product => {
							const quantity = cart.quantities[product.id]
							return <div key={product.id} className="cart-row">
								<ProductImage key={product.imageUrl} product={product} />
								<div className="cart-item">
									<h3>{product.name}</h3>
									<strong>{price(product.priceMinor * quantity)}</strong>
									<div className="cart-controls">
										<Button variant="outline" size="icon-sm" aria-label="Уменьшить количество"
											onClick={() => cart.change(product.id, quantity - 1)}><Minus /></Button>
										<span>{quantity}</span>
										<Button variant="outline" size="icon-sm" aria-label="Увеличить количество"
											onClick={() => cart.change(product.id, quantity + 1)}><Plus /></Button>
										<Button variant="ghost" size="icon-sm" aria-label="Убрать из корзины"
											onClick={() => cart.change(product.id, 0)}><Trash2 /></Button>
									</div>
								</div>
							</div>
						})}
					</div>
					<div className="cart-summary">
						<div><span>Итого</span><strong>{price(cart.total)}</strong></div>
						<Button className="primary" onClick={onClose}>Продолжить покупки</Button>
					</div>
				</>}
			</SheetContent>
		</Sheet>
	)
}
