import { useEffect, useState } from 'react'
import { Alert, Box, Button, MenuItem, TextField, Typography } from '@mui/material'

const stockUrl = '/api/admin/stock'

export default function AdminStock({ user }) {
  const [events, setEvents] = useState([])
  const [eventId, setEventId] = useState('')
  const [draft, setDraft] = useState('')
  const [saving, setSaving] = useState(false)
  const [feedback, setFeedback] = useState(null)

  useEffect(() => {
    const controller = new AbortController()

    async function loadStock() {
      try {
        const token = await user.getIdToken()
        const response = await fetch(stockUrl, {
          headers: { Authorization: `Bearer ${token}` },
          signal: controller.signal,
        })

        if (!response.ok) throw new Error('Stock request failed')
        setEvents(await response.json())
      } catch {
        if (!controller.signal.aborted) {
          setFeedback({ severity: 'error', text: 'Could not load event stock.' })
        }
      }
    }

    loadStock()
    return () => controller.abort()
  }, [user])

  const event = events.find((entry) => String(entry.id) === eventId)
  const remaining = Number(draft)
  const valid = /^\d+$/.test(draft) && remaining <= 2147483647

  async function saveStock(submitEvent) {
    submitEvent.preventDefault()
    if (!event || !valid || saving) return

    setSaving(true)
    setFeedback(null)

    try {
      const token = await user.getIdToken()
      const response = await fetch(`${stockUrl}/${event.id}`, {
        method: 'PATCH',
        headers: {
          Authorization: `Bearer ${token}`,
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({
          expected: event.remaining_tickets,
          remaining,
        }),
      })

      if (response.status === 409) {
        setFeedback({
          severity: 'warning',
          text: 'Stock changed. Reopen the Update Stock tab and try again.',
        })
        return
      }

      if (!response.ok) throw new Error('Stock update failed')

      setEvents((current) =>
        current.map((entry) =>
          entry.id === event.id ? { ...entry, remaining_tickets: remaining } : entry
        )
      )
      setFeedback({ severity: 'success', text: 'Stock updated.' })
    } catch {
      setFeedback({ severity: 'error', text: 'Could not update stock.' })
    } finally {
      setSaving(false)
    }
  }

  return (
    <Box component="form" onSubmit={saveStock} sx={{ display: 'grid', gap: 2 }}>
      <TextField
        select
        label="Event"
        value={eventId}
        disabled={saving || events.length === 0}
        onChange={(change) => {
          const id = change.target.value
          const selected = events.find((entry) => String(entry.id) === id)
          setEventId(id)
          setDraft(String(selected.remaining_tickets))
          setFeedback(null)
        }}
      >
        {events.map((entry) => (
          <MenuItem key={entry.id} value={String(entry.id)}>
            {entry.title}
          </MenuItem>
        ))}
      </TextField>

      {event && (
        <>
          <Typography>Current stock: {event.remaining_tickets}</Typography>
          <TextField
            label="Remaining tickets"
            type="number"
            value={draft}
            disabled={saving}
            onChange={(change) => setDraft(change.target.value)}
          />
          <Button type="submit" variant="contained" disabled={!valid || saving}>
            Save Stock
          </Button>
        </>
      )}

      {feedback && <Alert severity={feedback.severity}>{feedback.text}</Alert>}
    </Box>
  )
}