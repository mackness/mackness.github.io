## ADDED Requirements

### Requirement: Page header with identity
The homepage SHALL begin with a header that shows Mack's name and current title. The header MUST appear before every other section.

#### Scenario: Header content
- **WHEN** the homepage loads
- **THEN** the header contains the name "Mack Solomon" and the title "Staff Software Engineer"

#### Scenario: Header comes first
- **WHEN** the homepage loads
- **THEN** the header appears in the document before the "Now" section and the timeline

### Requirement: Labelled sections
Below the header, the page SHALL be composed of sections, each made of a label and a content area. The page MUST contain, in this order: a "Now" section, the timeline's role groups, and an "Elsewhere" section.

#### Scenario: Every section has a label and content
- **WHEN** a section is rendered
- **THEN** it contains one label element and one content element

#### Scenario: Section order
- **WHEN** the homepage loads
- **THEN** the "Now" section precedes the first role group and the "Elsewhere" section follows the last role group

### Requirement: Introduction in the Now section
The "Now" section SHALL contain a short first-person introduction describing who Mack is.

#### Scenario: Now section content
- **WHEN** the homepage loads
- **THEN** the section labelled "Now" contains a non-empty introduction that describes Mack as a staff software engineer

### Requirement: Contact links in the Elsewhere section
The "Elsewhere" section SHALL contain links to LinkedIn, the résumé PDF and email.

#### Scenario: Contact links are present
- **WHEN** the homepage loads
- **THEN** the section labelled "Elsewhere" contains a link to `linkedin.com/in/macksolomon`, a link to `resume/mack_solomon_resume.pdf` and a `mailto:` link

### Requirement: Two-column layout that collapses on narrow screens
On wide viewports each section SHALL place its label in a left column and its content in a right column. On narrow viewports the section MUST collapse to a single column with the label above the content. The page MUST be readable without horizontal scrolling at widths from 320px upward.

#### Scenario: Wide screen
- **WHEN** the page is viewed on a wide desktop viewport
- **THEN** each section's label sits to the left of its content, and the content is limited to a readable width instead of stretching across the screen

#### Scenario: Phone width
- **WHEN** the page is viewed at a 320px-wide viewport
- **THEN** each label sits above its content and all content fits the width with no horizontal scrolling

### Requirement: Restrained visual style
The site SHALL use a dark background, a single sans-serif typeface and a single accent colour reserved for links. Section labels and secondary lines MUST be visibly dimmer than body text.

#### Scenario: Links carry the accent
- **WHEN** the page is viewed
- **THEN** links are underlined and shown in the accent colour, and no other text uses that colour

#### Scenario: Labels recede
- **WHEN** the page is viewed
- **THEN** section labels and milestone secondary lines are dimmer than the body text

### Requirement: Editor presentation is removed
The site SHALL NOT render the Neovim editor presentation. The tabline, line-number gutter, statusline, command line and typing animation MUST NOT be present.

#### Scenario: No editor chrome
- **WHEN** the homepage loads
- **THEN** the page contains no tabline, line-number gutter, statusline or command line elements

#### Scenario: Content is visible without animation
- **WHEN** the homepage loads
- **THEN** all header, section and timeline text is present immediately, with no timed reveal

### Requirement: Page scrolls as a document
The page SHALL scroll as a normal document, with content taller than the viewport reachable by scrolling the page itself.

#### Scenario: Long content is reachable
- **WHEN** the timeline is taller than the viewport
- **THEN** the page scrolls vertically to reveal the rest of the timeline

### Requirement: Page title
The document title SHALL identify the site by name and MUST NOT refer to the editor buffer.

#### Scenario: Title
- **WHEN** the homepage loads
- **THEN** the document title contains "Mack Solomon" and does not contain "HELLO.md"
