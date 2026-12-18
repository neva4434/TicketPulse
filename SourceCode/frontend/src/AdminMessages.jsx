import { useEffect, useState } from 'react'
import { Alert, Box, Button, CircularProgress, Divider, TextField, Typography } from '@mui/material'

const messagesUrl = '/api/admin/messages'

export default function AdminMessages({ user }) {
  const [messages, setMessages] = useState(null)
  const [loadFailed, setLoadFailed] = useState(false)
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

        if (!response.ok) throw new Error('Messages request failed')
        setMessages(await response.json())
      } catch {
        if (!controller.signal.aborted) setLoadFailed(true)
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
        setError('This question is no longer pending. Refresh the page.')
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

  if (loadFailed) return <Alert severity="error">Could not load questions.</Alert>
  if (messages === null) return <CircularProgress aria-label="Loading questions" />

  return (
    <>
      {error && <Alert severity="error" sx={{ mb: 2 }}>{error}</Alert>}
      {messages.length === 0 && <Typography>No questions yet.</Typography>}

      {messages.map((message, index) => (
        <Box key={message.id}>
          {index > 0 && <Divider sx={{ my: 2 }} />}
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
  )
}
