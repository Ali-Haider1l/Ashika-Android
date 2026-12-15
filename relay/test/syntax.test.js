const test = require("node:test");
const assert = require("node:assert/strict");
const fs = require("node:fs");
const path = require("node:path");
const vm = require("node:vm");
const relayHandler = require("../api/relay");

const root = path.join(__dirname, "..");
for (const file of ["lib/db.js", "api/relay.js", "api/catalog.js", "api/admin.js", "api/sports.js", "api/health.js", "api/epg.js"]) {
  test(file + " parses", () => {
    const source = fs.readFileSync(path.join(root, file), "utf8");
    assert.doesNotThrow(() => new vm.Script(source, { filename: file }));
  });
}

test("relay blocks private, reserved, and documentation IP ranges", () => {
  for (const address of [
    "0.0.0.1", "10.0.0.1", "100.64.0.1", "127.0.0.1",
    "169.254.169.254", "172.16.0.1", "192.0.2.1", "192.168.1.1",
    "198.18.0.1", "198.51.100.1", "203.0.113.1", "224.0.0.1",
    "::", "::1", "::ffff:127.0.0.1", "fc00::1", "fe80::1",
    "ff02::1", "2001:db8::1", "2001:0::1", "2001:2::1", "2002::1"
  ]) {
    assert.equal(relayHandler.isPublicAddress(address), false, address);
  }
});

test("relay accepts representative public IPv4 and IPv6 addresses", () => {
  for (const address of ["8.8.8.8", "1.1.1.1", "2606:4700:4700::1111"]) {
    assert.equal(relayHandler.isPublicAddress(address), true, address);
  }
});
