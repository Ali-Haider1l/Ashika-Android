const test = require("node:test");
const assert = require("node:assert/strict");
const fs = require("node:fs");
const path = require("node:path");
const vm = require("node:vm");

const root = path.join(__dirname, "..");
for (const file of ["lib/db.js", "api/relay.js", "api/catalog.js", "api/admin.js", "api/sports.js", "api/health.js", "api/epg.js"]) {
  test(file + " parses", () => {
    const source = fs.readFileSync(path.join(root, file), "utf8");
    assert.doesNotThrow(() => new vm.Script(source, { filename: file }));
  });
}
