package site

import mhtml._
import org.scalajs.dom

import scala.scalajs.js

object Site {

  private val ResumePdf = "resume/mack_solomon_resume.pdf"

  /** Total duration of the page-load typing animation. Tunable. */
  private val TypingDurationMs: Double = 7000.0

  /** How long the statusline lingers in the Insert state after the text finishes
    * typing, before it transitions to Normal/saved. Tunable. */
  private val StatuslineHoldMs: Double = 1500.0

  /** True while the page-load typing animation is running. Consulted by
    * softGutterRender so a mid-animation resize (or the per-frame re-render)
    * never stomps the `-- INSERT --` mobile command line. */
  private var typing: Boolean = false

  def main(args: Array[String]): Unit = {
    mount(dom.document.body, home)
    // The markup renders the SAVED state (mode `Normal`, written cmdline, no
    // `ed-typing` class). Decide whether to animate BEFORE touching any text:
    // only a real browser with requestAnimationFrame and no reduced-motion
    // preference animates. Everything else (jsdom tests, reduced motion)
    // keeps today's behavior with the content fully intact.
    val win = dom.window.asInstanceOf[js.Dynamic]
    val hasRaf = js.typeOf(win.requestAnimationFrame) == "function"
    val animate = hasRaf && !prefersReducedMotion()
    val edRoot = dom.document.querySelector(".ed")
    if (animate && edRoot != null)
      startTypingAnimation(edRoot)
    else if (hasRaf)
      // Wait for layout before numbering the mobile soft-wrap gutter.
      dom.window.requestAnimationFrame((_: Double) => setupSoftGutter())
    else
      setupSoftGutter()
  }

  private def prefersReducedMotion(): Boolean = {
    val mm = dom.window.asInstanceOf[js.Dynamic].matchMedia
    js.typeOf(mm) == "function" &&
      dom.window.matchMedia("(prefers-reduced-motion: reduce)").matches
  }

  private def setText(selector: String, text: String): Unit = {
    val el = dom.document.querySelector(selector)
    if (el != null) el.textContent = text
  }

  /** One revealable buffer: the text nodes under some root elements, in
    * document order, plus a single blinking block cursor at the reveal
    * frontier. Only content text is touched — the roots are scoped by the
    * caller to `.ed-text` / `.ed-soft-content`, never the line-number gutter
    * (`.ed-lnr`) or sign column (`.ed-sign`), which are siblings of `.ed-text`.
    *
    * Whitespace-only text nodes (inline spacing, the mobile `pre-wrap` `\n`
    * separators) are skipped entirely: never cleared, never animated. A text
    * node whose parent carries the `emoji` class is atomic — the 👋 is a
    * surrogate pair, so it is revealed whole, never substring'd. */
  private final class RevealBuffer(roots: Seq[dom.Node]) {

    private final class Segment(val node: dom.Node, val fullText: String, val atomic: Boolean) {
      val count: Int = if (atomic) 1 else fullText.length
    }

    private val segments: Vector[Segment] = {
      val out = Vector.newBuilder[Segment]
      def walk(n: dom.Node): Unit =
        if (n.nodeType == 3) {
          val t = n.textContent
          if (t != null && t.trim.nonEmpty) {
            val p = n.parentNode
            val atomic = p != null && p.nodeType == 1 &&
              p.asInstanceOf[dom.Element].classList.contains("emoji")
            out += new Segment(n, t, atomic)
          }
        } else {
          val kids = n.childNodes
          var i = 0
          while (i < kids.length) { walk(kids(i)); i += 1 }
        }
      roots.foreach(walk)
      out.result()
    }

    /** Total reveal units (atomic nodes count as one keystroke). */
    val total: Int = segments.iterator.map(_.count).sum

    private val cursor: dom.Element = {
      val el = dom.document.createElement("span")
      el.classList.add("ed-cursor")
      el
    }

    def clearAll(): Unit = segments.foreach(_.node.textContent = "")

    /** Reveal the first `shown` units and park the cursor at the frontier.
      * An atomic segment at the boundary is all-or-nothing (count 1). */
    def revealTo(shown: Int): Unit = {
      var remaining = shown
      var boundary: dom.Node = null
      var lastRevealed: dom.Node = null
      var i = 0
      while (i < segments.length) {
        val seg = segments(i)
        if (boundary == null && remaining >= seg.count) {
          seg.node.textContent = seg.fullText
          remaining -= seg.count
          lastRevealed = seg.node
        } else if (boundary == null) {
          seg.node.textContent =
            if (seg.atomic) "" else seg.fullText.substring(0, remaining)
          boundary = seg.node
        } else {
          seg.node.textContent = ""
        }
        i += 1
      }
      // Park the cursor at the frontier, but only actually move it when it is
      // not already sitting right after the anchor. Re-inserting a connected
      // node restarts its CSS animation, so re-inserting every frame would
      // freeze the blink; skipping the no-op keeps `ed-cursor-blink` alive.
      val anchor = if (boundary != null) boundary else lastRevealed
      if (anchor != null && anchor.parentNode != null && (anchor.nextSibling ne cursor))
        anchor.parentNode.insertBefore(cursor, anchor.nextSibling)
    }

