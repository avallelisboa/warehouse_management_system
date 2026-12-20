import { createTheme } from '@mui/material/styles'

export const theme = createTheme({
  palette: {
    mode: 'light',
    primary: {
      main: '#205c4b',
    },
    secondary: {
      main: '#c06c45',
    },
    background: {
      default: '#f3f5f2',
      paper: '#ffffff',
    },
  },
  shape: {
    borderRadius: 6,
  },
  typography: {
    fontFamily: '"Source Sans 3", "Segoe UI", sans-serif',
  },
})
