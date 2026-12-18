import { useEffect, useState } from 'react'
import { Alert, Box, Button, CircularProgress, Paper, Typography } from '@mui/material'
import { dateFormat, formatPrice } from './format'
import { navigate } from './router'
import TicketPoster from './TicketPoster'

export default function MyTicketsPage({ user, onLogIn }) {
  const [tickets, setTickets] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    if (!user) return
    const controller = new AbortController()

    async function loadTickets() {
      setLoading(true)
      setError('')
      try {
        const token = await user.getIdToken()
        const response = await fetch('/api/orders/my', {
          headers: { Authorization: `Bearer ${token}` },
          signal: controller.signal,
        })
        if (!response.ok) throw new Error('Could not load your tickets.')
        setTickets(await response.json())
      } catch {
        if (!controller.signal.aborted) {
          setError('Could not load your tickets. Please try again.')
        }
      } finally {
        if (!controller.signal.aborted) setLoading(false)
      }
    }

    loadTickets()
    return () => controller.abort()
  }, [user])

  if (!user) {
    return (
      <Box>
        <Typography component="h1" variant="h4" fontWeight={800} sx={{ mb: 2 }}>
          My Tickets
        </Typography>
        <Alert
          severity="info"
          action={<Button color="inherit" onClick={onLogIn}>Log In</Button>}
        >
          Please log in to see your purchase history.
        </Alert>
      </Box>
    )
  }

  const ticketsByOrder = new Map()
  for (const ticket of tickets) {
    if (!ticketsByOrder.has(ticket.orderId)) ticketsByOrder.set(ticket.orderId, [])
    ticketsByOrder.get(ticket.orderId).push(ticket)
  }

  return (
    <Box sx={{ maxWidth: 760 }}>
      <Typography component="h1" variant="h4" fontWeight={800}>
        My Tickets
      </Typography>
      <Typography color="text.secondary" sx={{ mb: 3 }}>
        Your purchase history, newest orders first.
      </Typography>

      {loading && <CircularProgress aria-label="Loading tickets" />}
      {error && <Alert severity="error">{error}</Alert>}
      {!loading && !error && tickets.length === 0 && (
        <Alert
          severity="info"
          action={<Button color="inherit" onClick={() => navigate('/')}>Browse Events</Button>}
        >
          You haven’t purchased any tickets yet.
        </Alert>
      )}

      {Array.from(ticketsByOrder, ([orderId, orderTickets]) => (
        <Paper key={orderId} variant="outlined" sx={{ mb: 3, p: 2, borderRadius: 3 }}>
          <Typography fontWeight={700} sx={{ overflowWrap: 'anywhere' }}>
            Order {orderId}
          </Typography>
          <Typography variant="body2" color="text.secondary" sx={{ mb: 1.5 }}>
            Purchased {dateFormat.format(new Date(orderTickets[0].purchasedAt))}
          </Typography>

          {orderTickets.map((ticket) => (
            <Box
              key={ticket.ticketCode}
              sx={{ mb: 1, p: 2, borderRadius: 2, bgcolor: '#F3F6FC', display: 'flex', alignItems: 'flex-start', gap: 2 }}
            >
              <TicketPoster imageUrl={ticket.imageUrl} />
              <Box sx={{ minWidth: 0 }}>
                <Typography fontWeight={700}>
                  {ticket.eventTitle} · Ticket {ticket.ticketNumber}
                </Typography>
                <Typography>
                  {ticket.ticketType === 'student' ? 'Student Ticket' : 'Standard Ticket'}
                  {' · '}{formatPrice(ticket.unitPrice)}
                </Typography>
                <Typography variant="body2" sx={{ mt: 0.5, fontWeight: 700, overflowWrap: 'anywhere' }}>
                  Ticket Code: {ticket.ticketCode}
                </Typography>
              </Box>
            </Box>
          ))}
        </Paper>
      ))}
    </Box>
  )
}
