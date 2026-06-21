import { Chip, Grid, Stack, Typography } from '@mui/material';
import { SectionBody, SectionCard } from '../shared/SectionCard';

const concepts = [
  {
    title: 'Authentication',
    description: 'Login exchanges username and password for a JWT. The UI keeps only the returned session fields and uses them to drive protected calls.',
    highlights: ['POST /api/auth/login', 'JWT response', 'Cookie-backed session'],
  },
  {
    title: 'Authorization',
    description: 'The backend decides access with URL rules and method annotations. ROLE_USER reaches user endpoints, while ROLE_ADMIN reaches both user and admin slices.',
    highlights: ['ROLE_USER', 'ROLE_ADMIN', '@PreAuthorize'],
  },
  {
    title: 'Request flow',
    description: 'Every request travels through a single fetch helper. Protected calls automatically include the bearer token from cookies, and failures surface as typed API errors.',
    highlights: ['Shared fetch client', 'Typed errors', 'Central API catalog'],
  },
];

export function ConceptsPanel() {
  return (
    <Grid container spacing={3}>
      {concepts.map((concept) => (
        <Grid key={concept.title} size={{ xs: 12, md: 4 }}>
          <SectionCard>
            <SectionBody>
              <Stack spacing={2.5}>
                <Typography variant="h4">{concept.title}</Typography>
                <Typography color="text.secondary" variant="body2">
                  {concept.description}
                </Typography>
                <Stack direction="row" flexWrap="wrap" gap={1}>
                  {concept.highlights.map((item) => (
                    <Chip key={item} label={item} variant="outlined" />
                  ))}
                </Stack>
              </Stack>
            </SectionBody>
          </SectionCard>
        </Grid>
      ))}
    </Grid>
  );
}