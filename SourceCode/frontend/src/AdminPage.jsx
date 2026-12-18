import { Alert, Box, Paper, Tab, Tabs, Typography } from '@mui/material'
import AdminAddEvent from './AdminAddEvent.jsx'
import AdminMessages from './AdminMessages.jsx'
import AdminStock from './AdminStock.jsx'
import { navigate } from './router'

const tabs = [
  { path: '/admin/messages', label: 'Messages' },
  { path: '/admin/stock', label: 'Update Stock' },
  { path: '/admin/events', label: 'Manage Events' },
]

export default function AdminPage({ user, isAdmin, path }) {
  if (!user || !isAdmin) {
    return (
      <Alert severity="warning">This page is only available to the TicketPulse admin.</Alert>
    )
  }

  const current = tabs.some((tab) => tab.path === path) ? path : '/admin/messages'

  return (
    <Box sx={{ maxWidth: 820 }}>
      <Typography component="h1" variant="h4" fontWeight={800} sx={{ mb: 2 }}>
        Admin Panel
      </Typography>

      <Paper variant="outlined" sx={{ borderRadius: 3 }}>
        <Tabs
          value={current}
          onChange={(_, next) => navigate(next)}
          variant="scrollable"
          aria-label="Admin sections"
          sx={{ borderBottom: 1, borderColor: 'divider', px: 1 }}
        >
          {tabs.map((tab) => <Tab key={tab.path} value={tab.path} label={tab.label} />)}
        </Tabs>

        <Box sx={{ p: { xs: 2, sm: 3 } }}>
          {current === '/admin/stock' && <AdminStock user={user} />}
          {current === '/admin/events' && <AdminAddEvent user={user} />}
          {current === '/admin/messages' && <AdminMessages user={user} />}
        </Box>
      </Paper>
    </Box>
  )
}
