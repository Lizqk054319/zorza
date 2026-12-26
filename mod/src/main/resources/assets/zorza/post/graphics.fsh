#version 150
uniform sampler2D uTex;
uniform sampler2D uPrev;
uniform sampler2D uDepth;
uniform sampler2D uRays;
uniform int uMode;      // 0 motion blur, 1 gauss, 2 kopia, 3 kolory, 4 jasne miejsca, 5 złożenie, 6 zmniejszenie, 7 powiększenie, 8 promienie
uniform int uFlags;     // dla 5: 1 atmosfera, 2 bloom, 4 kolory, 8 promienie
uniform int uIters;
uniform float uMix;
uniform vec2 uStep;
uniform vec2 uSunUv;
uniform vec4 uGrade;    // nasycenie, kontrast, jasność, ciepło
uniform vec4 uProj;     // m22, m32, początek mgły, koniec mgły (bloki)
uniform vec4 uCam;      // P00, P11, wysokość kamery nad poziomem morza, -
uniform vec4 uHaze;     // kolor mgły rgb, siła mgły w oddali
uniform vec4 uHeight;   // gęstość mgły w dolinach, spadek z wysokością (bloki), siła rozpraszania, -
uniform vec4 uSun;      // kierunek światła (świat) xyz, widoczność
uniform vec4 uSunCol;   // kolor światła rgb, -
uniform vec4 uFx;       // moc bloomu, winieta, wyostrzenie, moc promieni
uniform mat3 uViewInv;  // obrót widok -> świat
in vec2 uv;
out vec4 frag;

const vec3 LUMA = vec3(0.2126, 0.7152, 0.0722);

vec3 grade(vec3 c) {
    c = (c - 0.5) * uGrade.y + 0.5;
    c += uGrade.z;
    float l = dot(c, vec3(0.299, 0.587, 0.114));
    c = mix(vec3(l), c, uGrade.x);
    c *= vec3(1.0 + uGrade.w * 0.12, 1.0 + uGrade.w * 0.02, 1.0 - uGrade.w * 0.12);
    return clamp(c, 0.0, 1.0);
}

float hash(vec2 p) { return fract(sin(dot(p, vec2(12.9898, 78.233))) * 43758.5453); }

vec3 tap(sampler2D s, vec2 o) { return texture(s, uv + o * uStep).rgb; }

// jasność do bloomu: kolorowe światła (lawa, pochodnie) liczą się mocniej niż biały śnieg czy chmury
vec3 brightPart(vec3 c) {
    float mx = max(c.r, max(c.g, c.b));
    float mn = min(c.r, min(c.g, c.b));
    float sat = (mx - mn) / max(mx, 1e-4);
    // obraz gry jest w zakresie 0..1, więc próg jest miękki: pełna jasność = pełny udział
    float w = smoothstep(uMix - 0.1, 1.0, mx);
    w *= mix(0.12, 1.0, smoothstep(0.2, 0.65, sat));
    return c * w;
}

// niebo (brak głębi) świeci tylko przy samym słońcu/księżycu: bez mlecznej mgiełki z jasnego nieba
float skyMask(vec2 o) {
    if ((uFlags & 16) == 0) return 1.0;
    return texture(uDepth, uv + o * uStep).r >= 0.99999 ? 0.0 : 1.0;
}

