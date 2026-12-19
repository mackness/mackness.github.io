package site

/** A major milestone within a role. `metric` is the quantified result, when
  * there is one. */
final case class Milestone(title: String, summary: String, metric: Option[String] = None)

/** A role held at Credit Karma and the milestones reached in it. */
final case class Role(title: String, team: String, period: String, milestones: Seq[Milestone])

/** The timeline content, newest first.
  *
  * Transcribed by hand from the Credit Karma roles in
  * `resume/mack_solomon_resume.tex`. The two are not linked by the build, so
  * when the résumé changes, update this to match. */
object Milestones {

  val roles: Seq[Role] = Seq(
    Role(
      title = "Staff Software Engineer",
      team = "Backend Frameworks",
      period = "Aug 2026 – Present",
      milestones = Seq(
        Milestone(
          title = "Agentic framework upgrades",
          summary =
            "An agentic system that handles major version framework upgrades for Scala and TypeScript services, fixing breaking changes, monitoring CI and opening review-ready PRs autonomously.",
          metric = Some("40+ engineer-hours per upgrade cut to under 10")
        )
      )
    ),
    Role(
      title = "Senior Software Engineer II",
      team = "Backend Frameworks",
      period = "Sep 2025 – Aug 2026",
      milestones = Seq(
        Milestone(
          title = "Auto recovery",
          summary =
            "Led the design and build of framework capabilities that eliminate service restarts during DR cutover across all 300+ backend services.",
          metric = Some("Failover time cut from 3 hours to 1")
        )
      )
    ),
    Role(
      title = "Senior Software Engineer",
      team = "Backend Frameworks",
      period = "Aug 2022 – Sep 2025",
      milestones = Seq(
        Milestone(
          title = "Endpoint readiness",
          summary =
            "Led the design and development, with several platform teams, of a feature that sends synthetic requests to a service's endpoints during startup, confirming every dependency works before real user traffic arrives."
        ),
        Milestone(
          title = "Automated framework releases",
          summary =
            "Led the redesign of the publishing workflow for the internal Scala and TypeScript frameworks, replacing hours of manual checks and babysitting per release.",
          metric = Some("Releases publish automatically every Monday")
        ),
        Milestone(
          title = "Real-time Spanner to BigQuery replication",
          summary =
            "Partnered with the architecture team on a proof-of-concept pipeline using Google CDC, which helped unblock the migration from Postgres to Spanner."
        ),
        Milestone(
          title = "Joined the Backend Frameworks team",
          summary =
            "Moved from product engineering on Autos to building the frameworks behind Credit Karma's backend services."
        )
      )
    ),
    Role(
      title = "Software Engineer IV",
      team = "Autos",
      period = "Jan 2021 – Aug 2022",
      milestones = Seq(
        Milestone(
          title = "Auto financing marketplace",
          summary =
            "Partnered with product and design to build the MVP of a marketplace where Credit Karma members find high-quality auto financing.",
          metric = Some("Millions in annual revenue")
        ),
        Milestone(
          title = "Application pre-fill",
          summary =
            "Worked across the stack to reduce friction for members applying for auto refinancing.",
          metric = Some("80% of application forms pre-filled")
        ),
        Milestone(
          title = "Latency fix on a revenue-critical surface",
          summary =
            "Identified and fixed a number of performance issues on a critical revenue-generating surface.",
          metric = Some("100ms off median request latency")
        )
      )
    ),
    Role(
      title = "Software Engineer III",
      team = "Autos",
      period = "Apr 2019 – Jan 2021",
      milestones = Seq(
        Milestone(
          title = "Experimentation in the auto insurance marketplace",
          summary =
            "Configured complex multivariate experiments across a number of features, letting the team learn and iterate quickly."
        ),
        Milestone(
          title = "Joined Credit Karma",
          summary = "Started on the Autos team, working in its React and TypeScript codebase."
        )
      )
    )
  )
}
