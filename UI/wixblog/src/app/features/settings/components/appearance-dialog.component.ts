import {
  ChangeDetectionStrategy,
  Component,
  OnInit,
  effect,
  inject,
  output,
  signal,
  untracked,
} from '@angular/core';
import { NgIcon, provideIcons } from '@ng-icons/core';
import { lucideCheck, lucideEye, lucideMoon, lucideSunMedium } from '@ng-icons/lucide';
import { HlmButtonImports } from '@shared/ui/button/src';
import { HlmDialogImports } from '@shared/ui/dialog/src';

import { ShellStore } from '@core/layout/shell.store';

import type { ThemePreference } from '../data/settings.model';

const OPTIONS: readonly { id: ThemePreference; label: string; icon: string }[] = [
  { id: 'AUTO', label: 'Auto (follow system settings)', icon: 'lucideEye' },
  { id: 'LIGHT', label: 'Light', icon: 'lucideSunMedium' },
  { id: 'DARK', label: 'Dark', icon: 'lucideMoon' },
];

/**
 * `prototyping/settings/apperance-adialog.png`
 *
 * Applies the choice immediately through the store, so the surrounding page visibly
 * re-themes while the dialog is still open. Closing without Done keeps the last pick.
 */
@Component({
  selector: 'app-appearance-dialog',
  imports: [NgIcon, HlmDialogImports, HlmButtonImports],
  providers: [provideIcons({ lucideEye, lucideSunMedium, lucideMoon, lucideCheck })],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <div class="sm:max-w-lg">
      <div hlmDialogHeader class="items-center">
        <h2 hlmDialogTitle>Appearance</h2>
        <span class="bg-secondary text-secondary-foreground rounded px-1.5 py-0.5 text-xs">Beta</span>
      </div>

      <p class="text-sm">
        This feature is still in beta! You can read all stories across Medium in dark mode, but you
        might run into an occasional area that is still under dark mode construction.
      </p>

      <ul class="divide-border divide-y rounded-md border border-border">
        @for (option of options; track option.id) {
          <li>
            <button
              type="button"
              class="hover:bg-accent flex w-full items-center gap-3 px-4 py-3 text-left text-sm"
              (click)="selected.set(option.id)"
            >
              <ng-icon [name]="option.icon" class="size-4 shrink-0" />
              <span class="flex-1">{{ option.label }}</span>
              @if (selected() === option.id) {
                <ng-icon name="lucideCheck" class="size-4 shrink-0" />
              }
            </button>
          </li>
        }
      </ul>

      <div hlmDialogFooter>
        <span class="text-muted-foreground mr-auto self-center text-xs underline">Give feedback</span>
        <button hlmBtn type="button" hlmDialogClose>Done</button>
      </div>
    </div>
  `,
  styles: [],
})
export class AppearanceDialog implements OnInit {
  readonly saved = output<ThemePreference>();

  protected readonly options = OPTIONS;
  protected readonly selected = signal<ThemePreference>('AUTO');

  private readonly shell = inject(ShellStore);

  constructor() {
    // Writing here rather than through an output keeps the dialog self-contained: it is
    // opened both by a trigger inside a page and imperatively from a dropdown that
    // destroys its owner, so there is no reliable caller to bind `(saved)` to.
    effect(() => {
      const preference = this.selected();
      untracked(() => this.saved.emit(preference));
      this.shell.setTheme(preference === 'DARK' ? 'dark' : 'light', preference === 'AUTO');
    });
  }

  ngOnInit() {
    this.selected.set(
      this.shell.autoTheme() ? 'AUTO' : this.shell.theme() === 'dark' ? 'DARK' : 'LIGHT',
    );
  }
}