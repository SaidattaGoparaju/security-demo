import { Alert, Grid, Stack, Typography } from '@mui/material';
import { decodeJwt } from '../../auth/jwt';
import { SectionBody, SectionCard } from '../shared/SectionCard';
import type { AuthState } from '../../types';

function JsonBlock({ value }: { value: unknown }) {
  return (
    <pre style={{ margin: 0, whiteSpace: 'pre-wrap', wordBreak: 'break-word' }}>
      {JSON.stringify(value, null, 2)}
    </pre>
  );
}

export function TokenPanel({ auth }: { auth: AuthState | null }) {
  if (!auth) {
    return <Alert severity="info">Sign in first to inspect the JWT payload stored in cookies.</Alert>;
  }

  const decoded = decodeJwt(auth.token);
  const expiresAt = decoded?.exp ? new Date(decoded.exp * 1000).toLocaleString() : 'Unavailable';

  return (
    <Grid container spacing={3}>
      <Grid size={{ xs: 12, md: 4 }}>
        <SectionCard>
          <SectionBody>
            <Stack spacing={2}>
              <Typography variant="h4">Session facts</Typography>
              <Typography color="text.secondary" variant="body2">Username: {auth.username}</Typography>
              <Typography color="text.secondary" variant="body2">Role: {auth.role}</Typography>
              <Typography color="text.secondary" variant="body2">Expires: {expiresAt}</Typography>
            </Stack>
          </SectionBody>
        </SectionCard>
      </Grid>
      <Grid size={{ xs: 12, md: 8 }}>
        <SectionCard>
          <SectionBody>
            <Stack spacing={2.5}>
              <Typography variant="h4">Decoded JWT payload</Typography>
              <JsonBlock value={decoded ?? { error: 'Unable to decode token payload.' }} />
            </Stack>
          </SectionBody>
        </SectionCard>
      </Grid>
    </Grid>
  );
}