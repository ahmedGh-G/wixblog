import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { NgIcon, provideIcons } from '@ng-icons/core';
import { lucideArrowUpRight } from '@ng-icons/lucide';
import { PageWithRail } from '@shared/components/page-with-rail.component';
import { HlmDialogImports } from '@shared/ui/dialog/src';

import { AppearanceDialog } from '../components/appearance-dialog.component';
import { BlockedUsersDialog } from '../components/blocked-users-dialog.component';
import { ConfirmDialog } from '../components/confirm-dialog.component';
import { EmailDialog } from '../components/email-dialog.component';
import { ProfileInfoDialog } from '../components/profile-info-dialog.component';

import { ShellStore } from '@core/layout/shell.store';

import { DEFAULT_SETTINGS, type SettingsState } from '../data/settings.model';

const TABS = [
  'Account',
  'Publishing',
  'Privacy',
  'Notifications',
  'Membership and payment',
  'Security and apps',
];

const HELP_ARTICLES = [
  'Sign in or sign up to Medium',
  'Your profile page',
  'Writing and publishing your first story',
  "About Medium's distribution system",
  'Get started with the Partner Program',
];

const FOOTER_LINKS = [
  'Help',
  'Status',
  'About',
  'Careers',
  'Press',
  'Blog',
  'Store',
  'Privacy',
  'Rules',
  'Terms',
  'Text to speech',
];

/**
 * `prototyping/settings/fullpage.png`
 *
 * Only the Account tab is built; the other five render as disabled text rather than
 * pretending to have content. The page owns the dialogs, `SettingsStore` owns the values.
 */
