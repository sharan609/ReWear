const http = require("node:http");
const fs = require("node:fs");
const path = require("node:path");
const crypto = require("node:crypto");

const PORT = Number(process.env.PORT) || 3000;
const HOST = process.env.HOST || "0.0.0.0";
const DATA_DIR = __dirname;
const DB_PATH = process.env.REWEAR_DB_PATH || path.join(DATA_DIR, "db.json");
const UPLOADS_DIR = process.env.REWEAR_UPLOADS_DIR || path.join(DATA_DIR, "uploads");
const DRAWABLES_DIR = path.resolve(DATA_DIR, "..", "app", "src", "main", "res", "drawable");
const TOKEN_SECRET = process.env.REWEAR_TOKEN_SECRET || "rewear-dev-secret-change-in-prod";
const MAX_BODY_BYTES = 12 * 1024 * 1024; // 12 MB for base64 image uploads

if (!fs.existsSync(UPLOADS_DIR)) {
  fs.mkdirSync(UPLOADS_DIR, { recursive: true });
}

function hashPassword(password, salt = crypto.randomBytes(16).toString("hex")) {
  const derived = crypto.scryptSync(password, salt, 64).toString("hex");
  return `${salt}:${derived}`;
}

function verifyPassword(password, stored) {
  const [salt, hash] = String(stored || "").split(":");
  if (!salt || !hash) return false;
  const derived = crypto.scryptSync(password, salt, 64);
  const expected = Buffer.from(hash, "hex");
  if (derived.length !== expected.length) return false;
  return crypto.timingSafeEqual(derived, expected);
}

function createToken(user) {
  const payload = Buffer.from(
    JSON.stringify({
      sub: user.id,
      email: user.email,
      iat: Date.now(),
      exp: Date.now() + 30 * 24 * 60 * 60 * 1000
    })
  ).toString("base64url");
  const sig = crypto.createHmac("sha256", TOKEN_SECRET).update(payload).digest("base64url");
  return `${payload}.${sig}`;
}

function verifyToken(token) {
  if (!token) return null;
  const parts = token.split(".");
  if (parts.length !== 2) return null;
  const [payload, sig] = parts;
  const expectedSig = crypto.createHmac("sha256", TOKEN_SECRET).update(payload).digest("base64url");
  const a = Buffer.from(sig);
  const b = Buffer.from(expectedSig);
  if (a.length !== b.length || !crypto.timingSafeEqual(a, b)) return null;
  try {
    const parsed = JSON.parse(Buffer.from(payload, "base64url").toString("utf8"));
    if (!parsed.sub || (parsed.exp && Date.now() > parsed.exp)) return null;
    return parsed;
  } catch {
    return null;
  }
}

