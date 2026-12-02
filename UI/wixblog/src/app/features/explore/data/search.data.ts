import type { PostSummary } from '@shared/ui/card/src/lib/post-summary.model';

const avatar = (n: number) => `https://i.pravatar.cc/80?img=${n}`;

/** A story hit, as shown in `prototyping/explore/search/main-section.png`. */
export interface SearchResult extends PostSummary {
  readonly claps: number;
  readonly comments: number;
  readonly relativeDate: string;
}

export interface ExploreTopicMatch {
  readonly label: string;
  readonly slug: string;
  readonly selected: boolean;
}

export type SearchTab = 'stories' | 'people' | 'publications' | 'topics' | 'lists';

export interface SearchTabDefinition {
  readonly id: SearchTab;
  readonly label: string;
}

/**
 * Single source for the search tabs: the filter bar renders them and explore.routes.ts
 * builds one child route per entry, so a tab can never exist in the bar but not the router.
 */
export const SEARCH_TABS: readonly SearchTabDefinition[] = [
  { id: 'stories', label: 'Stories' },
  { id: 'people', label: 'People' },
  { id: 'publications', label: 'Publications' },
  { id: 'topics', label: 'Topics' },
  { id: 'lists', label: 'Lists' },
];

export interface SearchPerson {
  readonly name: string;
  readonly handle: string;
  readonly blurb: string;
  readonly avatarUrl: string;
}

export interface SearchPublication {
  readonly name: string;
  readonly blurb: string;
  readonly avatarUrl: string;
}

/** People matching <query>. */
export const SEARCH_PEOPLE: readonly SearchPerson[] = [
  {
    name: 'Web Designer Depot',
    handle: 'web-designer-depot',
    blurb: 'Web Designer Depot is the ultimate resource for web design and development.',
    avatarUrl: avatar(11),
  },
  {
    name: 'Web Design Ledger',
    handle: 'web-design-ledger',
    blurb: 'The Web Design Ledger is a publication written by practitioners.',
    avatarUrl: avatar(60),
  },
  {
    name: 'Web Summit',
    handle: 'web-summit',
    blurb: "We're a company that holds events across the web industry.",
    avatarUrl: avatar(38),
  },
];

/** Publications matching <query>. */
export const SEARCH_PUBLICATIONS: readonly SearchPublication[] = [
  {
    name: "Jim's Tech / Blockchain / Web3",
    blurb: 'This publication features articles about web3, crypto and the open web.',
    avatarUrl: avatar(13),
  },
  {
    name: 'Reinventing Website Creation',
    blurb: 'A journal exploring how websites are conceived, designed and shipped.',
    avatarUrl: avatar(22),
  },
  {
    name: 'Web2 with Clarity',
    blurb: 'Clear explanations of the logic behind frameworks and the web platform.',
    avatarUrl: avatar(47),
  },
];

/** Footer links, matching the topic page's. */
export const SEARCH_FOOTER_LINKS = [
  { label: 'Help', path: '/' },
  { label: 'Status', path: '/' },
  { label: 'About', path: '/about' },
  { label: 'Careers', path: '/' },
  { label: 'Press', path: '/' },
  { label: 'Blog', path: '/' },
  { label: 'Store', path: '/' },
  { label: 'Privacy', path: '/legal/privacy' },
  { label: 'Rules', path: '/legal/rules' },
  { label: 'Terms', path: '/legal/terms' },
  { label: 'Text to speech', path: '/' },
];