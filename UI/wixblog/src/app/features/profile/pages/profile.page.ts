/*
import { ChangeDetectionStrategy, Component, computed, effect, inject, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { ActivatedRoute, RouterLink, RouterLinkActive } from '@angular/router';
import { map } from 'rxjs';

import { PageWithRail } from '@shared/components/page-with-rail.component';
import { PersonCard } from '@shared/components/person-card.component';
import { PostCardRow } from '@shared/ui/card/src/lib/post-card-row.component';
import type { PostSummary } from '@shared/ui/card/src/lib/post-summary.model';

import { AuthStore } from '@core/auth/auth.store';

import { findAuthor, findStories, FOLLOWING } from '../data/profile.data';
import type { ProfileAuthor } from '../data/profile.model';

const TABS = [
  { id: 'home', label: 'Home' },
  { id: 'reposts', label: 'Reposts' },
  { id: 'activity', label: 'Activity' },
  { id: 'about', label: 'About' },
] as const;

type ProfileTabId = (typeof TABS)[number]['id'];

/!**
 * `prototyping/following/!*`
 *
 * Home and About are real routes; Reposts and Activity render an empty state until their
 * slices are modelled, rather than pretending to have data.
 *!/
@Component({
  selector: 'app-profile-page',
  imports: [RouterLink, RouterLinkActive, PostCardRow, PageWithRail, PersonCard],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <app-page-with-rail railLabel="About the author">
      <img
        pageWithRailHeader
        [src]="author().coverUrl"
        alt=""
        class="mt-6 aspect-[7/1] w-full rounded-sm object-cover"
      />

      <div pageWithRailMain>
        <section data-section="Author header section" class="flex items-start justify-between">
          <h1 class="text-4xl font-bold tracking-tight">{{ author().name }}</h1>
          <button
            type="button"
            aria-label="Profile options"
            class="text-muted-foreground hover:text-foreground rounded-full px-3 py-1 text-lg leading-none"
          >
            �
          </button>
        </section>

        <nav data-section="Tabs section" class="mt-6 border-b border-border">
          <ul class="flex gap-6">
            @for (tab of tabs; track tab.id) {
              <li>
                @if (tab.id !== 'home' && tab.id !== 'about') {
                  <span class="text-muted-foreground block cursor-not-allowed pb-3 text-sm">
                    {{ tab.label }}
                  </span>
                } @else {
                  <!--
                      Absolute, not relative: the profile route is matched by the
                      profile matcher at path "" under MainLayout, so there is no parent
                      segment for a relative link to resolve against.
                    -->
                  <a
                    [routerLink]="tabLink(tab.id)"
                    class="block pb-3 text-sm"
                    routerLinkActive="border-b-2 border-foreground font-medium"
                    [routerLinkActiveOptions]="{ exact: true }"
                  >
                    {{ tab.label }}
                  </a>
                }
              </li>
            }
          </ul>
        </nav>

        <section data-section="Story list section" class="mt-2">
          @for (story of posts(); track story.id) {
            <app-post-card-row [post]="story" />
          } @empty {
            <p class="text-muted-foreground py-16 text-center text-sm">
              This writer has not published anything yet.
            </p>
          }
        </section>
      </div>

      <div pageWithRailAside class="flex flex-col gap-8">
        <section data-section="Author card section" class="flex flex-col gap-4">
          <img
            [src]="author().avatarUrl"
            [alt]="author().name"
            class="size-24 rounded-full object-cover"
          />
          <div>
            <p class="font-bold">{{ author().name }}</p>
            <p class="text-muted-foreground text-sm">{{ formatFollowers() }} followers</p>
            <p class="text-muted-foreground mt-3 text-sm">{{ author().bio }}</p>
          </div>

          <button
            type="button"
            class="bg-primary text-primary-foreground hover:bg-primary/90 w-fit rounded-full px-5 py-2 text-sm font-semibold"
            [attr.aria-pressed]="following()"
            (click)="following.set(!following())"
          >
            {{ following() ? 'Following' : 'Follow' }}
          </button>
        </section>

        <section data-section="Following section">
          <h2 class="mb-4 text-sm font-bold">Following</h2>
          <ul class="flex flex-col gap-4">
            @for (entry of followingList; track entry.id) {
              <li>
                <app-person-card
                  size="sm"
                  [name]="entry.name"
                  [avatarUrl]="entry.avatarUrl"
                  [showFollow]="false"
                >
                  <button
                    personCardActions
                    type="button"
                    class="text-muted-foreground hover:text-foreground px-1"
                    [attr.aria-label]="'Options for ' + entry.name"
                  >
                    �
                  </button>
                </app-person-card>
              </li>
            }
          </ul>
          <a routerLink="/" class="text-muted-foreground hover:text-foreground mt-5 block text-sm">
            See all ({{ author().following }})
          </a>
        </section>

        <section data-section="Footer links section">
          <ul class="text-muted-foreground flex flex-wrap gap-x-3 gap-y-1.5 text-xs">
            @for (link of footerLinks; track link) {
              <li>
                <a routerLink="/" class="hover:text-foreground">{{ link }}</a>
              </li>
            }
          </ul>
        </section>
      </div>
    </app-page-with-rail>
  `,
  styles: [],
})
export class ProfilePage {
  protected readonly tabs = TABS;
  protected readonly followingList = FOLLOWING;
  protected readonly footerLinks = [
    'Help',
    'Status',
    'About',
    'Careers',
    'Press',
    'Blog',
    'Store',
    'Privacy',
    'Rules',
    'Terms',
  ];
  protected readonly following = signal(false);
  /!**
   * Read from the route rather than an input: `withComponentInputBinding()` is not
   * registered, so route params are never bound to component inputs in this app.
   *!/
  private readonly username = toSignal(
    inject(ActivatedRoute).paramMap.pipe(map((params) => params.get('username') ?? '')),
    { initialValue: '' },
  );
  private readonly auth = inject(AuthStore);
  /!**
   * The mock profile, with the session overlaid when the route is the signed-in user's own.
   *
   * Only the identity fields come from the store � name, username, avatar, email. Bio,
   * follower counts and the cover image have no counterpart in `AuthUser` yet, so they keep
   * coming from `findAuthor`. That split is deliberate: a profile for someone else still
   * resolves entirely from the mock, while your own header shows the real account rather
   * than whichever fallback the mock happened to pick.
   *
   * Username comparison is case-insensitive because the email local part is lowercased when
   * the token is minted, but a hand-typed profile link may not be.
   *!/
  protected readonly author = computed<ProfileAuthor>(() => {
    const mock = findAuthor(this.username());
    const user = this.auth.user();

    if (!user || (user.displayName?.toLowerCase() ?? '') !== this.username().toLowerCase())
      return mock;

    return {
      ...mock,
      username: user.username ?? '',
      name: user.displayName ?? '',
      // The mock avatar is a remote portrait of a different person, so the session avatar
      // only wins when the account carries one; otherwise the header would lose its picture
      // and fall back to initials.
      avatarUrl: user.avatarUrl ?? mock.avatarUrl,
      email: user.email ?? '',
    };
  });
  protected readonly posts = computed<PostSummary[]>(() =>
    findStories(this.author()).map((story) => ({
      id: story.id,
      slug: story.slug,
      title: story.title,
      excerpt: story.excerpt,
      coverUrl: story.coverUrl,
      author: {
        id: '1',
        name: this.author().name,
        avatarUrl: this.author().avatarUrl,
      },
      category: story.category,
      publishedAt: story.publishedAt,
      readingMinutes: story.readingMinutes,
    })),
  );
  /!** True on your own profile, so the page can hide follow and edit affordances. *!/
  protected readonly isOwnProfile = computed(
    () => (this.auth.user()?.displayName?.toLowerCase() ?? '') === this.username().toLowerCase(),
  );

  /!**
   * Ensure profile is loaded when viewing own profile
   *!/
  constructor() {
    effect(() => {
      const currentUser = this.auth.user();
      const isOwnProfile =
        this.auth.isAuthenticated() &&
        currentUser?.displayName?.toLowerCase() === this.username().toLowerCase();
      if (isOwnProfile && !currentUser) {
        /!*this.auth.fetchProfile();*!/
      }
    });
  }

  /!** Built absolutely so the Home tab returns to this profile, never to the feed. *!/
  protected tabLink(id: ProfileTabId) {
    return id === 'about' ? ['/@' + this.username(), 'about'] : ['/@' + this.username()];
  }

  protected formatFollowers() {
    const count = this.author().followers;
    return count >= 1000 ? `${(count / 1000).toFixed(0)}K` : String(count);
  }
}
*/
