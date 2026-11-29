// Kliknięcie "Pobierz": dolicza 1 do licznika (Cloudflare KV, zmienna LICZNIK) i przekierowuje do instalatora.
// Ta sama osoba może pobrać raz na 120 s – wcześniej wraca na stronę z komunikatem.
// IP nie jest zapisywane: trzymamy tylko jego skrót SHA-256, który sam znika po 120 s.
const PLIK = "https://github.com/Lizqk054319/zorza/releases/download/app-latest/ZoraClient.exe";
const PRZERWA = 120;

async function skrot(tekst) {
  const b = await crypto.subtle.digest("SHA-256", new TextEncoder().encode("zora-licznik:" + tekst));
  return [...new Uint8Array(b)].map(x => x.toString(16).padStart(2, "0")).join("");
}

export async function onRequestGet({ request, env, waitUntil }) {
  if (!env.LICZNIK) return Response.redirect(PLIK, 302);
  const ip = request.headers.get("CF-Connecting-IP") || "";
  const klucz = "cd:" + (await skrot(ip));
  const od = parseInt(await env.LICZNIK.get(klucz));
  const teraz = Math.floor(Date.now() / 1000);
  if (od && teraz - od < PRZERWA) {
    const zostalo = PRZERWA - (teraz - od);
    return Response.redirect(new URL("/?czekaj=" + zostalo, request.url).toString(), 302);
  }
  waitUntil((async () => {
    await env.LICZNIK.put(klucz, String(teraz), { expirationTtl: PRZERWA });
    const n = parseInt(await env.LICZNIK.get("pobrania")) || 0;
    await env.LICZNIK.put("pobrania", String(n + 1));
  })());
  return Response.redirect(PLIK, 302);
}
