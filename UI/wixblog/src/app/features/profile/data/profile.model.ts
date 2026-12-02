export interface ProfileAuthor {
  readonly username: string;
  readonly name: string;
  readonly bio: string;
  readonly headline: string;
  readonly email: string;
  readonly coverUrl: string;
  readonly avatarUrl: string;
  readonly followers: number;
  readonly following: number;
}

export interface ProfileFollowingEntry {
  readonly id: string;
  readonly name: string;
  readonly avatarUrl: string;
}

/** Rows on the profile's Home tab. */
export interface ProfileStory {
  readonly id: string;
  readonly slug: string;
  readonly title: string;
  readonly excerpt: string;
  readonly coverUrl: string | null;
  readonly publishedAt: string;
  readonly readingMinutes: number;
  readonly category: { slug: string; name: string } | null;
}