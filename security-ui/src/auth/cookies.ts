import type { AuthState } from '../types';

const COOKIE_PREFIX = 'spring_security_demo';
const TOKEN_KEY = `${COOKIE_PREFIX}_token`;
const USERNAME_KEY = `${COOKIE_PREFIX}_username`;
const ROLE_KEY = `${COOKIE_PREFIX}_role`;
const COOKIE_MAX_AGE = 60 * 60 * 8;

function buildCookieAttributes(maxAge: number) {
  const secure = window.location.protocol === 'https:' ? '; Secure' : '';
  return `; Path=/; Max-Age=${maxAge}; SameSite=Lax${secure}`;
}

function setCookie(name: string, value: string, maxAge: number) {
  document.cookie = `${name}=${encodeURIComponent(value)}${buildCookieAttributes(maxAge)}`;
}

function getCookie(name: string) {
  const target = `${name}=`;
  const match = document.cookie
    .split('; ')
    .find((entry) => entry.startsWith(target));

  if (!match) {
    return null;
  }

  return decodeURIComponent(match.slice(target.length));
}

function clearCookie(name: string) {
  document.cookie = `${name}=; Path=/; Max-Age=0; SameSite=Lax`;
}

export function persistAuthState(auth: AuthState) {
  setCookie(TOKEN_KEY, auth.token, COOKIE_MAX_AGE);
  setCookie(USERNAME_KEY, auth.username, COOKIE_MAX_AGE);
  setCookie(ROLE_KEY, auth.role, COOKIE_MAX_AGE);
}

export function loadAuthState(): AuthState | null {
  const token = getCookie(TOKEN_KEY);
  const username = getCookie(USERNAME_KEY);
  const role = getCookie(ROLE_KEY);

  if (!token || !username || !role) {
    return null;
  }

  return { token, username, role };
}

export function clearAuthState() {
  clearCookie(TOKEN_KEY);
  clearCookie(USERNAME_KEY);
  clearCookie(ROLE_KEY);
}

export function getAuthToken() {
  return getCookie(TOKEN_KEY);
}