const { db, json, admin } = require("../lib/db");
const TABLES = new Set(["channels", "sports_events", "epg_programs", "app_settings"]);
const REQUIRED = {
  channels: ["name", "category", "stream_url"],
  sports_events: ["sport", "home_team", "away_team", "start_time"],
  epg_programs: ["channel_id", "title", "start_time", "end_time"],
  app_settings: ["key", "value"]
};
module.exports = async function handler(req, res) {
  res.setHeader("Access-Control-Allow-Origin", process.env.APP_CORS_ORIGIN || "*");
  res.setHeader("Access-Control-Allow-Methods", "POST, PATCH, DELETE, OPTIONS");
  res.setHeader("Access-Control-Allow-Headers", "Authorization, Content-Type");
  if (req.method === "OPTIONS") { res.statusCode = 204; return res.end(); }
  if (!["POST", "PATCH", "DELETE"].includes(req.method)) return json(res, 405, { error: "Method not allowed" });
  if (!admin(req)) return json(res, 401, { error: "Admin authorization required" });
  try {
    const { table, id, data } = req.body || {};
    if (!TABLES.has(table)) return json(res, 400, { error: "Unsupported table" });
    if (req.method === "POST") {
      if (!data || typeof data !== "object" || Array.isArray(data) || REQUIRED[table].some(k => data[k] == null || data[k] === "")) {
        return json(res, 400, { error: "Missing required fields: " + REQUIRED[table].join(", ") });
      }
      if (table === "channels" && !/^https?:\/\//i.test(String(data.stream_url))) return json(res, 400, { error: "Only HTTP(S) stream URLs are accepted" });
      const rows = await db(table, { method: "POST", body: JSON.stringify(data) });
      return json(res, 201, { ok: true, item: rows[0] || null });
    }
    if (typeof id !== "string" || !id.trim()) return json(res, 400, { error: "A record id is required" });
    const filter = "id=eq." + encodeURIComponent(id);
    if (req.method === "DELETE") {
      await db(table + "?" + filter, { method: "DELETE", prefer: "return=minimal" });
      return json(res, 200, { ok: true, deleted: id });
    }
    if (!data || typeof data !== "object" || Array.isArray(data)) return json(res, 400, { error: "A data object is required" });
    if (table === "channels" && data.stream_url && !/^https?:\/\//i.test(String(data.stream_url))) return json(res, 400, { error: "Only HTTP(S) stream URLs are accepted" });
    const rows = await db(table + "?" + filter, { method: "PATCH", body: JSON.stringify(data) });
    return json(res, 200, { ok: true, item: rows[0] || null });
  } catch (e) { return json(res, 503, { error: e.message }); }
};