import { useEffect, useState } from 'react'
import { Alert, Box, Button, TextField, Typography } from '@mui/material'
import { auth } from './firebase'

export default function EventQuestions({ eventId, user }) {
  const [answers, setAnswers] = useState([])
  const [loading, setLoading] = useState(true)
  const [loadError, setLoadError] = useState(false)
  const [question, setQuestion] = useState('')
  const [sending, setSending] = useState(false)
  const [message, setMessage] = useState(null)

  const url = `/api/events/${eventId}/questions`

  useEffect(() => {
    const controller = new AbortController()

    async function loadAnswers() {
      try {
        const response = await fetch(url, { signal: controller.signal })
        if (!response.ok) throw new Error()
        setAnswers(await response.json())
      } catch {
        if (!controller.signal.aborted) setLoadError(true)
      } finally {
        if (!controller.signal.aborted) setLoading(false)
      }
    }

    loadAnswers()
    return () => controller.abort()
  }, [url])

  async function submitQuestion(event) {
    event.preventDefault()

    const text = question.trim()
    const account = auth.currentUser
    if (sending || !account || !text || text.length > 500) return

    setSending(true)
    setMessage(null)

    try {
      const token = await account.getIdToken()
      const response = await fetch(url, {
        method: 'POST',
        headers: {
          Authorization: `Bearer ${token}`,
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({ question: text }),
      })

      if (!response.ok) throw new Error()

      setQuestion('')
      setMessage({
        severity: 'success',
        text: 'Question submitted. It will appear after an admin replies.',
      })
    } catch {
      setMessage({ severity: 'error', text: 'Could not submit your question. Please try again.' })
    } finally {
      setSending(false)
    }
  }

  return (
    <Box component="section" sx={{ mt: 3, pt: 2, borderTop: '1px solid #DCE4F2' }}>
      <Typography component="h3" variant="h6" sx={{ mb: 1 }}>
        Questions &amp; Answers
      </Typography>

      {loading && <Typography>Loading questions…</Typography>}
      {loadError && <Alert severity="error">Could not load questions.</Alert>}
      {!loading && !loadError && answers.length === 0 && (
        <Typography color="text.secondary">No answered questions yet.</Typography>
      )}

      {answers.map((entry) => (
        <Box key={entry.id} sx={{ my: 1, p: 1.5, borderRadius: 2, bgcolor: '#F3F6FC' }}>
          <Typography fontWeight={700}>{entry.question}</Typography>
          <Typography>TicketPulse: {entry.answer}</Typography>
        </Box>
      ))}

      {user ? (
        <Box component="form" onSubmit={submitQuestion} sx={{ display: 'grid', gap: 1, mt: 2 }}>
          <TextField
            label="Ask a question"
            value={question}
            onChange={(event) => setQuestion(event.target.value)}
            multiline
            minRows={2}
            slotProps={{ htmlInput: { maxLength: 500 } }}
          />
          <Button
            type="submit"
            variant="outlined"
            disabled={!question.trim() || sending}
            sx={{ justifySelf: 'start' }}
          >
            {sending ? 'Sending…' : 'Send Question'}
          </Button>
          {message && <Alert severity={message.severity}>{message.text}</Alert>}
        </Box>
      ) : (
        <Typography variant="body2" color="text.secondary" sx={{ mt: 1 }}>
          Log in to ask a question.
        </Typography>
      )}
    </Box>
  )
}