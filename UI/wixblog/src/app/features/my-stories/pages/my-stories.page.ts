import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { Router } from '@angular/router';
import { HlmButtonImports } from '@spartan-ng/helm/button';
import { HlmTabsImports } from '@spartan-ng/helm/tabs';

import { StoryRow } from '../components/story-row.component';
import type { MyStory } from '../data/my-story.model';
import { MyStoriesStore, type MyStoriesTab } from '../data/my-stories.store';

/**
 * `prototyping/editor/me-stories/me-stories-fullpage.png`
 *
 * Page header, filter tabs, column headers and the story rows, all in one reading column.
 * The page owns navigation and clipboard work; the store owns the list and the tab state.
 */
@Component({
  selector: 'app-my-stories-page',
  imports: [StoryRow, HlmButtonImports, HlmTabsImports],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <div class="mx-auto w-full max-w-5xl px-6 py-10">
      @if (store.persistenceWarning(); as warning) {
        <p
          data-section="Storage warning"
          class="mb-6 border border-dashed border-border bg-muted px-4 py-3 text-sm"
        >
          {{ warning }}
        </p>
      }

      <section data-section="Page header section" class="flex items-center justify-between">
        <h1 class="text-4xl font-bold tracking-tight">Stories</h1>

        <button hlmBtn variant="outline" type="button" disabled title="Coming soon">
          Import a story
        </button>
      </section>

      <section data-section="Tabs section" class="mt-8">
        <div hlmTabs [tab]="store.currentTab()" (tabActivated)="onTabActivated($event)">
          <div hlmTabsList variant="line" class="w-full justify-start gap-6">
            @for (tab of store.tabs; track tab.id) {
              <button
                hlmTabsTrigger
                type="button"
                [hlmTabsTrigger]="tab.id"
                class="flex-none"
              >
                {{ tab.label }}
                @if (count(tab.id); as n) {
                  <span class="bg-muted text-muted-foreground rounded-full px-1.5 text-xs">
                    {{ n }}
                  </span>
                }
              </button>
            }
          </div>
        </div>
      </section>

      <section data-section="Table header section" class="mt-4 grid grid-cols-[1fr_10rem_6rem] gap-4 border-b border-border pb-3 text-sm font-medium">
        <span>Latest</span>
        <span>Publication</span>
        <span>Status</span>
      </section>

      <section data-section="Story rows section" class="min-h-[20rem]">
        @for (story of store.visibleStories(); track story.id) {
          <app-story-row
            [story]="story"
            (open)="openEditor(story.id)"
            (edit)="openEditor(story.id)"
            (submit)="submitForReview(story)"
            (delete)="store.remove(story.id)"
            (copyLink)="copyLink(story.slug)"
          />
        } @empty {
          <div class="text-muted-foreground grid place-items-center py-20 text-center">
            <p class="font-medium">Nothing here yet</p>
            <p class="mt-1 text-sm">Stories in this state will show up here.</p>
          </div>
        }
      </section>
    </div>
  `,
  styles: [],
})
export class MyStoriesPage {
  protected readonly store = inject(MyStoriesStore);
  private readonly router = inject(Router);

  protected count(tab: MyStoriesTab): number | null {
    return this.store.counts()[tab as 'DRAFT' | 'PUBLISHED' | 'SUBMISSIONS'] ?? null;
  }

  /** The tabs directive emits a bare string, so it is narrowed against the known ids. */
  protected onTabActivated(tab: string) {
    if (this.store.tabs.some((t) => t.id === tab)) this.store.setTab(tab as MyStoriesTab);
  }

  protected openEditor(id: string) {
    void this.router.navigate(['/p', id, 'edit']);
  }

  protected submitForReview(story: MyStory) {
    this.store.submit(story);
    this.store.setTab('SUBMISSIONS');
  }

  /** Pasted links must resolve, so the copied URL uses the same path the router serves. */
  protected copyLink(slug: string) {
    void navigator.clipboard?.writeText(`${location.origin}/post/${slug}`);
  }
}