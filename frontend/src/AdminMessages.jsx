import { Tab, Tabs } from '@mui/material'
import AdminAddEvent from './AdminAddEvent.jsx'
import AdminStock from './AdminStock.jsx'
import { useEffect, useState } from 'react'
import {
  Alert,
  Box,
  Button,
  Dialog,
  DialogActions,
  DialogContent,
  DialogTitle,
  TextField,
  Typography,
} from '@mui/material'

const messagesUrl = '/api/admin/messages'

export default function AdminMessages({ user }) {
  const [messages, setMessages] = useState(null)
  const [open, setOpen] = useState(false)
 const [tab, setTab] = useState('messages')
  const [drafts, setDrafts] = useState({})
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState('')

  useEffect(() => {
    const controller = new AbortController()

    async function loadMessages() {
      try {
        const token = await user.getIdToken()
        const response = await fetch(messagesUrl, {
          headers: { Authorization: `Bearer ${token}` },
          signal: controller.signal,
        })

        if (response.ok) {
          setMessages(await response.json())
        }
      } catch (error) {
        if (!controller.signal.aborted) {
          console.error('Could not load admin messages.', error)
        }
      }
    }

    loadMessages()
    return () => controller.abort()
  }, [user])

  async function publishReply(id) {
    const answer = (drafts[id] ?? '').trim()
    if (!answer || saving) return

    setSaving(true)
    setError('')

    try {
      const token = await user.getIdToken()
      const response = await fetch(`${messagesUrl}/${id}`, {
        method: 'PATCH',
        headers: {
          Authorization: `Bearer ${token}`,
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({ answer }),
      })

      if (response.status === 409) {
        setError('This question is no longer pending. Close the panel and refresh the page.')
        return
      }

      if (!response.ok) throw new Error('Publish failed')

      setMessages((current) =>
        current.map((message) =>
          message.id === id ? { ...message, answer } : message
        )
      )
    } catch {
      setError('Could not publish the reply. Please try again.')
    } finally {
      setSaving(false)
    }
  }

  async function deleteMessage(id) {
    if (saving || !window.confirm('Permanently delete this question and its reply?')) {
      return
    }

    setSaving(true)
    setError('')

    try {
      const token = await user.getIdToken()
      const response = await fetch(`${messagesUrl}/${id}`, {
        method: 'DELETE',
        headers: { Authorization: `Bearer ${token}` },
      })

      if (!response.ok) throw new Error('Delete failed')

      setMessages((current) => current.filter((message) => message.id !== id))
    } catch {
      setError('Could not delete the question. Please try again.')
    } finally {
      setSaving(false)
    }
  }

  if (messages === null) return null

  return (
    <>
      <Button color="inherit" onClick={() => setOpen(true)}>
        Admin Panel
      </Button>

      <Dialog open={open} onClose={() => setOpen(false)} fullWidth maxWidth="sm">
<DialogTitle>Admin Panel</DialogTitle>

<Tabs value={tab} onChange={(_, nextTab) => setTab(nextTab)}>
  <Tab value="messages" label="Messages" />
  <Tab value="stock" label="Update Stock" />
  <Tab value="add" label="Manage Events" />
</Tabs>
       <DialogContent dividers>
  {tab === 'add' ? (
  open && <AdminAddEvent user={user} />
) : tab === 'stock' ? (
  open && <AdminStock user={user} />
) : (
  <>
      {error && <Alert severity="error" sx={{ mb: 2 }}>{error}</Alert>}
      {messages.length === 0 && <Typography>No questions yet.</Typography>}

      {messages.map((message) => (
        <Box key={message.id} sx={{ mb: 3 }}>
          <Typography fontWeight={700}>{message.event_title}</Typography>
          <Typography sx={{ mb: 1, overflowWrap: 'anywhere' }}>
            {message.question}
          </Typography>

          {message.answer != null ? (
            <Typography sx={{ mb: 1, overflowWrap: 'anywhere' }}>
              TicketPulse: {message.answer}
            </Typography>
          ) : (
            <>
              <TextField
                label="Reply"
                multiline
                minRows={2}
                fullWidth
                value={drafts[message.id] ?? ''}
                onChange={(event) => {
                  const answer = event.target.value.slice(0, 500)
                  setDrafts((current) => ({ ...current, [message.id]: answer }))
                }}
              />
              <Button
                sx={{ mt: 1 }}
                disabled={saving || !(drafts[message.id] ?? '').trim()}
                onClick={() => publishReply(message.id)}
              >
                Publish Reply
              </Button>
            </>
          )}

          <Button
            sx={{ mt: 1 }}
            color="error"
            disabled={saving}
            onClick={() => deleteMessage(message.id)}
          >
            Delete
          </Button>
        </Box>
      ))}
    </>
  )}
</DialogContent>

        <DialogActions>
          <Button onClick={() => setOpen(false)}>Close</Button>
        </DialogActions>
      </Dialog>
    </>
  )
}