import { ChangeDetectionStrategy, Component, computed, inject, input, output } from '@angular/core';
import { NgIcon, provideIcons } from '@ng-icons/core';
import { lucideEllipsis, lucideImage } from '@ng-icons/lucide';
import { HlmDropdownMenuImports } from '@spartan-ng/helm/dropdown-menu';

import type { MyStory } from '../data/my-story.model';

/**
 * One story row. Presentation only — every action is emitted so the page stays the
 * component that decides what publishing or deleting actually means.
 *
 * The whole row is the click target for opening the editor, not just the title, so the
 * overflow menu stops propagation to keep its own clicks from navigating.
 */
@Component({
  selector: 'app-story-row',
  imports: [NgIcon, HlmDropdownMenuImports],
  providers: [provideIcons({ lucideEllipsis, lucideImage })],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <div
      class="flex cursor-pointer items-center gap-4 border-b border-border py-6 transition-colors hover:bg-muted/50"
      (click)="open.emit()"
      (keydown.enter)="open.emit()"
      tabindex="0"
      role="link"
      [attr.aria-label]="'Edit story ' + story().title"
    >
      <div class="bg-muted grid size-16 shrink-0 place-items-center overflow-hidden">
        @if (story().thumbnailUrl) {
          <img [src]="story().thumbnailUrl" alt="" class="size-full object-cover" />
        } @else {
          <ng-icon name="lucideImage" class="text-muted-foreground size-5" />
        }
      </div>

      <div class="min-w-0 flex-1">
        <p class="truncate font-semibold">{{ story().title }}</p>
        <p class="text-muted-foreground mt-1 text-sm">
          {{ readMinutes() }} min read ({{ story().wordCount }} words) · Updated
          {{ story().updatedAt }}
        </p>
      </div>

      <span class="text-muted-foreground hidden w-40 shrink-0 text-sm sm:block">
        {{ story().publication ?? '—' }}
      </span>

      <span class="text-muted-foreground hidden w-24 shrink-0 text-sm sm:block">
        {{ statusLabel() }}
      </span>

      <button
        hlmDropdownMenuItem
        type="button"
        class="text-muted-foreground hover:text-foreground size-8 shrink-0 rounded-full p-0"
        aria-label="Story options"
        (click)="onMenuClick($event)"
        [hlmDropdownMenuTrigger]="storyMenu"
      >
        <ng-icon name="lucideEllipsis" class="size-5" />
      </button>

      <ng-template #storyMenu>
        <div hlmDropdownMenu class="min-w-44">
          <button hlmDropdownMenuItem type="button" (click)="edit.emit()">Edit</button>
          @if (story().status === 'DRAFT') {
            <button hlmDropdownMenuItem type="button" (click)="submit.emit()">
              Submit for publication
            </button>
          }
          <button hlmDropdownMenuItem type="button" (click)="copyLink.emit()">
            Copy link
          </button>
          <button hlmDropdownMenuItem variant="destructive" type="button" (click)="delete.emit()">
            Delete
          </button>
        </div>
      </ng-template>
    </div>
  `,
  styles: [],
})
export class StoryRow {
  readonly story = input.required<MyStory>();
  readonly open = output<void>();
  readonly edit = output<void>();
  readonly submit = output<void>();
  readonly delete = output<void>();
  readonly copyLink = output<void>();

  private readonly wordCount = computed(() => this.story().wordCount);

  /** Same 200 wpm basis the editor state service uses, so the two never disagree. */
  protected readonly readMinutes = computed(() => Math.max(1, Math.ceil(this.wordCount() / 200)));

  protected readonly statusLabel = computed(() =>
    this.story().status === 'PUBLISHED' ? 'Published' : 'Draft',
  );

  /** The row is itself the link, so menu clicks must not also trigger navigation. */
  protected onMenuClick(event: MouseEvent) {
    event.stopPropagation();
  }
}