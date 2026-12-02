import { ChangeDetectionStrategy, Component, computed, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { map } from 'rxjs';

import { findAuthor } from '../data/profile.data';

/**
 * `/@username/about` — the About tab, split out so it is linkable rather than a client-side
 * panel. Shares the author resolution with the Home tab so both always agree.
 */
@Component({
  selector: 'app-profile-about-page',
  imports: [RouterLink],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <div class="mx-auto w-full max-w-6xl px-4">
      <img [src]="author().coverUrl" alt="" class="mt-6 aspect-[7/1] w-full rounded-sm object-cover" />

      <div class="grid gap-0 lg:grid-cols-[minmax(0,1fr)_21.5rem]">
        <div class="flex flex-col py-8 lg:pe-10">
          <h1 class="text-4xl font-bold tracking-tight">{{ author().name }}</h1>

          <nav class="mt-6 border-b border-border">
            <ul class="flex gap-6">
              <li>
                <a [routerLink]="homeLink()" class="block pb-3 text-sm">Home</a>
              </li>
              <li>
                <span class="border-b-2 border-foreground block pb-3 text-sm font-medium">
                  About
                </span>
              </li>
            </ul>
          </nav>

          <section class="mt-8 flex flex-col gap-4">
            <p class="text-lg">{{ author().headline }}</p>
            <p class="text-muted-foreground">{{ author().bio }}</p>

            <dl class="text-muted-foreground mt-4 flex flex-col gap-2 text-sm">
              <div class="flex gap-2">
                <dt class="w-32 shrink-0">Email</dt>
                <dd class="text-foreground">{{ author().email }}</dd>
              </div>
              <div class="flex gap-2">
                <dt class="w-32 shrink-0">Joined</dt>
                <dd class="text-foreground">March 2023</dd>
              </div>
              <div class="flex gap-2">
                <dt class="w-32 shrink-0">Followers</dt>
                <dd class="text-foreground">{{ author().followers.toLocaleString() }}</dd>
              </div>
              <div class="flex gap-2">
                <dt class="w-32 shrink-0">Following</dt>
                <dd class="text-foreground">{{ author().following.toLocaleString() }}</dd>
              </div>
            </dl>
          </section>
        </div>

        <aside class="self-stretch py-8" aria-label="About the author">
          <div class="sticky top-[var(--shell-topbar-h)]">
            <img
              [src]="author().avatarUrl"
              [alt]="author().name"
              class="size-24 rounded-full object-cover"
            />
            <p class="mt-4 font-bold">{{ author().name }}</p>
            <p class="text-muted-foreground text-sm">{{ author().bio }}</p>
          </div>
        </aside>
      </div>
    </div>
  `,
  styles: [],
})
export class ProfileAboutPage {
  private readonly username = toSignal(
    inject(ActivatedRoute).paramMap.pipe(map((params) => params.get('username') ?? '')),
    { initialValue: '' },
  );

  protected readonly author = computed(() => findAuthor(this.username()));

  /** Absolute, so Home returns to this author's profile rather than the site feed. */
  protected homeLink() {
    return ['/@' + this.username()];
  }
}