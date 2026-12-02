import { ChangeDetectionStrategy, Component, effect, inject } from '@angular/core';
import { HlmSidebarImports, HlmSidebarService } from '@spartan-ng/helm/sidebar';

import { ShellStore } from '@core/layout/shell.store';

import { AppNavSidebar } from './app-nav-sidebar.component';
import { AppNavTopbar } from './app-topbar.component';

@Component({
  selector: 'app-shell',
  imports: [HlmSidebarImports, AppNavSidebar, AppNavTopbar],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <div hlmSidebarWrapper class="flex-col">
      <app-nav-topbar>
        <ng-content select="[appTopbarEnd]" />
      </app-nav-topbar>

      <div class="flex w-full flex-1">
        <hlm-sidebar
          collapsible="offcanvas"
          variant="sidebar"
          side="left"
          [sidebarContainerClass]="sidebarContainerClass"
        >
          <app-nav-sidebar />
        </hlm-sidebar>

        <main hlmSidebarInset>
          <ng-content />
        </main>
      </div>
    </div>
  `,
  styles: `
    :host {
      --shell-topbar-h: 3.5rem;
    }
  `,
})
export class AppShell {
  private readonly shell = inject(ShellStore);
  private readonly sidebar = inject(HlmSidebarService);

  protected readonly sidebarContainerClass =
    'top-[var(--shell-topbar-h)] h-[calc(100dvh-var(--shell-topbar-h))]';

  constructor() {
    // ShellStore owns the flag; the library keeps its own internal state, so it is pushed
    // across on change. Signals dedupe equal values, so echoing the same boolean back is a
    // no-op rather than a loop.
    effect(() => this.sidebar.setOpen(this.shell.isSidebarOpen()));
  }
}
