import { Alert, Button, Chip, Grid, Stack, Typography } from '@mui/material';
import { endpointTests } from '../../api';
import { SectionBody, SectionCard } from '../shared/SectionCard';
import { ResultsList } from './ResultsList';
import type { AuthState, TestResult } from '../../types';

interface TestingPanelProps {
  auth: AuthState | null;
  isAuthenticated: boolean;
  results: TestResult[];
  summary: {
    total: number;
    success: number;
    unauthorized: number;
    forbidden: number;
  };
  testing: boolean;
  onRunTests: () => Promise<void>;
}

export function TestingPanel({ auth, isAuthenticated, results, summary, testing, onRunTests }: TestingPanelProps) {
  return (
    <Grid container spacing={3}>
      <Grid size={{ xs: 12, md: 5 }}>
        <SectionCard>
          <SectionBody>
            <Stack spacing={3}>
              <Typography variant="h4">Endpoint runner</Typography>
              <Typography color="text.secondary" variant="body2">
                Run the full API matrix from one panel. Public, user, and admin routes are all exercised through the same request client so you can see 200, 401, and 403 behavior clearly.
              </Typography>
              <Stack direction="row" flexWrap="wrap" gap={1}>
                <Chip color="success" label={`${summary.success} success`} />
                <Chip color="warning" label={`${summary.unauthorized} unauthorized`} />
                <Chip color="error" label={`${summary.forbidden} forbidden`} />
                <Chip label={`${summary.total} total`} variant="outlined" />
              </Stack>
              <Button onClick={() => void onRunTests()} size="large" variant="contained">
                {testing ? 'Running checks...' : 'Run all endpoint checks'}
              </Button>
              {isAuthenticated ? (
                <Alert severity="success">Active session: {auth?.username} with {auth?.role}.</Alert>
              ) : (
                <Alert severity="info">No active session. Protected endpoints should return 401 until you sign in.</Alert>
              )}
            </Stack>
          </SectionBody>
        </SectionCard>
      </Grid>
      <Grid size={{ xs: 12, md: 7 }}>
        <SectionCard>
          <SectionBody>
            <Stack spacing={2.5}>
              <Typography variant="h4">Test catalog</Typography>
              <Stack direction="row" flexWrap="wrap" gap={1}>
                {endpointTests.map((endpoint) => (
                  <Chip key={endpoint.label} label={`${endpoint.method} ${endpoint.label}`} variant="outlined" />
                ))}
              </Stack>
            </Stack>
          </SectionBody>
        </SectionCard>
      </Grid>
      <Grid size={12}>
        <SectionCard>
          <SectionBody>
            <Stack spacing={3}>
              <Typography variant="h4">Results</Typography>
              {results.length === 0 ? (
                <Alert severity="info">Run the checks to populate live responses from the backend.</Alert>
              ) : (
                <ResultsList results={results} />
              )}
            </Stack>
          </SectionBody>
        </SectionCard>
      </Grid>
    </Grid>
  );
}