/*
import type { AuthRole, AuthTokenClaims, AuthUser } from './auth.model';

/!**
 * Structural JWT helpers.
 *
 * The payload is real base64 of the claims so a reload can rebuild the session from the
 * stored token alone, which is what a real app does before any request lands. The
 * signature is a fixed placeholder — nothing here verifies it, and nothing should: the
 * signature is the server's job, and faking a check would only pretend to be one.
 *!/

const BASE64URL_ALPHABET = /^[A-Za-z0-9\-_]+$/;

/!** Encodes to unpadded base64url, which is what the JWT spec uses. *!/
function encodeBase64Url(input: string): string {
  const bytes = new TextEncoder().encode(input);
  let binary = '';
  for (const byte of bytes) binary += String.fromCharCode(byte);

  const base64 = btoa(binary);
  return base64.replace(/\+/g, '-').replace(/\//g, '_').replace(/=+$/, '');
}

function decodeBase64Url(input: string): string {
  const base64 = input.replace(/-/g, '+').replace(/_/g, '/');
  const padded = base64.padEnd(Math.ceil(base64.length / 4) * 4, '=');

  const binary = atob(padded);
  const bytes = Uint8Array.from(binary, (char) => char.charCodeAt(0));
  return new TextDecoder().decode(bytes);
}

/!** Mints `header.payload.placeholder` with a real, decodable payload. *!/
export function mintToken(claims: AuthTokenClaims): string {
  const header = encodeBase64Url(JSON.stringify({ alg: 'HS256', typ: 'JWT' }));
  const payload = encodeBase64Url(JSON.stringify(claims));
  return `${header}.${payload}.mock-signature`;
}

/!**
 * Reads the claims back out. Returns null for anything that is not a token we minted:
 * a truncated value, a non-JSON segment, or claims missing the fields a session needs.
 *
 * Decoding is intentionally lenient about `exp` — the caller compares it — but strict
 * about shape, because a half-formed token would otherwise produce a signed-in user with
 * no username or role.
 *!/
export function decodeToken(token: string | null): AuthTokenClaims | null {
  if (!token) return null;

  const segments = token.split('.');
  if (segments.length !== 3) return null;

  const [header, payload] = segments;
  if (!header || !payload) return null;
  if (!BASE64URL_ALPHABET.test(header) || !BASE64URL_ALPHABET.test(payload)) return null;

  let parsed: unknown;
  try {
    parsed = JSON.parse(decodeBase64Url(payload));
  } catch {
    return null;
  }

  if (typeof parsed !== 'object' || parsed === null) return null;

  const claims = parsed as Partial<AuthTokenClaims>;
  if (
    typeof claims.sub !== 'string' ||
    typeof claims.email !== 'string' ||
    typeof claims.name !== 'string' ||
    typeof claims.username !== 'string' ||
    typeof claims.exp !== 'number'
  ) {
    return null;
  }

  return {
    sub: claims.sub,
    email: claims.email,
    name: claims.name,
    username: claims.username,
    avatarUrl: typeof claims.avatarUrl === 'string' ? claims.avatarUrl : null,
    roles: Array.isArray(claims.roles) ? (claims.roles.filter(isRole) as AuthRole[]) : ['USER'],
    exp: claims.exp,
  };
}

function isRole(value: unknown): value is AuthRole {
  return value === 'USER' || value === 'ADMIN';
}

/!** Rebuilds the user the claims describe, for session restore from a stored token. *!/
export function userFromClaims(claims: AuthTokenClaims): AuthUser {
  return {
    id: claims.sub,
    email: claims.email,
    name: claims.name,
    username: claims.username,
    avatarUrl: claims.avatarUrl,
    roles: claims.roles,
  };
}*/
