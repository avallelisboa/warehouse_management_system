import { useEffect } from 'react'
import { useDispatch } from 'react-redux'
import { ApplicationLayout } from './layouts/ApplicationLayout.jsx'
import { LoginPage } from './modules/auth/LoginPage.jsx'
import { useMeQuery } from './modules/auth/authApi.js'
import { clearAuthenticatedUser, setAuthenticatedUser } from './modules/auth/authSlice.js'
import { useCsrfQuery } from './modules/auth/authApi.js'

function App() {
  const dispatch = useDispatch()
  const { data: user, isLoading, isError } = useMeQuery()
  useCsrfQuery(undefined, { refetchOnMountOrArgChange: true })

  useEffect(() => {
    if (user) dispatch(setAuthenticatedUser(user))
    if (isError) dispatch(clearAuthenticatedUser())
  }, [dispatch, isError, user])

  if (isLoading) return null
  if (!user || isError) return <LoginPage />
  return <ApplicationLayout />
}

export default App
