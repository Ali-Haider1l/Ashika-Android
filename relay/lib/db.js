const { timingSafeEqual } = require("node:crypto");
const BASE = (process.env.SUPABASE_URL || "").replace(/\/$/, "");
const KEY = process.env.SUPABASE_SERVICE_ROLE_KEY || "";
function ready() { return /^https:\/\//.test(BASE) && KEY.length > 20; }
async function db(path, options = {}) {
  if (!ready()) throw new Error("Backend database is not configured");
  const response = await fetch(BASE + "/rest/v1/" + path, {
    ...options,
    headers: {
      apikey: KEY,
      Authorization: "Bearer " + KEY,
      "Content-Type": "application/json",
      Prefer: options.prefer || "return=representation",
      ...(options.headers || {})
    },
    signal: AbortSignal.timeout(12000)
  });
  const body = await response.text();
  if (!response.ok) throw new Error("Database request failed (" + response.status + "): " + body.slice(0, 300));
  return body ? JSON.parse(body) : [];
}
function json(res, status, value) {
  res.statusCode = status;
  res.setHeader("Content-Type", "application/json; charset=utf-8");
  res.setHeader("Cache-Control", "no-store");
  res.end(JSON.stringify(value));
}
function admin(req) {
  const expected = process.env.ASHIKA_ADMIN_API_KEY || "";
  const supplied = String(req.headers.authorization || "").replace(/^Bearer\\s+/i, "");
  const expectedBytes = Buffer.from(expected, "utf8");
  const suppliedBytes = Buffer.from(supplied, "utf8");
  return expectedBytes.length >= 32 && suppliedBytes.length === expectedBytes.length && timingSafeEqual(suppliedBytes, expectedBytes);
}
module.exports = { db, json, admin };