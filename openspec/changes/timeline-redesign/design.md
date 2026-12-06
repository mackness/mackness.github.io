## Context

The site is a single-page Scala.js app (`Site.main` mounts one monadic-html tree on `document.body`). `Editor.scala` supplies the Neovim chrome and `Site.scala` holds the homepage content plus about 250 lines of typing-animation and soft-wrap gutter logic. `css/index.css` is 417 lines of editor styling. There is no router and no second view: `css/resume.css` and the old `/resume` references are leftovers.

The milestones come from `resume/mack_solomon_resume.tex`. The résumé gives a date range per role, not per bullet, so individual milestones have no dates of their own.

The visual reference is sambreed.dev (screenshot supplied by Mack): a near-black page, quiet grey sans-serif text, a narrow column of dim section labels on the left with the content in a wider column on the right, and a great deal of empty space. It is a reference for the style, not something to copy element for element.

Tests run under jsdom via utest (`sbt test`). jsdom computes no layout, so tests can assert structure and content but not visual appearance.

## Goals / Non-Goals

**Goals:**
- A homepage whose main content is a timeline of Credit Karma milestones.
- Milestone content defined once, as data, and rendered from it.
- A page that reads well on a phone and on a wide screen with one layout.
- Less code than today: the editor chrome and animation are deleted, not hidden.

**Non-Goals:**
- Pre-Credit Karma roles on the timeline (eHarmony, Whalerock). The résumé PDF covers them.
- Parsing the TeX file at build time or generating the timeline from it.
- Scroll-triggered or page-load animation.
- A separate résumé view, routing, or any second page.
- New dependencies or a change of framework.
- Changing the résumé itself.

## Decisions

### 1. Milestones are hand-transcribed Scala data, not parsed from TeX

A new `Milestones.scala` holds the content:

```scala
final case class Milestone(title: String, summary: String, metric: Option[String] = None)
final case class Role(title: String, team: String, period: String, milestones: Seq[Milestone])
object Milestones { val roles: Seq[Role] = ... }  // newest first
```

*Why:* résumé bullets are written for a résumé; timeline entries want a short title and a tighter summary, so a straight parse would not give the right text anyway. A TeX parser in the sbt build is a lot of machinery for eleven entries.

*Alternative considered:* generate the data from the `.tex` at build time. Rejected as over-engineering; the cost is that the two can drift (see Risks).

### 2. Entries are grouped by role; roles carry the dates

The timeline is one ordered list of role groups, newest first. Each group is labelled with its period, role title and team, followed by that role's milestones. Promotions are therefore visible as the group boundaries.

*Why:* the résumé only dates roles. Inventing a date per milestone would be guessing.

*Alternative considered:* a flat list with a year on every entry. Better visually, but needs dates the source does not have (see Open Questions).

### 3. Milestone list

Transcribed from the Credit Karma roles in the résumé. The two "Joined" entries are derived from role start dates and team changes rather than from bullets.

| Role (period) | Milestone | Metric |
|---|---|---|
| Staff Software Engineer, Backend Frameworks (Aug 2026 – Present) | Agentic framework upgrades | 40+ → under 10 engineer-hours per upgrade |
| Senior Software Engineer II, Backend Frameworks (Sep 2025 – Aug 2026) | Auto recovery for DR cutover | Failover 3h → 1h across 300+ services |
| Senior Software Engineer, Backend Frameworks (Aug 2022 – Sep 2025) | Endpoint readiness | — |
| | Automated framework releases | Hours of manual work → automatic weekly releases |
| | Real-time Spanner → BigQuery replication proof of concept | — |
| | Joined the Backend Frameworks team | — |
| Software Engineer IV, Autos (Jan 2021 – Aug 2022) | Auto financing marketplace MVP | Millions in annual revenue |
| | Application pre-fill | 80% of application forms pre-filled |
| | Latency fix on a revenue-critical surface | −100ms median latency |
| Software Engineer III, Autos (Apr 2019 – Jan 2021) | Multivariate experiments in the auto insurance marketplace | — |
| | Joined Credit Karma | — |

Left out as not milestone-sized: the customer-interviews bullet and the formatting/linting bullet.

### 4. Two-column label/content layout, no rail

