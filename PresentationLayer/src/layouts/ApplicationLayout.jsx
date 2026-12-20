import { useState } from 'react'
import {
  AppBar,
  Box,
  Collapse,
  Drawer,
  IconButton,
  List,
  ListItemButton,
  ListItemText,
  Toolbar,
  Typography,
  useMediaQuery,
  useTheme,
} from '@mui/material'
import MenuIcon from '@mui/icons-material/Menu'
import ExpandLessIcon from '@mui/icons-material/ExpandLess'
import ExpandMoreIcon from '@mui/icons-material/ExpandMore'
import { NavigateNext as NavigateNextIcon } from '@mui/icons-material'
import { Link, Navigate, Route, Routes, useLocation } from 'react-router-dom'

const drawerWidth = 256

const navigation = [
  {
    label: 'Overview',
    items: [
      ['Dashboard', '/overview/dashboard'],
      ['Reports', '/overview/reports'],
    ],
  },
  {
    label: 'Operations',
    items: [
      ['Inventory', '/operations/inventory'],
      ['Purchasing', '/operations/purchasing'],
      ['Sales', '/operations/sales'],
    ],
  },
  {
    label: 'Management',
    items: [
      ['Catalog', '/management/catalog'],
      ['Resources', '/management/resources'],
      ['Administration', '/management/administration'],
    ],
  },
]

function PlaceholderPage() {
  const location = useLocation()

  return (
    <section className="placeholder-page">
      <Typography variant="h5" component="h1">
        Foundation placeholder
      </Typography>
      <Typography color="text.secondary">
        {location.pathname}
      </Typography>
    </section>
  )
}

export function ApplicationLayout() {
  const theme = useTheme()
  const isDesktop = useMediaQuery(theme.breakpoints.up('md'))
  const [sidebarOpen, setSidebarOpen] = useState(isDesktop)
  const [openGroups, setOpenGroups] = useState({ Overview: true })

  const toggleGroup = (label) => {
    setOpenGroups((current) => ({
      ...current,
      [label]: !current[label],
    }))
  }

  return (
    <Box sx={{ display: 'flex' }}>
      <AppBar position="fixed" sx={{ zIndex: (theme) => theme.zIndex.drawer + 1 }}>
        <Toolbar>
          <IconButton
            color="inherit"
            edge="start"
            aria-label="Toggle navigation"
            aria-expanded={isDesktop || sidebarOpen}
            aria-controls="application-navigation"
            onClick={() => setSidebarOpen((current) => !current)}
            sx={{ mr: 2 }}
          >
            <MenuIcon />
          </IconButton>
          <Typography variant="h6" component="div">
            Warehouse Management
          </Typography>
        </Toolbar>
      </AppBar>

      <Drawer
        id="application-navigation"
        variant={isDesktop ? 'persistent' : 'temporary'}
        open={isDesktop || sidebarOpen}
        onClose={() => setSidebarOpen(false)}
        ModalProps={{ keepMounted: true }}
        sx={{
          width: isDesktop ? drawerWidth : 'auto',
          flexShrink: isDesktop ? 0 : undefined,
          '& .MuiDrawer-paper': { width: drawerWidth, boxSizing: 'border-box' },
        }}
      >
        <Toolbar />
        <List component="nav" aria-label="Primary navigation">
          {navigation.map((group) => (
            <Box key={group.label}>
              <ListItemButton onClick={() => toggleGroup(group.label)}>
                <ListItemText primary={group.label} />
                {openGroups[group.label] ? <ExpandLessIcon /> : <ExpandMoreIcon />}
              </ListItemButton>
              <Collapse in={openGroups[group.label]} timeout="auto" unmountOnExit>
                <List component="div" disablePadding>
                  {group.items.map(([label, path]) => (
                    <ListItemButton
                      key={path}
                      component={Link}
                      to={path}
                      onClick={() => {
                        if (!isDesktop) {
                          setSidebarOpen(false)
                        }
                      }}
                      sx={{ pl: 4 }}
                    >
                      <NavigateNextIcon fontSize="small" />
                      <ListItemText primary={label} sx={{ ml: 1 }} />
                    </ListItemButton>
                  ))}
                </List>
              </Collapse>
            </Box>
          ))}
        </List>
      </Drawer>

      <Box component="main" sx={{ flexGrow: 1 }}>
        <Toolbar />
        <div className="application-content">
          <Routes>
            <Route path="/" element={<Navigate to="/overview/dashboard" replace />} />
            <Route path="/overview/*" element={<PlaceholderPage />} />
            <Route path="/operations/*" element={<PlaceholderPage />} />
            <Route path="/management/*" element={<PlaceholderPage />} />
            <Route path="*" element={<Navigate to="/overview/dashboard" replace />} />
          </Routes>
        </div>
      </Box>
    </Box>
  )
}
