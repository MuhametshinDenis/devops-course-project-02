import { useState } from 'react'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { ChevronDown, LoaderCircle, LogOut, PackageOpen, Pencil, Plus, Search, ShoppingBag, Trash2, UserRound, X } from 'lucide-react'
import { toast } from 'sonner'
import { api, errorMessage, productsKey, setSession, status, type Product, type User } from './api'
import { Brand } from './Auth'
import { CartSheet } from './Cart'
import { useCart } from './useCart'
import { ProductEditor } from './ProductEditor'
import { ProductImage } from './product'
import { price } from './price'
import { Button } from './components/ui/button'
import { Dialog, DialogContent, DialogDescription, DialogTitle } from './components/ui/dialog'
import { DropdownMenu, DropdownMenuContent, DropdownMenuItem, DropdownMenuLabel, DropdownMenuSeparator, DropdownMenuTrigger } from './components/ui/dropdown-menu'
import { Input } from './components/ui/input'
import { NativeSelect, NativeSelectOption } from './components/ui/native-select'

type Modal = { type: 'create' } | { type: 'view' | 'edit' | 'delete'; product: Product }

function Account({ user }: { user: User }) {
	const logout = useMutation({
		mutationFn: api.signOut,
		onSuccess: () => setSession(null),
		onError: error => toast.error(errorMessage(error)),
	})
	return (
		<DropdownMenu>
			<DropdownMenuTrigger asChild>
				<Button variant="ghost" className="account" aria-label="Меню профиля">
					<UserRound /><span>{user.email}</span><ChevronDown />
				</Button>
			</DropdownMenuTrigger>
			<DropdownMenuContent align="end" className="w-64 p-2">
				<DropdownMenuLabel className="break-all">{user.email}
					<div className="mt-1 text-xs font-normal text-muted-foreground">
						{user.role === 'ADMIN' ? 'Администратор' : 'Покупатель'}
					</div>
				</DropdownMenuLabel>
				<DropdownMenuSeparator />
				<DropdownMenuItem disabled={logout.isPending} onSelect={() => logout.mutate()}>
					<LogOut />Выйти
				</DropdownMenuItem>
			</DropdownMenuContent>
		</DropdownMenu>
	)
}

function ProductDetails({ id, onAdd }: { id: string; onAdd: (product: Product) => void }) {
	const client = useQueryClient()
	const detail = useQuery({
		queryKey: [...productsKey, id],
		queryFn: ({ signal }) => api.product(id, signal),
	})
	if (!detail.data) return (
		<DialogContent className="modal">
			<DialogTitle>Карточка товара</DialogTitle>
			<DialogDescription>{detail.isPending ? 'Загрузка…' : errorMessage(detail.error)}</DialogDescription>
			{detail.isError && <Button onClick={() => {
				if (status(detail.error) === 404) client.invalidateQueries({ queryKey: productsKey })
				detail.refetch()
			}}>Повторить</Button>}
		</DialogContent>
	)
	const product = detail.data
	return (
		<DialogContent className="modal details">
			<ProductImage product={product} key={product.imageUrl} />
			<div className="details-body">
				<DialogTitle>{product.name}</DialogTitle>
				<DialogDescription>{product.description}</DialogDescription>
				<strong>{price(product.priceMinor)}</strong>
				<Button className="primary" onClick={() => onAdd(product)}><ShoppingBag />В корзину</Button>
			</div>
		</DialogContent>
	)
}

