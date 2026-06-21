import {
  Accordion,
  AccordionDetails,
  AccordionSummary,
  Chip,
  Stack,
  Typography,
  styled,
} from '@mui/material';
import type { TestResult } from '../../types';

const ResultAccordion = styled(Accordion)(({ theme }) => ({
  background: 'rgba(12, 17, 25, 0.7)',
  border: `1px solid ${theme.palette.divider}`,
  borderRadius: '18px !important',
  boxShadow: 'none',
  '&::before': {
    display: 'none',
  },
}));

function formatStatus(result: TestResult) {
  if (result.status === null) {
    return 'No response';
  }

  return `${result.status}`;
}

function statusColor(status: number | null): 'success' | 'warning' | 'error' | 'default' {
  if (status !== null && status >= 200 && status < 300) {
    return 'success';
  }

  if (status === 401) {
    return 'warning';
  }

  if (status === 403 || status === null || status >= 400) {
    return 'error';
  }

  return 'default';
}

export function ResultsList({ results }: { results: TestResult[] }) {
  return (
    <Stack spacing={2}>
      {results.map((result) => (
        <ResultAccordion key={`${result.endpoint}-${result.timestamp}`} disableGutters>
          <AccordionSummary>
            <Stack alignItems="center" direction="row" spacing={1.5} sx={{ width: '100%' }}>
              <Chip color="primary" label={result.method} size="small" />
              <Typography fontFamily="monospace" sx={{ flexGrow: 1 }} variant="body2">
                {result.endpoint}
              </Typography>
              <Chip color={statusColor(result.status)} label={formatStatus(result)} size="small" />
              <Chip label={result.access.toUpperCase()} size="small" variant="outlined" />
              <Typography color="text.secondary" variant="caption">{result.timestamp}</Typography>
            </Stack>
          </AccordionSummary>
          <AccordionDetails>
            <pre style={{ margin: 0, whiteSpace: 'pre-wrap', wordBreak: 'break-word' }}>
              {result.error ? `Error: ${result.error}\n\n${JSON.stringify(result.data, null, 2)}` : JSON.stringify(result.data, null, 2)}
            </pre>
          </AccordionDetails>
        </ResultAccordion>
      ))}
    </Stack>
  );
}