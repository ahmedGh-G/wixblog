import { ChangeDetectionStrategy, Component, input, output } from '@angular/core';
import { HlmButtonImports } from '@shared/ui/button/src';
import { HlmDialogImports } from '@shared/ui/dialog/src';

/**
 * Guards the destructive account actions. The page owns the copy and reacts to `confirmed`,
 * so the dialog holds no state of its own.
 */
@Component({
  selector: 'app-confirm-dialog',
  imports: [HlmDialogImports, HlmButtonImports],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <div>
      <div hlmDialogHeader>
        <h2 hlmDialogTitle>{{ title() }}</h2>
      </div>

      <p class="text-sm">{{ description() }}</p>

      <div hlmDialogFooter>
        <button hlmBtn variant="outline" type="button" hlmDialogClose>Cancel</button>
        <button
          hlmBtn
          variant="destructive"
          type="button"
          hlmDialogClose
          (click)="confirmed.emit(true)"
        >
          {{ confirmLabel() }}
        </button>
      </div>
    </div>
  `,
  styles: [],
})
export class ConfirmDialog {
  readonly title = input.required<string>();
  readonly description = input.required<string>();
  readonly confirmLabel = input('Confirm');

  readonly confirmed = output<boolean>();
}