import { useState } from 'react'
import {
  Alert, Button, Dialog, DialogActions, DialogContent, DialogTitle, TextField,
} from '@mui/material'
import {
  createUserWithEmailAndPassword,
  signInWithEmailAndPassword,
} from 'firebase/auth'
import { auth } from './firebase'

export default function AccountDialog({ mode, onSwitch, onClose, onSuccess }) {
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)
  const signingUp = mode === 'signup'

  async function handleSubmit(event) {
    event.preventDefault()
    if (busy) return

    setError('')
    setBusy(true)

    try {
      if (signingUp) {
        await createUserWithEmailAndPassword(auth, email.trim(), password)
      } else {
        await signInWithEmailAndPassword(auth, email.trim(), password)
      }
    } catch (err) {
      const messages = {
        'auth/email-already-in-use': 'This email already has an account. Please log in.',
        'auth/weak-password': 'Please choose a password with at least 6 characters.',
        'auth/invalid-credential': 'Check your email and password and try again.',
        'auth/network-request-failed': 'Check your internet connection and try again.',
      }

      setError(messages[err.code] ?? 'Something went wrong. Please try again.')
      setBusy(false)
      return
    }

    setBusy(false)
    onSuccess()
  }

  return (
    <Dialog
      open
      onClose={busy ? undefined : onClose}
      aria-labelledby="account-title"
      fullWidth
      maxWidth="xs"
    >
      <form onSubmit={handleSubmit}>
        <DialogTitle id="account-title">
          {signingUp ? 'Create an Account' : 'Log In'}
        </DialogTitle>

        <DialogContent sx={{ display: 'grid', gap: 2 }}>
          {error && <Alert severity="error">{error}</Alert>}

          <TextField
            label="Email"
            type="email"
            autoComplete="email"
            margin="dense"
            value={email}
            onChange={(event) => setEmail(event.target.value)}
            required
          />

          <TextField
            label="Password"
            type="password"
            autoComplete={signingUp ? 'new-password' : 'current-password'}
            value={password}
            onChange={(event) => setPassword(event.target.value)}
            required
          />

          <Button type="button" onClick={onSwitch} disabled={busy}>
            {signingUp ? 'Already have an account? Log In' : 'New to TicketPulse? Sign Up'}
          </Button>
        </DialogContent>

        <DialogActions>
          <Button type="button" onClick={onClose} disabled={busy}>
            Cancel
          </Button>
          <Button type="submit" variant="contained" disabled={busy}>
            {busy ? 'Please wait…' : signingUp ? 'Sign Up' : 'Log In'}
          </Button>
        </DialogActions>
      </form>
    </Dialog>
  )
}