import { useEffect, useState } from 'react'
import { Alert, Box, Button, Card, CardContent, Stack, TextField, Typography } from '@mui/material'
import { useCsrfQuery, useLoginMutation } from './authApi.js'

export function LoginPage() {
  const { data: csrf } = useCsrfQuery()
  const [login, loginState] = useLoginMutation()
  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')

  useEffect(() => {
    if (csrf?.headerName) {
      document.cookie = `XSRF-TOKEN=${csrf.token}; Path=/; SameSite=Lax`
    }
  }, [csrf])

  return (
    <Box sx={{ minHeight: '100vh', display: 'grid', placeItems: 'center', background: '#f3f5f2' }}>
      <Card sx={{ width: 380, maxWidth: 'calc(100vw - 32px)' }}>
        <CardContent>
          <Typography variant="h5" component="h1" sx={{ mb: 2 }}>Sign in</Typography>
          {loginState.isError && <Alert severity="error" sx={{ mb: 2 }}>
            {loginState.error?.status === 403 ? 'Session validation failed. Refresh this page and try again.' : 'Invalid username or password'}
          </Alert>}
          <Box component="form" onSubmit={async (event) => {
            event.preventDefault()
            const result = await login({ username, password })
            if (!result.error) {
              window.location.reload()
            }
          }}>
            <Stack spacing={2}>
              <TextField
                label="Username"
                value={username}
                onChange={(event) => setUsername(event.target.value)}
                autoComplete="username"
                required
              />
              <TextField
                label="Password"
                type="password"
                value={password}
                onChange={(event) => setPassword(event.target.value)}
                autoComplete="current-password"
                required
              />
              <Button type="submit" variant="contained" disabled={loginState.isLoading || !csrf}>Sign in</Button>
            </Stack>
          </Box>
        </CardContent>
      </Card>
    </Box>
  )
}
