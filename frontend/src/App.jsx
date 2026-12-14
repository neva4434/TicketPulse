import AdminMessages from './AdminMessages.jsx'
import EventQuestions from './EventQuestions.jsx'
import { useEffect, useState } from 'react'
import {
  Alert,
  Box,
  Button,
  Card,
  CardActionArea,
  CardContent,
  CircularProgress,
  Container,
  CssBaseline,
  Dialog,
  DialogActions,
  DialogContent,
  DialogTitle,
  Tab,
  Tabs,
  TextField,
  Typography,
    Badge,
  IconButton,
  SvgIcon,
} from '@mui/material'
import { onAuthStateChanged, signOut } from 'firebase/auth'
import { auth } from './firebase'
import AccountDialog from './AccountDialog'

const categories = ['All', 'Concerts', 'Festivals', 'Theatre']

const dateFormat = new Intl.DateTimeFormat('en-GB', {
  dateStyle: 'medium',
  timeStyle: 'short',
  timeZone: 'Europe/Istanbul',
})

const priceFormat = new Intl.NumberFormat('en-GB', {
  minimumFractionDigits: 0,
  maximumFractionDigits: 2,
})

function formatPrice(price) {
  return `₺${priceFormat.format(price)}`
}

function EventCard({ event, onOpen }) {
  const [imageFailed, setImageFailed] = useState(false)

  return (
    <Card
      variant="outlined"
      sx={{
        display: 'flex',
        borderRadius: 3,
        bgcolor: '#F3F6FC',
        borderColor: '#DCE4F2',
      }}
    >
      <CardActionArea
        onClick={() => onOpen(event)}
        aria-label={`View event: ${event.title}`}
        sx={{
          display: 'flex',
          alignItems: 'stretch',
          minHeight: { lg: 152 },
          justifyContent: 'flex-start',
        }}
      >
        <Box
          sx={{
            width: { xs: 96, sm: 120, lg: 138 },
            flexShrink: 0,
            position: 'relative',
            overflow: 'hidden',
            display: 'grid',
            placeItems: 'center',
            bgcolor: '#efe5ed',
            color: '#542f4c',
          }}
        >
          {event.imageUrl && !imageFailed ? (
            <Box
              component="img"
              src={event.imageUrl}
              alt=""
              onError={() => setImageFailed(true)}
              sx={{
                position: 'absolute',
                inset: 0,
                width: '100%',
                height: '100%',
                objectFit: 'cover',
              }}
            />
          ) : (
            <Typography variant="caption">{event.category}</Typography>
          )}
        </Box>

        <CardContent
          sx={{ minWidth: 0, flex: 1, py: 1.25, '&:last-child': { pb: 1.25 } }}
        >
          <Typography component="h2" fontWeight={700}>
            {event.title}
          </Typography>
          <Typography variant="body2" color="text.secondary">
            {event.venue}
          </Typography>
          <Typography variant="body2" color="text.secondary">
            {dateFormat.format(new Date(event.startsAt))}
          </Typography>

          {event.remainingTickets > 0 ? (
            <Box sx={{ display: 'flex', flexWrap: 'wrap', gap: '2px 10px', mt: 0.5 }}>
              <Typography variant="body2">
                Standard {formatPrice(event.regularPrice)}
              </Typography>
              <Typography variant="body2" sx={{ color: '#a03935', fontWeight: 700 }}>
                Student {formatPrice(event.studentPrice)}
              </Typography>
            </Box>
          ) : (
            <Typography variant="body2" sx={{ color: '#a03935', mt: 0.5 }}>
              Sold out
            </Typography>
          )}

          <Typography
            variant="body2"
            sx={{ color: '#542f4c', fontWeight: 700, textAlign: 'right', mt: 0.5 }}
          >
            View Event →
          </Typography>
        </CardContent>
      </CardActionArea>
    </Card>
  )
}

