import { computed, Injectable, signal } from '@angular/core';

import type { MyStory } from './my-story.model';
import {
  exceedsStorageBudget,
  loadPersistedStories,
  persistStories,
  SEEDED_STORIES,
} from './story-library';

/**
 * Tabs beyond Drafts and Published stay visible because the prototype advertises them,
 * but nothing can land in them until their slice is modelled, so they only ever read empty.
 */
export type MyStoriesTab = 'DRAFT' | 'PUBLISHED' | 'SCHEDULED' | 'UNLISTED' | 'SUBMISSIONS';

export interface MyStoriesTabDefinition {
  readonly id: MyStoriesTab;
  readonly label: string;
}

const TAB_DEFINITIONS: readonly MyStoriesTabDefinition[] = [
  { id: 'DRAFT', label: 'Drafts' },
  { id: 'SCHEDULED', label: 'Scheduled' },
  { id: 'PUBLISHED', label: 'Published' },
  { id: 'UNLISTED', label: 'Unlisted' },
  { id: 'SUBMISSIONS', label: 'Submissions' },
];

@Injectable({ providedIn: 'root' })
export class MyStoriesStore {
  readonly tabs = TAB_DEFINITIONS;
  private readonly stories = signal<readonly MyStory[]>([
    ...loadPersistedStories(),
    ...SEEDED_STORIES,
  ]);
  private readonly activeTab = signal<MyStoriesTab>('DRAFT');
  /** Surfaced in the UI so a full storage quota never looks like data loss. */
  private readonly storageWarning = signal<string | null>(null);

  readonly currentTab = computed(() => this.activeTab());
  readonly persistenceWarning = this.storageWarning.asReadonly();

  readonly counts = computed(() => {
    const all = this.stories();
    return {
      DRAFT: all.filter((s) => s.status === 'DRAFT' && !s.submittedAt).length,
      PUBLISHED: all.filter((s) => s.status === 'PUBLISHED').length,
      SUBMISSIONS: all.filter((s) => s.submittedAt !== null).length,
    } satisfies Partial<Record<MyStoriesTab, number>>;
  });

  /**
   * Rows for the active tab. A submitted draft is deliberately absent from Drafts, so a
   * sent story never reads as unfinished work. Scheduled and Unlisted have no source yet
   * and always render the empty state.
   */
  readonly visibleStories = computed(() => {
    const all = this.stories();
    switch (this.activeTab()) {
      case 'DRAFT':
        return all.filter((s) => s.status === 'DRAFT' && !s.submittedAt);
      case 'PUBLISHED':
        return all.filter((s) => s.status === 'PUBLISHED');
      case 'SUBMISSIONS':
        return all.filter((s) => s.submittedAt !== null);
      default:
        return [];
    }
  });

  /**
   * Adds a newly authored story to the author's collection as an ordinary draft. This is
   * the result of finishing the editor, not of asking for publication — that is a separate,
   * deliberate act from the stories list.
   */
  addDraft(story: MyStory) {
    this.upsert({ ...story, submittedAt: null });
  }

  /**
   * Records an author sending a story for review. The row keeps status `DRAFT`; only
   * `submittedAt` changes, which is what moves it into Submissions.
   */
  submit(story: MyStory) {
    this.upsert({ ...story, submittedAt: new Date().toISOString() });
  }

  setTab(tab: MyStoriesTab) {
    this.activeTab.set(tab);
  }

  storyById(id: string): MyStory | undefined {
    return this.stories().find((s) => s.id === id);
  }

  /** Copy link resolves by slug, so the public side needs the same lookup. */
  storyBySlug(slug: string): MyStory | undefined {
    return this.stories().find((s) => s.slug === slug);
  }

  remove(id: string) {
    this.stories.update((all) => {
      const next = all.filter((story) => story.id !== id);
      this.persist(next);
      return next;
    });
  }

  private upsert(story: MyStory) {
    this.stories.update((all) => {
      const next = all.some((s) => s.id === story.id)
        ? all.map((s) => (s.id === story.id ? story : s))
        : [story, ...all];

      this.persist(next);
      return next;
    });
  }

  private persist(all: readonly MyStory[]): void {
    if (exceedsStorageBudget(all)) {
      this.storageWarning.set(
        'These stories are too large to save in this browser. Inline cover images will be lost on reload.',
      );
    }

    if (!persistStories(all)) {
      this.storageWarning.set(
        'Could not save your stories: this browser storage is full. Remove a cover image and try again.',
      );
    }
  }
}