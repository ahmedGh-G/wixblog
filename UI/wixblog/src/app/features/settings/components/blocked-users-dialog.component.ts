import { ChangeDetectionStrategy, Component, input, output } from '@angular/core';
import { RouterLink } from '@angular/router';
import { NgIcon, provideIcons } from '@ng-icons/core';
import { lucideInbox } from '@ng-icons/lucide';
import { HlmButtonImports } from '@shared/ui/button/src';
import { HlmDialogImports } from '@shared/ui/dialog/src';

/**
 * `prototyping/settings/blocked-users-dialog.png`
 *
 * The store lives on the page, so this stays dumb: it emits the add/remove intent and the
 * page mutates. Names come back on close so the page knows what to write.
 */
@Component({
  selector: 'app-blocked-users-dialog',
  imports: [RouterLink, NgIcon, HlmDialogImports, HlmButtonImports],
  providers: [provideIcons({ lucideInbox })],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <div class="sm:max-w-lg">
      <div hlmDialogHeader>
        <h2 hlmDialogTitle>Blocked users</h2>
      </div>

      <p class="text-sm">
        Blocked users will be removed from your feed and email digests, and you won't see them in
        the future.
        <a routerLink="/" class="text-muted-foreground underline">Learn more.</a>
      </p>

      @if (blocked().length) {
        <ul class="divide-border divide-y rounded-md border border-border">
          @for (user of blocked(); track user) {
            <li class="flex items-center gap-3 px-4 py-3 text-sm">
              <span class="flex-1 truncate">{{ user }}</span>
              <button
                hlmBtn
                variant="ghost"
                size="sm"
                type="button"
                (click)="unblocked.emit(user)"
              >
                Unblock
              </button>
            </li>
          }
        </ul>
      } @else {
        <div class="text-muted-foreground grid place-items-center gap-2 py-8 text-center text-sm">
          <ng-icon name="lucideInbox" class="size-5" />
          You are not blocking any users.
        </div>
      }

      <div hlmDialogFooter>
        <button hlmBtn type="button" hlmDialogClose>Done</button>
      </div>
    </div>
  `,
  styles: [],
})
export class BlockedUsersDialog {
  readonly blocked = input.required<readonly string[]>();
  /** Emitted immediately so the list updates live, rather than only on close. */
  readonly unblocked = output<string>();
}