export default function App() {
  const [selectedEvent, setSelectedEvent] = useState(null)
  const [ticketType, setTicketType] = useState('standard')
  const [quantity, setQuantity] = useState(1)
  const [cart, setCart] = useState([])
  const [cartOpen, setCartOpen] = useState(false)
  const [checkoutBusy, setCheckoutBusy] = useState(false)
const [checkoutError, setCheckoutError] = useState('')
const [orderReceipt, setOrderReceipt] = useState(null)
const [ticketsOpen, setTicketsOpen] = useState(false)
const [tickets, setTickets] = useState([])
const [ticketsLoading, setTicketsLoading] = useState(false)
const [ticketsError, setTicketsError] = useState('')
  const [user, setUser] = useState(null)
  const [accountMode, setAccountMode] = useState(null)
  const [pendingItem, setPendingItem] = useState(null)

  const [events, setEvents] = useState([])
  const [category, setCategory] = useState('All')
  const [search, setSearch] = useState('')
  const [status, setStatus] = useState('loading')

  const remaining = selectedEvent?.remainingTickets ?? 0
  const unitPrice = ticketType === 'student'
    ? selectedEvent?.studentPrice ?? 0
    : selectedEvent?.regularPrice ?? 0

  useEffect(() => {
    return onAuthStateChanged(auth, setUser)
  }, [])

  useEffect(() => {
    const controller = new AbortController()

    async function loadEvents() {
      try {
        const response = await fetch('/api/events', { signal: controller.signal })
        if (!response.ok) throw new Error('Could not load events')
        setEvents(await response.json())
        setStatus('ready')
      } catch {
        if (!controller.signal.aborted) setStatus('error')
      }
    }

    loadEvents()
    return () => controller.abort()
  }, [])

  function putInCart(item) {
    setCheckoutError('')
setOrderReceipt(null)
    setCart((items) => [
      ...items.filter((entry) => entry.eventId !== item.eventId),
      item,
    ])
    setCartOpen(true)
  }

  function closeAccount() {
    setAccountMode(null)
    setPendingItem(null)
  }

  function finishAccount() {
    if (pendingItem) putInCart(pendingItem)
    closeAccount()
  }

  async function logOut() {
    await signOut(auth)
    setCart([])
    setCartOpen(false)
  }

  function openEvent(event) {
    setTicketType('standard')
    setQuantity(1)
    setSelectedEvent(event)
  }

  function addToCart() {
    if (!selectedEvent || quantity < 1 || quantity > remaining) return

    const item = {
      eventId: selectedEvent.id,
      title: selectedEvent.title,
      type: ticketType,
      quantity,
      total: unitPrice * quantity,
    }

    setSelectedEvent(null)

    if (!auth.currentUser) {
      setPendingItem(item)
      setAccountMode('login')
      return
    }

    putInCart(item)
  }
  async function openMyTickets() {
  const account = auth.currentUser
  if (!account) return

  setTicketsOpen(true)
  setTickets([])
  setTicketsError('')
  setTicketsLoading(true)

  try {
    const token = await account.getIdToken()
    const response = await fetch('/api/orders/my', {
      headers: { Authorization: `Bearer ${token}` },
    })

    if (!response.ok) throw new Error('Could not load your tickets.')
    setTickets(await response.json())
  } catch {
    setTicketsError('Could not load your tickets. Please try again.')
  } finally {
    setTicketsLoading(false)
  }
}
async function confirmOrder() {
  if (checkoutBusy || cart.length === 0) return

  const account = auth.currentUser
  if (!account) {
    setCheckoutError('Please log in to confirm your order.')
    return
  }

  setCheckoutBusy(true)
  setCheckoutError('')

  try {
    const token = await account.getIdToken()
    const response = await fetch('/api/orders', {
      method: 'POST',
      headers: {
        Authorization: `Bearer ${token}`,
        'Content-Type': 'application/json',
      },
      body: JSON.stringify({
        items: cart.map(({ eventId, type, quantity }) => ({ eventId, type, quantity })),
      }),
    })

    if (!response.ok) {
      const error = await response.json().catch(() => null)
      throw new Error(error?.detail ?? 'Could not confirm your order.')
    }

    const receipt = await response.json()
    setOrderReceipt(receipt)
    setCart([])
  } catch (error) {
    setCheckoutError(error.message)
  } finally {
    setCheckoutBusy(false)
  }
}
const ticketsByOrder = new Map()
for (const ticket of tickets) {
  if (!ticketsByOrder.has(ticket.orderId)) {
    ticketsByOrder.set(ticket.orderId, [])
  }
  ticketsByOrder.get(ticket.orderId).push(ticket)
}
  const query = search.trim().toLowerCase()
  const visibleEvents = events.filter((event) => {
    const matchesCategory = category === 'All' || event.category === category
    const matchesSearch = `${event.title} ${event.venue}`.toLowerCase().includes(query)
    return matchesCategory && matchesSearch
  })

  return (
    <>
      <CssBaseline />
      <Box sx={{ minHeight: '100vh', bgcolor: '#FFFFFF' }}>
        <Box component="header" sx={{ bgcolor: '#10264F', color: 'white', py: 2 }}>
          <Container
            sx={{ display: 'flex', alignItems: 'center', flexWrap: 'wrap', gap: 2 }}
          >
            <Typography variant="h5" fontWeight={800}>
<Box component="span" sx={{ whiteSpace: 'nowrap', letterSpacing: '-0.04em', fontWeight: 700 }}>
  Ticket<Box component="span" sx={{ color: '#93C5FD', fontWeight: 800 }}>Pulse</Box>
</Box>
            </Typography>

            <TextField
              label="Search events or venues"
              size="small"
              value={search}
              onChange={(event) => setSearch(event.target.value)}
              sx={{
                flex: '1 1 220px',
                maxWidth: 440,
                bgcolor: 'white',
                borderRadius: 1,
              }}
            />

            <Box sx={{ display: 'flex', alignItems: 'center', gap: 1, ml: 'auto' }}>
              {user ? (
<>
  <Button color="inherit" onClick={openMyTickets}>My Tickets</Button>
 <AdminMessages key={user.uid} user={user} />
  <Button color="inherit" onClick={logOut}>Log Out</Button>
</>              ) : (
                <>
                  <Button color="inherit" onClick={() => setAccountMode('login')}>
                    Log In
                  </Button>
                  <Button variant="contained" onClick={() => setAccountMode('signup')}>
                    Sign Up
                  </Button>
                </>
              )}

              <Button color="inherit" onClick={() => setCartOpen(true)}>
<IconButton
  color="inherit"
  aria-label={`Open cart, ${cart.reduce((sum, item) => sum + item.quantity, 0)} tickets`}
  onClick={() => setCartOpen(true)}
>
  <Badge
    badgeContent={cart.reduce((sum, item) => sum + item.quantity, 0)}
    color="primary"
  >
    <SvgIcon>
      <path d="M7 18c-1.1 0-1.99.9-1.99 2S5.9 22 7 22s2-.9 2-2-.9-2-2-2ZM1 2v2h2l3.6 7.59-1.35 2.45A1.99 1.99 0 0 0 7 17h12v-2H7l1.1-2h7.45a2 2 0 0 0 1.75-1.03l3.58-6.49A1 1 0 0 0 20 4H5.21l-.94-2H1Zm16 16c-1.1 0-1.99.9-1.99 2S15.9 22 17 22s2-.9 2-2-.9-2-2-2Z" />
    </SvgIcon>
  </Badge>
</IconButton>
              </Button>
            </Box>
          </Container>
        </Box>

        <Container
          component="main"
          maxWidth={false}
          sx={{ maxWidth: 1360, py: { xs: 4, md: 6 } }}
        >
          <Typography component="h1" variant="h4" fontWeight={800}>
            What’s On
          </Typography>

          <Tabs
            value={category}
            onChange={(_, selected) => setCategory(selected)}
            variant="scrollable"
            aria-label="Event categories"
            sx={{ mb: 3 }}
          >
            {categories.map((name) => <Tab key={name} label={name} value={name} />)}
          </Tabs>

          {status === 'loading' && <CircularProgress aria-label="Loading events" />}
          {status === 'error' && (
            <Alert severity="error">
              Could not load events. Check that the backend is running.
            </Alert>
          )}
          {status === 'ready' && visibleEvents.length === 0 && (
            <Typography>No events found.</Typography>
          )}

          <Box
            sx={{
              display: 'grid',
              gap: 2,
              gridTemplateColumns: {
                xs: '1fr',
                sm: 'repeat(2, minmax(0, 1fr))',
                lg: 'repeat(3, minmax(0, 1fr))',
              },
            }}
          >
            {visibleEvents.map((event) => (
              <EventCard key={event.id} event={event} onOpen={openEvent} />
            ))}
          </Box>
        </Container>
      </Box>

      <Dialog
        open={selectedEvent !== null}
        onClose={() => setSelectedEvent(null)}
        aria-labelledby="event-detail-title"
        fullWidth
        maxWidth="sm"
      >
        {selectedEvent && (
          <>
            <DialogTitle id="event-detail-title">{selectedEvent.title}</DialogTitle>

            <DialogContent dividers>
              {selectedEvent.imageUrl && (
                <Box
                  component="img"
                  src={selectedEvent.imageUrl}
                  alt=""
                  sx={{
                    display: 'block',
                    width: '100%',
                    maxHeight: 280,
                    objectFit: 'contain',
                    bgcolor: '#faf7f3',
                    borderRadius: 2,
                    mb: 2,
                  }}
                />
              )}

              <Typography>{selectedEvent.venue}</Typography>
              <Typography color="text.secondary">
                {dateFormat.format(new Date(selectedEvent.startsAt))}
              </Typography>
              <Typography sx={{ mt: 2 }}>
                Standard Ticket · {formatPrice(selectedEvent.regularPrice)}
              </Typography>
              <Typography sx={{ color: '#a03935', fontWeight: 700 }}>
                Student Ticket · {formatPrice(selectedEvent.studentPrice)}
              </Typography>
              <Typography variant="body2" sx={{ mt: 1 }}>
                {remaining > 0 ? `${remaining} tickets available` : 'Sold out'}
              </Typography>

              {remaining > 0 && (
                <Box sx={{ mt: 2, display: 'grid', gap: 1 }}>
                  <label>
                    Ticket type{' '}
                    <select
                      value={ticketType}
                      onChange={(event) => setTicketType(event.target.value)}
                    >
                      <option value="standard">Standard Ticket</option>
                      <option value="student">Student Ticket</option>
                    </select>
                  </label>

                  <label>
                    Quantity{' '}
                    <select
                      value={quantity}
                      onChange={(event) => setQuantity(Number(event.target.value))}
                    >
                      {Array.from({ length: remaining }, (_, index) => index + 1).map(
                        (count) => <option key={count} value={count}>{count}</option>
                      )}
                    </select>
                  </label>

                  <Typography fontWeight={700}>
                    Total: {formatPrice(unitPrice * quantity)}
                  </Typography>
                </Box>
              )}
{selectedEvent && (
  <EventQuestions
    key={selectedEvent.id}
    eventId={selectedEvent.id}
    user={user}
  />
)}

            </DialogContent>

            <DialogActions>
              <Button onClick={() => setSelectedEvent(null)}>Close</Button>
              <Button variant="contained" disabled={remaining === 0} onClick={addToCart}>
Add Tickets
              </Button>
            </DialogActions>
          </>
        )}
      </Dialog>

      <Dialog
        open={cartOpen}
        onClose={() => setCartOpen(false)}
        aria-labelledby="cart-title"
        fullWidth
        maxWidth="xs"
      >
        <DialogTitle id="cart-title">Your Cart</DialogTitle>

        <DialogContent dividers>
          {checkoutError && <Alert severity="error" sx={{ mb: 2 }}>{checkoutError}</Alert>}
{orderReceipt && (
  <Alert severity="success" sx={{ mb: 2 }}>
    Order confirmed. Total: {formatPrice(orderReceipt.total)}
  </Alert>
)}
          {cart.length === 0 ? (
orderReceipt ? null : <Typography>Your cart is empty.</Typography>          ) : (
            <>
              {cart.map((item) => (
                <Box key={item.eventId} sx={{ mb: 2 }}>
                  <Typography fontWeight={700}>{item.title}</Typography>
                  <Typography>
                    {item.quantity} × {item.type === 'student' ? 'Student Ticket' : 'Standard Ticket'}
                  </Typography>
                  <Typography>{formatPrice(item.total)}</Typography>
                  <Button
                    size="small"
                    onClick={() => setCart((items) =>
                      items.filter((entry) => entry.eventId !== item.eventId)
                    )}
                  >
                    Remove
                  </Button>
                </Box>
              ))}
              <Typography fontWeight={700}>
                Total: {formatPrice(cart.reduce((sum, item) => sum + item.total, 0))}
              </Typography>
            </>
          )}
        </DialogContent>

        <DialogActions>
          <Button onClick={() => setCartOpen(false)}>Close</Button>
       <Button
  variant="contained"
  onClick={confirmOrder}
  disabled={cart.length === 0 || checkoutBusy}
>
  {checkoutBusy ? 'Confirming…' : 'Confirm Order'}
</Button>
        </DialogActions>
      </Dialog>
<Dialog
  open={ticketsOpen}
  onClose={() => setTicketsOpen(false)}
  aria-labelledby="my-tickets-title"
  fullWidth
  maxWidth="sm"
>
  <DialogTitle id="my-tickets-title">My Tickets</DialogTitle>

  <DialogContent dividers>
    {ticketsLoading && <Typography>Loading tickets…</Typography>}
    {ticketsError && <Alert severity="error">{ticketsError}</Alert>}
    {!ticketsLoading && !ticketsError && tickets.length === 0 && (
      <Typography>You haven’t purchased any tickets yet.</Typography>
    )}

   {Array.from(ticketsByOrder, ([orderId, orderTickets]) => (
  <Box key={orderId} sx={{ mb: 3 }}>
    <Typography fontWeight={700} sx={{ overflowWrap: 'anywhere' }}>
      Order {orderId}
    </Typography>
    <Typography variant="body2" color="text.secondary" sx={{ mb: 1.5 }}>
      Purchased {dateFormat.format(new Date(orderTickets[0].purchasedAt))}
    </Typography>

    {orderTickets.map((ticket) => (
      <Box
        key={ticket.ticketCode}
        sx={{ mb: 1, p: 2, borderRadius: 2, bgcolor: '#F3F6FC' }}
      >
        <Typography fontWeight={700}>
          {ticket.eventTitle} · Ticket {ticket.ticketNumber}
        </Typography>
        <Typography>
          {ticket.ticketType === 'student' ? 'Student Ticket' : 'Standard Ticket'}
          {' · '}{formatPrice(ticket.unitPrice)}
        </Typography>
        <Typography
          variant="body2"
          sx={{ mt: 0.5, fontWeight: 700, overflowWrap: 'anywhere' }}
        >
          Ticket Code: {ticket.ticketCode}
        </Typography>
      </Box>
    ))}
  </Box>
))}
  </DialogContent>

  <DialogActions>
    <Button onClick={() => setTicketsOpen(false)}>Close</Button>
  </DialogActions>
</Dialog>
      {accountMode && (
        <AccountDialog
          key={accountMode}
          mode={accountMode}
          onSwitch={() => setAccountMode(accountMode === 'login' ? 'signup' : 'login')}
          onClose={closeAccount}
          onSuccess={finishAccount}
        />
      )}
    </>
  )
}