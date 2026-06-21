export interface LoginRequest {
  username: string;
  password: string;
}

export interface RegisterRequest {
  username: string;
  password: string;
  role?: string;
}

export interface AuthResponse {
  token: string;
  username: string;
  role: string;
  message: string;
}

export interface ApiResponse {
  success: boolean;
  message: string;
  data?: unknown;
}

export interface User {
  id: number;
  username: string;
  role: string;
  password: string;
}

export interface AuthState {
  token: string;
  username: string;
  role: string;
}

export interface PublicHelloResponse {
  message: string;
  status: string;
}

export interface PublicInfoResponse {
  app: string;
  version: string;
  endpoints: Record<string, string>;
}

export interface UserDashboardResponse {
  message: string;
  username: string;
  roles: string;
  access: string;
}

export interface UserProfileResponse {
  username: string;
  authorities: string;
  authenticated: boolean;
}

export interface UserDataResponse {
  data: string;
  note: string;
}

export interface AdminDashboardResponse {
  message: string;
  username: string;
  access: string;
}

export interface AdminStatsResponse {
  totalUsers: number;
  serverTime: number;
}

export interface ApiErrorPayload {
  message?: string;
  success?: boolean;
  data?: unknown;
}

export type AccessLevel = 'public' | 'user' | 'admin';

export interface TestResult {
  endpoint: string;
  method: string;
  status: number | null;
  data: unknown;
  error: string | null;
  timestamp: string;
  access: AccessLevel;
}

export interface EndpointTestConfig {
  label: string;
  method: 'GET';
  access: AccessLevel;
  execute: () => Promise<unknown>;
}

export type AppTab = 'overview' | 'auth' | 'testing' | 'token';

export interface DecodedJwt {
  sub?: string;
  role?: string;
  exp?: number;
  iat?: number;
}