    def revealAll(): Unit = segments.foreach(s => s.node.textContent = s.fullText)

    def removeCursor(): Unit =
      if (cursor.parentNode != null) cursor.parentNode.removeChild(cursor)
  }

  /** Play the page-load typing animation: clear the buffer text synchronously
    * (before first paint), switch the chrome to the Insert/modified state via
    * the `ed-typing` root class + a few textContent writes, then reveal both
    * layouts' buffers off one shared requestAnimationFrame timeline. On
    * completion, restore the saved state exactly as the markup rendered it. */
  private def startTypingAnimation(edRoot: dom.Element): Unit = {
    val doc = dom.document
    def rootsOf(sel: String): Seq[dom.Node] = {
      val nl = doc.querySelectorAll(sel)
      (0 until nl.length).map(nl(_))
    }
    // Scope strictly to buffer text: desktop has one `.ed-text` per line;
    // mobile is a single flowing block. Line numbers and signs stay put.
    val desktop = new RevealBuffer(rootsOf(".ed-lines-desktop .ed-buffer .ed-text"))
    val mobile = new RevealBuffer(rootsOf(".ed-soft-content"))
    val buffers = Seq(desktop, mobile).filter(_.total > 0)
    if (buffers.isEmpty) { setupSoftGutter(); return }

    // Enter the typing state synchronously, before the first paint.
    edRoot.classList.add("ed-typing")
    setText(".ed-stl-mode", "Insert")
    def stash(selector: String): String = {
      val el = doc.querySelector(selector)
      if (el != null) el.textContent else ""
    }
    val savedDesktopCmd = stash(".ed-cmdline-desktop")
    val savedMobileCmd = stash(".ed-cmdline-mobile")
    setText(".ed-cmdline-desktop", "-- INSERT --")
    setText(".ed-cmdline-mobile", "-- INSERT --")
    typing = true
    buffers.foreach { b => b.clearAll(); b.revealTo(0) }
    // One initial (typing-aware) gutter render + the resize listener, exactly
    // once — the listener also renders typing-aware.
    setupSoftGutter()

    def finish(): Unit = {
      typing = false
      buffers.foreach { b => b.revealAll(); b.removeCursor() }
      edRoot.classList.remove("ed-typing")
      setText(".ed-stl-mode", "Normal")
      if (savedDesktopCmd.nonEmpty) setText(".ed-cmdline-desktop", savedDesktopCmd)
      // Restore the mobile cmdline too: when the desktop layout is showing,
      // softGutterRender() early-returns (mobile is display:none) and would
      // otherwise leave the hidden mobile cmdline stuck on "-- INSERT --".
      if (savedMobileCmd.nonEmpty) setText(".ed-cmdline-mobile", savedMobileCmd)
      softGutterRender() // when mobile is visible, overwrites with the row count
    }

    var start = -1.0
    def frame(ts: Double): Unit = {
      if (start < 0) start = ts
      val p = math.min(1.0, math.max(0.0, (ts - start) / TypingDurationMs))
      val eased = p * p * (3 - 2 * p) // smoothstep
      buffers.foreach(b => b.revealTo(math.round(eased * b.total).toInt))
      softGutterRender() // mobile gutter numbers grow as revealed lines wrap
      if (p < 1) dom.window.requestAnimationFrame(frame _)
      // Text is fully typed: linger in the Insert state (cursor still blinking,
      // `-- INSERT --`, `[+]`) for a beat before flipping to Normal/saved.
      else dom.window.setTimeout(() => finish(), StatuslineHoldMs)
    }
    dom.window.requestAnimationFrame(frame _)
  }

