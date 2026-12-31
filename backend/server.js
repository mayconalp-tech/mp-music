const express = require("express");
const cors = require("cors");
const helmet = require("helmet");
const { rateLimit } = require("express-rate-limit");

const app = express();
const PORT = process.env.PORT || 10000;
const API_KEY = process.env.YOUTUBE_API_KEY;

app.use(helmet());
app.use(cors({ origin: true }));
app.use(express.json({ limit: "20kb" }));

app.use("/api/", rateLimit({
  windowMs: 15 * 60 * 1000,
  limit: 30,
  standardHeaders: "draft-7",
  legacyHeaders: false,
  message: { error: "Muitas pesquisas em pouco tempo. Aguarde alguns minutos." }
}));

app.get("/", (_req, res) => {
  res.json({ app: "MP Music Search API", status: "online" });
});

app.get("/api/search", async (req, res) => {
  const query = String(req.query.q || "").trim().slice(0, 100);

  if (!query) {
    return res.status(400).json({ error: "Digite o nome de uma música ou artista." });
  }

  if (!API_KEY) {
    return res.status(503).json({ error: "A pesquisa ainda não foi configurada no servidor." });
  }

  try {
    const params = new URLSearchParams({
      key: API_KEY,
      part: "snippet",
      q: query,
      type: "video",
      maxResults: "25",
      order: "date",
      regionCode: "BR",
      relevanceLanguage: "pt",
      safeSearch: "strict"
    });

    const response = await fetch(
      "https://youtube.googleapis.com/youtube/v3/search?" + params.toString()
    );
    const data = await response.json();

    if (!response.ok) {
      console.error("YouTube API error:", data.error?.code, data.error?.message);
      return res.status(502).json({
        error: "O YouTube não conseguiu concluir a pesquisa. Tente novamente mais tarde."
      });
    }

    const items = (data.items || [])
      .filter(item => item.id && item.id.videoId && item.snippet)
      .map(item => ({
        videoId: item.id.videoId,
        title: item.snippet.title || "",
        description: item.snippet.description || "",
        channelTitle: item.snippet.channelTitle || "",
        channelId: item.snippet.channelId || "",
        publishedAt: item.snippet.publishedAt || "",
        thumbnail:
          item.snippet.thumbnails?.medium?.url ||
          item.snippet.thumbnails?.default?.url ||
          ""
      }));

    res.set("Cache-Control", "public, max-age=60");
    return res.json({ items, count: items.length });
  } catch (error) {
    console.error("Search request failed:", error.message);
    return res.status(500).json({ error: "Não foi possível pesquisar agora. Tente novamente." });
  }
});

app.listen(PORT, "0.0.0.0", () => {
  console.log("MP Music Search API listening on port " + PORT);
});