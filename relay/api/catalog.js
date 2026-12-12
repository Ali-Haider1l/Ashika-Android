const { db, json } = require("../lib/db");
module.exports = async function handler(req, res) {
  res.setHeader("Access-Control-Allow-Origin", process.env.APP_CORS_ORIGIN || "*");
  res.setHeader("Access-Control-Allow-Methods", "GET, OPTIONS");
  res.setHeader("Access-Control-Allow-Headers", "Content-Type");
  if (req.method === "OPTIONS") { res.statusCode = 204; return res.end(); }
  if (req.method !== "GET") return json(res, 405, { error: "Method not allowed" });
  try {
    const [channels, events, epg, settings] = await Promise.all([
      db("channels?select=id,name,category,country,logo_url,stream_url,epg_id,updated_at&is_active=eq.true&order=name.asc"),
      db("sports_events?select=id,sport,competition,home_team,away_team,home_logo,away_logo,start_time,status,home_score,away_score,source_url&is_published=eq.true&order=start_time.asc&limit=200"),\n      db("epg_programs?select=id,channel_id,title,description,start_time,end_time&order=start_time.asc&limit=2000"),
      db("app_settings?select=key,value&is_public=eq.true")
    ]);
    return json(res, 200, { ok: true, channels, events, epg, settings, generated_at: new Date().toISOString() });
  } catch (e) { return json(res, 503, { ok: false, error: e.message }); }
};