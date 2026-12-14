import { useEffect, useState } from 'react'
import { Alert, Box, Button, MenuItem, TextField } from '@mui/material'

export default function AdminAddEvent({ user }) {
      const [categories, setCategories] = useState([])
  const [saving, setSaving] = useState(false)
  const [feedback, setFeedback] = useState(null)
const [events, setEvents] = useState([])
const [selectedId, setSelectedId] = useState('')

const selected = events.find((event) => String(event.id) === selectedId)
const localStart = selected
  ? new Date(Date.parse(selected.startsAt) + 3 * 60 * 60 * 1000)
      .toISOString()
      .slice(0, 16)
  : ''
  useEffect(() => {
    const controller = new AbortController()

    async function loadCategories() {
      try {
        const response = await fetch('/api/events', { signal: controller.signal })
        if (!response.ok) throw new Error('Events request failed')

        const events = await response.json()
        setEvents(events)
        setCategories([...new Set(events.map((event) => event.category).filter(Boolean))])
      } catch {
        if (!controller.signal.aborted) {
          setFeedback({ severity: 'error', text: 'Could not load event categories.' })
        }
      }
    }

    loadCategories()
    return () => controller.abort()
  }, [])

  async function addEvent(event) {
    event.preventDefault()
    if (saving) return

    const form = event.currentTarget
    const fields = new FormData(form)
    const regularPrice = fields.get('regularPrice')
    const studentPrice = fields.get('studentPrice')

    if (Number(studentPrice) >= Number(regularPrice)) {
      setFeedback({
        severity: 'error',
        text: 'Student price must be lower than standard price.',
      })
      return
    }

    setSaving(true)
    setFeedback(null)

    try {
      const token = await user.getIdToken()
     const url = selected ? `/api/admin/events/${selected.id}` : '/api/admin/events'
const response = await fetch(url, {
  method: selected ? 'PATCH' : 'POST', 
        headers: {
          Authorization: `Bearer ${token}`,
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({
          title: fields.get('title'),
          category: fields.get('category'),
          venue: fields.get('venue'),
          startsAt: `${fields.get('startsAt')}:00+03:00`,
          regularPrice,
          studentPrice,
remainingTickets: selected ? selected.remainingTickets : Number(fields.get('remainingTickets')),
          imageUrl: fields.get('imageUrl'),
        }),
      })

      if (response.status === 400) {
        setFeedback({ severity: 'error', text: 'Please check the event fields.' })
        return
      }

      if (!response.ok) throw new Error('Create event failed')

      form.reset()
     setFeedback({
  severity: 'success',
  text: 'Event saved. Refresh the page to see the changes in What’s On.',
})
    } catch {
      setFeedback({ severity: 'error', text: 'Could not add the event.' })
    } finally {
      setSaving(false)
    }
  }
async function archiveEvent() {
  if (!selected || saving) return
  if (!window.confirm(`Archive "${selected.title}" and close ticket sales?`)) return

  setSaving(true)
  setFeedback(null)

  try {
    const token = await user.getIdToken()
    const response = await fetch(`/api/admin/events/${selected.id}`, {
      method: 'DELETE',
      headers: { Authorization: `Bearer ${token}` },
    })

    if (!response.ok) throw new Error('Archive failed')

    setEvents((current) => current.filter((event) => event.id !== selected.id))
    setSelectedId('')
    setFeedback({
      severity: 'success',
      text: 'Event archived. Refresh the page to update What’s On.',
    })
  } catch {
    setFeedback({ severity: 'error', text: 'Could not archive the event.' })
  } finally {
    setSaving(false)
  }
}
 return (
  <Box sx={{ display: 'grid', gap: 2 }}>
    <TextField
      select
      label="Event to manage"
      value={selectedId}
      disabled={saving}
      onChange={(event) => {
        setSelectedId(event.target.value)
        setFeedback(null)
      }}
    >
      <MenuItem value="">Create a new event</MenuItem>
      {events.map((event) => (
        <MenuItem key={event.id} value={String(event.id)}>
          {event.title}
        </MenuItem>
      ))}
    </TextField>

    <Box key={selectedId} component="form" onSubmit={addEvent} sx={{ display: 'grid', gap: 2 }}>
      <TextField name="title" label="Event title" defaultValue={selected?.title ?? ''} required />
      <TextField name="category" label="Category" select defaultValue={selected?.category ?? ''} required>
        {categories.map((category) => (
          <MenuItem key={category} value={category}>{category}</MenuItem>
        ))}
      </TextField>
      <TextField name="venue" label="Venue" defaultValue={selected?.venue ?? ''} required />
      <TextField
        name="startsAt"
        label="Date and time (Istanbul)"
        type="datetime-local"
        defaultValue={localStart}
        required
        slotProps={{ inputLabel: { shrink: true } }}
      />
      <TextField
        name="regularPrice"
        label="Standard price (TRY)"
        type="number"
        defaultValue={selected?.regularPrice ?? ''}
        required
        slotProps={{ htmlInput: { min: 0, step: '0.01' } }}
      />
      <TextField
        name="studentPrice"
        label="Student price (TRY)"
        type="number"
        defaultValue={selected?.studentPrice ?? ''}
        required
        slotProps={{ htmlInput: { min: 0, step: '0.01' } }}
      />
      {!selected && (
        <TextField
          name="remainingTickets"
          label="Available tickets"
          type="number"
          required
          slotProps={{ htmlInput: { min: 0, max: 2147483647, step: 1 } }}
        />
      )}
      <TextField
        name="imageUrl"
        label="Poster URL or path (optional)"
        defaultValue={selected?.imageUrl ?? ''}
      />
      <Button type="submit" variant="contained" disabled={saving || categories.length === 0}>
        {selected ? 'Save Changes' : 'Add Event'}
      </Button>
      {selected && (
        <Button type="button" color="error" disabled={saving} onClick={archiveEvent}>
          Archive Event
        </Button>
      )}
    </Box>

    {feedback && <Alert severity={feedback.severity}>{feedback.text}</Alert>}
  </Box>
)
}