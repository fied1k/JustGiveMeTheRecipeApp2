import dns from "node:dns/promises";
import net from "node:net";

function isPrivateIp(ip) {
  if (!ip) return true;
  const clean = ip.replace(/^::ffff:/i, "");
  if (net.isIPv4(clean)) {
    const parts = clean.split(".").map(Number);
    const [a, b] = parts;
    if (a === 0 || a === 10 || a === 127) return true;
    if (a === 169 && b === 254) return true;
    if (a === 172 && b >= 16 && b <= 31) return true;
    if (a === 192 && b === 168) return true;
    if (a === 100 && b >= 64 && b <= 127) return true;
    if (a >= 224) return true;
    return false;
  }
  const lower = clean.toLowerCase();
  if (
    lower === "::" ||
    lower === "::1" ||
    lower.startsWith("fc") ||
    lower.startsWith("fd") ||
    lower.startsWith("fe80") ||
    lower.startsWith("ff")
  ) {
    return true;
  }
  return false;
}

async function assertPublicHttpUrl(rawUrl) {
  let target;
  try {
    target = new URL(rawUrl);
  } catch {
    throw Object.assign(new Error("Please enter a valid http:// or https:// recipe URL."), { statusCode: 400 });
  }
  if (target.protocol !== "http:" && target.protocol !== "https:") {
    throw Object.assign(new Error("Only public http:// and https:// recipe URLs are supported."), { statusCode: 400 });
  }
  const host = target.hostname.toLowerCase().replace(/^\[|\]$/g, "");
  if (
    host === "localhost" ||
    host === "metadata.google.internal" ||
    host.endsWith(".local") ||
    host.endsWith(".internal")
  ) {
    throw Object.assign(new Error("Only public http:// and https:// recipe URLs are supported."), { statusCode: 400 });
  }
  if (net.isIP(host)) {
    if (isPrivateIp(host)) {
      throw Object.assign(new Error("Only public http:// and https:// recipe URLs are supported."), { statusCode: 400 });
    }
    return target;
  }
  try {
    const records = await dns.lookup(host, { all: true });
    if (!records.length || records.some((r) => isPrivateIp(r.address))) {
      throw Object.assign(new Error("Only public http:// and https:// recipe URLs are supported."), { statusCode: 400 });
    }
  } catch (err) {
    if (err?.statusCode) throw err;
    throw Object.assign(new Error("Could not resolve that website host."), { statusCode: 400 });
  }
  return target;
}

