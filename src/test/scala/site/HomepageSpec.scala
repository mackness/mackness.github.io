package site

package tutorial.webapp

import utest._

import org.scalajs.dom
import org.scalajs.dom.document
import org.scalajs.dom.ext._

object HomepageSpec extends TestSuite {

  object TestUtils {
    def clean() = document.body.innerHTML = ""
  }

  override def utestBeforeEach(path: Seq[String]): Unit = {
    TestUtils.clean()
    Site.main(Array.empty[String])
  }

  private def texts(selector: String): List[String] =
    document.querySelectorAll(selector).map(_.textContent.trim).toList

  private def hrefs(selector: String): List[String] =
    document.querySelectorAll(selector).map(_.asInstanceOf[dom.Element].getAttribute("href")).toList

  /** True when `b` comes after `a` in document order. */
  private def follows(a: dom.Node, b: dom.Node): Boolean =
    (a.compareDocumentPosition(b) & dom.Node.DOCUMENT_POSITION_FOLLOWING) != 0

  def tests = Tests {

    test("HeaderTest") {
      assert(texts(".page-header .name") == List("Mack Solomon"))
      assert(texts(".page-header .title") == List("Staff Software Engineer"))
      val photo = document.querySelector(".page-header img.photo")
      assert(photo != null)
      assert(photo.getAttribute("src") == "img/mack_solomon.jpg")
      assert(photo.getAttribute("alt").nonEmpty)
    }

    test("NowTest") {
      assert(texts(".section-now .section-label") == List("Now"))
      assert(texts(".section-now .section-content").head.contains("staff software engineer"))
    }

    test("ElsewhereLinksTest") {
      assert(texts(".section-elsewhere .section-label") == List("Elsewhere"))
      val links = hrefs(".section-elsewhere a")
      assert(links.exists(_.contains("linkedin.com/in/macksolomon")))
      assert(links.exists(_.endsWith("resume/mack_solomon_resume.pdf")))
      assert(links.exists(_.startsWith("mailto:")))
    }

    test("SectionStructureTest") {
      val sections = document.querySelectorAll(".section").toList.map(_.asInstanceOf[dom.Element])
      assert(sections.nonEmpty)
      sections.foreach { s =>
        assert(s.querySelectorAll(".section-label").length == 1)
        assert(s.querySelectorAll(".section-content").length == 1)
      }
    }

    test("SectionOrderTest") {
      val header = document.querySelector(".page-header")
      val now = document.querySelector(".section-now")
      val timeline = document.querySelector(".timeline")
      val elsewhere = document.querySelector(".section-elsewhere")
      assert(follows(header, now))
      assert(follows(now, timeline))
      assert(follows(timeline, elsewhere))
      // The résumé link (earlier history) comes after the last role group.
      val resume = document.querySelector(".section-elsewhere a[href$='mack_solomon_resume.pdf']")
      assert(resume != null)
      assert(follows(timeline, resume))
    }

    test("RoleGroupsTest") {
      val titles = texts(".timeline > .role .role-title")
      assert(titles == Milestones.roles.map(_.title).toList)
      assert(
        titles.toSet == Set(
          "Staff Software Engineer",
          "Senior Software Engineer II",
          "Senior Software Engineer",
          "Software Engineer IV",
          "Software Engineer III"
        )
      )
      assert(titles.head == "Staff Software Engineer")
      assert(titles.last == "Software Engineer III")
      assert(texts(".timeline > .role .role-team") == Milestones.roles.map(_.team).toList)
      assert(texts(".timeline > .role .role-period") == Milestones.roles.map(_.period).toList)
    }

    test("MilestonesTest") {
      val groups = document.querySelectorAll(".timeline > .role").toList.map(_.asInstanceOf[dom.Element])
      assert(groups.length == Milestones.roles.length)
      groups.zip(Milestones.roles).foreach { case (group, role) =>
        val entries = group.querySelectorAll(".milestone").toList.map(_.asInstanceOf[dom.Element])
        assert(entries.nonEmpty)
        assert(entries.length == role.milestones.length)
        entries.zip(role.milestones).foreach { case (entry, m) =>
          assert(entry.querySelector(".milestone-title").textContent.trim == m.title)
          assert(entry.querySelector(".milestone-summary").textContent.trim == m.summary)
          assert(m.title.nonEmpty && m.summary.nonEmpty)
          val metric = entry.querySelector(".milestone-metric")
          m.metric match {
            case Some(value) => assert(metric != null && metric.textContent.trim == value)
            case None        => assert(metric == null)
          }
        }
      }
    }

    test("OrderedListTest") {
      val timeline = document.querySelector(".timeline")
      assert(timeline.tagName.toLowerCase == "ol")
      document.querySelectorAll(".timeline > .role").foreach { r =>
        assert(r.asInstanceOf[dom.Element].tagName.toLowerCase == "li")
      }
      val lists = document.querySelectorAll(".timeline .milestones").toList.map(_.asInstanceOf[dom.Element])
      assert(lists.length == Milestones.roles.length)
      lists.foreach(l => assert(l.tagName.toLowerCase == "ol"))
      document.querySelectorAll(".milestone").foreach { m =>
        assert(m.asInstanceOf[dom.Element].tagName.toLowerCase == "li")
      }
    }

    test("CreditKarmaOnlyTest") {
      val text = document.body.textContent
      assert(!text.contains("eHarmony"))
      assert(!text.contains("Whalerock"))
    }

    test("NoEditorChromeTest") {
      assert(document.querySelectorAll("[class*='ed-']").length == 0)
    }
  }
}
