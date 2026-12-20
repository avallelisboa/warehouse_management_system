import { useState } from 'react'
import { useSelector } from 'react-redux'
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
import LogoutIcon from '@mui/icons-material/Logout'
import LockResetIcon from '@mui/icons-material/LockReset'
import { NavigateNext as NavigateNextIcon } from '@mui/icons-material'
import { Link, Navigate, Route, Routes, useLocation } from 'react-router-dom'
import { CompaniesPage } from '../modules/identity/CompaniesPage.jsx'
import { UsersPage } from '../modules/identity/UsersPage.jsx'
import { MembershipsPage } from '../modules/identity/MembershipsPage.jsx'
import { CatalogPage } from '../modules/catalog/CatalogPage.jsx'
import { OperationsPage } from '../modules/operations/OperationsPage.jsx'
import { DashboardPage } from '../modules/dashboard/DashboardPage.jsx'
import { useLogoutMutation } from '../modules/auth/authApi.js'
import { ChangePasswordDialog } from '../modules/auth/ChangePasswordDialog.jsx'

const drawerWidth = 256

const navigation = [
  {
    label: 'Overview',
    items: [
      ['Dashboard', '/dashboard'],
      ['Reports', '/overview/reports'],
    ],
  },
  {
    label: 'Operations',
    items: [
      ['Inventory', '/operations/inventory'],
      ['Warehouses', '/operations/warehouses'],
      ['Catalog', '/operations/catalog'],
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
      ['Companies', '/management/companies'],
      ['Users', '/management/users'],
      ['Memberships', '/management/memberships'],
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
  const [logout] = useLogoutMutation()
  const authenticatedUser = useSelector((state) => state.auth.user)
  const [passwordDialogOpen, setPasswordDialogOpen] = useState(false)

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
          <Typography variant="h6" component="div" sx={{ flexGrow: 1 }}>
            Warehouse Management
          </Typography>
          <IconButton
            color="inherit"
            aria-label="Change password"
            onClick={() => setPasswordDialogOpen(true)}
          >
            <LockResetIcon />
          </IconButton>
          <IconButton
            color="inherit"
            aria-label="Logout"
            onClick={async () => {
              await logout()
              window.location.reload()
            }}
          >
            <LogoutIcon />
          </IconButton>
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

      <ChangePasswordDialog
        open={passwordDialogOpen}
        onClose={() => setPasswordDialogOpen(false)}
        user={authenticatedUser}
      />

      <Box component="main" sx={{ flexGrow: 1 }}>
        <Toolbar />
        <div className="application-content">
          <Routes>
            <Route path="/" element={<Navigate to="/dashboard" replace />} />
            <Route path="/overview/*" element={<PlaceholderPage />} />
            <Route path="/operations/*" element={<PlaceholderPage />} />
            <Route path="/dashboard" element={<DashboardPage />} />
            <Route path="/operations/catalog" element={<CatalogPage />} />
            <Route path="/operations/warehouses" element={<OperationsPage />} />
            <Route path="/operations/inventory" element={<OperationsPage />} />
            <Route path="/operations/purchasing" element={<OperationsPage />} />
            <Route path="/operations/sales" element={<OperationsPage />} />
            <Route path="/management/companies" element={<CompaniesPage />} />
            <Route path="/management/users" element={<UsersPage />} />
            <Route path="/management/memberships" element={<MembershipsPage />} />
            <Route path="/management/*" element={<PlaceholderPage />} />
            <Route path="*" element={<Navigate to="/dashboard" replace />} />
          </Routes>
        </div>
      </Box>
    </Box>
  )
}
