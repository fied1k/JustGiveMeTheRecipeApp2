import http from "node:http";
import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";
import { extractRecipeFromUrl } from "./api/extract.js";

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const PORT = Number(process.env.DEFAULT_APP_PORT || 3000);
const HOST = "0.0.0.0";

const PUBLIC_DIR = path.join(__dirname, "public");
const FONT_DIR = path.join(PUBLIC_DIR, "fonts");
const APK_PATH = path.join(__dirname, "app/build/outputs/apk/debug/app-debug.apk");

const ALLOWED_FONTS = new Set([
  "andika.ttf",
  "atkinson_hyperlegible.ttf",
  "lexend.ttf",
  "lora.ttf",
  "open_sans.ttf",
  "plus_jakarta_sans.ttf",
  "roboto_slab.ttf",
]);

function sendJson(res, status, data) {
  const body = JSON.stringify(data);
  res.writeHead(status, {
    "Content-Type": "application/json; charset=utf-8",
    "Content-Length": Buffer.byteLength(body),
    "Cache-Control": "no-store",
  });
  res.end(body);
}

const server = http.createServer(async (req, res) => {
  const urlObj = new URL(req.url || "/", `http://${req.headers.host || "localhost"}`);
  const pathname = urlObj.pathname;

  if ((req.method === "GET" || req.method === "HEAD") && (pathname === "/" || pathname === "/index.html")) {
    const indexPath = path.join(PUBLIC_DIR, "index.html");
    fs.readFile(indexPath, (err, buf) => {
      if (err) {
        res.writeHead(500, { "Content-Type": "text/plain; charset=utf-8" });
        res.end("Missing public/index.html");
        return;
      }
      res.writeHead(200, {
        "Content-Type": "text/html; charset=utf-8",
        "Content-Length": buf.length,
        "Cache-Control": "no-cache",
      });
      res.end(req.method === "HEAD" ? undefined : buf);
    });
    return;
  }

  if (req.method === "GET" && pathname === "/health") {
    sendJson(res, 200, { status: "ok" });
    return;
  }

  if ((req.method === "GET" || req.method === "HEAD") && pathname.startsWith("/fonts/")) {
    const fontName = path.basename(pathname);
    if (!ALLOWED_FONTS.has(fontName)) {
      res.writeHead(404);
      res.end("Not found");
      return;
    }
    const filePath = path.join(FONT_DIR, fontName);
    fs.readFile(filePath, (err, buf) => {
      if (err) {
        res.writeHead(404);
        res.end("Font not found");
        return;
      }
      res.writeHead(200, {
        "Content-Type": "font/ttf",
        "Content-Length": buf.length,
        "Cache-Control": "public, max-age=86400",
      });
      res.end(req.method === "HEAD" ? undefined : buf);
    });
    return;
  }

  if ((req.method === "GET" || req.method === "HEAD") && pathname === "/app-debug.apk") {
    const publicApkPath = path.join(PUBLIC_DIR, "app-debug.apk");
    const resolvedApk = fs.existsSync(APK_PATH) ? APK_PATH : publicApkPath;
    fs.stat(resolvedApk, (err, stats) => {
      if (err || !stats.isFile()) {
        res.writeHead(404, { "Content-Type": "text/plain; charset=utf-8" });
        res.end("Debug APK not built yet.");
        return;
      }
      res.writeHead(200, {
        "Content-Type": "application/vnd.android.package-archive",
        "Content-Disposition": 'attachment; filename="JustGiveMeTheRecipe-debug.apk"',
        "Content-Length": stats.size,
      });
      if (req.method === "HEAD") {
        res.end();
      } else {
        fs.createReadStream(resolvedApk).pipe(res);
      }
    });
    return;
  }

  if (req.method === "POST" && pathname === "/api/extract") {
    try {
      const chunks = [];
      let total = 0;
      for await (const chunk of req) {
        total += chunk.length;
        if (total > 32768) {
          sendJson(res, 413, { error: "Request too large." });
          return;
        }
        chunks.push(chunk);
      }
      const parsedBody = JSON.parse(Buffer.concat(chunks).toString("utf8") || "{}");
      const result = await extractRecipeFromUrl(parsedBody?.url);
      sendJson(res, 200, result);
    } catch (err) {
      sendJson(res, err?.statusCode || 500, { error: err?.message || "Failed to extract recipe." });
    }
    return;
  }

  res.writeHead(404, { "Content-Type": "text/plain; charset=utf-8" });
  res.end("Not found");
});

process.on("SIGHUP", () => {});

server.listen(PORT, HOST, () => {
  console.log(`JustGiveMeTheRecipe preview server listening on http://${HOST}:${PORT}`);
});
