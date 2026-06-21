import type { DecodedJwt } from '../types';

export function decodeJwt(token: string): DecodedJwt | null {
  try {
    const payload = token.split('.')[1];

    if (!payload) {
      return null;
    }

    return JSON.parse(atob(payload)) as DecodedJwt;
  } catch {
    return null;
  }
}