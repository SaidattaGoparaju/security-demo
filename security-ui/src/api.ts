import { getAuthToken } from './auth/cookies';
import type {
  AdminDashboardResponse,
  AdminStatsResponse,
  ApiErrorPayload,
  ApiResponse,
  AuthResponse,
  EndpointTestConfig,
  LoginRequest,
  PublicHelloResponse,
  PublicInfoResponse,
  RegisterRequest,
  User,
  UserDashboardResponse,
  UserDataResponse,
  UserProfileResponse,
} from './types';

export const API_BASE_URL = import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080';

export class ApiError extends Error {
  status: number | null;
  data: unknown;

  constructor(message: string, status: number | null, data: unknown) {
    super(message);
    this.name = 'ApiError';
    this.status = status;
    this.data = data;
  }
}

async function request<T>(path: string, init: RequestInit = {}): Promise<T> {
  const headers = new Headers(init.headers);
  const token = getAuthToken();

  if (token) {
    headers.set('Authorization', `Bearer ${token}`);
  }

  if (init.body && !headers.has('Content-Type')) {
    headers.set('Content-Type', 'application/json');
  }

  const response = await fetch(`${API_BASE_URL}${path}`, {
    ...init,
    headers,
  });

  const rawBody = await response.text();
  let data: unknown = null;

  if (rawBody) {
    try {
      data = JSON.parse(rawBody);
    } catch {
      data = rawBody;
    }
  }

  if (!response.ok) {
    const payload = (data ?? {}) as ApiErrorPayload;
    throw new ApiError(payload.message || response.statusText || 'Request failed', response.status, data);
  }

  return data as T;
}

function postJson<TResponse, TBody>(path: string, body: TBody): Promise<TResponse> {
  return request<TResponse>(path, {
    method: 'POST',
    body: JSON.stringify(body),
  });
}

export const authApi = {
  register: (data: RegisterRequest) => postJson<ApiResponse, RegisterRequest>('/api/auth/register', data),
  login: (data: LoginRequest) => postJson<AuthResponse, LoginRequest>('/api/auth/login', data),
};

export const publicApi = {
  hello: () => request<PublicHelloResponse>('/api/public/hello'),
  info: () => request<PublicInfoResponse>('/api/public/info'),
};

export const userApi = {
  dashboard: () => request<UserDashboardResponse>('/api/user/dashboard'),
  profile: () => request<UserProfileResponse>('/api/user/profile'),
  myData: () => request<UserDataResponse>('/api/user/my-data'),
};

export const adminApi = {
  dashboard: () => request<AdminDashboardResponse>('/api/admin/dashboard'),
  getAllUsers: () => request<User[]>('/api/admin/users'),
  stats: () => request<AdminStatsResponse>('/api/admin/stats'),
};

export const endpointTests: EndpointTestConfig[] = [
  {
    label: '/api/public/hello',
    method: 'GET',
    access: 'public',
    execute: publicApi.hello,
  },
  {
    label: '/api/public/info',
    method: 'GET',
    access: 'public',
    execute: publicApi.info,
  },
  {
    label: '/api/user/dashboard',
    method: 'GET',
    access: 'user',
    execute: userApi.dashboard,
  },
  {
    label: '/api/user/profile',
    method: 'GET',
    access: 'user',
    execute: userApi.profile,
  },
  {
    label: '/api/user/my-data',
    method: 'GET',
    access: 'user',
    execute: userApi.myData,
  },
  {
    label: '/api/admin/dashboard',
    method: 'GET',
    access: 'admin',
    execute: adminApi.dashboard,
  },
  {
    label: '/api/admin/users',
    method: 'GET',
    access: 'admin',
    execute: adminApi.getAllUsers,
  },
  {
    label: '/api/admin/stats',
    method: 'GET',
    access: 'admin',
    execute: adminApi.stats,
  },
];
