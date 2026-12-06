## ADDED Requirements

### Requirement: Timeline of Credit Karma milestones
The homepage SHALL present a timeline whose entries are major milestones from Mack's roles at Credit Karma. The timeline MUST NOT include entries from employers other than Credit Karma.

#### Scenario: Timeline is rendered
- **WHEN** the homepage loads
- **THEN** a timeline containing at least one milestone entry is present in the page

#### Scenario: Only Credit Karma history appears
- **WHEN** the homepage loads
- **THEN** no timeline entry or role group refers to eHarmony or Whalerock Industries

### Requirement: Milestones are grouped by role
The timeline SHALL group milestones under the role held when they occurred. Each role group MUST show the role title, the team and the period of the role, and MUST contain at least one milestone. Every Credit Karma role in the résumé MUST have a group.

#### Scenario: Each Credit Karma role has a group
- **WHEN** the homepage loads
- **THEN** there is one role group for each of Staff Software Engineer, Senior Software Engineer II, Senior Software Engineer, Software Engineer IV and Software Engineer III

#### Scenario: Role group shows its details
- **WHEN** a role group is rendered
- **THEN** it displays the role title, the team name and the period of the role

#### Scenario: No empty role groups
- **WHEN** a role group is rendered
- **THEN** it contains at least one milestone entry

### Requirement: Newest first ordering
The timeline SHALL order role groups in reverse chronological order, with the current role first.

#### Scenario: Current role leads
- **WHEN** the homepage loads
- **THEN** the first role group is Staff Software Engineer and the last is Software Engineer III

### Requirement: Milestone entry content
Each milestone entry SHALL show a title and a summary. When a milestone has a quantified result, the entry MUST show that result as a distinct metric element separate from the summary text.

#### Scenario: Entry has title and summary
- **WHEN** a milestone entry is rendered
- **THEN** it contains a non-empty title and a non-empty summary

#### Scenario: Metric is shown when present
- **WHEN** a milestone with a quantified result is rendered (for example the auto recovery milestone)
- **THEN** the entry contains a metric element with that result

#### Scenario: No metric element when absent
- **WHEN** a milestone without a quantified result is rendered
- **THEN** the entry contains no metric element

### Requirement: Milestones are defined as data
Milestone content SHALL be defined in a single data structure, and the rendered timeline MUST be derived from it so that the page shows exactly the roles and milestones the data contains.

#### Scenario: Rendered entries match the data
- **WHEN** the homepage loads
- **THEN** the number of rendered role groups and milestone entries equals the number of roles and milestones in the data structure

### Requirement: Timeline is an ordered list
The timeline SHALL be marked up as ordered lists so that its sequence is conveyed to assistive technology.

#### Scenario: Semantic structure
- **WHEN** the homepage loads
- **THEN** role groups are items of an ordered list and each group's milestones are items of an ordered list

### Requirement: Path to earlier history
The page SHALL provide a link to the résumé PDF after the timeline for career history that predates Credit Karma.

#### Scenario: Résumé link follows the timeline
- **WHEN** the homepage loads
- **THEN** a link to `resume/mack_solomon_resume.pdf` appears after the last role group