function createSeedDb() {
  const demoUserId = "user_demo_rewear";
  return {
    users: [
      {
        id: demoUserId,
        fullName: "ReWear Demo Seller",
        email: "demo@rewear.app",
        passwordHash: hashPassword("demo123"),
        createdAt: new Date().toISOString()
      }
    ],
    products: [
      {
        id: "prod_1",
        name: "Vintage Denim Jacket",
        price: 899,
        condition: "Like New",
        type: "Pre-owned",
        category: "Women",
        description: "Classic medium-wash vintage denim jacket in great condition, worn only twice.",
        imageUrl: "/uploads/denim_jacket.jpeg",
        sellerId: demoUserId,
        sellerName: "ReWear Demo Seller",
        status: "available",
        createdAt: "2026-11-20T10:00:00.000Z"
      },
      {
        id: "prod_2",
        name: "Classic White Shirt",
        price: 499,
        condition: "Good",
        type: "Pre-owned",
        category: "Men",
        description: "Breathable 100% cotton button-down shirt, freshly laundered and ready to re-wear.",
        imageUrl: "/uploads/white_shirt.jpeg",
        sellerId: demoUserId,
        sellerName: "ReWear Demo Seller",
        status: "available",
        createdAt: "2026-11-21T10:00:00.000Z"
      },
      {
        id: "prod_3",
        name: "Classic Sneakers",
        price: 1299,
        condition: "Like New",
        type: "Pre-owned",
        category: "Shoes",
        description: "Clean everyday low-top sneakers with minimal sole wear.",
        imageUrl: "/uploads/sneakers.jpeg",
        sellerId: demoUserId,
        sellerName: "ReWear Demo Seller",
        status: "available",
        createdAt: "2026-11-22T10:00:00.000Z"
      },
      {
        id: "prod_4",
        name: "Black Summer Dress",
        price: 699,
        condition: "Good",
        type: "Pre-owned",
        category: "Women",
        description: "Lightweight black summer dress suitable for casual outings and evening wear.",
        imageUrl: "/uploads/black_dress.jpeg",
        sellerId: demoUserId,
        sellerName: "ReWear Demo Seller",
        status: "available",
        createdAt: "2026-11-23T10:00:00.000Z"
      },
      {
        id: "prod_5",
        name: "Oversized Hoodie",
        price: 799,
        condition: "Like New",
        type: "Upcycled",
        category: "Men",
        description: "Soft fleece upcycled oversized hoodie with custom reinforced stitching.",
        imageUrl: "/uploads/hoodie.jpeg",
        sellerId: demoUserId,
        sellerName: "ReWear Demo Seller",
        status: "available",
        createdAt: "2026-11-24T10:00:00.000Z"
      },
      {
        id: "prod_6",
        name: "Kids Corduroy Dungarees",
        price: 549,
        condition: "Like New",
        type: "Pre-owned",
        category: "Kids",
        description: "Soft ochre corduroy dungarees with adjustable brass buckles (ages 4–6).",
        imageUrl: "/uploads/kids_dungarees.jpg",
        sellerId: demoUserId,
        sellerName: "ReWear Demo Seller",
        status: "available",
        createdAt: "2026-11-25T10:00:00.000Z"
      },
      {
        id: "prod_7",
        name: "Upcycled Canvas Tote",
        price: 349,
        condition: "Like New",
        type: "Upcycled",
        category: "Accessories",
        description: "Handmade heavyweight natural cotton canvas tote stitched from surplus fabric.",
        imageUrl: "/uploads/canvas_tote.jpg",
        sellerId: demoUserId,
        sellerName: "ReWear Demo Seller",
        status: "available",
        createdAt: "2026-11-26T10:00:00.000Z"
      },
      {
        id: "prod_8",
        name: "Vintage Belt & Sunglasses",
        price: 649,
        condition: "Good",
        type: "Pre-owned",
        category: "Accessories",
        description: "Distressed brown leather belt paired with retro tortoiseshell sunglasses.",
        imageUrl: "/uploads/vintage_sunglasses.jpg",
        sellerId: demoUserId,
        sellerName: "ReWear Demo Seller",
        status: "available",
        createdAt: "2026-11-27T10:00:00.000Z"
      },
      {
        id: "prod_9",
        name: "Olive Corduroy Overshirt",
        price: 949,
        condition: "Like New",
        type: "Upcycled",
        category: "Men",
        description: "Structured olive green corduroy overshirt with dual chest pockets.",
        imageUrl: "/uploads/olive_overshirt.jpg",
        sellerId: demoUserId,
        sellerName: "ReWear Demo Seller",
        status: "available",
        createdAt: "2026-11-28T10:00:00.000Z"
      },
      {
        id: "prod_10",
        name: "Tan Suede Chelsea Boots",
        price: 1499,
        condition: "Good",
        type: "Pre-owned",
        category: "Shoes",
        description: "Classic tan suede ankle boots with sturdy stacked soles and minimal creasing.",
        imageUrl: "/uploads/suede_boots.jpg",
        sellerId: demoUserId,
        sellerName: "ReWear Demo Seller",
        status: "available",
        createdAt: "2026-11-29T10:00:00.000Z"
      }
    ],
    wishlists: {},
    carts: {},
    addresses: {},
    orders: []
  };
}

function loadDb() {
  if (!fs.existsSync(DB_PATH)) {
    const seed = createSeedDb();
    saveDb(seed);
    return seed;
  }
  const raw = fs.readFileSync(DB_PATH, "utf8");
  const parsed = JSON.parse(raw);
  return {
    users: parsed.users || [],
    products: parsed.products || [],
    wishlists: parsed.wishlists || {},
    carts: parsed.carts || {},
    addresses: parsed.addresses || {},
    orders: parsed.orders || []
  };
}

function saveDb(db) {
  const tmpPath = `${DB_PATH}.tmp`;
  fs.writeFileSync(tmpPath, JSON.stringify(db, null, 2), "utf8");
  fs.renameSync(tmpPath, DB_PATH);
}

let db = loadDb();

function sanitizeUser(user) {
  return {
    id: user.id,
    fullName: user.fullName,
    email: user.email,
    createdAt: user.createdAt
  };
}

