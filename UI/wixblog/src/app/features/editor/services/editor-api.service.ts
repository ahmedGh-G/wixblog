import { inject, Injectable, signal } from '@angular/core';

import { MyStoriesStore } from '@features/my-stories/data/my-stories.store';
import { SEEDED_STORIES } from '@features/my-stories/data/story-library';

import type { EditorBlock, EditorOutput, StoryDraft, StoryStatus } from '../data/story-draft.model';

export type { StoryStatus };

export interface CoverUploadResponse {
  coverImageUrl: string;
  fileName: string;
  bytes: number;
}

export interface InlineImageResponse {
  blockId: string;
  block: EditorBlock;
}

export interface StoryResponse {
  storyId: string;
  slug: string;
  status: StoryStatus;
  createdAt: string;
  request: Partial<StoryDraft>;
}

export type DraftValidationError = 'EMPTY_TITLE' | 'EMPTY_CONTENT' | 'TITLE_TOO_LONG';

const KNOWN_TOPICS = [
  'Web Development',
  'Productivity',
  'Mindfulness',
  'Writing',
  'Design',
  'AI',
  'Self Improvement',
  'Technology',
  'Life',
  'Media',
  'Culture',
  'Society',
] as const;

const MAX_TITLE = 140;

/**
 * Backend gateway for the editor.
 *
 * Bodies are simulated rather than issued over HttpClient so the feature stays
 * demonstrable with no server running. The signatures are the real contract: moving to
 * HttpClient later is a change to each method body, not to any caller. Note that
 * `provideHttpClient` is not registered in app.config.ts, so real transport would need
 * that added first.
 *
 * The two image methods return the user's real file, encoded as a data: URL. That is
 * larger than a hosted image and shares the storage quota, but it survives a reload,
 * which an object URL does not.
 */
@Injectable({ providedIn: 'root' })
export class EditorApiService {
  readonly lastDraft = signal<StoryResponse | null>(null);
  private readonly myStories = inject(MyStoriesStore);
  private counter = 0;

  /** Inlined rather than stored remotely, so the authored collection can be serialized. */
  private readAsDataUrl(file: File): Promise<string> {
    return new Promise((resolve, reject) => {
      const reader = new FileReader();
      reader.onload = () => resolve(String(reader.result));
      reader.onerror = () => reject(reader.error);
      reader.readAsDataURL(file);
    });
  }

  async uploadCoverImage(file: File): Promise<CoverUploadResponse> {
    const coverImageUrl = await this.readAsDataUrl(file);
    return { coverImageUrl, fileName: file.name, bytes: file.size };
  }

  async uploadInlineImage(file: File): Promise<InlineImageResponse> {
    const url = await this.readAsDataUrl(file);
    const blockId = this.nextId('block');
    return {
      blockId,
      block: {
        id: blockId,
        type: 'image',
        data: {
          file: { url },
          caption: file.name.replace(/\.[^.]+$/, ''),
          withBorder: false,
        },
      },
    };
  }

  /**
   * Kept so the existing call sites still compile. Data: URLs carry no blob handle, so
   * there is nothing left to release and this is deliberately a no-op.
   */
  releaseObjectUrl(_url: string | null) {}

  /** GET /stories/:id — used when opening an existing story for editing. */
  loadStory(id: string): Promise<StoryDraft> {
    // The author's own collection is consulted first, since a story they just submitted
    // exists only there; the constant is the fallback for rows that were never touched.
    const story =
      this.myStories.storyById(id) ?? SEEDED_STORIES.find((s) => s.id === id);
    if (!story) return Promise.reject(new Error('Story not found.'));

    return this.simulate(() => ({
      id: story.id,
      title: story.title,
      // Authored stories carry their real blocks. Only the seeded fixtures have none, and
      // for those a placeholder body keeps the editor from opening completely empty.
      content: {
        time: Date.now(),
        blocks:
          story.blocks.length > 0
            ? story.blocks.map((b) => ({ id: b.id, type: b.type, data: b.data }))
            : [
                {
                  id: `${story.id}-b1`,
                  type: 'paragraph',
                  data: { text: `Editing "${story.title}" — last updated ${story.updatedAt}.` },
                },
              ],
      },
      subTitle: '',
      // Object URLs do not survive a reload, so a stored cover falls back to the remote
      // thumbnail. releaseObjectUrl ignores it since this service never created it.
      coverImageUrl: story.thumbnailUrl,
      topics: [],
      status: story.status === 'PUBLISHED' ? 'PUBLISHED' : 'DRAFT',
      scheduledAt: null,
      categorySlug: null,
      publicationSlug: story.publication,
    }));
  }

  /** PUT /stories/:id — the debounced autosave target. */
  saveDraft(draft: StoryDraft): Promise<StoryResponse> {
    return this.simulate(() => this.toResponse(draft));
  }

  /** POST /stories/:id/publish */
  publishStory(id: string, metadata: Partial<StoryDraft>): Promise<StoryResponse> {
    return this.simulate(() =>
      this.toResponse({ ...this.blank(id), ...metadata }, 'PUBLISHED'),
    ).then((response) => {
      console.log('Story published successfully!', response);
      return response; // Make sure to return the response so the chain doesn't break
    });
  }

  /** GET /topics?query= */
  searchTopics(query: string): Promise<string[]> {
    const needle = query.trim().toLowerCase();
    return this.simulate(() =>
      needle
        ? KNOWN_TOPICS.filter((topic) => topic.toLowerCase().includes(needle))
        : [...KNOWN_TOPICS],
    );
  }

  createDraft(draft: Partial<StoryDraft>): Promise<StoryResponse> {
    const failure = this.validate(draft);
    if (failure) return Promise.reject(new Error(failure));
    return this.simulate(() =>
      this.toResponse({ ...this.blank(this.nextId('story')), ...draft }, 'DRAFT'),
    );
  }

  private readonly now = () => new Date().toISOString();

  private validate(draft: Partial<StoryDraft>): DraftValidationError | null {
    const title = (draft.title ?? '').trim();
    if (!title) return 'EMPTY_TITLE';
    if (title.length > MAX_TITLE) return 'TITLE_TOO_LONG';
    const content: EditorOutput | undefined = draft.content;
    if (!content?.blocks.length) return 'EMPTY_CONTENT';
    return null;
  }

  private blank(id: string): StoryDraft {
    return {
      id,
      title: '',
      content: { time: Date.now(), blocks: [] },
      subTitle: '',
      coverImageUrl: null,
      topics: [],
      status: 'DRAFT',
      scheduledAt: null,
      categorySlug: null,
      publicationSlug: null,
    };
  }

  private toResponse(draft: StoryDraft, status: StoryStatus = draft.status): StoryResponse {
    const response: StoryResponse = {
      storyId: draft.id,
      slug: draft.title
        .trim()
        .toLowerCase()
        .replace(/[^a-z0-9]+/g, '-')
        .replace(/^-+|-+$/g, ''),
      status,
      createdAt: this.now(),
      request: { ...draft, status },
    };

    this.lastDraft.set(response);
    return response;
  }

  /** Round-trips the payload so callers exercise a real async boundary. */
  private simulate<T>(produce: () => T): Promise<T> {
    return new Promise((resolve) => setTimeout(() => resolve(produce()), 320));
  }

  private nextId(prefix: string): string {
    this.counter += 1;
    return `${prefix}-${Date.now().toString(36)}-${this.counter}`;
  }
}
