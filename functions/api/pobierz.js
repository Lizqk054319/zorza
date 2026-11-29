// Kliknięcie "Pobierz": dolicza 1 do licznika (Cloudflare KV, zmienna LICZNIK) i przekierowuje do instalatora.
const PLIK = "https://github.com/Lizqk054319/zorza/releases/download/app-latest/ZoraClient.exe";

export async function onRequestGet({ env, waitUntil }) {
  if (env.LICZNIK) {
    waitUntil((async () => {
      const n = parseInt(await env.LICZNIK.get("pobrania")) || 0;
      await env.LICZNIK.put("pobrania", String(n + 1));
    })());
  }
  return Response.redirect(PLIK, 302);
}
