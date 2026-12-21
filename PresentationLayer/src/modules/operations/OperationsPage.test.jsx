import { render, screen } from '@testing-library/react'
import { Provider } from 'react-redux'
import { MemoryRouter } from 'react-router-dom'
import { describe,it,expect } from 'vitest'
import { store } from '../../app/store.js'
import { OperationsPage } from './OperationsPage.jsx'

describe('operations page',()=>{
 it('renders resources and requests an explicit company selection',()=>{render(<Provider store={store}><MemoryRouter><OperationsPage/></MemoryRouter></Provider>);expect(screen.getByText('Resources')).toBeInTheDocument();expect(screen.getByText('Warehouses')).toBeInTheDocument();expect(screen.getByText('Select a company to continue.')).toBeInTheDocument();})
})
