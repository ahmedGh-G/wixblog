import type { Routes } from "@angular/router";
import { profileMatcher } from "@core/routing/profile.matcher";
import { authGuard } from "@core/auth/auth.guards";

/**
 * Skeleton generated from docs/SITEMAP.md.
 * Feature route files do not exist yet: create each one as you build that slice,
 * and keep unbuilt lines commented out so the app compiles.
 * don\'t create the commented blocks components
 */
export const routes: Routes = [
  // ----------------------------- ? MainLayout: reading + member shell
  {
    path: "",
    loadComponent: () => import("./layouts/main.layout").then((m) => m.MainLayout),
    children: [
      // "/" is two different pages depending on who asks

      // -- TEMPORARY DIAGNOSTIC: exactly one empty-path child may be active.
      // The feed wins "/" so the shell has an unambiguous root. The two commented out
      // below are the real cause of routes being unreachable right now, not a loop:
      //   explore  ? /explore-topics, /topic/:slug, /search/**  (BROKEN while commented)
      //   static   ? /about, /membership, /legal/**             (BROKEN while commented)
      // Re-enable both as soon as the layout is confirmed to mount.
      {
        path: "",
        data: { pageTitle: "Home" },
        loadChildren: () => import("@features/feed/feed.routes").then((m) => m.FEED_ROUTES),
      },

      // public content (SSR)
      {
        path: "post/:slug",
        data: { pageTitle: ":slug" },
        loadChildren: () => import("@features/story/story.routes").then((m) => m.STORY_ROUTES),
      },
      {
        path: "",
        loadChildren: () =>
          import("@features/explore/explore.routes").then((m) => m.EXPLORE_ROUTES),
      },
      {
        matcher: profileMatcher,
        loadChildren: () =>
          import("@features/profile/profile.routes").then((m) => m.PROFILE_ROUTES),
      }, // @:username [1.0]
      // { path: "list/:id", loadChildren: ... LISTS_ROUTES },                                  // [1.2]
      // { path: "pub/:slug", loadChildren: ... PUBLICATION_ROUTES },                           // [2.0]
      // {
      //   path: "",
      //   loadChildren: () => import("@features/static/static.routes").then((m) => m.STATIC_ROUTES),
      // }, // about, membership, legal/*

      // member area (/me/*) - PROTECTED with authGuard
      {
        path: "me",
        canMatch: [authGuard],
        data: { pageTitle: "Member area" },
        children: [
          {
            path: "library",
            loadChildren: () =>
              import("@features/library/library.routes").then((m) => m.LIBRARY_ROUTES),
          }, // [1.1]
          {
            path: "following",
            loadChildren: () =>
              import("@features/following/following.routes").then((m) => m.FOLLOWING_ROUTES),
          }, // [1.1]
          {
            path: "stories",
            loadChildren: () =>
              import("@features/my-stories/my-stories.routes").then((m) => m.MY_STORIES_ROUTES),
          }, // [1.0]
          // { path: "stats", ... STATS_ROUTES },                                               // [1.2]
          // { path: "notifications", ... NOTIFICATIONS_ROUTES },                               // [1.2]
          {
            path: "settings",
            data: { pageTitle: "Settings" },
            loadChildren: () =>
              import("@features/settings/settings.routes").then((m) => m.SETTINGS_ROUTES),
          },
          { path: "", pathMatch: "full", redirectTo: "stories" },
        ],
      },

      // system pages - no auth guard
      {
        path: "forbidden",
        data: { pageTitle: "Forbidden" },
        loadComponent: () => import("@features/system/forbidden.page").then((m) => m.ForbiddenPage),
      },
      {
        path: "gone",
        data: { pageTitle: "Gone" },
        loadComponent: () => import("@features/system/gone.page").then((m) => m.GonePage),
      },
    ],
  },

  // ----------------------------- ? EditorLayout: distraction-free writing
  {
    path: "editor",
    // canMatch: [authMatchGuard, roleGuard("USER")],
    data: { pageTitle: "Editor" },
    loadComponent: () => import("./layouts/editor.layout").then((m) => m.EditorLayout),
    loadChildren: () => import("@features/editor/editor.routes").then((m) => m.EDITOR_ROUTES),
  },

  // ----------------------------- ? AuthLayout: centered card
  // Public routes - NO guards (accessible to everyone)
  {
    path: "auth",
    data: { pageTitle: "Sign in" },
    loadComponent: () => import("./layouts/auth.layout").then((m) => m.AuthLayout),
    loadChildren: () => import("@features/auth/auth.routes").then((m) => m.AUTH_ROUTES),
  },

  // ----------------------------- ? StaffLayout: back office, permission per page
  // {
  //   path: "staff",
  //   canMatch: [authGuard],
  //   loadComponent: () => import("./layouts/staff.layout").then(m => m.StaffLayout),
  //   children: [
  //     { path: "queue",     canMatch: [permissionGuard("post:review")],
  //                          loadChildren: () => import("@features/moderation/moderation.routes").then(m => m.MODERATION_ROUTES) },  // queue, queue/:postId, published, reports
  //     { path: "topics",    canMatch: [permissionGuard("taxonomy:manage")],
  //                          loadChildren: () => import("@features/taxonomy/taxonomy.routes").then(m => m.TAXONOMY_ROUTES) },       // [1.1]
  //     // { path: "users",     canMatch: [permissionGuard("user:manage")], ... USERS_ROUTES },                                     // [1.1]
  //     // { path: "dashboard", canMatch: [permissionGuard("dashboard:view")], ... DASHBOARD_ROUTES },                              // [1.2]
  //     // { path: "audit-log", canMatch: [permissionGuard("user:manage")], ... AUDIT_ROUTES },                                     // [1.1]
  //     { path: "", pathMatch: "full", redirectTo: "queue" },   // TODO: redirect to the first page the user may open
  //   ],
  // },

  // The playground must precede the wildcard: "**" matches anything, so a "**" above it
  // would swallow /playground/post-cards before the router ever reached it.
  {
    path: "playground/post-cards",
    data: { pageTitle: "Post Cards Playground" },
    loadComponent: () =>
      import("./shared/ui/card/src/lib/post-cards.gallery").then((m) => m.PostCardsGallery),
  },

  // "**" is last by definition ? it is the fallback for everything unmatched above.
  {
    path: "**",
    data: { pageTitle: "Not found" },
    loadComponent: () => import("@features/system/not-found.page").then((m) => m.NotFoundPage),
  },
];
