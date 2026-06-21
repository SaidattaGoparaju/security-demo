import { useState } from 'react';
import {
  Alert,
  Box,
  Button,
  Divider,
  FormControl,
  Grid,
  InputLabel,
  MenuItem,
  Select,
  Stack,
  TextField,
  Typography,
} from '@mui/material';
import { styled } from '@mui/material/styles';
import { SectionBody, SectionCard } from '../shared/SectionCard';
import type { AuthState, LoginRequest, RegisterRequest } from '../../types';

const FormCard = styled(SectionCard)({
  height: '100%',
});

interface AuthPanelProps {
  auth: AuthState | null;
  loginPending: boolean;
  registerPending: boolean;
  onLogin: (credentials: LoginRequest) => Promise<void>;
  onRegister: (payload: RegisterRequest) => Promise<void>;
}

export function AuthPanel({ auth, loginPending, registerPending, onLogin, onRegister }: AuthPanelProps) {
  const [loginForm, setLoginForm] = useState<LoginRequest>({ username: '', password: '' });
  const [registerForm, setRegisterForm] = useState<RegisterRequest>({
    username: '',
    password: '',
    role: 'ROLE_USER',
  });

  return (
    <Grid container spacing={3}>
      <Grid size={{ xs: 12, md: 6 }}>
        <FormCard>
          <SectionBody>
            <Stack spacing={3}>
              <Box>
                <Typography gutterBottom variant="h4">Sign in</Typography>
                <Typography color="text.secondary" variant="body2">
                  Existing demo users: admin/admin123 and user/user123.
                </Typography>
              </Box>
              <TextField
                fullWidth
                label="Username"
                onChange={(event) => setLoginForm((current) => ({ ...current, username: event.target.value }))}
                value={loginForm.username}
              />
              <TextField
                fullWidth
                label="Password"
                onChange={(event) => setLoginForm((current) => ({ ...current, password: event.target.value }))}
                type="password"
                value={loginForm.password}
              />
              <Button
                disabled={loginPending || !loginForm.username || !loginForm.password}
                onClick={() => void onLogin(loginForm)}
                size="large"
                variant="contained"
              >
                {loginPending ? 'Signing in...' : 'Sign in'}
              </Button>
            </Stack>
          </SectionBody>
        </FormCard>
      </Grid>
      <Grid size={{ xs: 12, md: 6 }}>
        <FormCard>
          <SectionBody>
            <Stack spacing={3}>
              <Box>
                <Typography gutterBottom variant="h4">Register</Typography>
                <Typography color="text.secondary" variant="body2">
                  Create a new user and choose a role that maps to the backend rules.
                </Typography>
              </Box>
              <TextField
                fullWidth
                label="Username"
                onChange={(event) => setRegisterForm((current) => ({ ...current, username: event.target.value }))}
                value={registerForm.username}
              />
              <TextField
                fullWidth
                label="Password"
                onChange={(event) => setRegisterForm((current) => ({ ...current, password: event.target.value }))}
                type="password"
                value={registerForm.password}
              />
              <FormControl fullWidth>
                <InputLabel id="role-label">Role</InputLabel>
                <Select
                  label="Role"
                  labelId="role-label"
                  onChange={(event) => setRegisterForm((current) => ({ ...current, role: event.target.value }))}
                  value={registerForm.role ?? 'ROLE_USER'}
                >
                  <MenuItem value="ROLE_USER">ROLE_USER</MenuItem>
                  <MenuItem value="ROLE_ADMIN">ROLE_ADMIN</MenuItem>
                </Select>
              </FormControl>
              <Button
                disabled={registerPending || !registerForm.username || !registerForm.password}
                onClick={() => void onRegister(registerForm)}
                size="large"
                variant="outlined"
              >
                {registerPending ? 'Creating account...' : 'Create account'}
              </Button>
            </Stack>
          </SectionBody>
        </FormCard>
      </Grid>
      <Grid size={12}>
        <SectionCard>
          <SectionBody>
            <Stack spacing={2.5}>
              <Typography variant="h5">Session storage policy</Typography>
              <Typography color="text.secondary" variant="body2">
                This client stores token, username, and role in cookies with `SameSite=Lax` instead of `localStorage`. The backend still expects a bearer token, so the shared fetch client reads the cookie and attaches the header for every protected request.
              </Typography>
              <Divider flexItem />
              {auth ? (
                <Alert severity="success">Signed in as {auth.username} with {auth.role}.</Alert>
              ) : (
                <Alert severity="info">No active session. Sign in to exercise protected endpoints.</Alert>
              )}
            </Stack>
          </SectionBody>
        </SectionCard>
      </Grid>
    </Grid>
  );
}