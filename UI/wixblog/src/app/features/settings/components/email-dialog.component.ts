import { ChangeDetectionStrategy, Component, input, OnInit, output, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { HlmButtonImports } from '@shared/ui/button/src';
import { HlmDialogImports } from '@shared/ui/dialog/src';

import { EMAIL_PATTERN } from './settings-validation';

/**
 * `prototyping/settings/email-adress-dialog.png`
 *
 * Dumb: it validates and emits, and the page decides what to do with the value. Closing is
 * handled by `hlmDialogClose`, so nothing here needs the dialog ref.
 */
@Component({
  selector: 'app-email-dialog',
  imports: [FormsModule, HlmDialogImports, HlmButtonImports],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <div>
      <div hlmDialogHeader>
        <h2 hlmDialogTitle>Email address</h2>
      </div>

      <input
        type="email"
        [ngModel]="draft()"
        (ngModelChange)="onInput($event)"
        aria-label="Email address"
        class="bg-muted/50 border-input h-11 w-full rounded-sm border px-4 text-sm"
      />
      <p class="text-muted-foreground text-sm">You can sign in to Medium with this email address.</p>

      @if (error(); as message) {
        <p class="text-destructive text-sm">{{ message }}</p>
      }

      <div hlmDialogFooter>
        <button hlmBtn variant="outline" type="button" hlmDialogClose>Cancel</button>
        <button
          hlmBtn
          type="button"
          hlmDialogClose
          [disabled]="!isValid()"
          (click)="saved.emit(draft())"
        >
          Save
        </button>
      </div>
    </div>
  `,
  styles: [],
})
export class EmailDialog implements OnInit {
  readonly value = input.required<string>();

  readonly saved = output<string>();

  protected readonly draft = signal('');
  protected readonly error = signal<string | null>(null);

  ngOnInit() {
    // Seeded here rather than in the field, because a required input is not readable until
    // after construction.
    this.draft.set(this.value());
  }

  protected onInput(value: string) {
    const next = value.trim();
    this.draft.set(next);
    this.error.set(next && !EMAIL_PATTERN.test(next) ? 'Enter a valid email address.' : null);
  }

  protected isValid() {
    return EMAIL_PATTERN.test(this.draft()) && this.draft() !== this.value();
  }
}