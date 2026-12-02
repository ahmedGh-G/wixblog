import {
  ChangeDetectionStrategy,
  Component,
  computed,
  contentChild,
  input,
  output,
} from '@angular/core';
import { RouterLink } from '@angular/router';
import { HlmAvatarImports } from '@spartan-ng/helm/avatar';
import { HlmButtonImports } from '@spartan-ng/helm/button';
import { HlmItemImports } from '@spartan-ng/helm/item';

/**
 * `app-person-card` — one row describing a person or publication: avatar, name, an optional
 * two-line bio, and an optional Follow action.
 *
 * Composed from the shared `hlm-item` row primitives (media / content / actions) so every
 * such row in the app shares one layout instead of re-declaring avatar + name + button.
 *
 * Used by: the /search People and Publications tabs, the search discover aside, and the
 * feed's "Who to follow" rail.
 *
 * Presentation only — `following` is an input and the press is an output, so the owner
 * decides the state. There is no auth service yet, so no follow persists.
 */
@Component({
  selector: 'app-person-card',
  imports: [RouterLink, HlmItemImports, HlmAvatarImports, HlmButtonImports],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <hlm-item [size]="itemSize()" [class.border-b]="bordered()" [class.border-border]="bordered()">
      <hlm-item-media>
        <hlm-avatar [size]="avatarSize()" [class]="avatarClass()">
          @if (avatarUrl(); as url) {
            <img hlmAvatarImage [src]="url" alt="" />
          } @else {
            <span hlmAvatarFallback [class]="fallbackClass()">{{ initial() }}</span>
          }
        </hlm-avatar>
      </hlm-item-media>

      <hlm-item-content>
        <hlm-item-title [class]="titleClass()">
          @if (nameLink(); as link) {
            <a [routerLink]="link" class="hover:underline">{{ name() }}</a>
          } @else {
            {{ name() }}
          }
        </hlm-item-title>

        @if (blurb(); as bio) {
          <hlm-item-description class="line-clamp-2 leading-relaxed">{{ bio }}</hlm-item-description>
        }
      </hlm-item-content>

      @if (showFollow() || projectedActions()) {
        <hlm-item-actions>
          <ng-content select="[personCardActions]" />
          @if (showFollow()) {
            <button
              hlmBtn
              variant="outline"
              type="button"
              [size]="followSize()"
              [class]="followClass()"
              [attr.aria-pressed]="following()"
              (click)="followToggle.emit()"
            >
              {{ following() ? 'Following' : 'Follow' }}
            </button>
          }
        </hlm-item-actions>
      }
    </hlm-item>
  `,
  styles: [],
})
export class PersonCard {
  readonly name = input.required<string>();
  readonly blurb = input('');
  readonly avatarUrl = input<string | null>(null);
  /** Renders the name as a link when the destination is known. */
  readonly nameLink = input<string | null>(null);
  readonly following = input(false);
  /** Publications and topics reuse the row without a Follow affordance. */
  readonly showFollow = input(true);
  /** Hairline between stacked rows, as in the search result lists. */
  readonly bordered = input(false);

  readonly followToggle = output<void>();

  /** Trailing control projected by the owner, e.g. a `…` menu, alongside Follow. */
  private readonly projectedActions = contentChild('personCardActions');

  readonly size = input<'sm' | 'md' | 'lg'>('md');

  protected readonly initial = computed(() => this.name().charAt(0).toUpperCase());

  protected readonly itemSize = computed(() => (this.size() === 'sm' ? 'sm' : 'default'));

  private readonly avatarClasses = {
    sm: 'size-8',
    md: 'size-10',
    lg: 'size-14',
  } as const;

  private readonly avatarSizes = { sm: 'default', md: 'lg', lg: 'lg' } as const;

  private readonly titleClasses = {
    sm: 'text-[13px] font-bold',
    md: 'text-sm font-semibold',
    lg: 'text-base font-semibold',
  } as const;

  private readonly followClasses = {
    sm: 'rounded-4xl px-3',
    md: 'rounded-4xl px-4 py-1.5 text-sm',
    lg: 'rounded-4xl px-5 py-2 text-sm',
  } as const;

  protected readonly avatarClass = computed(() => this.avatarClasses[this.size()]);
  protected readonly avatarSize = computed(() => this.avatarSizes[this.size()]);
  protected readonly titleClass = computed(() => this.titleClasses[this.size()]);
  protected readonly followClass = computed(() => this.followClasses[this.size()]);
  protected readonly followSize = computed(() => (this.size() === 'sm' ? 'xs' : 'sm'));
  protected readonly fallbackClass = computed(() =>
    this.size() === 'lg' ? 'text-base' : 'text-xs',
  );
}