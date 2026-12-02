import { patchState, signalStore, withMethods, withState } from '@ngrx/signals';

export interface AppStoreState {
  isInitialized: boolean;
  globalLoading: boolean;
  isOnline: boolean;
  error: string | null;
}

export const AppStore = signalStore(
  { providedIn: 'root' },
  withState<AppStoreState>({
    isInitialized: false,
    globalLoading: false,
    isOnline: true,
    error: null,
  }),

  withMethods((store) => ({
    initNetworkListeners(): void {
      if (typeof window === 'undefined') return;

      const update = () => patchState(store, { isOnline: navigator.onLine });

      window.addEventListener('online', update);
      window.addEventListener('offline', update);

      // A document restored from bfcache can mount already offline, and no event fires.
      patchState(store, { isOnline: navigator.onLine });
    },

    setInitialized(value: boolean): void {
      patchState(store, { isInitialized: value });
    },

    setLoading(value = false): void {
      patchState(store, { globalLoading: value });
    },

    completeInitialization(): void {
      patchState(store, { isInitialized: true });
    },

    setInitializationError(errorMessage: string): void {
      patchState(store, { isInitialized: true, error: errorMessage });
    },
  })),
);