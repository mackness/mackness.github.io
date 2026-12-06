package site

import mhtml._
import org.scalajs.dom

object Site {

  private val ResumePdf = "resume/mack_solomon_resume.pdf"

  def main(args: Array[String]): Unit = {
    mount(dom.document.body, page)
    ()
  }

  /** The whole page: header, "Now", the timeline of role groups, "Elsewhere".
    * Every block below the header is a `.section` — a label and a content
    * element — which CSS lays out as two columns on wide screens. */
  private def page: scala.xml.Node =
    <main class="page">
      <header class="page-header">
        <img class="photo" src="img/mack_solomon.jpg" alt="Portrait of Mack Solomon" width="64" height="64"/>
        <div>
          <h1 class="name">Mack Solomon</h1>
          <p class="title">Staff Software Engineer</p>
        </div>
      </header>
      {section("section-now", "Now", now)}
      <ol class="timeline">
        {Milestones.roles.map(role)}
      </ol>
      {section("section-elsewhere", "Elsewhere", elsewhere)}
    </main>

  private def section(cls: String, label: String, content: scala.xml.Node): scala.xml.Node =
    <section class={s"section $cls"}>
      <h2 class="section-label">{label}</h2>
      {content}
    </section>

  private def now: scala.xml.Node =
    <div class="section-content">
      <p>I'm a staff software engineer with over ten years of experience across the stack, from React frontends to the TypeScript and Node.js frameworks that more than 300 production services at <a href="https://www.creditkarma.com">Credit Karma</a> are built on.</p>
      <p>In my free time I like to get outside: skiing, surfing (not well), and endurance sports like triathlon and running.</p>
    </div>

  private def role(r: Role): scala.xml.Node =
    <li class="section role">
      <h2 class="section-label">
        <span class="role-period">{r.period}</span>
        <span class="role-title">{r.title}</span>
        <span class="role-team">{r.team}</span>
      </h2>
      <ol class="section-content milestones">
        {r.milestones.map(milestone)}
      </ol>
    </li>

  private def milestone(m: Milestone): scala.xml.Node =
    <li class="milestone">
      <h3 class="milestone-title">{m.title}</h3>
      <p class="milestone-detail">{
        m.metric.toSeq.map(v => <span class="milestone-metric">{v}</span>)
      }<span class="milestone-summary">{m.summary}</span></p>
    </li>

  private def elsewhere: scala.xml.Node =
    <ul class="section-content links">
      <li><a href="https://www.linkedin.com/in/macksolomon">LinkedIn</a></li>
      <li><a href={ResumePdf}>Résumé</a></li>
      <li><a href="mailto:macksol+github@gmail.com">Email</a></li>
    </ul>
}
