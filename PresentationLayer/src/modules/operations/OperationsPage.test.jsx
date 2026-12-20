import { render, screen } from '@testing-library/react'
import { Provider } from 'react-redux'
import { MemoryRouter } from 'react-router-dom'
import { describe,it,expect } from 'vitest'
import { store } from '../../app/store.js'
import { OperationsPage } from './OperationsPage.jsx'

describe('operations page',()=>{
 it('renders the operations tab set',()=>{render(<Provider store={store}><MemoryRouter><OperationsPage/></MemoryRouter></Provider>);expect(screen.getByText('Operations')).toBeInTheDocument();expect(screen.getByText('Warehouses')).toBeInTheDocument();expect(screen.getByText('Inventory')).toBeInTheDocument();})
})