function toAbsoluteImageUrl(req, imageUrl) {
  if (!imageUrl) return "";
  if (imageUrl.startsWith("http://") || imageUrl.startsWith("https://")) {
    return imageUrl;
  }
  const host = req.headers.host || `localhost:${PORT}`;
  const proto = req.headers["x-forwarded-proto"] || "http";
  return `${proto}://${host}${imageUrl.startsWith("/") ? "" : "/"}${imageUrl}`;
}

function serializeProduct(req, product) {
  return {
    ...product,
    imageUrl: toAbsoluteImageUrl(req, product.imageUrl)
  };
}

function sendJson(res, statusCode, data) {
  const body = JSON.stringify(data);
  res.writeHead(statusCode, {
    "Content-Type": "application/json; charset=utf-8",
    "Access-Control-Allow-Origin": "*",
    "Access-Control-Allow-Methods": "GET, POST, PUT, DELETE, OPTIONS",
    "Access-Control-Allow-Headers": "Content-Type, Authorization"
  });
  res.end(body);
}

function parseJsonBody(req) {
  return new Promise((resolve, reject) => {
    let size = 0;
    const chunks = [];
    req.on("data", (chunk) => {
      size += chunk.length;
      if (size > MAX_BODY_BYTES) {
        reject(Object.assign(new Error("Payload too large"), { statusCode: 413 }));
        req.destroy();
        return;
      }
      chunks.push(chunk);
    });
    req.on("end", () => {
      if (chunks.length === 0) return resolve({});
      try {
        resolve(JSON.parse(Buffer.concat(chunks).toString("utf8")));
      } catch {
        reject(Object.assign(new Error("Invalid JSON body"), { statusCode: 400 }));
      }
    });
    req.on("error", reject);
  });
}

function getAuthenticatedUser(req) {
  const header = req.headers.authorization || "";
  const match = header.match(/^Bearer\s+(.+)$/i);
  if (!match) return null;
  const payload = verifyToken(match[1].trim());
  if (!payload) return null;
  return db.users.find((u) => u.id === payload.sub) || null;
}

function serveImage(res, filename) {
  const safeName = path.basename(filename);
  const uploadCandidate = path.join(UPLOADS_DIR, safeName);
  const drawableCandidate = path.join(DRAWABLES_DIR, safeName);
  const target = fs.existsSync(uploadCandidate)
    ? uploadCandidate
    : fs.existsSync(drawableCandidate)
      ? drawableCandidate
      : null;

  if (!target) {
    return sendJson(res, 404, { error: "Image not found" });
  }

  const ext = path.extname(target).toLowerCase();
  const mimeTypes = {
    ".jpg": "image/jpeg",
    ".jpeg": "image/jpeg",
    ".png": "image/png",
    ".webp": "image/webp"
  };

  res.writeHead(200, {
    "Content-Type": mimeTypes[ext] || "application/octet-stream",
    "Cache-Control": "public, max-age=86400"
  });
  fs.createReadStream(target).pipe(res);
}

function getCartProducts(userId) {
  const ids = db.carts[userId] || [];
  return ids
    .map((id) => db.products.find((p) => p.id === id))
    .filter((p) => p && p.status === "available");
}

function getWishlistIds(userId) {
  return (db.wishlists[userId] || []).filter((id) => db.products.some((p) => p.id === id));
}

const VISION_PRICE_RULES = [
  { keywords: ["sneaker", "boot", "shoe", "footwear", "heel", "sandal", "loafer"], base: 1150, category: "Shoes", item: "Footwear" },
  { keywords: ["jacket", "coat", "blazer", "outerwear", "denim", "overshirt", "trench"], base: 880, category: "Women", item: "Jacket / Outerwear" },
  { keywords: ["hoodie", "sweatshirt", "sweater", "cardigan", "fleece", "pullover"], base: 760, category: "Men", item: "Hoodie / Knitwear" },
  { keywords: ["dress", "gown", "skirt", "saree", "kurti"], base: 690, category: "Women", item: "Dress / Skirt" },
  { keywords: ["jeans", "pants", "trouser", "chinos", "shorts", "dungaree"], base: 640, category: "Men", item: "Bottoms / Denim" },
  { keywords: ["sunglasses", "eyewear", "glasses", "watch", "belt", "jewelry", "cap", "hat", "scarf"], base: 560, category: "Accessories", item: "Fashion Accessory" },
  { keywords: ["tote", "handbag", "backpack", "bag", "purse", "luggage"], base: 440, category: "Accessories", item: "Bag / Tote" },
  { keywords: ["baby", "toddler", "kid", "child", "romper"], base: 520, category: "Kids", item: "Kids Wear" },
  { keywords: ["shirt", "t-shirt", "tee", "polo", "top", "blouse"], base: 490, category: "Men", item: "Shirt / Top" },
  { keywords: ["clothing", "apparel", "textile", "fashion", "fabric", "garment"], base: 550, category: "Women", item: "Apparel" }
];

