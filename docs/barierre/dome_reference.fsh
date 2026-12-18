#version 150

// Reference for the barrier dome, ported from the web draft. Not tested in game.
// Positions are relative to the dome centre, in blocks. vLocal is the unit direction from the centre.

uniform sampler2D Sampler0;   // dome_emblem.png, white on transparent

uniform float Time;           // seconds, from the game time and partial tick
uniform float Radius;         // blocks
uniform float Rise;           // 0 -> 1 during the first 0.6 s
uniform float Fade;           // 0 -> 1 during the last 1.5 s
uniform vec3 Color;           // colour of the rank
uniform int EmblemCount;      // grows with the radius
uniform float EmblemSize;     // side of an emblem on the unit sphere
uniform vec4 Ripple0;         // xyz: unit direction of the hit, w: start time (-99 when unused)
uniform vec4 Ripple1;
uniform vec4 Ripple2;
uniform vec4 Ripple3;

uniform float FogStart;
uniform float FogEnd;
uniform vec4 FogColor;

in vec3 vLocal;               // unit direction from the centre
in vec3 vRel;                 // position relative to the centre, in blocks
in vec3 vToCamera;            // camera position minus fragment position
in float vertexDistance;

out vec4 fragColor;

float h3(vec3 p) {
    p = fract(p * 0.3183 + 0.1);
    p *= 17.0;
    return fract(p.x * p.y * p.z * (p.x + p.y + p.z));
}

float noise(vec3 x) {
    vec3 i = floor(x), f = fract(x);
    f = f * f * (3.0 - 2.0 * f);
    return mix(mix(mix(h3(i), h3(i + vec3(1, 0, 0)), f.x), mix(h3(i + vec3(0, 1, 0)), h3(i + vec3(1, 1, 0)), f.x), f.y),
               mix(mix(h3(i + vec3(0, 0, 1)), h3(i + vec3(1, 0, 1)), f.x), mix(h3(i + vec3(0, 1, 1)), h3(i + vec3(1, 1, 1)), f.x), f.y), f.z);
}

// Emblem i of n, spread evenly on the sphere (Fibonacci). Computed here, so no uniform array is needed.
vec3 emblemCentre(int i, int n) {
    float y = 1.0 - (float(i) + 0.5) / float(n) * 2.0;
    float r = sqrt(max(0.0, 1.0 - y * y));
    float t = float(i) * 2.39996323;
    return vec3(cos(t) * r, y, sin(t) * r);
}

float emblem(vec3 d) {
    float best = 0.0;
    for (int i = 0; i < 48; i++) {
        if (i >= EmblemCount) break;
        vec3 p = emblemCentre(i, EmblemCount);
        if (dot(d, p) < 0.8) continue;

        vec3 t = normalize(abs(p.y) > 0.99 ? cross(vec3(1, 0, 0), p) : cross(vec3(0, 1, 0), p));
        vec3 b = cross(p, t);
        vec2 q = vec2(dot(d, t), dot(d, b)) / EmblemSize + 0.5;
        if (all(greaterThan(q, vec2(0.0))) && all(lessThan(q, vec2(1.0)))) {
            best = max(best, texture(Sampler0, q).a);
        }
    }
    return best;
}

float ripple(vec4 r, vec3 d) {
    float age = Time - r.w;
    if (age < 0.0 || age > 1.6) return 0.0;
    float angle = acos(clamp(dot(d, r.xyz), -1.0, 1.0));
    return smoothstep(0.18, 0.0, abs(angle - age * 1.6)) * (1.0 - age / 1.6) * 1.6;
}

void main() {
    // Rise from the ground: the part above the front is not drawn yet.
    float h = (vRel.y + Radius) / (2.0 * Radius);
    if (h > Rise) discard;

    // Dissolve by patches.
    float n = noise(vLocal * 6.0 + Time * 0.2);
    float cut = Fade * 1.15 - 0.05;
    if (n < cut) discard;

    // Bright rim (Fresnel), seen from outside as from inside.
    float fresnel = pow(1.0 - abs(dot(vLocal, normalize(vToCamera))), 2.5);

    float em = emblem(vLocal);

    // Electric veins: ridges of warped noise that flicker.
    vec3 w = vLocal * 3.2 + vec3(noise(vLocal * 2.0 + Time * 0.05)) * 1.3;
    float rv = 1.0 - abs(noise(w) * 2.0 - 1.0);
    float rv2 = 1.0 - abs(noise(w * 2.1 + 7.0) * 2.0 - 1.0);
    float flicker = 0.55 + 0.45 * noise(vec3(floor(Time * 9.0), vLocal.xy * 3.0));
    float vein = (pow(rv, 26.0) + pow(rv2, 34.0) * 0.7) * flicker;

    float rip = ripple(Ripple0, vLocal) + ripple(Ripple1, vLocal) + ripple(Ripple2, vLocal) + ripple(Ripple3, vLocal);
    float edge = smoothstep(0.06, 0.0, Rise - h) * step(Rise, 0.999) * 2.0;
    float burn = smoothstep(0.12, 0.0, n - cut) * step(0.001, Fade) * 2.0;

    float alpha = 0.10 + fresnel * 0.55 + em * 0.42 + vein * 0.55 + rip + edge + burn;
    if (!gl_FrontFacing) alpha *= 0.45;
    alpha *= 1.0 - Fade * 0.5;

    vec3 base = mix(Color, vec3(0.85, 0.93, 1.0), 0.35);
    vec3 colour = base * (0.75 + fresnel * 0.5) + vec3(0.9, 0.96, 1.0) * (em * 0.6 + vein * 0.8 + edge + burn + rip * 0.5) * 0.6;

    // Vanilla linear fog, so that the dome fades with the landscape.
    float fog = vertexDistance <= FogStart ? 0.0 : clamp((vertexDistance - FogStart) / (FogEnd - FogStart), 0.0, 1.0);
    fragColor = vec4(mix(colour, FogColor.rgb, fog * FogColor.a), clamp(alpha, 0.0, 0.95));
}