@Component({
  selector: 'app-settings-page',
  imports: [
    RouterLink,
    NgIcon,
    PageWithRail,
    HlmDialogImports,
    EmailDialog,
    ProfileInfoDialog,
    AppearanceDialog,
    BlockedUsersDialog,
    ConfirmDialog,
  ],
  providers: [provideIcons({ lucideArrowUpRight })],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <app-page-with-rail railLabel="Help">
      <div pageWithRailMain>
        <section data-section="Page header section">
          <h1 class="text-4xl font-bold tracking-tight">Settings</h1>
        </section>

        <nav data-section="Tabs section" class="mt-8 border-b border-border">
          <ul class="flex flex-wrap gap-x-8 gap-y-2">
            @for (tab of tabs; track tab; let first = $first) {
              <li>
                <span
                  class="block pb-3 text-sm"
                  [class.border-b-2]="first"
                  [class.border-foreground]="first"
                  [class.font-medium]="first"
                  [class.text-muted-foreground]="!first"
                  [class.cursor-not-allowed]="!first"
                >
                  {{ tab }}
                </span>
              </li>
            }
          </ul>
        </nav>

        <section data-section="Profile group" class="mt-10">
          <h2 class="mb-8 text-sm font-bold">Profile</h2>

          <!--
            Dialog pattern, per the Spartan docs: the trigger lives inside hlm-dialog and
            picks up the dialog through DI, and *hlmDialogPortal applies BrnDialogContent,
            which is the only thing that registers the template for open(). Dropping either
            half makes open() return silently, so the dialog simply never appears.
          -->
          <hlm-dialog>
            <button
              type="button"
              hlmDialogTrigger
              class="hover:bg-accent/50 block w-full border-b border-border py-5 text-left"
            >
              <span class="flex items-baseline justify-between gap-4">
                <span class="text-sm">Email address</span>
                <span class="text-muted-foreground truncate text-sm">{{ settings().email }}</span>
              </span>
              <span class="text-muted-foreground mt-1 block text-sm">
                Edit the email address you use to sign in to Medium.
              </span>
            </button>

            <hlm-dialog-content *hlmDialogPortal>
              <app-email-dialog
                [value]="settings().email"
                (saved)="update({ email: $event })"
              />
            </hlm-dialog-content>
          </hlm-dialog>

          <div class="border-b border-border py-5">
            <div class="flex items-baseline justify-between gap-4">
              <span class="text-sm">Username and subdomain</span>
              <span class="text-muted-foreground truncate text-sm">{{ settings().username }}</span>
            </div>
            <p class="text-muted-foreground mt-1 text-sm">Edit your &#64;username and subdomain.</p>
          </div>

          <hlm-dialog>
            <button
              type="button"
              hlmDialogTrigger
              class="hover:bg-accent/50 block w-full border-b border-border py-5 text-left"
            >
              <span class="flex items-baseline justify-between gap-4">
                <span class="text-sm">Profile information</span>
                <span class="flex shrink-0 items-center gap-2 text-sm">
                  {{ settings().displayName }}
                  <img
                    [src]="settings().avatarUrl"
                    alt=""
                    class="size-6 rounded-full object-cover"
                  />
                </span>
              </span>
              <span class="text-muted-foreground mt-1 block text-sm">
                Edit your photo, name, pronouns, short bio, etc.
              </span>
            </button>

            <hlm-dialog-content *hlmDialogPortal>
              <app-profile-info-dialog [current]="settings()" (saved)="update($event)" />
            </hlm-dialog-content>
          </hlm-dialog>

          <hlm-dialog>
            <button
              type="button"
              hlmDialogTrigger
              class="hover:bg-accent/50 block w-full border-b border-border py-5 text-left"
            >
              <span class="flex items-baseline justify-between gap-4">
                <span class="flex items-center gap-2 text-sm">
                  Appearance
                  <span
                    class="bg-secondary text-secondary-foreground rounded px-1.5 py-0.5 text-xs"
                  >
                    Beta
                  </span>
                </span>
                <span class="text-muted-foreground text-sm">{{ themeLabel() }}</span>
              </span>
              <span class="text-muted-foreground mt-1 block text-sm">
                Choose how Medium looks to you.
              </span>
            </button>

            <hlm-dialog-content *hlmDialogPortal>
              <app-appearance-dialog />
            </hlm-dialog-content>
          </hlm-dialog>

          <div
            class="hover:bg-accent/50 flex w-full items-start justify-between gap-4 border-b border-border py-5"
          >
            <span>
              <span class="block text-sm">Profile design</span>
              <span class="text-muted-foreground mt-1 block text-sm">
                Edit the appearance of your profile.
              </span>
            </span>
            <ng-icon name="lucideArrowUpRight" class="text-muted-foreground mt-1 size-4 shrink-0" />
          </div>

          <div
            class="hover:bg-accent/50 flex w-full items-start justify-between gap-4 border-b border-border py-5"
          >
            <span>
              <span class="block text-sm">Custom domain</span>
              <span class="text-muted-foreground mt-1 block text-sm">
                Upgrade to a Medium Membership to redirect your profile URL to a domain like
                yourdomain.com.
              </span>
            </span>
            <span class="flex shrink-0 items-center gap-3">
              <span class="text-muted-foreground text-sm">None</span>
              <ng-icon name="lucideArrowUpRight" class="text-muted-foreground size-4" />
            </span>
          </div>
        </section>

        <section data-section="Stories group" class="mt-10">
          <h2 class="mb-8 text-sm font-bold">Stories</h2>

          <div
            class="hover:bg-accent/50 flex w-full items-start justify-between gap-4 border-b border-border py-5"
          >
            <span>
              <span class="block text-sm">Partner Program</span>
              <span class="text-muted-foreground mt-1 block text-sm">
                You are not enrolled in the Partner Program.
              </span>
            </span>
            <ng-icon name="lucideArrowUpRight" class="text-muted-foreground mt-1 size-4 shrink-0" />
          </div>

          <div
            class="hover:bg-accent/50 flex w-full items-start justify-between gap-4 border-b border-border py-5"
          >
            <span>
              <span class="block text-sm">Third-party AI and your stories</span>
              <span class="text-muted-foreground mt-1 block text-sm">
                Edit how AI companies access your content.
              </span>
            </span>
            <ng-icon name="lucideArrowUpRight" class="text-muted-foreground mt-1 size-4 shrink-0" />
          </div>

          <label class="flex items-start justify-between gap-4 border-b border-border py-5">
            <span>
              <span class="block text-sm">Hide highlights from others</span>
              <span class="text-muted-foreground mt-1 block text-sm">
                Hide highlights made by other readers on stories you view.
              </span>
            </span>
            <input
              hlmCheckbox
              type="checkbox"
              class="mt-1"
              [checked]="settings().hideHighlights"
              (change)="update({ hideHighlights: $any($event.target).checked })"
            />
          </label>
        </section>

        <section data-section="Recommendations group" class="mt-10">
          <h2 class="mb-8 text-sm font-bold">Recommendations</h2>

          <div
            class="hover:bg-accent/50 flex w-full items-start justify-between gap-4 border-b border-border py-5"
          >
            <span>
              <span class="block text-sm">Refine recommendations</span>
              <span class="text-muted-foreground mt-1 block text-sm">
                Edit what you follow to refine your recommendations.
              </span>
            </span>
            <ng-icon name="lucideArrowUpRight" class="text-muted-foreground mt-1 size-4 shrink-0" />
          </div>

          <div
            class="hover:bg-accent/50 flex w-full items-start justify-between gap-4 border-b border-border py-5"
          >
            <span>
              <span class="block text-sm">Muted writers and publications</span>
              <span class="text-muted-foreground mt-1 block text-sm">
                Edit which writers and publications you have muted.
              </span>
            </span>
            <ng-icon name="lucideArrowUpRight" class="text-muted-foreground mt-1 size-4 shrink-0" />
          </div>

          <hlm-dialog>
            <button
              type="button"
              hlmDialogTrigger
              class="hover:bg-accent/50 flex w-full items-start justify-between gap-4 border-b border-border py-5 text-left"
            >
              <span>
                <span class="block text-sm">Blocked users</span>
                <span class="text-muted-foreground mt-1 block text-sm">
                  Edit the list of users you have blocked.
                </span>
              </span>
              <ng-icon
                name="lucideArrowUpRight"
                class="text-muted-foreground mt-1 size-4 shrink-0"
              />
            </button>

            <hlm-dialog-content *hlmDialogPortal>
              <app-blocked-users-dialog
                [blocked]="settings().blockedUsers"
                (unblocked)="unblockUser($event)"
              />
            </hlm-dialog-content>
          </hlm-dialog>
        </section>

        <section data-section="Account group" class="mt-10">
          <h2 class="mb-8 text-sm font-bold">Account</h2>

          <label class="flex items-start justify-between gap-4 border-b border-border py-5">
            <span>
              <span class="block text-sm">Provide Feedback</span>
              <span class="text-muted-foreground mt-1 block text-sm">
                Receive occasional invitations to share your feedback with Medium.
              </span>
              <a routerLink="/" class="text-foreground mt-1 block text-sm underline">
                Share feedback now
              </a>
            </span>
            <input
              hlmCheckbox
              type="checkbox"
              class="mt-1"
              [checked]="settings().provideFeedback"
              (change)="update({ provideFeedback: $any($event.target).checked })"
            />
          </label>

          <hlm-dialog>
            <button
              type="button"
              hlmDialogTrigger
              class="hover:bg-accent/50 block w-full border-b border-border py-5 text-left"
            >
              <span class="text-destructive block text-sm">Deactivate account</span>
              <span class="text-muted-foreground mt-1 block text-sm">
                Deactivating will suspend your account until you sign back in.
              </span>
            </button>

            <hlm-dialog-content *hlmDialogPortal>
              <app-confirm-dialog
                title="Deactivate account"
                description="Deactivating will suspend your account until you sign back in."
                confirmLabel="Deactivate"
                (confirmed)="onDestructive()"
              />
            </hlm-dialog-content>
          </hlm-dialog>

          <hlm-dialog>
            <button
              type="button"
              hlmDialogTrigger
              class="hover:bg-accent/50 block w-full py-5 text-left"
            >
              <span class="text-destructive block text-sm">Delete account</span>
              <span class="text-muted-foreground mt-1 block text-sm">
                Permanently delete your account and all of your content.
              </span>
            </button>

            <hlm-dialog-content *hlmDialogPortal>
              <app-confirm-dialog
                title="Delete account"
                description="Permanently delete your account and all of your content."
                confirmLabel="Delete"
                (confirmed)="onDestructive()"
              />
            </hlm-dialog-content>
          </hlm-dialog>
        </section>
      </div>

      <div pageWithRailAside class="flex flex-col gap-10">
        <section data-section="Suggested help articles section">
          <h2 class="mb-6 text-sm font-bold">Suggested help articles</h2>
          <ul class="flex flex-col gap-4">
            @for (article of helpArticles; track article) {
              <li>
                <a routerLink="/" class="hover:text-foreground text-sm">{{ article }}</a>
              </li>
            }
          </ul>
        </section>

        <section data-section="Footer links section">
          <ul class="text-muted-foreground flex flex-wrap gap-x-3 gap-y-1.5 text-xs">
            @for (link of footerLinks; track link) {
              <li>
                <a routerLink="/" class="hover:text-foreground">{{ link }}</a>
              </li>
            }
          </ul>
        </section>
      </div>
    </app-page-with-rail>
  `,
  styles: [],
})
export class SettingsPage {
  private readonly shell = inject(ShellStore);

  protected readonly settings = signal<SettingsState>({ ...DEFAULT_SETTINGS });

  protected readonly tabs = TABS;
  protected readonly helpArticles = HELP_ARTICLES;
  protected readonly footerLinks = FOOTER_LINKS;

  protected update(patch: Partial<SettingsState>) {
    this.settings.update((current) => ({ ...current, ...patch }));
  }

  protected unblockUser(name: string) {
    this.update({ blockedUsers: this.settings().blockedUsers.filter((user) => user !== name) });
  }

  protected themeLabel() {
    if (this.shell.autoTheme()) return 'Auto';
    return this.shell.theme() === 'dark' ? 'Dark' : 'Light';
  }

  /** Nothing is destroyed — there is no backend — but the confirmation step is real. */
  protected onDestructive() {
    console.info('[settings] Destructive action confirmed');
  }
}
