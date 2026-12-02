/*

import { MIN_PASSWORD_LENGTH } from './auth.model';
import { mintToken } from './auth-token';

/!**
 * The mock auth backend.
 *
 * Stands in for the dev server so the whole auth path — service, interceptor, guards — can
 * run for real with nothing listening. Deleting `mock-backend.interceptor.ts` and pointing
 * `AUTH_API` at the live host is the only change a real backend requires; the request and
 * response shapes here are the contract.
 *!/

export const AUTH_API = {
  login: '/api/auth/login',
  register: '/api/auth/register',
  me: '/api/auth/me',
} as const;

/!** Token lifetime, matching a typical dev-server default. *!/
export const MOCK_EXPIRES_IN = 60 * 60 * 8;

export interface AuthFailure {
  readonly code: string;
  readonly message: string;
}

/!**
 * Permissive by design, so the app is explorable without credentials — with one escape
 * hatch each way: a password under {@link MIN_PASSWORD_LENGTH}, or the word `fail`
 * anywhere in the email, is refused. That makes the 401 path reachable without needing a
 * real server that can fail.
 *!/
export function authenticate({ email, password }: LoginRequest): AuthResponse | AuthFailure {
  if (password.length < MIN_PASSWORD_LENGTH) {
    return { code: 'WEAK_PASSWORD', message: `Password must be at least ${MIN_PASSWORD_LENGTH} characters.` };
  }

  if (email.toLowerCase().includes('fail')) {
    return { code: 'INVALID_CREDENTIALS', message: 'Those credentials do not match an account.' };
  }

  return success(email, password);
}

export function register(request: RegisterRequest): AuthResponse | AuthFailure {
  if (request.password.length < MIN_PASSWORD_LENGTH) {
    return { code: 'WEAK_PASSWORD', message: `Password must be at least ${MIN_PASSWORD_LENGTH} characters.` };
  }

  if (request.username.trim().length === 0) {
    return { code: 'INVALID_CREDENTIALS', message: 'Choose a username.' };
  }

  return success(request.email, request.password, {
    name: request.name.trim() || titleCase(request.email),
    username: request.username.trim(),
  });
}

function success(email: string, password: string, identity?: { name: string; username: string }): AuthResponse {
  const trimmed = email.trim().toLowerCase();
  const user = buildUser(trimmed, identity);

  return {
    accessToken: mintToken({
      sub: user.id,
      email: user.email,
      name: user.name,
      username: user.username,
      avatarUrl: user.avatarUrl,
      roles: user.roles,
      exp: Math.floor(Date.now() / 1000) + MOCK_EXPIRES_IN,
    }),
    expiresIn: MOCK_EXPIRES_IN,
    user,
  };
}

/!**
 * Derives a whole profile from the email, so any address works. A local part containing
 * `admin` mints an ADMIN, which is what makes the `roleGuard('ADMIN')` branch reachable
 * without editing code.
 *!/
function buildUser(email: string, identity?: { name: string; username: string }): AuthUser {
  const localPart = email.split('@')[0] ?? 'member';
  const roles: AuthRole[] = localPart.includes('admin') ? ['ADMIN', 'USER'] : ['USER'];

  const username = identity?.username ?? localPart.replace(/[^a-z0-9]+/gi, '-').toLowerCase();
  const name = identity?.name ?? titleCase(localPart);

  return {
    id: `u-${username}`,
    email,
    name,
    username,
    avatarUrl: avatarFor(username),
    roles,
  };
}

/!**
 * Stable portrait per username, so the same account always gets the same face across
 * reloads and the profile menu and profile page agree. Hashing the username rather than
 * listing names keeps it working for any email, since every account is derived.
 *!/
function avatarFor(username: string): string {
  let hash = 0;
  for (let index = 0; index < username.length; index++) {
    hash = (hash * 31 + username.charCodeAt(index)) % 100000;
  }

  return `https://i.pravatar.cc/160?img=${(hash % 70) + 1}`;
}

function titleCase(value: string): string {
  return value
    .split(/[-._]+/)
    .filter(Boolean)
    .map((part) => part.charAt(0).toUpperCase() + part.slice(1))
    .join(' ');
}*/