export default function Catalog({ user }: { user: User }) {
	const [search, setSearch] = useState('')
	const [sort, setSort] = useState('newest')
	const [modal, setModal] = useState<Modal | null>(null)
	const [cartOpen, setCartOpen] = useState(false)
	const catalog = useQuery({ queryKey: productsKey, queryFn: ({ signal }) => api.products(signal) })
	const products = catalog.data ?? []
	const cart = useCart(user.id, products)
	const admin = user.role === 'ADMIN'
	const term = search.trim().toLowerCase()
	const visible = products.filter(product =>
		product.name.toLowerCase().includes(term) || product.description.toLowerCase().includes(term))
	if (sort === 'asc') visible.sort((a, b) => a.priceMinor - b.priceMinor)
	if (sort === 'desc') visible.sort((a, b) => b.priceMinor - a.priceMinor)
	if (sort === 'name') visible.sort((a, b) => a.name.localeCompare(b.name, 'ru'))

	function add(product: Product) {
		cart.change(product.id, (cart.quantities[product.id] ?? 0) + 1)
		setModal(null)
		toast.success('Товар добавлен в корзину', { action: { label: 'Открыть', onClick: () => setCartOpen(true) } })
	}

	function closeEditor() {
		if (modal?.type === 'delete') cart.change(modal.product.id, 0)
		setModal(null)
	}

	return (
		<div className="store">
			<header className="store-header">
				<div className="wrap">
					<Brand />
					<div className="header-actions">
						<Button variant="outline" className="cart-button" onClick={() => setCartOpen(true)}
							aria-label={'Корзина, товаров: ' + cart.count}>
							<ShoppingBag /><span>Корзина</span>{cart.count > 0 && <b>{cart.count}</b>}
						</Button>
						<Account user={user} />
					</div>
				</div>
			</header>
			<main className="wrap catalog">
				<div className="catalog-title">
					<h1>Каталог</h1>
					{admin && <Button className="primary" onClick={() => setModal({ type: 'create' })}>
						<Plus />Добавить товар
					</Button>}
				</div>
				{catalog.isPending ? <div className="empty"><LoaderCircle className="animate-spin" aria-label="Загрузка" /></div>
				: !catalog.data ? <div className="empty">
					<p role="alert">{errorMessage(catalog.error)}</p>
					<Button onClick={() => catalog.refetch()}>Повторить</Button>
				</div>
				: products.length === 0 ? <div className="empty">
					<PackageOpen /><h2>В каталоге пока нет товаров</h2>
				</div>
				: <>
					<div className="catalog-tools">
						<div className="input-icon">
							<Search />
							<Input placeholder="Поиск товаров" aria-label="Поиск товаров" value={search} onChange={event => setSearch(event.target.value)} />
							{search && <button className="reveal" aria-label="Очистить поиск" onClick={() => setSearch('')}><X /></button>}
						</div>
						<NativeSelect aria-label="Сортировка" value={sort} onChange={event => setSort(event.target.value)}>
							<NativeSelectOption value="newest">Сначала новые</NativeSelectOption>
							<NativeSelectOption value="asc">Сначала дешевле</NativeSelectOption>
							<NativeSelectOption value="desc">Сначала дороже</NativeSelectOption>
							<NativeSelectOption value="name">По названию</NativeSelectOption>
						</NativeSelect>
					</div>
					{visible.length === 0 ? <div className="empty"><Search /><h2>Ничего не найдено</h2>
						<Button variant="outline" onClick={() => setSearch('')}>Сбросить поиск</Button>
					</div> : <div className="products">
						{visible.map(product => <article key={product.id} className="product-card">
							<button className="product-link" onClick={() => setModal({ type: 'view', product })}>
								<ProductImage key={product.imageUrl} product={product} />
								<h2>{product.name}</h2>
								<p>{product.description}</p>
							</button>
							<div className="product-actions">
								<strong>{price(product.priceMinor)}</strong>
								<Button className="add-button" size="icon-lg" aria-label={'Добавить в корзину: ' + product.name}
									onClick={() => add(product)}><ShoppingBag /></Button>
							</div>
							{admin && <div className="admin-actions">
								<Button variant="outline" size="icon" aria-label={'Редактировать: ' + product.name}
									onClick={() => setModal({ type: 'edit', product })}><Pencil /></Button>
								<Button variant="outline" size="icon" aria-label={'Удалить: ' + product.name}
									onClick={() => setModal({ type: 'delete', product })}><Trash2 /></Button>
							</div>}
						</article>)}
					</div>}
				</>}
			</main>
			<CartSheet cart={cart} open={cartOpen} onClose={() => setCartOpen(false)} />
			<Dialog open={modal !== null} onOpenChange={open => !open && setModal(null)}>
				{modal?.type === 'view' ? <ProductDetails id={modal.product.id} onAdd={add} />
					: modal && <ProductEditor product={modal.type === 'create' ? undefined : modal.product}
						deleting={modal.type === 'delete'} onDone={closeEditor} onCancel={() => setModal(null)} />}
			</Dialog>
		</div>
	)
}
