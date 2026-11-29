const test = require("node:test");
const assert = require("node:assert/strict");
const fs = require("node:fs");
const os = require("node:os");
const path = require("node:path");

const tmpDir = fs.mkdtempSync(path.join(os.tmpdir(), "rewear-test-"));
process.env.REWEAR_DB_PATH = path.join(tmpDir, "db.json");
process.env.REWEAR_UPLOADS_DIR = path.join(tmpDir, "uploads");

const { createServer } = require("./server");

let server;
let baseUrl;

test.before(async () => {
  server = createServer();
  await new Promise((resolve) => server.listen(0, "127.0.0.1", resolve));
  const { port } = server.address();
  baseUrl = `http://127.0.0.1:${port}`;
});

test.after(async () => {
  await new Promise((resolve) => server.close(resolve));
  fs.rmSync(tmpDir, { recursive: true, force: true });
});

async function api(route, options = {}) {
  const res = await fetch(`${baseUrl}${route}`, {
    ...options,
    headers: {
      "Content-Type": "application/json",
      ...(options.headers || {})
    }
  });
  const data = await res.json();
  return { status: res.status, data };
}

test("full marketplace API flow works end-to-end", async () => {
  // 1. Health check
  const health = await api("/api/health");
  assert.equal(health.status, 200);
  assert.equal(health.data.ok, true);

  // 2. Seeded products + category/search filtering
  const allProducts = await api("/api/products");
  assert.equal(allProducts.status, 200);
  assert.equal(allProducts.data.products.length, 10);

  const womenProducts = await api("/api/products?category=Women");
  assert.equal(womenProducts.data.products.length, 2);

  // 3. Signup & Login
  const signup = await api("/api/auth/signup", {
    method: "POST",
    body: JSON.stringify({
      fullName: "Aarav Mehta",
      email: "aarav@example.com",
      password: "password123"
    })
  });
  assert.equal(signup.status, 201);
  assert.ok(signup.data.token);
  const token = signup.data.token;
  const authHeader = { Authorization: `Bearer ${token}` };

  const login = await api("/api/auth/login", {
    method: "POST",
    body: JSON.stringify({
      email: "aarav@example.com",
      password: "password123"
    })
  });
  assert.equal(login.status, 200);
  assert.equal(login.data.user.fullName, "Aarav Mehta");

  // 3b. CV Price Estimation
  const priceEst = await api("/api/pricing/estimate", {
    method: "POST",
    headers: authHeader,
    body: JSON.stringify({
      visionLabels: [
        { text: "Sneakers", confidence: 0.94 },
        { text: "Footwear", confidence: 0.91 }
      ],
      condition: "Like New",
      type: "Pre-owned",
      title: ""
    })
  });
  assert.equal(priceEst.status, 200);
  assert.equal(priceEst.data.detectedCategory, "Shoes");
  assert.ok(priceEst.data.suggestedPrice >= 900);

  // 4. Create listing with base64 image
  const tinyPngBase64 =
    "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+a8b0AAAAASUVORK5CYII=";
  const created = await api("/api/products", {
    method: "POST",
    headers: authHeader,
    body: JSON.stringify({
      name: "Linen Tote Bag",
      price: 350,
      condition: "Like New",
      type: "Upcycled",
      category: "Accessories",
      description: "Handmade tote bag from surplus linen.",
      imageBase64: tinyPngBase64,
      imageExt: "png"
    })
  });
  assert.equal(created.status, 201);
  assert.ok(created.data.product.imageUrl.includes("/uploads/"));
  const newId = created.data.product.id;

  // Verify image is served back over HTTP
  const imgRes = await fetch(created.data.product.imageUrl);
  assert.equal(imgRes.status, 200);

  // 5. Wishlist add & remove
  const wishAdd = await api(`/api/wishlist/${newId}`, { method: "POST", headers: authHeader });
  assert.equal(wishAdd.status, 200);
  assert.ok(wishAdd.data.productIds.includes(newId));

  // 6. Cart add + Address + Checkout (marks prod_1 sold)
  const cartAdd = await api("/api/cart/prod_1", { method: "POST", headers: authHeader });
  assert.equal(cartAdd.status, 200);
  assert.equal(cartAdd.data.items.length, 1);

  const addrRes = await api("/api/addresses", {
    method: "POST",
    headers: authHeader,
    body: JSON.stringify({
      label: "Home",
      recipientName: "Aarav Mehta",
      phone: "9876543210",
      street: "221B MG Road",
      city: "Bengaluru",
      pincode: "560001"
    })
  });
  assert.equal(addrRes.status, 201);

  const orderRes = await api("/api/orders", {
    method: "POST",
    headers: authHeader,
    body: JSON.stringify({
      paymentMethod: "Cash on Delivery",
      shippingAddress: "Aarav Mehta, 221B MG Road, Bengaluru - 560001 (9876543210)"
    })
  });
  assert.equal(orderRes.status, 201);
  assert.equal(orderRes.data.order.total, 899);

  // Cart should now be empty and prod_1 should no longer be in available catalog
  const cartAfter = await api("/api/cart", { headers: authHeader });
  assert.equal(cartAfter.data.items.length, 0);

  const availableAfter = await api("/api/products");
  assert.ok(!availableAfter.data.products.some((p) => p.id === "prod_1"));

  // 7. Seller listings & delete
  const myListings = await api("/api/listings", { headers: authHeader });
  assert.equal(myListings.data.products.length, 1);

  const del = await api(`/api/products/${newId}`, { method: "DELETE", headers: authHeader });
  assert.equal(del.status, 200);
});
