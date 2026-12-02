import { ChangeDetectionStrategy, Component, computed, inject } from '@angular/core';
import { NgIcon, provideIcons } from '@ng-icons/core';
import {
  lucideChartColumn,
  lucideFileText,
  lucideHouse,
  lucideLibrary,
  lucidePlus,
  lucideSearch,
  lucideUser,
  lucideUsers,
} from '@ng-icons/lucide';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { HlmSidebarImports } from '@spartan-ng/helm/sidebar';

import { PATHS } from '@shared/paths';

import { AuthStore } from '@core/auth/auth.store';

@Component({
  selector: 'app-nav-sidebar',
  imports: [HlmSidebarImports, RouterLink, NgIcon, RouterLinkActive],
  providers: [
    provideIcons({
      lucideHouse,
      lucideLibrary,
      lucideUser,
      lucideFileText,
      lucideChartColumn,
      lucideUsers,
      lucidePlus,
      lucideSearch,
    }),
  ],
  changeDetection: ChangeDetectionStrategy.OnPush,
  styles: [
    `
      @reference "../../../styles.scss";

      /*
       * The selected nav item paints with the primary token, so it flips with the app theme.
       * The extra class in the selector is what lets this outrank the menu button's own
       * hover:bg-sidebar-accent, which would otherwise paint grey over the selected pill.
       */
      .nav-item {
        @apply relative;
      }
      .nav-item[data-nav-active='true'] {
        @apply bg-primary font-medium text-primary-foreground;
      }
      .nav-item[data-nav-active='true']:hover {
        @apply bg-primary text-primary-foreground;
      }
      .nav-item[data-nav-active='true']::before {
        content: '';
        @apply bg-primary absolute inset-y-1.5 -left-2 w-0.5 rounded-full;
      }
    `,
  ],
  template: `
    <div id="app-nav-sidebar" class="flex h-full flex-col" hlmSidebarContent>
      <nav hlmSidebarGroup aria-label="Main">
        <ul hlmSidebarMenu>
          @for (item of navItems(); track item.label) {
            @if (item.route) {
              <li hlmSidebarMenuItem>
                <a
                  hlmSidebarMenuButton
                  class="nav-item"
                  routerLinkActive
                  #rla="routerLinkActive"
                  [routerLink]="item.route"
                  [routerLinkActiveOptions]="{ exact: item.exact }"
                  [attr.data-nav-active]="rla.isActive || null"
                  [attr.aria-current]="rla.isActive ? 'page' : null"
                >
                  <ng-icon [name]="item.icon" class="size-5" />
                  <span>{{ item.label }}</span>
                </a>
              </li>
            } @else {
              <li hlmSidebarMenuItem>
                <a hlmSidebarMenuButton class="nav-item text-muted-foreground" aria-disabled="true">
                  <ng-icon [name]="item.icon" class="size-5" />
                  <span>{{ item.label }}</span>
                </a>
              </li>
            }
          }
        </ul>
      </nav>

      <div hlmSidebarSeparator class="my-2 border-t border-border"></div>

      <div hlmSidebarGroup class="px-4 pb-6">
        <h2 hlmSidebarGroupLabel class="h-auto px-0 text-[13px] font-normal text-muted-foreground">
          Following
        </h2>

        <a
          hlmSidebarMenuButton
          [routerLink]="PATHS.following"
          class="mt-2 h-auto justify-start gap-3 px-0 py-1.5 text-[15px] font-normal text-muted-foreground hover:bg-transparent hover:text-foreground"
        >
          <ng-icon name="lucideUsers" class="size-5 shrink-0" />
          <span>Following</span>
        </a>

        <div
          hlmSidebarMenuButton
          class="h-auto justify-start gap-3 px-0 py-1.5 text-[15px] font-normal text-muted-foreground"
        >
          <span class="grid size-5 shrink-0 place-items-center text-xs font-bold">W</span>
          <span>WixBlog Staff</span>
          <span class="ms-auto size-1.5 rounded-full bg-brand" title="Active"></span>
        </div>

        <div class="mt-4 flex gap-3">
          <ng-icon name="lucidePlus" class="size-5 shrink-0 text-muted-foreground" />
          <p class="text-[15px] leading-relaxed text-muted-foreground">
            Find writers and publications to follow.
            <br />
            <a routerLink="/" class="underline underline-offset-2 hover:text-foreground">
              See suggestions
            </a>
          </p>
        </div>
      </div>
    </div>
  `,
})
export class AppNavSidebar {
  protected readonly PATHS = PATHS;
  /**
   * Profile resolves from the session, so the item is inert until sign-in and needs no
   * active binding of its own � `routerLink` on the resolved URL highlights on its own,
   * where the previous hardcoded `routerLink="/"` would have lit up Home as well.
   */
  protected readonly navItems = computed(() => [
    { label: 'Home', icon: 'lucideHouse', route: '/', exact: true },
    { label: 'Library', icon: 'lucideLibrary', route: '/me/library', exact: false },
    /*{
      label: "Profile",
      icon: "lucideUser",
      route: this.auth.isAuthenticated() ? PATHS.profile(this.auth.displayName()) : null,
      exact: false,
    },*/
    { label: 'Stories', icon: 'lucideFileText', route: '/me/stories', exact: false },
    // STATS_ROUTES is still a commented block in app.routes.ts; agent.md treats those as
    // forbidden, so no link is invented for it.
    { label: 'Stats', icon: 'lucideChartColumn', route: null, exact: false },
  ]);
  private readonly auth = inject(AuthStore);
}
