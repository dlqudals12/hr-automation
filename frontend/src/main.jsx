import React from 'react'
import { createRoot } from 'react-dom/client'
import AppRouter from './router/AppRouter.jsx'
import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import './style.css'

const queryClient = new QueryClient({ defaultOptions: { queries: { retry: 1, refetchOnWindowFocus: false } } })
createRoot(document.getElementById('root')).render(<QueryClientProvider client={queryClient}><AppRouter /></QueryClientProvider>)
