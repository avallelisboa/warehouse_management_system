import { useState } from 'react'
import { AppBar, Breadcrumbs, Collapse, Drawer, IconButton, List, ListItemButton, ListItemText, Stack, Toolbar, Typography, useMediaQuery, useTheme } from '@mui/material'
import MenuIcon from '@mui/icons-material/Menu'
import ExpandLessIcon from '@mui/icons-material/ExpandLess'
import ExpandMoreIcon from '@mui/icons-material/ExpandMore'
import LogoutIcon from '@mui/icons-material/Logout'
import LockResetIcon from '@mui/icons-material/LockReset'
import { Link, Navigate, Route, Routes, useLocation } from 'react-router-dom'
import { CompaniesPage } from '../modules/identity/CompaniesPage.jsx'
import { UsersPage } from '../modules/identity/UsersPage.jsx'
import { MembershipsPage } from '../modules/identity/MembershipsPage.jsx'
import { CatalogPage } from '../modules/catalog/CatalogPage.jsx'
import { OrdersPage } from '../modules/operations/OrdersPage.jsx'
import { InventoryPage } from '../modules/operations/InventoryPage.jsx'
import { ResourcesPage } from '../modules/operations/ResourcesPage.jsx'
import { DashboardPage } from '../modules/dashboard/DashboardPage.jsx'
import { useLogoutMutation } from '../modules/auth/authApi.js'
import { ChangePasswordDialog } from '../modules/auth/ChangePasswordDialog.jsx'
import { usePermissions } from '../shared/hooks/usePermissions.js'
import { CompanySelector } from './CompanySelector.jsx'
import { Feedback } from '../shared/components/Feedback.jsx'
import { useFeedback } from '../shared/hooks/useFeedback.js'
import styles from './ApplicationLayout.module.scss'

const navigation = [
  { label: 'Overview', items: [['Dashboard', '/dashboard'], ['Reports', '/overview/reports']] },
  { label: 'Operations', items: [['Inventory', '/operations/inventory'], ['Purchasing', '/operations/purchasing'], ['Sales', '/operations/sales']] },
  { label: 'Management', items: [['Catalog', '/management/catalog'], ['Resources', '/management/resources'], ['Administration', '/management/administration']] },
]

export function ApplicationLayout() {
  const theme = useTheme()
  const desktop = useMediaQuery(theme.breakpoints.up('md'))
  const [sidebarOpen, setSidebarOpen] = useState(desktop)
  const [groups, setGroups] = useState({ Overview: true, Operations: true, Management: true })
  const [passwordOpen, setPasswordOpen] = useState(false)
  const [logout] = useLogoutMutation()
  const { user, admin, companyId } = usePermissions()
  const location = useLocation()
  const feedback = useFeedback()
  const page = navigation.flatMap((group) => group.items).find(([, path]) => path === location.pathname)?.[0] || 'Administration'
  return <div className={styles.shell}>
    <AppBar position="fixed" sx={{ zIndex: theme.zIndex.drawer + 1 }}>
      <Toolbar className={styles.header}>
        <IconButton color="inherit" aria-label="Toggle navigation" aria-expanded={sidebarOpen} onClick={() => setSidebarOpen(!sidebarOpen)}><MenuIcon /></IconButton>
        <Typography className={styles.title} variant="h6">Warehouse Management</Typography>
        <CompanySelector />
        <IconButton color="inherit" aria-label="Change password" onClick={() => setPasswordOpen(true)}><LockResetIcon /></IconButton>
        <IconButton color="inherit" aria-label="Logout" disabled={feedback.busy} onClick={async () => {
          if (await feedback.run(() => logout().unwrap())) window.location.assign('/')
        }}><LogoutIcon /></IconButton>
      </Toolbar>
    </AppBar>
    <Drawer variant={desktop ? 'persistent' : 'temporary'} open={sidebarOpen} onClose={() => setSidebarOpen(false)}
      className={`${styles.drawer} ${desktop && sidebarOpen ? styles.drawerOpen : ''}`} slotProps={{ paper: { className: styles.paper } }}>
      <Toolbar />
      <List component="nav" aria-label="Primary navigation">
        {navigation.map((group) => <div key={group.label}>
          <ListItemButton selected={group.items.some(([, path]) => location.pathname === path)} onClick={() => setGroups({ ...groups, [group.label]: !groups[group.label] })}>
            <ListItemText primary={group.label} />{groups[group.label] ? <ExpandLessIcon /> : <ExpandMoreIcon />}
          </ListItemButton>
          <Collapse in={groups[group.label]} unmountOnExit><List disablePadding>
            {group.items.filter(([label]) => label !== 'Administration' || admin).map(([label, path]) => <ListItemButton
              className={styles.navigationItem} key={path} component={Link} to={path} selected={location.pathname === path}
              onClick={() => { if (!desktop) setSidebarOpen(false) }}><ListItemText primary={label} /></ListItemButton>)}
          </List></Collapse>
        </div>)}
      </List>
    </Drawer>
    <ChangePasswordDialog open={passwordOpen || Boolean(user?.mustChangePassword)}
      onClose={() => setPasswordOpen(false)} user={user} />
    <main className={styles.main}><Toolbar /><div className={styles.content}>
      <Stack spacing={3}>
        <Breadcrumbs aria-label="Breadcrumb"><Typography>Workspace</Typography><Typography>{page}</Typography></Breadcrumbs>
        <Feedback {...feedback} />
        {!user?.mustChangePassword && <div key={companyId}><Routes>
          <Route path="/" element={<Navigate to="/dashboard" replace />} />
          <Route path="/dashboard" element={<DashboardPage />} />
          <Route path="/overview/reports" element={<InventoryPage reports />} />
          <Route path="/operations/inventory" element={<InventoryPage />} />
          <Route path="/operations/purchasing" element={<OrdersPage key="purchase" />} />
          <Route path="/operations/sales" element={<OrdersPage key="sale" kind="sale" />} />
          <Route path="/management/catalog" element={<CatalogPage />} />
          <Route path="/management/resources" element={<ResourcesPage />} />
          <Route path="/management/administration" element={admin ? <Administration /> : <Navigate to="/dashboard" replace />} />
          <Route path="/management/companies" element={admin ? <CompaniesPage /> : <Navigate to="/dashboard" replace />} />
          <Route path="/management/users" element={admin ? <UsersPage /> : <Navigate to="/dashboard" replace />} />
          <Route path="/management/memberships" element={admin ? <MembershipsPage /> : <Navigate to="/dashboard" replace />} />
          <Route path="/operations/catalog" element={<Navigate to="/management/catalog" replace />} />
          <Route path="/operations/warehouses" element={<Navigate to="/management/resources" replace />} />
          <Route path="*" element={<Navigate to="/dashboard" replace />} />
        </Routes></div>}
      </Stack>
    </div></main>
  </div>
}

function Administration() {
  return <Stack spacing={2}><Typography variant="h5" component="h1">Administration</Typography>
    <List>{[['Companies', '/management/companies'], ['Users', '/management/users'], ['Roles and memberships', '/management/memberships']].map(([label, path]) =>
      <ListItemButton key={path} component={Link} to={path}><ListItemText primary={label} /></ListItemButton>)}</List>
  </Stack>
}
