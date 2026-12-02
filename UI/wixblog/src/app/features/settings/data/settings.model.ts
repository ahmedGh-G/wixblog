export type ThemePreference = 'AUTO' | 'LIGHT' | 'DARK';

export interface SettingsState {
  readonly email: string;
  readonly username: string;
  readonly displayName: string;
  readonly pronouns: string;
  readonly shortBio: string;
  readonly avatarUrl: string;
  readonly hideHighlights: boolean;
  readonly provideFeedback: boolean;
  readonly blockedUsers: readonly string[];
}

export const THEME_STORAGE_KEY = 'wixblog.theme';

export const DEFAULT_SETTINGS: SettingsState = {
  email: 'ahmed.ghorbel1998@gmail.com',
  username: '@ahmed.ghorbel1998',
  displayName: 'Ahmed Ghorbel',
  pronouns: '',
  shortBio: '',
  avatarUrl: 'https://i.pravatar.cc/160?img=15',
  hideHighlights: false,
  provideFeedback: false,
  blockedUsers: [],
};

export const NAME_MAX = 50;
export const PRONOUNS_MAX = 4;
export const BIO_MAX = 160;