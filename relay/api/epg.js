const { db, json } = require("../lib/db");
module.exports = async function handler(req, res) {
  res.setHeader("Access-Control-Allow-Origin", process.env.APP_CORS_ORIGIN || "*");
  res.setHeader("Access-Control-Allow-Methods", "GET, OPTIONS");
  res.setHeader("Access-Control-Allow-Headers", "Content-Type");
  if (req.method === "OPTIONS") { res.statusCode = 204; return res.end(); }
  if (req.method !== "GET") return json(res, 405, { error: "Method not allowed" });
  const channelId = String(req.query.channel_id || "");
  if (!/^[0-9a-f-]{36}$/i.test(channelId)) return json(res, 400, { error: "A valid channel_id UUID is required" });
  const from = req.query.from ? new Date(req.query.from) : new Date(Date.now() - 6 * 60 * 60 * 1000);
  const to = req.query.to ? new Date(req.query.to) : new Date(Date.now() + 24 * 60 * 60 * 1000);
  if (!Number.isFinite(from.getTime()) || !Number.isFinite(to.getTime()) || to <= from || to - from > 7 * 24 * 60 * 60 * 1000) {
    return json(res, 400, { error: "Invalid time range (maximum 7 days)" });
  }
  try {
    const rows = await db("epg_programs?select=id,channel_id,title,description,start_time,end_time&channel_id=eq." + channelId + "&start_time=gte." + encodeURIComponent(from.toISOString()) + "&start_time=lte." + encodeURIComponent(to.toISOString()) + "&order=start_time.asc&limit=1000");
    return json(res, 200, { ok: true, channel_id: channelId, programmes: rows });
  } catch (e) { return json(res, 503, { error: e.message }); }
};
