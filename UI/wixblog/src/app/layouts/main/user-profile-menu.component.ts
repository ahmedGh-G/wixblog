/*
import { ChangeDetectionStrategy, Component, computed, inject } from '@angular/core';
import { NgIcon, provideIcons } from '@ng-icons/core';
import { lucideCircleHelp, lucideContrast, lucideSettings } from '@ng-icons/lucide';
import { RouterLink } from '@angular/router';
import { HlmAvatarImports } from '@spartan-ng/helm/avatar';
import { HlmDropdownMenuImports } from '@spartan-ng/helm/dropdown-menu';
import { ShellStore } from '@core/layout/shell.store';

import { AppearanceDialog } from '@features/settings/components/appearance-dialog.component';
import type { ThemePreference } from '@features/settings/data/settings.model';

import { HlmDialogService } from '@shared/ui/dialog/src';

import { PATHS } from '@shared/paths';
import { AuthFacadeService } from '@core/auth/AuthFacadeService';

@Component({
  selector: 'app-user-profile-menu',
  imports: [RouterLink, NgIcon, HlmAvatarImports, HlmDropdownMenuImports],
  providers: [provideIcons({ lucideContrast, lucideSettings, lucideCircleHelp })],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <div hlmDropdownMenu class="min-w-[17.5rem] rounded-2xl p-0" align="end" sideOffset="8">
      <div class="flex items-center gap-3 px-4 py-4">
        <hlm-avatar size="lg" class="shrink-0">
          @if (displayAvatar(); as src) {
            <img hlmAvatarImage [src]="src" alt="" />
          } @else {
            <span hlmAvatarFallback class="text-sm">{{ initial() }}</span>
          }
        </hlm-avatar>

        <div class="min-w-0">
          <p class="truncate text-sm font-semibold">{{ displayName() }}</p>
          <!--
            Only rendered with a session. Signed out there is no username to build a
            profile URL from, and an empty one would resolve to the bare /@ matcher
            rather than a real profile.
          -->
          @if (auth.isAuthenticated()) {
            <a
              [routerLink]="profilePath()"
              class="text-muted-foreground hover:text-foreground text-sm transition-colors"
            >
              View profile
            </a>
          } @else {
            <a
              [routerLink]="PATHS.login"
              class="text-muted-foreground hover:text-foreground text-sm transition-colors"
            >
              Sign in
            </a>
          }
        </div>
      </div>

      <div class="bg-foreground h-[3px] w-full"></div>

      <div class="p-1.5">
        <button hlmDropdownMenuItem type="button" (click)="openAppearance()">
          <ng-icon name="lucideContrast" aria-hidden="true" />
          <span class="flex-1">Appearance</span>
          <span class="text-muted-foreground text-xs">{{ themeLabel() }}</span>
          <span
            class="bg-secondary text-secondary-foreground rounded px-1.5 py-0.5 text-[10px] font-semibold tracking-wide uppercase"
          >
            Beta
          </span>
        </button>

        <a hlmDropdownMenuItem [routerLink]="settingsPath()">
          <ng-icon name="lucideSettings" aria-hidden="true" />
          Settings
        </a>

        <button hlmDropdownMenuItem type="button">
          <ng-icon name="lucideCircleHelp" aria-hidden="true" />
          Help
        </button>
      </div>

      <div hlmDropdownMenuSeparator class="bg-border/70 -mx-1 my-1"></div>

      <div class="p-1.5">
        @if (auth.isAuthenticated()) {
          <button
            hlmDropdownMenuItem
            type="button"
            class="h-auto flex-col items-start gap-0 py-3"
            (click)="signOut()"
          >
            <span class="text-sm font-normal">Sign out</span>
            <span class="text-muted-foreground text-xs">{{ displayEmail() }}</span>
          </button>
        } @else {
          <a hlmDropdownMenuItem [routerLink]="PATHS.login">
            <ng-icon name="lucideCircleHelp" aria-hidden="true" />
            Sign in
          </a>
        }
      </div>

      <div hlmDropdownMenuSeparator class="bg-border/70 -mx-1 my-1"></div>

      <div class="flex flex-wrap gap-x-3 gap-y-1 px-4 py-3">
        @for (link of footerLinks; track link.label) {
          <a
            [routerLink]="link.path"
            class="text-muted-foreground hover:text-foreground text-xs transition-colors"
          >
            {{ link.label }}
          </a>
        }
        <span class="text-muted-foreground text-xs">More</span>
      </div>
    </div>
  `,
  styles: [],
})
export class UserProfileMenu {
  /!** Exposed for the template, which links to the login page directly when signed out. *!/
  protected readonly PATHS = PATHS;
  protected readonly auth = inject(AuthFacadeService);
  /!*  protected readonly displayAvatar = computed(() => this.auth.displayAvatar());
  protected readonly displayName = computed(() => this.auth.displayName());
  protected readonly displayEmail = computed(() => this.auth.displayEmail());
  protected readonly displayUsername = computed(() => this.auth.user()?.username ?? '');
  protected readonly initial = computed(() => this.displayName().charAt(0).toUpperCase());*!/
  protected readonly footerLinks = [
    { label: 'About', path: PATHS.about },
    { label: 'Blog', path: PATHS.home },
    { label: 'Careers', path: PATHS.home },
    { label: 'Privacy', path: PATHS.privacy },
    { label: 'Terms', path: PATHS.terms },
  ];
  private readonly shell = inject(ShellStore);
  protected readonly currentTheme = computed<ThemePreference>(() => {
    if (this.shell.autoTheme()) return 'AUTO';
    return this.shell.theme() === 'dark' ? 'DARK' : 'LIGHT';
  });
  protected themeLabel = computed(() => {
    if (this.shell.autoTheme()) return 'Auto';
    return this.shell.theme() === 'dark' ? 'Dark' : 'Light';
  });
  private readonly dialog = inject(HlmDialogService);

  /!**
   * Opened imperatively rather than through `hlmDialogTrigger`: this component is the
   * dropdown's lazy content, so selecting the item destroys it in the same tick the
   * dialog would open, taking the dialog's own state with it. The service keeps the
   * dialog in an overlay that outlives the menu.
   *!/
  protected openAppearance = () => {
    this.dialog.open(AppearanceDialog, { contentClass: 'sm:max-w-lg' });
  };

  protected profilePath = () => PATHS.profile(this.displayUsername());

  protected settingsPath = () => PATHS.settings;

  protected signOut = () => this.auth.logout();
}
*/
