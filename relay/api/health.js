const { db, json } = require("../lib/db");
module.exports = async function handler(req, res) {
  res.setHeader("Cache-Control", "no-store");
  if (req.method !== "GET") return json(res, 405, { ok: false, error: "Method not allowed" });
  const checks = {
    database_configured: Boolean(process.env.SUPABASE_URL && process.env.SUPABASE_SERVICE_ROLE_KEY),
    admin_configured: Boolean((process.env.ASHIKA_ADMIN_API_KEY || "").length >= 32),
    cricket_provider_configured: Boolean(process.env.CRICKET_API_BASE_URL && process.env.CRICKET_API_KEY),
    football_provider_configured: Boolean(process.env.FOOTBALL_API_BASE_URL && process.env.FOOTBALL_API_KEY)
  };
  try {
    await db("app_settings?select=key&limit=1");
    checks.database = "ok";
  } catch (e) {
    checks.database = "unavailable";
    return json(res, 503, { ok: false, checks, error: "Database health check failed" });
  }
  const configured = checks.database === "ok" && checks.admin_configured;
  return json(res, configured ? 200 : 503, { ok: configured, service: "ashika-tv-api", checks, timestamp: new Date().toISOString() });
};
