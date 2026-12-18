#version 150

#moj_import <fog.glsl>

// The dome of a barrier. Everything is drawn from the direction between its center and the pixel.

uniform sampler2D Sampler0;   // Emblem, white on transparent

uniform float Radius;         // In blocks
uniform float Time;           // Seconds since the dome was raised
uniform float Rise;           // From 0 to 1 while it comes out of the ground
uniform float Fade;           // From 0 to 1 while it falls apart
uniform float FarSide;        // Opacity left to the far side, which is all that is seen from the inside
uniform float EdgeStrength;   // Of the bright edge
uniform vec3 Color;           // Color of the rank
uniform int EmblemCount;
uniform float EmblemSize;     // Side of an emblem, on a sphere of radius 1
uniform vec4 Ripple0;         // Direction of an impact, then its time: far below 0 if there is none
uniform vec4 Ripple1;
uniform vec4 Ripple2;
uniform vec4 Ripple3;

uniform float FogStart;
uniform float FogEnd;
uniform vec4 FogColor;

in vec3 outward;
in vec3 toCamera;
in float vertexDistance;

out vec4 fragColor;

float hash(vec3 p) {
    p = fract(p * 0.3183 + 0.1);
    p *= 17.0;
    return fract(p.x * p.y * p.z * (p.x + p.y + p.z));
}

float noise(vec3 x) {
    vec3 i = floor(x), f = fract(x);
    f = f * f * (3.0 - 2.0 * f);
    return mix(mix(mix(hash(i), hash(i + vec3(1, 0, 0)), f.x), mix(hash(i + vec3(0, 1, 0)), hash(i + vec3(1, 1, 0)), f.x), f.y),
               mix(mix(hash(i + vec3(0, 0, 1)), hash(i + vec3(1, 0, 1)), f.x), mix(hash(i + vec3(0, 1, 1)), hash(i + vec3(1, 1, 1)), f.x), f.y), f.z);
}

// Direction of emblem i: they go down along a Fibonacci spiral, which spreads them evenly. None is right on a pole.
vec3 emblemDirection(int i) {
    float y = 1.0 - (float(i) + 0.5) / float(EmblemCount) * 2.0;
    float distanceToAxis = sqrt(1.0 - y * y);
    float angle = float(i) * 2.39996323;
    return vec3(cos(angle) * distanceToAxis, y, sin(angle) * distanceToAxis);
}

// How much of an emblem is there, from 0 to 1. dx and dy: change of the direction from one pixel to the next.
float emblem(vec3 direction, vec3 dx, vec3 dy) {
    // Each emblem is lower than the previous one, and they never touch: only those at this height can be here.
    float first = (1.0 - direction.y - EmblemSize * 0.5) * 0.5 * float(EmblemCount) - 0.5;
    int last = min(int(first + EmblemSize * 0.5 * float(EmblemCount)), EmblemCount - 1);
    for (int i = max(int(ceil(first)), 0); i <= last; i++) {
        vec3 center = emblemDirection(i);
        if (dot(direction, center) < 0.8) continue;

        vec3 right = normalize(cross(vec3(0, 1, 0), center));
        vec3 down = cross(right, center);
        vec2 place = vec2(dot(direction, right), dot(direction, down)) / EmblemSize + 0.5;
        if (all(greaterThan(place, vec2(0.0))) && all(lessThan(place, vec2(1.0)))) {
            // Turned over on the far side, so that it can be read from there too.
            if (!gl_FrontFacing) place.x = 1.0 - place.x;
            return textureGrad(Sampler0, place, vec2(dot(dx, right), dot(dx, down)) / EmblemSize, vec2(dot(dy, right), dot(dy, down)) / EmblemSize).a;
        }
    }
    return 0.0;
}

// 1 at 0, then down to 0 at the given width.
float glow(float gap, float width) {
    return 1.0 - smoothstep(0.0, width, gap);
}

