import {
  AppBar,
  Avatar,
  Box,
  Button,
  Chip,
  Container,
  Stack,
  Tab,
  Tabs,
  Toolbar,
  Typography,
  styled,
} from '@mui/material';
import type { ReactNode, SyntheticEvent } from 'react';
import type { AppTab, AuthState } from '../../types';

const tabLabels: Array<{ value: AppTab; label: string }> = [
  { value: 'overview', label: 'Overview' },
  { value: 'auth', label: 'Auth Flow' },
  { value: 'testing', label: 'API Testing' },
  { value: 'token', label: 'Token Inspect' },
];

const ShellRoot = styled(Box)({
  minHeight: '100vh',
  paddingBottom: 56,
});

const HeroBar = styled(AppBar)(({ theme }) => ({
  background: 'rgba(12, 15, 23, 0.82)',
  borderBottom: `1px solid ${theme.palette.divider}`,
  boxShadow: 'none',
  backdropFilter: 'blur(18px)',
}));

const HeroPanel = styled(Box)(({ theme }) => ({
  marginTop: theme.spacing(5),
  marginBottom: theme.spacing(4),
  padding: theme.spacing(4),
  borderRadius: 32,
  border: `1px solid ${theme.palette.divider}`,
  background: 'linear-gradient(135deg, rgba(194, 120, 51, 0.18), rgba(50, 81, 145, 0.12) 44%, rgba(11, 16, 26, 0.96) 100%)',
  boxShadow: '0 30px 90px rgba(4, 8, 16, 0.34)',
}));

const TabRail = styled(Box)(({ theme }) => ({
  marginTop: theme.spacing(3),
  borderRadius: 22,
  border: `1px solid ${theme.palette.divider}`,
  background: 'rgba(13, 18, 27, 0.74)',
  padding: theme.spacing(1),
  backdropFilter: 'blur(14px)',
}));

interface AppShellProps {
  activeTab: AppTab;
  auth: AuthState | null;
  children: ReactNode;
  onLogout: () => void;
  onTabChange: (tab: AppTab) => void;
}

export function AppShell({ activeTab, auth, children, onLogout, onTabChange }: AppShellProps) {
  const handleChange = (_event: SyntheticEvent, value: AppTab) => {
    onTabChange(value);
  };

  return (
    <ShellRoot>
      <HeroBar position="sticky">
        <Toolbar sx={{ gap: 2 }}>
          <Avatar sx={{ bgcolor: 'secondary.main', color: 'background.default', fontWeight: 700 }}>SS</Avatar>
          <Box>
            <Typography variant="h6">Spring Security UI</Typography>
            <Typography color="text.secondary" variant="body2">
              Clean client architecture with cookies, shared fetch, and typed API calls.
            </Typography>
          </Box>
          <Box sx={{ flexGrow: 1 }} />
          {auth ? (
            <Stack alignItems="center" direction="row" spacing={1.5}>
              <Chip color="secondary" label={auth.role} variant="outlined" />
              <Typography fontWeight={600} variant="body2">{auth.username}</Typography>
              <Button color="inherit" onClick={onLogout} variant="outlined">Logout</Button>
            </Stack>
          ) : (
            <Chip color="warning" label="Guest session" variant="outlined" />
          )}
        </Toolbar>
      </HeroBar>

      <Container maxWidth="lg">
        <HeroPanel>
          <Stack direction={{ xs: 'column', md: 'row' }} justifyContent="space-between" spacing={3}>
            <Box maxWidth={680}>
              <Typography color="secondary.light" gutterBottom variant="overline">
                Frontend Refresh
              </Typography>
              <Typography gutterBottom variant="h2">
                Standardized React structure for the Spring Security demo.
              </Typography>
              <Typography color="text.secondary" variant="body1">
                Authentication state is stored in cookies, requests flow through one fetch client, and the UI is split into focused MUI components instead of one large screen component.
              </Typography>
            </Box>
            <Stack direction={{ xs: 'row', md: 'column' }} spacing={1.5}>
              <Chip color="success" label="Cookie-backed auth" />
              <Chip color="primary" label="Centralized API module" />
              <Chip color="secondary" label="MUI styled components" />
            </Stack>
          </Stack>
        </HeroPanel>

        <TabRail>
          <Tabs onChange={handleChange} value={activeTab} variant="scrollable">
            {tabLabels.map((tab) => (
              <Tab key={tab.value} label={tab.label} value={tab.value} />
            ))}
          </Tabs>
        </TabRail>

        <Box sx={{ mt: 4 }}>{children}</Box>
      </Container>
    </ShellRoot>
  );
}