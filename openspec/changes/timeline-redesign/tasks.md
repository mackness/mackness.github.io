## 1. Setup

- [x] 1.1 Commit or stash the uncommitted résumé edits, then create a feature branch (a push to `main` publishes the site)
- [x] 1.2 Run `sbt test` to confirm the suite passes before any changes
- [x] 1.3 Resolve the open questions in `design.md` (per-milestone dates, order, font, accent colour, milestone selection, "Now" wording)

## 2. Milestone data

- [x] 2.1 Create `src/main/scala/site/Milestones.scala` with the `Milestone` and `Role` case classes and a comment naming `resume/mack_solomon_resume.tex` as the source
- [x] 2.2 Fill `Milestones.roles` with the five Credit Karma roles and their milestones from the table in `design.md`, newest first
- [x] 2.3 Write the title, summary and optional metric for each milestone, checking each against the résumé wording

## 3. Tests

- [x] 3.1 Rewrite `src/test/scala/site/HomepageSpec.scala`: header name and title, the "Now" section, and the three links in the "Elsewhere" section
- [x] 3.2 Add tests for role groups: one per role, each with title, team and period, first is Staff Software Engineer and last is Software Engineer III
- [x] 3.3 Add tests for milestone entries: rendered counts equal `Milestones.roles`, every entry has a title and summary, the metric element appears only when the data has one
- [x] 3.4 Add tests for structure and scope: every section has a label and a content element, ordered-list markup, résumé link after the timeline, no eHarmony or Whalerock text, no `.ed-*` elements
- [x] 3.5 Confirm the new tests fail against the current site

## 4. Rendering

- [x] 4.1 Rewrite `Site.scala`: `main` mounts the page; remove the typing animation, `RevealBuffer` and soft-gutter code
- [x] 4.2 Add a shared section helper (label + content), the header view (name, title) and the "Now" section
- [x] 4.3 Add the timeline view: ordered list of role groups, each a section whose label is the period, role title and team and whose content is an ordered list of milestone entries rendered from `Milestones.roles`
- [x] 4.4 Add the "Elsewhere" section after the timeline with the LinkedIn, résumé PDF and email links
- [x] 4.5 Delete `src/main/scala/site/Editor.scala`
- [x] 4.6 Run `sbt test` until all tests pass

## 5. Styling and page shell

- [x] 5.1 Rewrite `css/index.css` from scratch: new colour tokens (background, text, dim text, link accent), Inter with a system fallback, and a normally scrolling body; no `.ed-*` or `.md-*` rules remain
- [x] 5.2 Style the header, the two-column section grid (dim label left, content right), milestone entries with their smaller dim secondary line, the metric, and links
- [x] 5.3 Add the responsive rules: capped content width and generous section spacing on wide screens; below the breakpoint the grid collapses to one column with labels above content; no horizontal scroll at 320px
- [x] 5.4 Update `index.html`: title to "Mack Solomon", swap the JetBrains Mono font link for Inter, update `theme-color` to the new background, remove the `css/resume.css` link
- [x] 5.5 Delete `css/resume.css`

## 6. Verification

- [x] 6.1 Run `sbt test` and `sbt fastOptJS` with no errors or warnings introduced
- [x] 6.2 Run `npm run dev` and check the page in a browser at about 375px and 1440px wide against the reference screenshot: layout, spacing, type hierarchy, link targets, no horizontal scroll
- [x] 6.3 Search the repo for leftover references to removed code (`ed-`, `HELLO.md`, `Editor.`, `resume.css`) and update the README if it describes the editor theme
- [x] 6.4 Run `openspec validate timeline-redesign`
