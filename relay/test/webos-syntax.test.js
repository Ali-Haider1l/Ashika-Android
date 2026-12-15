const test = require("node:test");
const assert = require("node:assert/strict");
const fs = require("node:fs");
const path = require("node:path");
const vm = require("node:vm");

const repoRoot = path.resolve(__dirname, "../..");
for (const relative of ["webos/index.html", "ashika_live_tv.html"]) {
  test(relative + " inline JavaScript parses", () => {
    const html = fs.readFileSync(path.join(repoRoot, relative), "utf8");
    const scripts = [...html.matchAll(/<script\\b([^>]*)>([\\s\\S]*?)<\\/script>/gi)];
    const executable = scripts.filter(([, attrs, code]) => {
      if (!code.trim() || /\\bsrc\\s*=/i.test(attrs)) return false;
      const type = attrs.match(/\\btype\\s*=\\s*["']([^"']+)["']/i)?.[1]?.toLowerCase();
      return !type || type === "text/javascript" || type === "application/javascript";
    });
    assert.ok(executable.length > 0, "expected at least one inline JavaScript block");
    executable.forEach(([, , code], index) => {
      assert.doesNotThrow(() => new vm.Script(code, { filename: relative + "#" + index }));
    });
  });
}
