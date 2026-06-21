import { createContext } from 'react';
import type { AuthResponse, AuthState } from '../types';

export interface AuthContextValue {
  auth: AuthState | null;
  isAuthenticated: boolean;
  login: (response: AuthResponse) => void;
  logout: () => void;
}

export const AuthContext = createContext<AuthContextValue | undefined>(undefined);