async function estimatePriceWithGemini({ imageBase64, condition, type, title }) {
  const apiKey = process.env.GEMINI_API_KEY;
  if (!apiKey || !imageBase64) return null;

  try {
    const cleaned = String(imageBase64).replace(/^data:image\/\w+;base64,/, "");
    const prompt =
      `You are a sustainable thrift fashion pricing assistant in India (currency INR). ` +
      `Analyze this garment/accessory photo. Condition: "${condition}", Type: "${type}", Hint title: "${title || ""}". ` +
      `Return ONLY valid JSON with keys: ` +
      `{"suggestedPrice": number, "minPrice": number, "maxPrice": number, "detectedCategory": "Women"|"Men"|"Kids"|"Shoes"|"Accessories", "detectedItem": string, "labels": string[], "reason": string}.`;

    const res = await fetch(
      `https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=${encodeURIComponent(apiKey)}`,
      {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          contents: [
            {
              parts: [
                { text: prompt },
                { inlineData: { mimeType: "image/jpeg", data: cleaned } }
              ]
            }
          ],
          generationConfig: { responseMimeType: "application/json" }
        })
      }
    );
    if (!res.ok) return null;
    const payload = await res.json();
    const rawText = payload?.candidates?.[0]?.content?.parts?.[0]?.text;
    if (!rawText) return null;
    const parsed = JSON.parse(rawText);
    if (!Number.isFinite(Number(parsed.suggestedPrice))) return null;
    return {
      suggestedPrice: Math.round(Number(parsed.suggestedPrice)),
      minPrice: Math.round(Number(parsed.minPrice || parsed.suggestedPrice * 0.85)),
      maxPrice: Math.round(Number(parsed.maxPrice || parsed.suggestedPrice * 1.15)),
      detectedCategory: parsed.detectedCategory || "Women",
      detectedItem: parsed.detectedItem || "Fashion Item",
      labels: Array.isArray(parsed.labels) ? parsed.labels.slice(0, 5) : [],
      reason: parsed.reason || "Estimated via Gemini Vision analysis.",
      source: "gemini-vision"
    };
  } catch {
    return null;
  }
}

async function estimatePriceFromVision({ visionLabels = [], condition = "Good", type = "Pre-owned", title = "", imageBase64 = null }) {
  const geminiResult = await estimatePriceWithGemini({ imageBase64, condition, type, title });
  if (geminiResult) return geminiResult;

  const normalizedLabels = (Array.isArray(visionLabels) ? visionLabels : [])
    .map((entry) => {
      if (typeof entry === "string") return { text: entry.trim(), confidence: 0.8 };
      return { text: String(entry?.text || "").trim(), confidence: Number(entry?.confidence || 0.75) };
    })
    .filter((entry) => entry.text.length > 0);

  const searchTokens = [
    ...normalizedLabels.map((l) => l.text.toLowerCase()),
    ...String(title || "").toLowerCase().split(/\s+/).filter(Boolean)
  ];

  let matchedRule = VISION_PRICE_RULES[VISION_PRICE_RULES.length - 1];
  let bestScore = -1;

  for (const rule of VISION_PRICE_RULES) {
    let score = 0;
    for (const kw of rule.keywords) {
      for (const lbl of normalizedLabels) {
        if (lbl.text.toLowerCase().includes(kw)) {
          score = Math.max(score, lbl.confidence + (rule === VISION_PRICE_RULES[VISION_PRICE_RULES.length - 1] ? 0 : 0.3));
        }
      }
      if (String(title || "").toLowerCase().includes(kw)) {
        score = Math.max(score, 0.9);
      }
    }
    if (score > bestScore && score > 0) {
      bestScore = score;
      matchedRule = rule;
    }
  }

  const comparables = db.products.filter((p) => {
    if (p.category.toLowerCase() === matchedRule.category.toLowerCase()) return true;
    const pText = `${p.name} ${p.description || ""}`.toLowerCase();
    return searchTokens.some((tok) => tok.length > 3 && pText.includes(tok));
  });

  const avgComparable =
    comparables.length > 0
      ? comparables.reduce((acc, p) => acc + Number(p.price || 0), 0) / comparables.length
      : matchedRule.base;

  const blendedBase = matchedRule.base * 0.65 + avgComparable * 0.35;
  const conditionFactor = condition === "Like New" ? 1.15 : condition === "Fair" ? 0.78 : 1.0;
  const typeFactor = type === "Upcycled" ? 1.18 : 1.0;

  const rawSuggested = blendedBase * conditionFactor * typeFactor;
  const suggestedPrice = Math.max(149, Math.round(rawSuggested / 50) * 50 - 1);
  const minPrice = Math.max(99, Math.round((suggestedPrice * 0.85) / 10) * 10);
  const maxPrice = Math.round((suggestedPrice * 1.15) / 10) * 10;

  const topTags = normalizedLabels.slice(0, 4).map((l) => l.text);
  const tagSummary = topTags.length > 0 ? topTags.join(", ") : matchedRule.item;
  const comparableNote =
    comparables.length > 0
      ? `${comparables.length} similar ReWear listing${comparables.length > 1 ? "s" : ""}`
      : "category baseline";

  return {
    suggestedPrice,
    minPrice,
    maxPrice,
    detectedCategory: matchedRule.category,
    detectedItem: matchedRule.item,
    labels: topTags.length > 0 ? topTags : [matchedRule.item],
    reason: `Detected ${tagSummary} • Adjusted for ${condition} ${type.toLowerCase()} & ${comparableNote}.`,
    source: "mlkit-vision-engine"
  };
}

