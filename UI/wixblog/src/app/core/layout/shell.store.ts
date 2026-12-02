import { computed, effect } from '@angular/core';
import {
  patchState,
  signalStore,
  withComputed,
  withHooks,
  withMethods,
  withState,
} from '@ngrx/signals';

export type ShellTheme = 'light' | 'dark';

export interface ShellStoreState {
  isSidebarOpen: boolean;
  theme: ShellTheme;
  autoTheme: boolean;
  pageTitle: string;
}

const THEME_STORAGE_KEY = 'wixblog.theme';

function readStoredTheme(): { theme: ShellTheme; autoTheme: boolean } {
  try {
    const raw = localStorage.getItem(THEME_STORAGE_KEY);
    return raw === 'LIGHT' || raw === 'DARK'
      ? { theme: raw === 'DARK' ? 'dark' : 'light', autoTheme: false }
      : { theme: 'light', autoTheme: true };
  } catch {
    return { theme: 'light', autoTheme: true };
  }
}

// Prerender runs this store on the server, where matchMedia throws a bare ReferenceError
// that takes the whole render down.
function prefersDark(): boolean {
  if (typeof document === 'undefined' || typeof matchMedia === 'undefined') return false;
  return matchMedia('(prefers-color-scheme: dark)').matches;
}

export const ShellStore = signalStore(
  { providedIn: 'root' },
  withState<ShellStoreState>({
    isSidebarOpen: true,
    ...readStoredTheme(),
    pageTitle: '',
  }),

  withComputed(({ isSidebarOpen, theme, autoTheme }) => ({
    effectiveTheme: computed<ShellTheme>(() => (autoTheme() ? (prefersDark() ? 'dark' : 'light') : theme())),
    sidebarVisible: computed(() => isSidebarOpen()),
  })),

  withMethods((store) => ({
    toggleSidebar(): void {
      patchState(store, { isSidebarOpen: !store.isSidebarOpen() });
    },

    setPageTitle(title: string): void {
      patchState(store, { pageTitle: title });
      if (typeof document === 'undefined') return;
      document.title = title ? `${title} · WixBlog` : 'WixBlog';
    },

    toggleTheme(): void {
      this.setTheme(store.effectiveTheme() === 'dark' ? 'light' : 'dark', false);
    },

    setTheme(theme: ShellTheme, autoTheme: boolean): void {
      patchState(store, { theme, autoTheme });
      try {
        if (autoTheme) localStorage.removeItem(THEME_STORAGE_KEY);
        else localStorage.setItem(THEME_STORAGE_KEY, theme === 'dark' ? 'DARK' : 'LIGHT');
      } catch {
        // storage blocked: the in-memory theme still applies for this session
      }
    },
  })),

  // The class is applied here rather than in setTheme so the stored theme lands on the
  // document at boot, before any view paints.
  withHooks({
    onInit(store) {
      const paint = () => {
        if (typeof document === 'undefined') return;
        document.documentElement.classList.toggle('dark', store.effectiveTheme() === 'dark');
      };

      effect(paint);

      if (typeof matchMedia !== 'undefined') {
        matchMedia('(prefers-color-scheme: dark)').addEventListener('change', paint);
      }
    },
  }),
);