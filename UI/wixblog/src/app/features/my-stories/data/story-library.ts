import type { MyStory } from './my-story.model';

export const STORAGE_KEY = 'wixblog.my-stories';

/**
 * Prototype fixtures mirroring `prototyping/editor/me-stories/me-stories-fullpage.png`.
 * They are never persisted, so they cannot be mistaken for the author's own work.
 */
export const SEEDED_STORIES: readonly MyStory[] = [
  {
    id: 'kjhkjh',
    title: 'kjhkjh',
    slug: 'kjhkjh',
    thumbnailUrl: 'https://picsum.photos/seed/kjhkjh/80/64',
    wordCount: 2,
    updatedAt: 'just now',
    status: 'DRAFT',
    publication: null,
    submittedAt: null,
    blocks: [],
  },
  {
    id: 'sdfsdjjj',
    title: 'sdfsdjjj',
    slug: 'sdfsdjjj',
    thumbnailUrl: 'https://picsum.photos/seed/sdfsdjjj/80/64',
    wordCount: 2,
    updatedAt: 'just now',
    status: 'DRAFT',
    publication: null,
    submittedAt: null,
    blocks: [],
  },
  {
    id: 'fdqsfqdf',
    title: 'fdqsfqdf',
    slug: 'fdqsfqdf',
    thumbnailUrl: 'https://picsum.photos/seed/fdqsfqdf/80/64',
    wordCount: 1,
    updatedAt: 'Oct 31, 2025',
    status: 'DRAFT',
    publication: null,
    submittedAt: null,
    blocks: [],
  },
  {
    id: 'sdqfqkdsjfqksdf',
    title: 'sdqfqkdsjfqksdf',
    slug: 'sdqfqkdsjfqksdf',
    thumbnailUrl: 'https://picsum.photos/seed/sdqfqkdsjfqksdf/80/64',
    wordCount: 2,
    updatedAt: 'Oct 23, 2025',
    status: 'DRAFT',
    publication: null,
    submittedAt: null,
    blocks: [],
  },
  {
    id: 'sdqfd',
    title: 'sdqfd',
    slug: 'sdqfd',
    thumbnailUrl: 'https://picsum.photos/seed/sdqfd/80/64',
    wordCount: 3,
    updatedAt: 'Oct 23, 2025',
    status: 'DRAFT',
    publication: null,
    submittedAt: null,
    blocks: [],
  },
  {
    id: 'quarterly-notes',
    title: 'Notes from a slow quarter',
    slug: 'notes-from-a-slow-quarter',
    thumbnailUrl: 'https://picsum.photos/seed/quarterly-notes/80/64',
    wordCount: 840,
    updatedAt: 'Oct 12, 2025',
    status: 'PUBLISHED',
    publication: 'WixBlog Staff',
    submittedAt: null,
    blocks: [],
  },
];

export const isSeededStory = (story: MyStory) =>
  SEEDED_STORIES.some((seed) => seed.id === story.id);

/**
 * Older payloads predate the `blocks` field, so every read is normalised rather than
 * trusted. A missing field here previously threw inside the public page renderer.
 */
const normalise = (raw: unknown): MyStory | null => {
  if (!raw || typeof raw !== 'object') return null;
  const value = raw as Partial<MyStory>;
  if (typeof value.id !== 'string' || typeof value.slug !== 'string') return null;

  return {
    id: value.id,
    title: value.title ?? '',
    slug: value.slug,
    thumbnailUrl: typeof value.thumbnailUrl === 'string' ? value.thumbnailUrl : '',
    wordCount: typeof value.wordCount === 'number' ? value.wordCount : 0,
    updatedAt: typeof value.updatedAt === 'string' ? value.updatedAt : '',
    status: value.status === 'PUBLISHED' ? 'PUBLISHED' : 'DRAFT',
    publication: typeof value.publication === 'string' ? value.publication : null,
    submittedAt: typeof value.submittedAt === 'string' ? value.submittedAt : null,
    blocks: Array.isArray(value.blocks) ? value.blocks : [],
  };
};

/** Returns the authored rows only; a corrupt payload is discarded, never half-applied. */
export function loadPersistedStories(): readonly MyStory[] {
  try {
    const raw = sessionStorage.getItem(STORAGE_KEY);
    if (!raw) return [];
    const parsed: unknown = JSON.parse(raw);
    if (!Array.isArray(parsed)) return [];
    return parsed.map(normalise).filter((s): s is MyStory => s !== null);
  } catch {
    return [];
  }
}

/**
 * Storage is best-effort. Inlined covers are base64, so a couple of photos exhaust the
 * ~5MB sessionStorage quota — failures are reported rather than swallowed, because a
 * silent write loss is indistinguishable from "my story vanished".
 */
export function persistStories(stories: readonly MyStory[]): boolean {
  try {
    sessionStorage.setItem(
      STORAGE_KEY,
      JSON.stringify(stories.filter((s) => !isSeededStory(s))),
    );
    return true;
  } catch {
    console.warn(
      '[my-stories] Could not persist: sessionStorage is full. Inline covers are large; remove one or use the real backend.',
    );
    return false;
  }
}

/** True when the payload would exceed the quota, so callers can warn before writing. */
export function exceedsStorageBudget(stories: readonly MyStory[]): boolean {
  try {
    const bytes = new Blob([JSON.stringify(stories)]).size;
    return bytes > 4 * 1024 * 1024;
  } catch {
    return false;
  }
}