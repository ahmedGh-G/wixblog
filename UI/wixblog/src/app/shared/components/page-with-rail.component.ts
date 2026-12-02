import { ChangeDetectionStrategy, Component, input } from '@angular/core';

/**
 * `app-page-with-rail` — the two-column reading frame shared by the profile and settings
 * pages: a wide main column on the left and a narrow rail on the right.
 *
 * Owns four things so pages do not each re-derive them:
 *   - the page width and gutter,
 *   - the two-column grid and its responsive collapse,
 *   - the sticky rail, and
 *   - the project-content slots.
 *
 * Sticky structure, which is easy to get wrong when copied by hand:
 *   1. The grid stretches the <aside> to the main column's full height. That tall box is
 *      the sticky containing block.
 *   2. The sticky element is the inner div. A sticky element can only be offset from its
 *      natural position, so it needs a parent taller than itself to travel within.
 *   3. `top` is offset by the app shell's topbar height so the rail tucks under the fixed
 *      header instead of sliding behind it.
 *   4. Deliberately no max-height and no overflow. Either one makes the rail its own scroll
 *      container, so the wheel stops driving the page.
 *
 * Content goes in three slots: `[pageWithRailHeader]` spans both columns above the grid,
 * `[pageWithRailMain]` fills the left, `[pageWithRailAside]` fills the rail.
 */
@Component({
  selector: 'app-page-with-rail',
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <div class="mx-auto w-full max-w-6xl px-4">
      <ng-content select="[pageWithRailHeader]" />

      <div class="grid gap-0 lg:grid-cols-[minmax(0,1fr)_21.5rem]">
        <div class="flex flex-col py-8 lg:pe-10">
          <ng-content select="[pageWithRailMain]" />
        </div>

        <aside class="self-stretch py-8" [attr.aria-label]="railLabel()">
          <div class="sticky top-[var(--shell-topbar-h)] flex flex-col gap-8">
            <ng-content select="[pageWithRailAside]" />
          </div>
        </aside>
      </div>
    </div>
  `,
  styles: [],
})
export class PageWithRail {
  readonly railLabel = input('Related');
}