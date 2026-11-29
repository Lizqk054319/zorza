// Zwraca liczbę kliknięć "Pobierz".
export async function onRequestGet({ env }) {
  const n = env.LICZNIK ? parseInt(await env.LICZNIK.get("pobrania")) || 0 : null;
  return new Response(JSON.stringify({ pobrania: n }), {
    headers: { "content-type": "application/json", "cache-control": "no-store" },
  });
}
