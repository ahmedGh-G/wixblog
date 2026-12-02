import { UrlSegment, type UrlMatchResult } from '@angular/router';

/**
 * Matches the public profile namespace:
 *   /@username
 *   /@username/about
 *
 * Pops the `@` prefix and republishes `username` in `posParams` so
 * @features/profile child routes can read it from the param map.
 *
 * Only the first segment is consumed. Consuming the whole list would swallow the tab
 * segment too, leaving the child routes nothing to match and collapsing /@user/about onto
 * the same route as /@user.
 */
export function profileMatcher(segments: UrlSegment[]): UrlMatchResult | null {
  const [head] = segments;

  if (!head || !head.path.startsWith('@') || head.path.length < 2) {
    return null;
  }

  return {
    consumed: [head],
    posParams: {
      username: new UrlSegment(head.path.slice(1), head.parameters),
    },
  };
}
