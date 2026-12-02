export type MyStoryStatus = 'DRAFT' | 'PUBLISHED';

/** A story row in the author's own list. */
export interface MyStory {
  readonly id: string;
  readonly title: string;
  readonly slug: string;
  readonly thumbnailUrl: string;
  readonly wordCount: number;
  readonly updatedAt: string;
  readonly status: MyStoryStatus;
  readonly publication: string | null;
  /**
   * Set once the author has sent the story. A submitted story keeps status `DRAFT` until
   * an admin promotes it, so this flag — not the status — is what moves it to Submissions
   * and out of Drafts.
   */
  readonly submittedAt: string | null;
  /** Editor.js blocks, stored so the public page and a reopened editor show real content. */
  readonly blocks: readonly MyStoryBlock[];
}

export interface MyStoryBlock {
  readonly id: string;
  readonly type: string;
  readonly data: Record<string, unknown>;
}