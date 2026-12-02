import { MOCK_POST_DTOS } from '@shared/ui/card/src/lib/mock-posts';

import type { ProfileAuthor, ProfileFollowingEntry, ProfileStory } from './profile.model';

/**
 * `prototyping/following/*`
 *
 * The author and their stories come from the feed mock so a profile resolves for any author
 * that already appears in the app, rather than only for one hardcoded username.
 */
const AUTHORS: Record<string, ProfileAuthor> = {
  'jane-doe': {
    username: 'jane-doe',
    name: 'Jane Doe',
    bio: 'Building games & apps with AI. Open for sponsorships.',
    headline: 'AI & Tech | Weekly AI Newsletter',
    email: 'jane@example.com',
    coverUrl: 'https://picsum.photos/seed/profile-cover-jane/1600/320',
    avatarUrl: 'https://i.pravatar.cc/160?img=1',
    followers: 59000,
    following: 134,
  },
  'omar-ben-ali': {
    username: 'omar-ben-ali',
    name: 'Omar Ben Ali',
    bio: 'Staff engineer. Angular, signals, distributed systems.',
    headline: 'Writing about the parts of software that only show up once you have to maintain them.',
    email: 'omar@example.com',
    coverUrl: 'https://picsum.photos/seed/profile-cover-omar/1600/320',
    avatarUrl: 'https://i.pravatar.cc/160?img=12',
    followers: 12400,
    following: 302,
  },
};

export const FALLBACK_AUTHOR: ProfileAuthor = {
  username: 'anul',
  name: 'Anul Agarwal',
  bio: 'Building games & apps with AI. Open for sponsorships.',
  headline: 'LEVEL UP YOUR GAME DESIGN & DEVELOPMENT',
  email: 'anulagarwal12@gmail.com',
  coverUrl: 'https://picsum.photos/seed/profile-cover-anul/1600/320',
  avatarUrl: 'https://i.pravatar.cc/160?img=15',
  followers: 4000,
  following: 59,
};

export const FOLLOWING: readonly ProfileFollowingEntry[] = [
  { id: 'zenite', name: 'Zenite', avatarUrl: 'https://i.pravatar.cc/80?img=32' },
  { id: 'michal', name: 'Michal Malewicz', avatarUrl: 'https://i.pravatar.cc/80?img=11' },
  { id: 'mohit', name: 'Mohit Vaswani', avatarUrl: 'https://i.pravatar.cc/80?img=45' },
  { id: 'venture', name: 'Venture', avatarUrl: 'https://i.pravatar.cc/80?img=52' },
  { id: 'cubed', name: 'Cubed', avatarUrl: 'https://i.pravatar.cc/80?img=60' },
];

const toSlug = (name: string) => name.toLowerCase().replace(/\s+/g, '-');

export function findAuthor(username: string): ProfileAuthor {
  return AUTHORS[username] ?? { ...FALLBACK_AUTHOR, username, name: FALLBACK_AUTHOR.name };
}

/** Stories are whatever the feed mock already has for this author, so ids and slugs line up. */
export function findStories(author: ProfileAuthor): readonly ProfileStory[] {
  const matches = MOCK_POST_DTOS.filter((post) => toSlug(post.authorName) === author.username);

  // A username with no feed posts still needs a populated Home tab to be reviewable.
  const source = matches.length > 0 ? matches : MOCK_POST_DTOS.slice(0, 9);

  return source.map((post) => ({
    id: String(post.id),
    slug: post.slug,
    title: post.title,
    excerpt: post.excerpt,
    coverUrl: post.coverImageUrl,
    publishedAt: post.publishedAt,
    readingMinutes: post.readingTimeMinutes,
    category:
      post.categorySlug && post.categoryName
        ? { slug: post.categorySlug, name: post.categoryName }
        : null,
  }));
}