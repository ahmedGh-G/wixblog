export const AUTH_STORAGE_KEY = 'wixblog.auth';
export const MIN_PASSWORD_LENGTH = 8;

export const AUTH_ROLES = ['USER', 'ADMIN'] as const;
export type AuthRole = (typeof AUTH_ROLES)[number];
