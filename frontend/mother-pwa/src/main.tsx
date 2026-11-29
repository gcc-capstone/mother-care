import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import './index.css'
import App from './App.tsx'
import { motherApiFetchV1 } from './api/authClient.ts'

declare global {
  interface Window {
    motherApiFetchV1: typeof motherApiFetchV1
  }
}

window.motherApiFetchV1 = motherApiFetchV1

createRoot(document.getElementById('root')!).render(
  <StrictMode>
    <App />
  </StrictMode>,
)