// A ring that grows from the impact.
float ripple(vec4 impact, vec3 direction) {
    float age = Time - impact.w;
    if (age < 0.0 || age > 1.6) return 0.0;
    float angle = acos(clamp(dot(direction, impact.xyz), -1.0, 1.0));
    return glow(abs(angle - age * 1.6), 0.18) * (1.0 - age / 1.6) * 1.6;
}

// Sharp corners, from 0 to 0.5 on each axis.
vec3 zigzag(vec3 p) {
    return abs(fract(p.yzx + abs(fract(p.zxy) - 0.5)) - 0.5);
}

// A line of constant width where the value is 0. pixel: size of a pixel of the screen there, in blocks.
float arc(float value, float pixel) {
    float gap = abs(value) / max(length(vec2(dFdx(value), dFdy(value))), 0.0001) * pixel;
    float width = max(0.007, pixel * 0.6);
    return 1.0 - smoothstep(width - pixel * 0.6, width + pixel * 0.6, gap);
}

void main() {
    vec3 direction = normalize(outward);
    vec3 dx = dFdx(direction), dy = dFdy(direction);

    // Electric arcs: the lines of a twisted noise, which jump and flicker. Here, because dFdx does not work after a discard.
    float tick = floor(Time * 9.0);
    float pixel = min(length(dx), length(dy)) * Radius;
    vec3 jagged = zigzag(direction * 7.0 + tick * 0.31) * 0.16 + zigzag(direction * 17.0 - tick * 0.17) * 0.07;
    vec3 twisted = direction * 3.2 + noise(direction * 2.0 + Time * 0.05) * 1.3 + jagged;
    float wide = noise(twisted) - 0.5, thin = noise(twisted * 2.1 + 7.0) - 0.5;
    float flicker = smoothstep(0.1, 0.9, noise(vec3(tick * 0.4, direction.xy * 3.0))) * 0.8 + 0.2;
    float core = max(arc(wide, pixel), arc(thin, pixel) * 0.5) * flicker;
    float halo = (exp(-abs(wide) * 18.0) + exp(-abs(thin) * 24.0) * 0.4) * flicker;

    // It comes out of the ground from the bottom to the top, behind a bright front.
    float front = 0.0;
    if (Rise < 1.0) {
        float below = Rise - (direction.y * 0.5 + 0.5);
        if (below < 0.0) discard;
        front = glow(below, 0.06) * 2.0;
    }

    // It falls apart by patches, with burning edges.
    float burn = 0.0;
    if (Fade > 0.0) {
        float left = noise(direction * 6.0 + Time * 0.2) - (Fade * 1.15 - 0.05);
        if (left < 0.0) discard;
        burn = glow(left, 0.04);
    }

    // max: rounding can make it go just below 0, which has no power.
    float edge = pow(max(1.0 - abs(dot(direction, normalize(toCamera))), 0.0), 2.5) * EdgeStrength;

    float mark = emblem(direction, dx, dy);

    float ripples = ripple(Ripple0, direction) + ripple(Ripple1, direction) + ripple(Ripple2, direction) + ripple(Ripple3, direction);

    float side = gl_FrontFacing ? 1.0 : FarSide;
    // Thin lines hide nothing: they stay brighter than the rest on the far side.
    float lines = sqrt(side);
    float alpha = ((0.10 + edge * 0.55 + mark * 0.42 + ripples + front) * side + core * 0.9 * lines) * (1.0 - Fade * 0.5);

    vec3 base = mix(Color, vec3(0.85, 0.93, 1.0), 0.35);
    vec3 color = base * (0.75 + edge * 0.5) + vec3(0.9, 0.96, 1.0) * (mark * 0.6 + core * 1.2 + front + ripples * 0.5) * 0.6;
    // Only added to what is behind, which makes it paler: hence a deeper color.
    vec3 light = Color * Color * (halo * 0.5 + burn * 1.1) * lines;

    vec4 veil = linear_fog(vec4(color, clamp(alpha, 0.0, 0.95)), vertexDistance, FogStart, FogEnd, FogColor);
    fragColor = vec4(min(veil.rgb, 1.0) * veil.a + light * linear_fog_fade(vertexDistance, FogStart, FogEnd), veil.a);
}
