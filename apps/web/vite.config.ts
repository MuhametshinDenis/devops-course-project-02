import babel from '@rolldown/plugin-babel'
import tailwindcss from '@tailwindcss/vite'
import react, { reactCompilerPreset } from '@vitejs/plugin-react'
import path from 'path'
import { defineConfig, loadEnv } from 'vite'

// https://vite.dev/config/
export default defineConfig(({ mode }) => {
	const { API_URL } = loadEnv(mode, path.resolve(import.meta.dirname, '../..'), 'API_URL')
	const proxy = {
		'/api': {
			target: API_URL || 'http://localhost:8000',
			changeOrigin: false,
			rewrite: (url: string) => url.replace(/^\/api/, ''),
		},
	}

	return {
		server: { proxy },
		preview: { proxy },
		devtools: {
			// Remove this `apply` property to enable devtools for build as well
			apply: 'serve',
		},
		plugins: [
			react(),
			tailwindcss(),
			babel({ presets: [reactCompilerPreset()] }),
		],
		resolve: {
			alias: {
				'@': path.resolve(import.meta.dirname, './src'),
			},
		},
	}
})
