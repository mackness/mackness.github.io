# mackness.github.io

[![Deploy static content to Pages](https://github.com/mackness/mackness.github.io/actions/workflows/static.yml/badge.svg)](https://github.com/mackness/mackness.github.io/actions/workflows/static.yml)

My humble personal site.

### Prerequisites

- `pdflatex` from [TeX Live 2023+](https://www.tug.org/texlive/) (or [MacTeX](https://www.tug.org/mactex/) on macOS) — resume PDF only

### Developing

The site is a single static page: `index.html` and `css/index.css`. Open `index.html` in a browser.

The resume PDF is rebuilt on every deploy. To preview it locally:
```
cd resume && pdflatex mack_solomon_resume.tex
```

> Optionally, the [LaTeX Workshop](https://marketplace.visualstudio.com/items?itemName=James-Yu.latex-workshop)
> VS Code extension previews resume changes live as you edit the `.tex`.