void main() {
    if (uMode == 0) {
        frag = vec4(mix(texture(uTex, uv).rgb, texture(uPrev, uv).rgb, uMix), 1.0);
    } else if (uMode == 1) {
        vec3 c = texture(uTex, uv).rgb * 0.2270270270;
        c += (tap(uTex, vec2(1.0)) + tap(uTex, vec2(-1.0))) * 0.1945945946;
        c += (tap(uTex, vec2(2.0)) + tap(uTex, vec2(-2.0))) * 0.1216216216;
        c += (tap(uTex, vec2(3.0)) + tap(uTex, vec2(-3.0))) * 0.0540540541;
        c += (tap(uTex, vec2(4.0)) + tap(uTex, vec2(-4.0))) * 0.0162162162;
        frag = vec4(c, 1.0);
    } else if (uMode == 2) {
        frag = vec4(texture(uTex, uv).rgb, 1.0);
    } else if (uMode == 3) {
        frag = vec4(grade(texture(uTex, uv).rgb), 1.0);
    } else if (uMode == 4) {
        // 4 próbki dwuliniowe (= 16 pikseli) ze średnią ważoną jasnością: brak migających pojedynczych pikseli
        vec3 a = tap(uTex, vec2(-1.0, 1.0)), b = tap(uTex, vec2(1.0, 1.0));
        vec3 c = tap(uTex, vec2(-1.0, -1.0)), d = tap(uTex, vec2(1.0, -1.0));
        float wa = 1.0 / (1.0 + dot(a, LUMA)), wb = 1.0 / (1.0 + dot(b, LUMA));
        float wc = 1.0 / (1.0 + dot(c, LUMA)), wd = 1.0 / (1.0 + dot(d, LUMA));
        vec3 m = (a * wa + b * wb + c * wc + d * wd) / (wa + wb + wc + wd);
        float solid = 0.25 * (skyMask(vec2(-1.0, 1.0)) + skyMask(vec2(1.0, 1.0)) + skyMask(vec2(-1.0, -1.0)) + skyMask(vec2(1.0, -1.0)));
        float sun = smoothstep(0.93, 0.99, min(m.r, min(m.g, m.b)));
        frag = vec4(brightPart(m) * solid + m * (1.0 - solid) * sun * 0.6, 1.0);
    } else if (uMode == 6) {
        vec3 e = tap(uTex, vec2(0.0));
        vec3 a = tap(uTex, vec2(-2.0, 2.0)), b = tap(uTex, vec2(0.0, 2.0)), c = tap(uTex, vec2(2.0, 2.0));
        vec3 d = tap(uTex, vec2(-2.0, 0.0)), f = tap(uTex, vec2(2.0, 0.0));
        vec3 g = tap(uTex, vec2(-2.0, -2.0)), h = tap(uTex, vec2(0.0, -2.0)), i = tap(uTex, vec2(2.0, -2.0));
        vec3 j = tap(uTex, vec2(-1.0, 1.0)), k = tap(uTex, vec2(1.0, 1.0));
        vec3 l = tap(uTex, vec2(-1.0, -1.0)), m = tap(uTex, vec2(1.0, -1.0));
        vec3 r = e * 0.125 + (a + c + g + i) * 0.03125 + (b + d + f + h) * 0.0625 + (j + k + l + m) * 0.125;
        frag = vec4(r, 1.0);
    } else if (uMode == 7) {
        vec3 t = (tap(uPrev, vec2(-1.0, 1.0)) + tap(uPrev, vec2(1.0, 1.0)) + tap(uPrev, vec2(-1.0, -1.0)) + tap(uPrev, vec2(1.0, -1.0)))
               + (tap(uPrev, vec2(0.0, 1.0)) + tap(uPrev, vec2(-1.0, 0.0)) + tap(uPrev, vec2(1.0, 0.0)) + tap(uPrev, vec2(0.0, -1.0))) * 2.0
               + tap(uPrev, vec2(0.0)) * 4.0;
        frag = vec4(texture(uTex, uv).rgb + t * (uMix / 16.0), 1.0);
    } else if (uMode == 8) {
        // promienie: zbieramy jasne niebo na drodze do słońca; teren i chmury (mają głębię) przesłaniają
        vec2 d = (uSunUv - uv) / float(uIters) * 0.92;
        vec2 p = uv + d * hash(uv * 517.3);
        float acc = 0.0, decay = 1.0;
        for (int i = 0; i < uIters; i++) {
            p += d;
            vec2 q = clamp(p, vec2(0.001), vec2(0.999));
            if (texture(uDepth, q).r >= 0.99999) {
                float l = max(dot(texture(uTex, q).rgb, LUMA) - 0.3, 0.0);
                vec2 s = (q - uSunUv) * vec2(uMix, 1.0);
                acc += l * exp(-dot(s, s) * 14.0) * decay;
            }
            decay *= 0.975;
        }
        frag = vec4(vec3(acc * 2.4 / float(uIters)), 1.0);
    } else {
        vec3 c = texture(uTex, uv).rgb;
        if (uFx.z > 0.001) {
            vec3 nr = tap(uTex, vec2(1.0, 0.0)), nl = tap(uTex, vec2(-1.0, 0.0));
            vec3 nu = tap(uTex, vec2(0.0, 1.0)), nd = tap(uTex, vec2(0.0, -1.0));
            vec3 sharp = c + (c - (nr + nl + nu + nd) * 0.25) * uFx.z;
            // bez jasnych/ciemnych obwódek: wynik zostaje w zakresie sąsiadów
            vec3 lo = min(min(c, min(nr, nl)), min(nu, nd));
            vec3 hi = max(max(c, max(nr, nl)), max(nu, nd));
            c = clamp(sharp, lo - 0.04, hi + 0.04);
        }
        if ((uFlags & 1) != 0) {
            float dz = texture(uDepth, uv).r;
            if (dz < 0.99999) {
                vec2 ndc = uv * 2.0 - 1.0;
                vec3 rv = vec3(ndc.x / uCam.x, ndc.y / uCam.y, -1.0);
                float zl = uProj.y / ((dz * 2.0 - 1.0) + uProj.x);
                float dist = zl * length(rv);
                vec3 rw = normalize(uViewInv * rv);

                // mgła w oddali (zlewanie z niebem)
                float t = clamp((dist - uProj.z) / max(uProj.w - uProj.z, 1.0), 0.0, 1.0);
                float f1 = pow(t, 2.0) * uHaze.a;     // bliski teren zostaje czysty, mgła narasta z odległością

                // mgła w dolinach: gęstsza nisko, liczona analitycznie wzdłuż promienia
                float tau = 0.0;
                if (uHeight.x > 0.0) {
                    float H = uHeight.y;
                    float k = rw.y * dist / H;
                    float shape = abs(k) > 1e-3 ? (1.0 - exp(-k)) / k : 1.0;
                    tau = uHeight.x * exp(-clamp(uCam.z, -8.0, 200.0) / H) * dist * shape * smoothstep(16.0, 64.0, dist);
                }
                float f = 1.0 - (1.0 - f1) * exp(-tau);

                // rozpraszanie: mgła w stronę słońca świeci jego kolorem (złota godzina!)
                float mu = dot(rw, uSun.xyz);
                float g = 0.72;
                float phase = (1.0 - g * g) / pow(1.0 + g * g - 2.0 * g * mu, 1.5);
                vec3 fogC = uHaze.rgb + uSunCol.rgb * (phase * 0.032 * uHeight.z * uSun.w);
                c = mix(c, min(fogC, vec3(1.0)), clamp(f, 0.0, 0.9));
            }
        }
        if ((uFlags & 4) != 0) c = grade(c);
        if ((uFlags & 2) != 0) {
            vec3 b = texture(uPrev, uv).rgb * uFx.x;
            b = b / (1.0 + b);                 // miękkie ograniczenie, bez przepaleń
            // źródło światła zachowuje swój kolor (lawa zostaje pomarańczowa), poświata idzie na otoczenie
            b *= 1.0 - 0.65 * smoothstep(0.55, 1.0, max(c.r, max(c.g, c.b)));
            c = 1.0 - (1.0 - c) * (1.0 - b);
        }
        if ((uFlags & 8) != 0) {
            vec3 r = clamp(texture(uRays, uv).r * uFx.w * uSunCol.rgb, 0.0, 1.0);
            c = 1.0 - (1.0 - c) * (1.0 - r);
        }
        if (uFx.y > 0.001) {
            vec2 q = (uv - 0.5) * vec2(1.0, 0.82);
            float r = length(q) * 1.414;
            c *= 1.0 - uFx.y * smoothstep(0.42, 1.05, r);
        }
        c += (hash(uv * 1013.7) - 0.5) / 255.0;
        frag = vec4(c, 1.0);
    }
}
