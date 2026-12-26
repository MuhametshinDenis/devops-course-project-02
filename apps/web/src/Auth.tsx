import { useState, type FormEvent } from 'react'
import { useMutation } from '@tanstack/react-query'
import { ArrowRight, Eye, EyeOff, LoaderCircle, LockKeyhole, Mail, ShieldCheck } from 'lucide-react'
import { api, errorMessage, setSession, status, type AuthMode } from './api'
import { Button } from './components/ui/button'
import { Input } from './components/ui/input'
import { Label } from './components/ui/label'
import lounge from './assets/lounge.webp'

export function Brand() {
	return <div className="brand"><span className="emblem" aria-hidden="true"><i /><i /><i /><i /></span>MiniMarket</div>
}

const modes = {
	'sign-in': { title: 'Вход в магазин', action: 'Войти', note: 'Нет аккаунта?', link: 'Зарегистрироваться' },
	'sign-up': { title: 'Регистрация', action: 'Создать аккаунт', note: 'Уже есть аккаунт?', link: 'Войти' },
	init: { title: 'Первый администратор', action: 'Создать администратора', note: 'Уже есть аккаунт?', link: 'Войти' },
}

export function Auth() {
	const [mode, setMode] = useState<AuthMode>('sign-in')
	const [visible, setVisible] = useState(false)
	const login = mode === 'sign-in'
	const copy = modes[mode]
	const mutation = useMutation({
		mutationFn: (credentials: { email: string; password: string }) => api.authenticate(mode, credentials),
		onSuccess: setSession,
	})

	function switchMode(next: AuthMode) {
		setMode(next)
		setVisible(false)
		mutation.reset()
	}

	function submit(event: FormEvent<HTMLFormElement>) {
		event.preventDefault()
		const data = new FormData(event.currentTarget)
		mutation.mutate({ email: String(data.get('email')).trim(), password: String(data.get('password')) })
	}

	const error = status(mutation.error) === 409
		? mode === 'init' ? 'Магазин уже инициализирован. Войдите в свой аккаунт.' : 'Этот email уже зарегистрирован.'
		: status(mutation.error) === 401 ? 'Неверный email или пароль.' : errorMessage(mutation.error)

	return (
		<main className="auth-page">
			<div className="auth-art"><img src={lounge} alt="" /><Brand /></div>
			<section className="auth-panel">
				<div className="auth-content">
					<h1>{copy.title}</h1>
					<p className="auth-note">{copy.note}{' '}
						<button disabled={mutation.isPending} onClick={() => switchMode(login ? 'sign-up' : 'sign-in')}>{copy.link}</button>
					</p>
					{mode === 'init' && <p className="hint">Создать администратора можно только до регистрации первого пользователя.</p>}
					<form onSubmit={submit} className="auth-form">
						<div className="field">
							<Label htmlFor="email">Электронная почта</Label>
							<div className="input-icon">
								<Mail aria-hidden="true" />
								<Input id="email" name="email" type="email" autoComplete="email" placeholder="name@example.com" required maxLength={254} />
							</div>
						</div>
						<div className="field">
							<Label htmlFor="password">Пароль</Label>
							<div className="input-icon">
								<LockKeyhole aria-hidden="true" />
								<Input key={mode} id="password" name="password" type={visible ? 'text' : 'password'}
									autoComplete={login ? 'current-password' : 'new-password'} placeholder="Введите пароль"
									minLength={login ? 1 : 12} maxLength={128} required />
								<button type="button" className="reveal" aria-label={visible ? 'Скрыть пароль' : 'Показать пароль'}
									onClick={() => setVisible(!visible)}>{visible ? <EyeOff /> : <Eye />}</button>
							</div>
							{!login && <span className="hint">От 12 до 128 символов</span>}
						</div>
						{mutation.isError && <p role="alert" className="error">{error}</p>}
						<Button type="submit" className="primary auth-submit" disabled={mutation.isPending}>
							{copy.action}{mutation.isPending ? <LoaderCircle className="animate-spin" /> : <ArrowRight />}
						</Button>
					</form>
					{login && (
						<div className="init-link">
							<button disabled={mutation.isPending} onClick={() => switchMode('init')}>
								<ShieldCheck /> Создать администратора
							</button>
						</div>
					)}
				</div>
			</section>
		</main>
	)
}
