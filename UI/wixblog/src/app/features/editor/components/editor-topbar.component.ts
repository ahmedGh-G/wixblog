import { ChangeDetectionStrategy, Component, computed, inject, input, output } from '@angular/core';
import { NgIcon, provideIcons } from '@ng-icons/core';
import { lucideBell, lucideEllipsis } from '@ng-icons/lucide';
import { HlmDropdownMenuImports } from '@spartan-ng/helm/dropdown-menu';

import { EditorStateService } from '../services/editor-state.service';

/**
 * `prototyping/editor/editor-topbar.png`
 *
 * Wordmark left-of-centre, draft status and the save indicator, then the overflow,
 * notification and avatar cluster on the right.
 */
@Component({
  selector: 'app-editor-topbar',
  imports: [NgIcon, HlmDropdownMenuImports],
  providers: [provideIcons({ lucideEllipsis, lucideBell })],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <header class="border-border bg-background flex h-14 shrink-0 items-center gap-4 border-b px-6">
      <div class="flex flex-1 items-center justify-center gap-3">
        <span class="text-xl font-bold tracking-tight">Medium</span>
        <span class="text-sm font-medium">{{ statusLabel() }}</span>
        <span
          class="text-sm"
          [class.text-muted-foreground]="state.saveStatus() !== 'error'"
          [class.text-destructive]="state.saveStatus() === 'error'"
        >
          {{ saveLabel() }}
        </span>
      </div>

      <div class="flex flex-1 items-center justify-end gap-4">
        <button
          type="button"
          class="bg-brand text-brand-foreground hover:bg-brand/90 rounded-full px-4 py-1.5 text-sm font-semibold transition-colors disabled:pointer-events-none disabled:opacity-50"
          [disabled]="publishDisabled()"
          [attr.title]="publishDisabledReason()"
          (click)="publish.emit()"
        >
          Publish
        </button>

        <button
          type="button"
          class="text-muted-foreground hover:text-foreground rounded-full p-2 transition-colors"
          [hlmDropdownMenuTrigger]="moreMenu"
          aria-label="More options"
        >
          <ng-icon name="lucideEllipsis" class="size-5" />
        </button>

        <ng-template #moreMenu>
          <div hlmDropdownMenu class="min-w-52">
            <button hlmDropdownMenuItem type="button" (click)="changeCoverImage.emit()">
              Change cover image
            </button>
          </div>
        </ng-template>

        <button
          type="button"
          class="text-muted-foreground hover:text-foreground rounded-full p-2 transition-colors"
          aria-label="Notifications"
        >
          <ng-icon name="lucideBell" class="size-5" />
        </button>

        <span class="bg-muted grid size-8 place-items-center rounded-full text-xs font-semibold"
          >A</span
        >
      </div>
    </header>
  `,
  styles: [],
})
export class EditorTopbar {
  readonly publish = output<void>();
  readonly changeCoverImage = output<void>();
  /** Set by the layout, which owns the draft and knows whether it can be published. */
  readonly publishDisabled = input(false);
  /** Why the button is greyed out, so the state is not a dead end for the author. */
  readonly publishDisabledReason = input<string | null>(null);
  protected readonly state = inject(EditorStateService);
  protected readonly statusLabel = computed(() => {
    switch (this.state.status()) {
      case 'DRAFT':
        return 'Draft';
      case 'SUBMITTED':
        return 'Submitted';
      default:
        return 'Published';
    }
  });

  protected readonly saveLabel = computed(() => {
    switch (this.state.saveStatus()) {
      case 'saving':
        return 'Savingâ€¦';
      case 'error':
        return 'Not saved';
      default:
        return 'Saved';
    }
  });
}
