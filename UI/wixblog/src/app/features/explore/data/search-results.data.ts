import { MOCK_POST_DTOS } from '@shared/ui/card/src/lib/mock-posts';

import { EXPLORE_TAXONOMY } from './explore-taxonomy.data';
import type { ExploreTopicMatch, SearchResult } from './search.data';

/**
 * Seeded result collections for /search, kept in the explore feature's data layer next to
 * the rest of the search fixtures.
 *
 * Titles and excerpts are generated per subject area so that searching "web", "culture" or
 * "life" returns something plausible for that word. Slugs are borrowed from the feed mock so
 * every card links to a story that actually resolves, at the cost of the destination title
 * not always matching the card.
 */

const AREAS = [
  'Web',
  'Culture',
  'Life',
  'Technology',
  'Design',
  'Writing',
  'Productivity',
  'Society',
  'Media',
  'Work',
  'Self Improvement',
  'World',
] as const;

const TITLES = [
  '{area} is changing faster than we can measure',
  'A practical guide to {lower}',
  'What I learned from a year of {lower}',
  'Why {lower} keeps surprising us',
  'The quiet cost of ignoring {lower}',
  'How a small team rebuilt its {lower} stack',
  '{area} after the hype wore off',
  'Five things nobody tells you about {lower}',
  'The case for slower {lower}',
  'Notes on {lower} from the other side',
];

const EXCERPTS = [
  'A first-hand account of what actually happened, with the trade-offs left in.',
  'Mostly a list of things I got wrong, which turned out to be more useful than the plan.',
  'Some notes on a problem that has no clean answer, written after enough failed attempts.',
  'The version of this I believed two years ago was wrong. Here is what changed my mind.',
  'A practical walkthrough, short on advice and long on what to expect.',
];

const AUTHORS = [
  'Sabit',
  'Words By Egypt',
  'Bharat Chandra',
  'Civil Learning',
  'Rost Glukhov',
  'Claudio Lupi',
  'Alex Sterling',
  'Tech with Tabish',
  'Nadia Farouk',
  'Ibrahim Salama',
];

/** Web-flavoured topics first, since "web" is the default landing query. */
const SEARCH_AREA_TOPICS: readonly ExploreTopicMatch[] = [
  { label: 'Web', slug: 'web', selected: false },
  { label: 'Web Development', slug: 'web-development', selected: false },
  { label: 'Web Design', slug: 'web-design', selected: false },
  { label: 'Web3', slug: 'web3', selected: false },
  { label: 'Website Design', slug: 'website-design', selected: false },
  { label: 'Website', slug: 'website', selected: false },
];

const slugPool = MOCK_POST_DTOS.map((post) => post.slug);

const buildStories = (count: number): SearchResult[] =>
  Array.from({ length: count }, (_, i) => {
    const area = AREAS[i % AREAS.length]!;
    const lower = area.toLowerCase();
    const fill = (template: string) => template.replace('{area}', area).replace('{lower}', lower);

    return {
      id: `search-story-${i}`,
      // Ids are what the card links to, so they must come from posts that really exist.
      slug: slugPool[i % slugPool.length]!,
      title: fill(TITLES[i % TITLES.length]!),
      excerpt: fill(EXCERPTS[i % EXCERPTS.length]!),
      coverUrl: `https://picsum.photos/seed/search-${i}/800/450`,
      author: { id: `sa-${i % AUTHORS.length}`, name: AUTHORS[i % AUTHORS.length]!, avatarUrl: null },
      category: null,
      publishedAt: new Date(Date.UTC(2026, 9, 1) - i * 36e5).toISOString(),
      readingMinutes: 4 + (i % 9),
      claps: 10 + ((i * 37) % 900),
      comments: i % 18,
      relativeDate: `${(i % 30) + 1}d ago`,
    };
  });

/** Categories and subcategories from the explore taxonomy, so their pill links resolve. */
const TAXONOMY_GROUPS: readonly ExploreTopicMatch[] = EXPLORE_TAXONOMY.flatMap((category) => [
  { label: category.label, slug: category.slug, selected: false },
  ...category.subcategories.map((sub) => ({
    label: sub.label,
    slug: sub.slug,
    selected: false,
  })),
]);

/** Tags come last, because the 100-pill budget must never truncate a category name. */
const TAXONOMY_TAGS: readonly ExploreTopicMatch[] = EXPLORE_TAXONOMY.flatMap((category) =>
  category.subcategories.flatMap((sub) =>
    [...sub.tags, ...sub.hiddenTags].map((tag) => ({
      label: tag.label,
      slug: tag.slug,
      selected: false,
    })),
  ),
);

const dedupeTopics = (topics: readonly ExploreTopicMatch[]) => {
  const seen = new Set<string>();
  return topics.filter((topic) => !seen.has(topic.slug) && !!seen.add(topic.slug));
};

export const SEARCH_STORY_RESULTS: readonly SearchResult[] = buildStories(100);

export const SEARCH_TOPIC_PILLS: readonly ExploreTopicMatch[] = dedupeTopics([
  ...SEARCH_AREA_TOPICS,
  ...TAXONOMY_GROUPS,
  ...TAXONOMY_TAGS,
]).slice(0, 100);

const matches = (query: string, ...fields: (string | null)[]) => {
  const q = query.trim().toLowerCase();
  if (!q) return true;
  return fields.some((field) => field?.toLowerCase().includes(q) ?? false);
};

export function searchStories(query: string): readonly SearchResult[] {
  return SEARCH_STORY_RESULTS.filter((story) =>
    matches(query, story.title, story.excerpt, story.author.name),
  );
}

export function searchTopics(query: string): readonly ExploreTopicMatch[] {
  return SEARCH_TOPIC_PILLS.filter((topic) => matches(query, topic.label));
}