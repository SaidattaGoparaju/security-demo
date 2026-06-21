import { useMemo, useState, type ReactNode } from 'react';
import { AuthContext, type AuthContextValue } from './context';
import { clearAuthState, loadAuthState, persistAuthState } from './cookies';
import type { AuthState } from '../types';

export function AuthProvider({ children }: { children: ReactNode }) {
  const [auth, setAuth] = useState<AuthState | null>(() => loadAuthState());

  const value = useMemo<AuthContextValue>(() => ({
    auth,
    isAuthenticated: Boolean(auth),
    login: (response) => {
      const nextAuth = {
        token: response.token,
    username: response.username,
        role: response.role,
      };

      persistAuthState(nextAuth);
      setAuth(nextAuth);
    },
    logout: () => {
      clearAuthState();
      setAuth(null);
    },
  }), [auth]);

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}