  /** The HELLO.md buffer — raw, syntax-highlighted markdown.
    *
    * Two presentations of the same content, toggled by CSS at the viewport
    * width: wide screens get `desktopLines`, hard-wrapped to ~80 columns with a
    * number per line; narrow screens get `mobileContent`, one flowing block that
    * soft-wraps to the viewport with the gutter numbered per visual row by JS
    * (see setupSoftGutter). The head and links are shared. */
  private def home: scala.xml.Node = {
    // Lines 1-4: heading, blank, greeting, blank — identical in both layouts.
    val head: Seq[scala.xml.Node] = Seq(
      Editor.line(
        1,
        <span class="md-h1"># Mack Solomon</span>,
        cls = "ed-heading ed-h1"
      ),
      Editor.blank(2),
      Editor.line(
        3,
        <xml:group>Hey there, I'm Mack <span class="emoji wave-animation">👋</span></xml:group>
      ),
      Editor.blank(4)
    )

    // Links block (blank + three bullets + blank), numbered from `start`.
    def links(start: Int): Seq[scala.xml.Node] = Seq(
      Editor.blank(start),
      Editor.line(
        start + 1,
        <xml:group>{Editor.Bullet} Connect with me on {Editor.link("https://www.linkedin.com/in/macksolomon", "LinkedIn")}</xml:group>
      ),
      Editor.line(
        start + 2,
        <xml:group>{Editor.Bullet} Read my {Editor.link(ResumePdf, "résumé")}</xml:group>
      ),
      Editor.line(
        start + 3,
        <xml:group>{Editor.Bullet} Send me an {Editor.link("mailto:macksol+github@gmail.com", "email")}</xml:group>
      ),
      Editor.blank(start + 4)
    )

    // Wide screens: prose hard-wrapped to ~80 columns (lines 5-7).
    val desktopLines: Seq[scala.xml.Node] = head ++ Seq(
      Editor.line(
        5,
        <xml:group>I'm a full-stack software engineer with over a decade of {Editor.link(ResumePdf, "experience")} across</xml:group>
      ),
      Editor.line(
        6,
        <xml:group>product and platform teams. Today I build the core backend frameworks</xml:group>
      ),
      Editor.line(
        7,
        <xml:group>hundreds of engineers at {Editor.link("https://www.creditkarma.com", "Credit Karma")} rely on.</xml:group>
      )
    ) ++ links(8)

    // Narrow screens: the same content as one flowing block that soft-wraps to
    // the viewport. The paragraph is a single logical line; JS numbers each
    // wrapped visual row in the gutter after layout (see setupSoftGutter).
    // Built as explicit nodes (not an XML literal) so no stray indentation
    // whitespace leaks into the `white-space: pre-wrap` content.
    val nl = scala.xml.Text("\n")
    def txt(s: String) = scala.xml.Text(s)
    val mobileContent: Seq[scala.xml.Node] = Seq(
      <span class="md-h1"># Mack Solomon</span>, nl,
      nl,
      txt("Hey there, I'm Mack "), <span class="emoji wave-animation">👋</span>, nl,
      nl,
      txt("I'm a full-stack software engineer with over a decade of "),
      Editor.link(ResumePdf, "experience"),
      txt(" across product and platform teams. Today I build the core backend frameworks hundreds of engineers at "),
      Editor.link("https://www.creditkarma.com", "Credit Karma"),
      txt(" rely on."), nl,
      nl,
      Editor.Bullet, txt(" Connect with me on "), Editor.link("https://www.linkedin.com/in/macksolomon", "LinkedIn"), nl,
      Editor.Bullet, txt(" Read my "), Editor.link(ResumePdf, "résumé"), nl,
      Editor.Bullet, txt(" Send me an "), Editor.link("mailto:macksol+github@gmail.com", "email"), nl
    )

    Editor.screen(
      desktopLines = desktopLines,
      mobileContent = mobileContent,
      path = "~/dev/mackness.github.io/HELLO.md",
      desktopCmd = "\"HELLO.md\" 12L, 498B written",
      mobileCmd = "\"HELLO.md\" 10L, 498B written"
    )
  }

  /** Number the mobile soft-wrap gutter, one entry per *visual* row.
    *
    * Wrap points depend on the viewport, so the gutter can't be numbered in
    * markup. We measure the content's rendered height, divide by the row
    * height to get the visual-row count, and emit that many sequential numbers
    * (continuing past the text to fill the pane, like the desktop filler). The
    * command line's line count is set to match. Re-runs on resize (and per
    * animation frame while the typing animation runs). No-op while the
    * desktop layout is showing (the mobile block is `display:none`). */
  private def softGutterRender(): Unit = {
    val gutter = dom.document.querySelector(".ed-soft-gutter")
    val content = dom.document.querySelector(".ed-soft-content")
    val cmd = dom.document.querySelector(".ed-cmdline-mobile")
    if (gutter == null || content == null) return
    val gEl = gutter.asInstanceOf[dom.html.Element]
    val cEl = content.asInstanceOf[dom.html.Element]

    def rowHeight(): Double = {
      val style = dom.window.getComputedStyle(cEl)
      val lh = scala.util.Try(style.lineHeight.stripSuffix("px").toDouble).toOption
      lh.filter(_ > 0).getOrElse {
        val fs = scala.util.Try(style.fontSize.stripSuffix("px").toDouble).getOrElse(15.0)
        fs * 1.15
      }
    }

    // offsetParent is null when the block is display:none (desktop view).
    if (cEl.offsetParent == null) return
    val rh = rowHeight()
    if (rh <= 0) return
    val contentRows = math.max(1, math.round(cEl.scrollHeight / rh).toInt)
    val paneH = Option(gEl.parentElement).map(_.asInstanceOf[dom.html.Element].clientHeight).getOrElse(0)
    val total = math.max(contentRows, math.ceil(paneH / rh).toInt + 2)
    gEl.textContent = (1 to total).mkString("\n")
    // While the typing animation runs, the cmdline reads `-- INSERT --`;
    // only the post-animation (or non-animated) render writes the message.
    if (!typing && cmd != null)
      cmd.textContent = "\"HELLO.md\" " + contentRows + "L, 498B written"
  }

  /** One initial gutter render plus the resize listener (registered exactly
    * once per page load; the listener re-renders typing-aware). */
  private def setupSoftGutter(): Unit = {
    softGutterRender()
    dom.window.addEventListener("resize", (_: dom.Event) => softGutterRender())
  }
}