function createServer() {
  return http.createServer(async (req, res) => {
    if (req.method === "OPTIONS") {
      res.writeHead(204, {
        "Access-Control-Allow-Origin": "*",
        "Access-Control-Allow-Methods": "GET, POST, PUT, DELETE, OPTIONS",
        "Access-Control-Allow-Headers": "Content-Type, Authorization"
      });
      res.end();
      return;
    }

    const url = new URL(req.url || "/", `http://${req.headers.host || "localhost"}`);
    const pathname = url.pathname;

    try {
      // Static image serving
      if (req.method === "GET" && pathname.startsWith("/uploads/")) {
        return serveImage(res, pathname.slice("/uploads/".length));
      }

      // Health check
      if (req.method === "GET" && pathname === "/api/health") {
        return sendJson(res, 200, { ok: true, service: "rewear-backend" });
      }

      // ---------------- CV PRICE ESTIMATION ----------------
      if (req.method === "POST" && pathname === "/api/pricing/estimate") {
        const body = await parseJsonBody(req);
        const estimate = await estimatePriceFromVision({
          visionLabels: body.visionLabels,
          condition: String(body.condition || "Good").trim(),
          type: String(body.type || "Pre-owned").trim(),
          title: String(body.title || "").trim(),
          imageBase64: body.imageBase64 || null
        });
        return sendJson(res, 200, estimate);
      }

      // ---------------- AUTH ----------------
      if (req.method === "POST" && pathname === "/api/auth/signup") {
        const body = await parseJsonBody(req);
        const fullName = String(body.fullName || "").trim();
        const email = String(body.email || "").trim().toLowerCase();
        const password = String(body.password || "");

        if (!fullName) return sendJson(res, 400, { error: "Full name is required." });
        if (!email || !email.includes("@")) return sendJson(res, 400, { error: "Valid email is required." });
        if (password.length < 6) return sendJson(res, 400, { error: "Password must be at least 6 characters." });

        if (db.users.some((u) => u.email === email)) {
          return sendJson(res, 409, { error: "An account with this email already exists." });
        }

        const user = {
          id: `user_${crypto.randomUUID()}`,
          fullName,
          email,
          passwordHash: hashPassword(password),
          createdAt: new Date().toISOString()
        };
        db.users.push(user);
        saveDb(db);

        return sendJson(res, 201, {
          token: createToken(user),
          user: sanitizeUser(user)
        });
      }

      if (req.method === "POST" && pathname === "/api/auth/login") {
        const body = await parseJsonBody(req);
        const email = String(body.email || "").trim().toLowerCase();
        const password = String(body.password || "");

        if (!email || !password) {
          return sendJson(res, 400, { error: "Email and password are required." });
        }

        const user = db.users.find((u) => u.email === email);
        if (!user || !verifyPassword(password, user.passwordHash)) {
          return sendJson(res, 401, { error: "Invalid email or password." });
        }

        return sendJson(res, 200, {
          token: createToken(user),
          user: sanitizeUser(user)
        });
      }

      if (req.method === "POST" && pathname === "/api/auth/forgot-password") {
        const body = await parseJsonBody(req);
        const email = String(body.email || "").trim().toLowerCase();
        if (!email || !email.includes("@")) {
          return sendJson(res, 400, { error: "Please enter a valid email address." });
        }
        return sendJson(res, 200, {
          message: "If an account exists for that email, password reset instructions have been queued."
        });
      }

      if (req.method === "GET" && pathname === "/api/auth/me") {
        const user = getAuthenticatedUser(req);
        if (!user) return sendJson(res, 401, { error: "Unauthorized" });
        return sendJson(res, 200, { user: sanitizeUser(user) });
      }

      // ---------------- PRODUCTS ----------------
      if (req.method === "GET" && pathname === "/api/products") {
        const search = (url.searchParams.get("search") || "").trim().toLowerCase();
        const category = (url.searchParams.get("category") || "All").trim();
        const includeSold = url.searchParams.get("includeSold") === "true";

        const filtered = db.products
          .filter((p) => {
            if (!includeSold && p.status !== "available") return false;
            if (category && category !== "All" && p.category.toLowerCase() !== category.toLowerCase()) {
              return false;
            }
            if (search) {
              const haystack = `${p.name} ${p.description || ""} ${p.category} ${p.type}`.toLowerCase();
              if (!haystack.includes(search)) return false;
            }
            return true;
          })
          .sort((a, b) => String(b.createdAt).localeCompare(String(a.createdAt)))
          .map((p) => serializeProduct(req, p));

        return sendJson(res, 200, { products: filtered });
      }

      if (req.method === "GET" && pathname.startsWith("/api/products/")) {
        const id = decodeURIComponent(pathname.slice("/api/products/".length));
        const product = db.products.find((p) => p.id === id);
        if (!product) return sendJson(res, 404, { error: "Product not found." });
        return sendJson(res, 200, { product: serializeProduct(req, product) });
      }

      if (req.method === "POST" && pathname === "/api/products") {
        const user = getAuthenticatedUser(req);
        if (!user) return sendJson(res, 401, { error: "Please log in to list an item." });

        const body = await parseJsonBody(req);
        const name = String(body.name || "").trim();
        const price = Number(body.price);
        const condition = String(body.condition || "Good").trim();
        const type = String(body.type || "Pre-owned").trim();
        const category = String(body.category || "Women").trim();
        const description = String(body.description || "").trim();

        if (!name) return sendJson(res, 400, { error: "Product name is required." });
        if (!Number.isFinite(price) || price <= 0) {
          return sendJson(res, 400, { error: "Please enter a valid price greater than 0." });
        }

        const productId = `prod_${crypto.randomUUID().slice(0, 8)}`;
        let imageUrl = "/uploads/white_shirt.jpeg";

        if (body.imageBase64) {
          const cleaned = String(body.imageBase64).replace(/^data:image\/\w+;base64,/, "");
          const rawExt = String(body.imageExt || "jpg").toLowerCase().replace(/[^a-z0-9]/g, "");
          const ext = ["jpg", "jpeg", "png", "webp"].includes(rawExt) ? rawExt : "jpg";
          const fileName = `${productId}.${ext}`;
          fs.writeFileSync(path.join(UPLOADS_DIR, fileName), Buffer.from(cleaned, "base64"));
          imageUrl = `/uploads/${fileName}`;
        }

        const newProduct = {
          id: productId,
          name,
          price: Math.round(price * 100) / 100,
          condition,
          type,
          category,
          description: description || `${condition} ${type.toLowerCase()} item listed on ReWear.`,
          imageUrl,
          sellerId: user.id,
          sellerName: user.fullName,
          status: "available",
          createdAt: new Date().toISOString()
        };

        db.products.unshift(newProduct);
        saveDb(db);

        return sendJson(res, 201, { product: serializeProduct(req, newProduct) });
      }

      if (req.method === "DELETE" && pathname.startsWith("/api/products/")) {
        const user = getAuthenticatedUser(req);
        if (!user) return sendJson(res, 401, { error: "Unauthorized" });

        const id = decodeURIComponent(pathname.slice("/api/products/".length));
        const idx = db.products.findIndex((p) => p.id === id);
        if (idx === -1) return sendJson(res, 404, { error: "Product not found." });
        if (db.products[idx].sellerId !== user.id) {
          return sendJson(res, 403, { error: "You can only delete your own listings." });
        }

        db.products.splice(idx, 1);
        for (const uid of Object.keys(db.carts)) {
          db.carts[uid] = (db.carts[uid] || []).filter((pid) => pid !== id);
        }
        for (const uid of Object.keys(db.wishlists)) {
          db.wishlists[uid] = (db.wishlists[uid] || []).filter((pid) => pid !== id);
        }
        saveDb(db);
        return sendJson(res, 200, { deleted: true });
      }

      if (req.method === "GET" && pathname === "/api/listings") {
        const user = getAuthenticatedUser(req);
        if (!user) return sendJson(res, 401, { error: "Unauthorized" });

        const listings = db.products
          .filter((p) => p.sellerId === user.id)
          .sort((a, b) => String(b.createdAt).localeCompare(String(a.createdAt)))
          .map((p) => serializeProduct(req, p));
        return sendJson(res, 200, { products: listings });
      }

      // ---------------- WISHLIST ----------------
      if (pathname === "/api/wishlist" && req.method === "GET") {
        const user = getAuthenticatedUser(req);
        if (!user) return sendJson(res, 401, { error: "Unauthorized" });

        const productIds = getWishlistIds(user.id);
        const products = productIds
          .map((id) => db.products.find((p) => p.id === id))
          .filter(Boolean)
          .map((p) => serializeProduct(req, p));
        return sendJson(res, 200, { productIds, products });
      }

      if (pathname.startsWith("/api/wishlist/")) {
        const user = getAuthenticatedUser(req);
        if (!user) return sendJson(res, 401, { error: "Unauthorized" });
        const productId = decodeURIComponent(pathname.slice("/api/wishlist/".length));

        if (req.method === "POST") {
          const exists = db.products.some((p) => p.id === productId);
          if (!exists) return sendJson(res, 404, { error: "Product not found." });
          const current = new Set(db.wishlists[user.id] || []);
          current.add(productId);
          db.wishlists[user.id] = Array.from(current);
          saveDb(db);
          return sendJson(res, 200, { productIds: db.wishlists[user.id] });
        }

        if (req.method === "DELETE") {
          db.wishlists[user.id] = (db.wishlists[user.id] || []).filter((id) => id !== productId);
          saveDb(db);
          return sendJson(res, 200, { productIds: db.wishlists[user.id] });
        }
      }

      // ---------------- CART ----------------
      if (pathname === "/api/cart" && req.method === "GET") {
        const user = getAuthenticatedUser(req);
        if (!user) return sendJson(res, 401, { error: "Unauthorized" });
        const items = getCartProducts(user.id).map((p) => serializeProduct(req, p));
        return sendJson(res, 200, { items });
      }

      if (pathname.startsWith("/api/cart/")) {
        const user = getAuthenticatedUser(req);
        if (!user) return sendJson(res, 401, { error: "Unauthorized" });
        const productId = decodeURIComponent(pathname.slice("/api/cart/".length));

        if (req.method === "POST") {
          const product = db.products.find((p) => p.id === productId);
          if (!product) return sendJson(res, 404, { error: "Product not found." });
          if (product.status !== "available") {
            return sendJson(res, 409, { error: "This item has already been sold." });
          }
          const current = db.carts[user.id] || [];
          if (!current.includes(productId)) {
            db.carts[user.id] = [...current, productId];
            saveDb(db);
          }
          const items = getCartProducts(user.id).map((p) => serializeProduct(req, p));
          return sendJson(res, 200, { items });
        }

        if (req.method === "DELETE") {
          db.carts[user.id] = (db.carts[user.id] || []).filter((id) => id !== productId);
          saveDb(db);
          const items = getCartProducts(user.id).map((p) => serializeProduct(req, p));
          return sendJson(res, 200, { items });
        }
      }

      // ---------------- ADDRESSES ----------------
      if (pathname === "/api/addresses" && req.method === "GET") {
        const user = getAuthenticatedUser(req);
        if (!user) return sendJson(res, 401, { error: "Unauthorized" });
        return sendJson(res, 200, { addresses: db.addresses[user.id] || [] });
      }

      if (pathname === "/api/addresses" && req.method === "POST") {
        const user = getAuthenticatedUser(req);
        if (!user) return sendJson(res, 401, { error: "Unauthorized" });

        const body = await parseJsonBody(req);
        const label = String(body.label || "Home").trim();
        const recipientName = String(body.recipientName || user.fullName).trim();
        const phone = String(body.phone || "").trim();
        const street = String(body.street || "").trim();
        const city = String(body.city || "").trim();
        const pincode = String(body.pincode || "").trim();

        if (!recipientName || !phone || !street || !city || !pincode) {
          return sendJson(res, 400, { error: "Please fill in all address fields." });
        }

        const addr = {
          id: `addr_${crypto.randomUUID().slice(0, 8)}`,
          label,
          recipientName,
          phone,
          street,
          city,
          pincode
        };
        const current = db.addresses[user.id] || [];
        db.addresses[user.id] = [addr, ...current];
        saveDb(db);
        return sendJson(res, 201, { address: addr, addresses: db.addresses[user.id] });
      }

      if (pathname.startsWith("/api/addresses/") && req.method === "DELETE") {
        const user = getAuthenticatedUser(req);
        if (!user) return sendJson(res, 401, { error: "Unauthorized" });
        const id = decodeURIComponent(pathname.slice("/api/addresses/".length));
        db.addresses[user.id] = (db.addresses[user.id] || []).filter((a) => a.id !== id);
        saveDb(db);
        return sendJson(res, 200, { addresses: db.addresses[user.id] });
      }

      // ---------------- ORDERS / CHECKOUT ----------------
      if (pathname === "/api/orders" && req.method === "GET") {
        const user = getAuthenticatedUser(req);
        if (!user) return sendJson(res, 401, { error: "Unauthorized" });
        const orders = db.orders
          .filter((o) => o.buyerId === user.id)
          .sort((a, b) => String(b.createdAt).localeCompare(String(a.createdAt)))
          .map((o) => ({
            ...o,
            items: (o.items || []).map((item) => serializeProduct(req, item))
          }));
        return sendJson(res, 200, { orders });
      }

      if (pathname === "/api/orders" && req.method === "POST") {
        const user = getAuthenticatedUser(req);
        if (!user) return sendJson(res, 401, { error: "Unauthorized" });

        const body = await parseJsonBody(req);
        const paymentMethod = String(body.paymentMethod || "Cash on Delivery").trim();
        const shippingAddress = String(body.shippingAddress || "").trim();

        if (!shippingAddress) {
          return sendJson(res, 400, { error: "Shipping address is required." });
        }

        const cartIds = db.carts[user.id] || [];
        if (cartIds.length === 0) {
          return sendJson(res, 400, { error: "Your cart is empty." });
        }

        const itemsToBuy = [];
        for (const pid of cartIds) {
          const product = db.products.find((p) => p.id === pid);
          if (!product || product.status !== "available") {
            return sendJson(res, 409, {
              error: product
                ? `"${product.name}" is no longer available.`
                : "One of the items in your cart no longer exists."
            });
          }
          itemsToBuy.push(product);
        }

        const total = itemsToBuy.reduce((sum, item) => sum + Number(item.price || 0), 0);
        const order = {
          id: `ORD-${Date.now().toString().slice(-6)}`,
          buyerId: user.id,
          buyerEmail: user.email,
          items: itemsToBuy.map((item) => ({
            id: item.id,
            name: item.name,
            price: item.price,
            condition: item.condition,
            type: item.type,
            category: item.category,
            imageUrl: item.imageUrl
          })),
          total: Math.round(total * 100) / 100,
          paymentMethod,
          shippingAddress,
          status: "Confirmed",
          createdAt: new Date().toISOString()
        };

        const boughtIds = new Set(itemsToBuy.map((i) => i.id));
        for (const product of db.products) {
          if (boughtIds.has(product.id)) {
            product.status = "sold";
          }
        }
        for (const uid of Object.keys(db.carts)) {
          db.carts[uid] = (db.carts[uid] || []).filter((pid) => !boughtIds.has(pid));
        }

        db.orders.unshift(order);
        saveDb(db);

        return sendJson(res, 201, {
          order: {
            ...order,
            items: order.items.map((item) => serializeProduct(req, item))
          }
        });
      }

      return sendJson(res, 404, { error: `Route not found: ${req.method} ${pathname}` });
    } catch (err) {
      const status = err.statusCode || 500;
      return sendJson(res, status, { error: err.message || "Internal server error" });
    }
  });
}

if (require.main === module) {
  const server = createServer();
  server.listen(PORT, HOST, () => {
    console.log(`ReWear REST API running at http://localhost:${PORT}`);
    console.log(`Android Emulator URL: http://10.0.2.2:${PORT}/`);
    console.log(`Demo account: demo@rewear.app / demo123`);
  });
}

module.exports = { createServer, createSeedDb };
