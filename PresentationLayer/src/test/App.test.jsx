import { fireEvent, render, screen } from '@testing-library/react'
import { Provider } from 'react-redux'
import { MemoryRouter } from 'react-router-dom'
import { ThemeProvider } from '@mui/material/styles'
import { describe, expect, it } from 'vitest'

import { ApplicationLayout } from '../layouts/ApplicationLayout.jsx'
import { store } from '../app/store.js'
import { theme } from '../theme/theme.js'

describe('application shell', () => {
  it('renders the approved primary navigation', () => {
    render(
      <Provider store={store}>
        <ThemeProvider theme={theme}>
          <MemoryRouter>
            <ApplicationLayout />
          </MemoryRouter>
        </ThemeProvider>
      </Provider>,
    )

    const menuButton = screen.getByRole('button', { name: 'Toggle navigation' })
    fireEvent.click(menuButton)

    expect(menuButton).toHaveAttribute('aria-expanded', 'true')
    expect(screen.getByText('Overview')).toBeInTheDocument()
    expect(screen.getByText('Operations')).toBeInTheDocument()
    expect(screen.getByText('Management')).toBeInTheDocument()
  })
})
