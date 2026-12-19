// Rebuilds the résumé PDF whenever the LaTeX source or its class file is saved.
// Run with `npm run resume:watch`; stop with Ctrl-C.
const { spawnSync } = require("child_process");
const fs = require("fs");
const path = require("path");

const sources = ["mack_solomon_resume.tex", "resume.cls"].map((f) => path.join(__dirname, f));

function build() {
    const r = spawnSync("npm", ["run", "--silent", "resume"], { encoding: "utf8" });
    const time = new Date().toLocaleTimeString();
    if (r.status === 0) {
        console.log(`[${time}] built resume/mack_solomon_resume.pdf`);
    } else {
        // pdflatex prints the error near the end of its output.
        console.log(r.stdout.split("\n").slice(-15).join("\n"));
        console.log(`[${time}] build failed`);
    }
}

build();
// Polling (watchFile) keeps working when an editor saves by replacing the file.
sources.forEach((f) => fs.watchFile(f, { interval: 500 }, build));
console.log("watching the résumé source for changes…");