The page is a stack of sections. Each section is a two-column grid: a dim label in a narrow left column and the content in a wider right column, as in the reference. There is no drawn rail and there are no nodes; the timeline is expressed by the sequence of dated labels down the left edge.

| Section label (left) | Content (right) |
|---|---|
| *(none — page header)* | Name, with "Staff Software Engineer" beneath it in smaller dim text |
| Now | One or two sentences on the current role |
| One per role: the period, with role title and team beneath it | That role's milestones, each a title with a smaller dim line beneath it (metric · summary) |
| Elsewhere | LinkedIn, résumé PDF and email links |

Below a breakpoint the grid collapses to one column, with each label sitting above its content. It is the same markup at every width.

*Why:* this is the structure of the reference, and it suits the data: role periods are the only dates there are, and they become the left-hand labels. It also needs no decorative elements.

*Alternatives considered:* a drawn vertical rail with a node per milestone (the first draft of this design) — more literal as a "timeline" but busier than the reference. Entries alternating left and right of a centre rail — decorative and needs a second layout for mobile.

### 5. Semantic markup

- Timeline: `<ol>` of role groups; each group contains a heading and an `<ol>` of milestones.
- Role period is a plain span, not a `<time>` element (a range is not a single datetime).
- Milestone title is a heading element; the metric, when present, is a separate element with its own class so tests and CSS can target it.
- Header links stay real `<a>` elements with the current hrefs.

### 6. Visual theme: quiet, dark and typographic

- **Colour:** a near-black neutral background, soft grey body text, noticeably dimmer grey for labels and secondary lines, and one accent colour used only for links (underlined). No syntax colours, no panels, no borders.
- **Type:** one sans-serif family, Inter, loaded from Google Fonts in place of JetBrains Mono, with the system sans-serif stack as fallback. Two sizes do nearly all the work: body, and a smaller size for secondary lines. Weight stays regular; hierarchy comes from size and brightness, not bold.
- **Space:** generous vertical gaps between sections and a content column capped at a comfortable reading width, so the page feels unhurried.
- **Metric:** shown at the start of a milestone's secondary line in the body text colour, so the number stands out from the dim summary without a second accent.

The existing vscode.nvim colour tokens and the monospace font are removed along with the editor.

*Why:* simple and elegant is the brief, and the reference gets there by restraint: few colours, one typeface, lots of space.

### 7. No animation

All content is in the DOM and visible at mount. The typing animation, cursor and wave animation are removed and nothing replaces them.

*Why:* it removes the largest block of code on the site and every reduced-motion and jsdom special case with it. Animation can be proposed separately once the layout exists.

### 8. Delete orphaned code rather than leaving it

`Editor.scala` and `css/resume.css` are deleted; `css/index.css` is rewritten rather than appended to. `Elements.scala` was already unused before this change and is left alone.

## Risks / Trade-offs

- [Timeline text drifts from the résumé as either is edited] → A comment at the top of `Milestones.scala` names the `.tex` file as the source; accepted as a manual sync for a list this small.
- [The redesign removes the site's most distinctive feature] → Intentional per the request; the old design remains in git history (`28ffc61`, `d4d7a0c`).
- [Visual quality cannot be checked by the test suite] → A manual browser check at phone and desktop widths is an explicit task.
- [A push to `main` publishes immediately] → Work happens on a branch; nothing is pushed without an explicit request.
- [Role-level dates make the timeline feel coarse] → See Open Questions; the data model takes a per-milestone date with a one-field change.

## Migration Plan

1. Build on a feature branch; `sbt test` and a local `npm run dev` check before any PR.
2. Merging to `main` deploys through the existing Pages workflow. No data or URL migration: the site has one URL and the résumé PDF path is unchanged.
3. Rollback is a revert of the merge commit.

## Open Questions

- **Per-milestone dates:** do you want a year (or month) on each milestone? If so, the dates need to come from you; the résumé does not have them.
- **Order:** newest first is assumed. Oldest first tells the story chronologically but buries current work.
- **Font:** Inter from Google Fonts is assumed. A system-font stack would avoid the external request at the cost of looking different per platform.
- **Accent colour:** one link accent is assumed; the exact hue is to be chosen during styling (the reference uses a teal).
- **Milestone selection:** is the list in Decision 3 the right cut, and should the two omitted bullets stay out?
- **"Now" wording:** assumed to be a shortened form of the current homepage bio, not the new résumé summary.
