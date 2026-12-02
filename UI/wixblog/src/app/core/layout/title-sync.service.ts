import { DestroyRef, inject, Injectable } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import {
  NavigationEnd,
  Router,
  type ActivatedRouteSnapshot,
  type Params,
  type RouterStateSnapshot,
} from '@angular/router';
import { filter } from 'rxjs';

import { ShellStore } from '@core/layout/shell.store';

export const DEFAULT_PAGE_TITLE = 'WixBlog Portal';

@Injectable({ providedIn: 'root' })
export class TitleSyncService {
  private readonly router = inject(Router);
  private readonly shell = inject(ShellStore);
  private readonly destroyRef = inject(DestroyRef);

  initTitleListener(): void {
    this.apply(this.router.routerState.snapshot);

    this.router.events
      .pipe(
        filter((event): event is NavigationEnd => event instanceof NavigationEnd),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe(() => this.apply(this.router.routerState.snapshot));
  }

  private apply(snapshot: RouterStateSnapshot): void {
    this.shell.setPageTitle(resolveTitle(snapshot) ?? DEFAULT_PAGE_TITLE);
  }
}

function resolveTitle(snapshot: RouterStateSnapshot): string | null {
  let node: ActivatedRouteSnapshot | undefined = snapshot.root;
  let title: string | null = null;
  const params: Params = {};

  while (node) {
    Object.assign(params, node.params);

    const declared = node.data?.['pageTitle'];
    if (typeof declared === 'string' && declared.trim()) title = declared;

    node = node.firstChild ?? undefined;
  }

  return title === null ? null : interpolate(title, params);
}

// `:slug` is the same token the router uses, so a title can read as `data: { pageTitle: ':slug' }`
// and resolve against params declared by an ancestor route rather than its own.
function interpolate(template: string, params: Params): string | null {
  const filled = template.replace(/:([A-Za-z0-9_]+)/g, (match, name: string) => {
    const value = params[name];
    return typeof value === 'string' ? value : match;
  });

  return filled.trim() ? filled : null;
}