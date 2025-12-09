import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import './index.css'
import App from './App.jsx'

// Add global error handler
window.addEventListener('error', (event) => {
  console.error('Global error:', event.error);
});

window.addEventListener('unhandledrejection', (event) => {
  console.error('Unhandled promise rejection:', event.reason);
});

console.log('main.jsx loaded');

const rootElement = document.getElementById('root');

if (!rootElement) {
  console.error('Root element not found!');
  document.body.innerHTML = '<div style="padding: 2rem;"><h1>Error: Root element not found</h1></div>';
} else {
  console.log('Root element found, rendering app...');
  try {
    const root = createRoot(rootElement);
    root.render(
      <StrictMode>
        <App />
      </StrictMode>
    );
    console.log('App rendered successfully');
  } catch (error) {
    console.error('Failed to render app:', error);
    rootElement.innerHTML = `
      <div style="padding: 2rem; text-align: center; font-family: sans-serif;">
        <h1 style="color: #d32f2f;">Failed to load application</h1>
        <p style="color: #666; margin: 1rem 0;">${error.message}</p>
        <button onclick="window.location.reload()" style="padding: 0.75rem 1.5rem; background: #667eea; color: white; border: none; border-radius: 4px; cursor: pointer;">Reload Page</button>
        <details style="margin-top: 2rem; text-align: left;">
          <summary style="cursor: pointer; color: #666;">Error Details</summary>
          <pre style="margin-top: 1rem; padding: 1rem; background: #f5f5f5; border-radius: 4px; overflow: auto;">${error.stack}</pre>
        </details>
      </div>
    `;
  }
}
