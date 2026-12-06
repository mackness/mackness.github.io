## Why

The homepage is a Neovim editor mock-up showing a three-sentence bio. It is distinctive, but it says almost nothing about what Mack has actually done: the substance lives only in the résumé PDF. Redesigning the site around a timeline of major Credit Karma milestones puts that work on the page itself, in a format that reads as a career story rather than a list of bullets.

## What Changes

- Replace the homepage with a timeline in which each entry is a major milestone from Mack's time at Credit Karma (April 2019 to present), grouped under the role held at the time and ordered newest first.
- Source the milestones from `resume/mack_solomon_resume.tex` (the Credit Karma roles only). They are transcribed into a Scala data structure; the TeX file is not parsed at build time.
- Adopt a simple, quiet visual style modelled on sambreed.dev: near-black background, grey sans-serif text, dim section labels in a left column with content in a right column, and generous spacing.
- Open the page with a small header (name and current title), then a "Now" section with a short introduction. The existing LinkedIn, résumé PDF and email links move to an "Elsewhere" section after the timeline.
- Pre-Credit Karma history (eHarmony, Whalerock) is not shown on the timeline; the résumé PDF link after it covers that.
- **BREAKING** Remove the Neovim editor presentation entirely: tabline, sign column and line-number gutter, statusline, command line, the 80-column ruler, the desktop/mobile dual buffers, and the page-load typing animation.
- The page becomes a normally scrolling document (today the body is `overflow: hidden` inside a fixed-height editor frame).
- Delete code orphaned by the removal: `Editor.scala`, the animation and soft-gutter logic in `Site.scala`, the `.ed-*` / `.md-*` rules in `css/index.css`, and `css/resume.css` (every selector in it targets editor classes).
- Rewrite `HomepageSpec.scala` to test the timeline instead of the editor buffer.

## Capabilities

### New Capabilities
- `career-timeline`: The timeline itself — which milestones appear, how they are grouped by role and ordered, what each entry shows, and how the content is defined as data.
- `site-layout`: The page around the timeline — the header, the labelled two-column sections ("Now", the role groups, "Elsewhere"), the visual style, removal of the editor chrome, normal document scrolling, and responsive behaviour.

### Modified Capabilities

None. `openspec/specs/` is empty: the earlier `man-page-redesign` change was never archived, so there are no existing specs to modify.

## Impact

- **Code**: `src/main/scala/site/Site.scala` (rewritten), `src/main/scala/site/Editor.scala` (deleted), a new milestone data file, `src/test/scala/site/HomepageSpec.scala` (rewritten), `css/index.css` (rewritten), `css/resume.css` (deleted), `index.html` (title, stylesheet links, web font).
- **Dependencies**: no library changes. Scala.js, monadic-html and utest stay as they are. The Google Fonts request changes from JetBrains Mono to Inter.
- **Build and deploy**: unchanged. `sbt fastOptJS` still produces the bundle and the Pages workflow still builds the résumé PDF. A push to `main` publishes the site, so this work belongs on a branch.
- **Content**: milestone text is public. Everything on the timeline already appears in the public résumé PDF.
- **Housekeeping (out of scope)**: the stale `openspec/changes/man-page-redesign` change should be archived or deleted separately. `Elements.scala` is already unused and is left alone.
