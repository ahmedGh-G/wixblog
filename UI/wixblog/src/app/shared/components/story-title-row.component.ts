import { ChangeDetectionStrategy, Component, input } from '@angular/core';
import { RouterLink } from '@angular/router';
import { HlmAvatarImports } from '@spartan-ng/helm/avatar';
import { HlmItemImports } from '@spartan-ng/helm/item';

/**
 * `app-story-title-row` — a compact row for a *story* in a rail: small avatar, clamped
 * title, and an optional meta line beneath it.
 *
 * Built on the shared `hlm-item` primitives, like `PersonCard`. It exists because a story
 * row is not a person row — the leading text is a title, not a name — and forcing those
 * through `PersonCard` would have made the card's `name` input mean two things.
 *
 * Used by the feed's Trending and Staff Picks rails.
 */
@Component({
  selector: 'app-story-title-row',
  imports: [RouterLink, HlmItemImports, HlmAvatarImports],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <hlm-item size="sm">
      <hlm-item-media>
        <hlm-avatar size="sm" class="size-6">
          @if (avatarUrl(); as url) {
            <img hlmAvatarImage [src]="url" alt="" />
          } @else {
            <span hlmAvatarFallback class="text-[9px]">{{ initial() }}</span>
          }
        </hlm-avatar>
      </hlm-item-media>

      <hlm-item-content>
        <hlm-item-title>
          @if (link(); as to) {
            <a [routerLink]="to" class="line-clamp-2 text-[13px] leading-snug hover:underline">
              {{ title() }}
            </a>
          } @else {
            <span class="line-clamp-2 text-[13px] leading-snug">{{ title() }}</span>
          }
        </hlm-item-title>

        @if (meta(); as line) {
          <hlm-item-description class="text-xs">{{ line }}</hlm-item-description>
        }
      </hlm-item-content>
    </hlm-item>
  `,
  styles: [],
})
export class StoryTitleRow {
  readonly title = input.required<string>();
  readonly avatarUrl = input<string | null>(null);
  /** Secondary line, e.g. a relative time or a publication tag. */
  readonly meta = input('');
  /** Router link array for the title; omit for a non-navigable row. */
  readonly link = input<readonly string[] | null>(null);

  protected initial = () => this.title().charAt(0).toUpperCase();
}