function decodeHtmlEntities(str) {
  return String(str || "")
    .replace(/<[^>]+>/g, " ")
    .replace(/&amp;/g, "&")
    .replace(/&lt;/g, "<")
    .replace(/&gt;/g, ">")
    .replace(/&quot;/g, '"')
    .replace(/&#39;|&apos;/g, "'")
    .replace(/&nbsp;/g, " ")
    .replace(/&#(\d+);/g, (_, n) => String.fromCharCode(Number(n)))
    .replace(/\s+/g, " ")
    .trim();
}

function formatIsoDuration(raw) {
  const trimmed = String(raw || "").trim();
  if (!trimmed) return "";
  const m = trimmed.match(/^P(?:(\d+)D)?(?:T(?:(\d+)H)?(?:(\d+)M)?(?:(\d+)S)?)?$/i);
  if (!m) return trimmed;
  const days = Number(m[1] || 0);
  const hours = Number(m[2] || 0);
  const mins = Number(m[3] || 0);
  const secs = Number(m[4] || 0);
  const parts = [];
  if (days) parts.push(`${days} ${days === 1 ? "day" : "days"}`);
  if (hours) parts.push(`${hours} ${hours === 1 ? "hr" : "hrs"}`);
  if (mins) parts.push(`${mins} ${mins === 1 ? "min" : "mins"}`);
  if (secs && !hours && !days) parts.push(`${secs} sec`);
  return parts.join(" ") || trimmed;
}

function walkForRecipe(node) {
  if (!node) return null;
  if (Array.isArray(node)) {
    for (const item of node) {
      const hit = walkForRecipe(item);
      if (hit) return hit;
    }
    return null;
  }
  if (typeof node === "object") {
    const t = node["@type"];
    const isRecipe =
      (typeof t === "string" && t.toLowerCase() === "recipe") ||
      (Array.isArray(t) && t.some((v) => typeof v === "string" && v.toLowerCase() === "recipe"));
    if (isRecipe) return node;
    if (node["@graph"]) return walkForRecipe(node["@graph"]);
  }
  return null;
}

function extractSteps(raw, out) {
  if (!raw) return;
  if (typeof raw === "string") {
    const cleaned = decodeHtmlEntities(raw);
    if (cleaned) out.push(cleaned);
  } else if (Array.isArray(raw)) {
    for (const item of raw) extractSteps(item, out);
  } else if (typeof raw === "object") {
    const name = decodeHtmlEntities(raw.name || "");
    const items = raw.itemListElement;
    if (name && items) {
      out.push(`**${name}**`);
      extractSteps(items, out);
    } else if (raw.text) {
      const cleaned = decodeHtmlEntities(raw.text);
      if (cleaned) out.push(cleaned);
    } else if (items) {
      extractSteps(items, out);
    }
  }
}

export function parseRecipeFromHtml(html, sourceUrl) {
  const titleMatch = html.match(/<title[^>]*>([\s\S]*?)<\/title>/i);
  const fallbackTitle = titleMatch ? decodeHtmlEntities(titleMatch[1]) : "Untitled Recipe";

  const ldRegex = /<script[^>]*type=["']application\/ld\+json["'][^>]*>([\s\S]*?)<\/script>/gi;
  let match;
  let recipeNode = null;
  while ((match = ldRegex.exec(html)) !== null) {
    try {
      const parsed = JSON.parse(match[1].trim());
      recipeNode = walkForRecipe(parsed);
      if (recipeNode) break;
    } catch {
      // ignore malformed JSON-LD blocks
    }
  }

  if (recipeNode) {
    const title = decodeHtmlEntities(recipeNode.name) || fallbackTitle;
    const prep = formatIsoDuration(recipeNode.prepTime);
    const cook = formatIsoDuration(recipeNode.cookTime);
    const total = formatIsoDuration(recipeNode.totalTime);
    const times = [
      prep ? `Prep: ${prep}` : "",
      cook ? `Cook: ${cook}` : "",
      total ? `Total: ${total}` : "",
    ]
      .filter(Boolean)
      .join(" | ");

    let yieldText = "";
    if (Array.isArray(recipeNode.recipeYield)) {
      yieldText = decodeHtmlEntities(recipeNode.recipeYield[0]);
    } else if (recipeNode.recipeYield != null) {
      yieldText = decodeHtmlEntities(recipeNode.recipeYield);
    }

    const ingRaw = recipeNode.recipeIngredient;
    const ingredients = Array.isArray(ingRaw)
      ? ingRaw.map(decodeHtmlEntities).filter(Boolean)
      : typeof ingRaw === "string"
        ? ingRaw.split(/\r?\n/).map(decodeHtmlEntities).filter(Boolean)
        : [];

    const steps = [];
    extractSteps(recipeNode.recipeInstructions, steps);

    const n = recipeNode.nutrition;
    const notesParts = [];
    if (n && typeof n === "object") {
      if (n.calories) notesParts.push(decodeHtmlEntities(n.calories));
      if (n.proteinContent) notesParts.push(`Protein: ${decodeHtmlEntities(n.proteinContent)}`);
      if (n.carbohydrateContent) notesParts.push(`Carbs: ${decodeHtmlEntities(n.carbohydrateContent)}`);
      if (n.fatContent) notesParts.push(`Fat: ${decodeHtmlEntities(n.fatContent)}`);
    }

    return {
      mode: "parsed",
      recipe: {
        title,
        times,
        yieldText,
        ingredientsText: ingredients.join("\n"),
        stepsText: steps.join("\n"),
        notes: notesParts.join(" | "),
        sourceUrl,
      },
    };
  }

  const bodyText = html
    .replace(/<script[\s\S]*?<\/script>/gi, "\n")
    .replace(/<style[\s\S]*?<\/style>/gi, "\n")
    .replace(/<\/(p|div|li|h[1-6]|br|tr)>/gi, "\n")
    .replace(/<[^>]+>/g, " ")
    .split("\n")
    .map((l) => decodeHtmlEntities(l))
    .filter((l) => l.length > 2)
    .slice(0, 120)
    .join("\n");

  return {
    mode: "fallback",
    title: fallbackTitle,
    rawText: bodyText,
    sourceUrl,
  };
}

export async function extractRecipeFromUrl(rawUrl) {
  let currentUrl = await assertPublicHttpUrl(String(rawUrl || "").trim());

  const controller = new AbortController();
  const timeout = setTimeout(() => controller.abort(), 10000);
  try {
    let response;
    for (let redirects = 0; redirects < 5; redirects++) {
      response = await fetch(currentUrl.toString(), {
        signal: controller.signal,
        redirect: "manual",
        headers: {
          "User-Agent": "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 Chrome/126.0 Mobile Safari/537.36",
          Accept: "text/html,application/xhtml+xml",
        },
      });
      if (response.status >= 300 && response.status < 400) {
        const location = response.headers.get("location");
        if (!location) break;
        currentUrl = await assertPublicHttpUrl(new URL(location, currentUrl).toString());
        continue;
      }
      break;
    }

    if (!response || !response.ok) {
      const code = response ? response.status : 502;
      throw Object.assign(
        new Error(`Website returned HTTP ${code}. Try copying and pasting the recipe text instead.`),
        { statusCode: 502 }
      );
    }

    const html = (await response.text()).slice(0, 2_000_000);
    return parseRecipeFromHtml(html, currentUrl.toString());
  } catch (err) {
    if (err?.statusCode) throw err;
    if (err?.name === "AbortError") {
      throw Object.assign(new Error("Timed out fetching recipe page."), { statusCode: 504 });
    }
    throw Object.assign(
      new Error("Could not fetch that recipe URL. Try pasting the recipe text directly."),
      { statusCode: 500 }
    );
  } finally {
    clearTimeout(timeout);
  }
}

export default async function handler(req, res) {
  if (req.method !== "POST") {
    res.status(405).json({ error: "Method not allowed." });
    return;
  }

  try {
    let body = req.body;
    if (typeof body === "string") {
      body = JSON.parse(body || "{}");
    } else if (!body) {
      const chunks = [];
      let total = 0;
      for await (const chunk of req) {
        total += chunk.length;
        if (total > 32768) {
          res.status(413).json({ error: "Request too large." });
          return;
        }
        chunks.push(chunk);
      }
      body = JSON.parse(Buffer.concat(chunks).toString("utf8") || "{}");
    }

    const result = await extractRecipeFromUrl(body?.url);
    res.setHeader("Cache-Control", "no-store");
    res.status(200).json(result);
  } catch (err) {
    const status = err?.statusCode || 500;
    res.setHeader("Cache-Control", "no-store");
    res.status(status).json({ error: err?.message || "Failed to extract recipe." });
  }
}
