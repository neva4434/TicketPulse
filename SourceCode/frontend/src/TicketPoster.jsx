import { Box } from '@mui/material'

export default function TicketPoster({ imageUrl }) {
  if (!imageUrl) return null

  return (
    <Box
      component="img"
      src={imageUrl}
      alt=""
      loading="lazy"
      onError={(event) => { event.currentTarget.hidden = true }}
      sx={{ width: 72, height: 80, objectFit: 'contain', borderRadius: 1, flexShrink: 0 }}
    />
  )
}
