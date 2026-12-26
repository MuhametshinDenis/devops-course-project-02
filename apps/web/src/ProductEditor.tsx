import { useState, type FormEvent } from 'react'
import { useMutation, useQueryClient } from '@tanstack/react-query'
import { toast } from 'sonner'
import { api, errorMessage, productsKey, type Product } from './api'
import { Button } from './components/ui/button'
import { DialogContent, DialogDescription, DialogTitle } from './components/ui/dialog'
import { Input } from './components/ui/input'
import { Label } from './components/ui/label'
import { Textarea } from './components/ui/textarea'

type EditorProps = {
	product?: Product
	deleting: boolean
	onDone: () => void
	onCancel: () => void
}

export function ProductEditor({ product, deleting, onDone, onCancel }: EditorProps) {
	const client = useQueryClient()
	const [error, setError] = useState('')
	const mutation = useMutation({
		mutationFn: async (data: FormData) => {
			if (deleting && product) return api.remove(product.id)
			const amount = String(data.get('price')).replace(',', '.')
			const [whole, fraction = ''] = amount.split('.')
			const priceMinor = Number(whole) * 100 + Number(fraction.padEnd(2, '0'))
			return api.save({
				name: String(data.get('name')).trim(),
				description: String(data.get('description')).trim(),
				priceMinor,
				imageUrl: String(data.get('image')).trim() || null,
			}, product?.id)
		},
		onSuccess: () => {
			client.invalidateQueries({ queryKey: productsKey })
			toast.success(deleting ? 'Товар удалён' : product ? 'Изменения сохранены' : 'Товар добавлен')
			onDone()
		},
		onError: err => setError(errorMessage(err)),
	})

	function submit(event: FormEvent<HTMLFormElement>) {
		event.preventDefault()
		const data = new FormData(event.currentTarget)
		if (!deleting) {
			if (!String(data.get('name')).trim() || !String(data.get('description')).trim()) {
				setError('Укажите название и описание товара.')
				return
			}
			if (Number(String(data.get('price')).replace(',', '.')) > 21474836.47) {
				setError('Максимальная цена — 21 474 836,47 ₽.')
				return
			}
		}
		setError('')
		mutation.mutate(data)
	}

	return (
		<DialogContent className="editor modal">
			<DialogTitle>{deleting ? 'Удалить товар?' : product ? 'Редактировать товар' : 'Новый товар'}</DialogTitle>
			<DialogDescription className={deleting ? 'break-words' : 'sr-only'}>
				{deleting ? '«' + product?.name + '» исчезнет из каталога.' : 'Название, описание, цена и изображение товара'}
			</DialogDescription>
			<form onSubmit={submit}>
				{!deleting && <>
					<div className="field">
						<Label htmlFor="name">Название</Label>
						<Input id="name" name="name" defaultValue={product?.name} required maxLength={120} />
					</div>
					<div className="field">
						<Label htmlFor="description">Описание</Label>
						<Textarea id="description" name="description" defaultValue={product?.description} required maxLength={2000} />
					</div>
					<div className="field">
						<Label htmlFor="price">Цена, ₽</Label>
						<Input id="price" name="price" inputMode="decimal" pattern="[0-9]+([.,][0-9]{1,2})?"
							title="Укажите цену с точностью до двух знаков после запятой" placeholder="0,00"
							defaultValue={product ? String(product.priceMinor / 100).replace('.', ',') : ''} required />
					</div>
					<div className="field">
						<Label htmlFor="image">Ссылка на изображение</Label>
						<Input id="image" name="image" type="url" maxLength={2048} placeholder="https://…" defaultValue={product?.imageUrl ?? ''} />
					</div>
				</>}
				{error && <p role="alert" className="error">{error}</p>}
				<div className="editor-actions">
					<Button type="button" variant="outline" onClick={onCancel} disabled={mutation.isPending}>Отмена</Button>
					<Button type="submit" className={deleting ? 'danger' : 'primary'} disabled={mutation.isPending}>
						{deleting ? 'Удалить' : product ? 'Сохранить' : 'Добавить'}
					</Button>
				</div>
			</form>
		</DialogContent>
	)
}
