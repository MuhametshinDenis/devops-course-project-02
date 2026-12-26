const options = { style: 'currency', currency: 'RUB' } as const
const rubles = new Intl.NumberFormat('ru-RU', { ...options, minimumFractionDigits: 0 })
const kopecks = new Intl.NumberFormat('ru-RU', options)

export function price(minor: number) {
	return (minor % 100 ? kopecks : rubles).format(minor / 100)
}
