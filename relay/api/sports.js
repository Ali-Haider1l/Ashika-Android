const { json } = require("../lib/db");
const PROVIDERS = {
  football: { base: process.env.FOOTBALL_API_BASE_URL, key: process.env.FOOTBALL_API_KEY, host: process.env.FOOTBALL_API_HOST, header: "x-apisports-key" },
  cricket: { base: process.env.CRICKET_API_BASE_URL, key: process.env.CRICKET_API_KEY, host: process.env.CRICKET_API_HOST, header: "x-apisports-key" }
};
module.exports = async function handler(req, res) {
  res.setHeader("Access-Control-Allow-Origin", process.env.APP_CORS_ORIGIN || "*");
  res.setHeader("Access-Control-Allow-Methods", "GET, OPTIONS");
  if (req.method === "OPTIONS") { res.statusCode = 204; return res.end(); }
  if (req.method !== "GET") return json(res, 405, { error: "Method not allowed" });
  const sport = String(req.query.sport || "").toLowerCase();
  const provider = PROVIDERS[sport];
  if (!provider || !provider.base || !provider.key) return json(res, 503, { error: sport + " provider is not configured" });
  const route = String(req.query.route || "");
  if (!/^\/[a-z0-9/_-]{1,80}$/i.test(route) || route.includes("..")) return json(res, 400, { error: "Invalid provider route" });
  const params = new URLSearchParams();
  for (const [key, value] of Object.entries(req.query || {})) {
    if (["sport", "route", "key"].includes(key)) continue;
    if (!/^[a-z][a-z0-9_]{0,30}$/i.test(key) || typeof value !== "string" || value.length > 100) return json(res, 400, { error: "Invalid query parameter" });
    params.set(key, value);
  }
  try {
    const url = new URL(route.replace(/^\//, ""), provider.base.endsWith("/") ? provider.base : provider.base + "/");
    url.search = params.toString();
    const headers = { [provider.header]: provider.key, Accept: "application/json" };
    if (provider.host) headers["x-rapidapi-host"] = provider.host;
    const upstream = await fetch(url, { headers, signal: AbortSignal.timeout(12000) });
    const body = await upstream.text();
    res.setHeader("Cache-Control", "public, max-age=20, stale-while-revalidate=60");
    res.statusCode = upstream.status;
    res.setHeader("Content-Type", "application/json; charset=utf-8");
    return res.end(body);
  } catch (e) { return json(res, 502, { error: "Sports provider request failed", detail: e.message }); }
};