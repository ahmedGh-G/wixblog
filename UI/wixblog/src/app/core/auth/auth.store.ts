import { computed, Injectable, signal } from '@angular/core';

export interface UserProfile {
  id?: number;
  username: string;
  email: string;
  roles: string[];
}

@Injectable({
  providedIn: 'root',
})
export class AuthStore {
  // --- Core State Storage (Private Signals) ---
  private _token = signal<string | null>(localStorage.getItem('token'));
  // --- Read-Only Selectors (Exposed to UI Components) ---
  token = this._token.asReadonly();
  isAuthenticated = computed(() => !!this._token());
  private _refreshToken = signal<string | null>(localStorage.getItem('refreshToken'));
  refreshToken = this._refreshToken.asReadonly();
  private _user = signal<UserProfile | null>(null);
  user = this._user.asReadonly();
  private _theme = signal<'light' | 'dark'>(
    (localStorage.getItem('theme') as 'light' | 'dark') || 'dark',
  );
  currentTheme = this._theme.asReadonly();
  private _sidebarOpen = signal<boolean>(true);
  isSidebarOpen = this._sidebarOpen.asReadonly();

  // --- Auth Mutation Mutations/Actions ---
  setSession(token: string, refreshToken: string | null, user: UserProfile): void {
    localStorage.setItem('token', token);
    this._token.set(token);
    this._user.set(user);

    if (refreshToken) {
      localStorage.setItem('refreshToken', refreshToken);
      this._refreshToken.set(refreshToken);
    }
  }

  clearSession(): void {
    localStorage.removeItem('token');
    localStorage.removeItem('refreshToken');
    this._token.set(null);
    this._refreshToken.set(null);
    this._user.set(null);
  }

  // --- UI Layout Mutations/Actions ---
  toggleTheme(): void {
    const nextTheme = this._theme() === 'light' ? 'dark' : 'light';
    localStorage.setItem('theme', nextTheme);
    this._theme.set(nextTheme);
  }

  toggleSidebar(): void {
    this._sidebarOpen.update((state) => !state);
  }
}
