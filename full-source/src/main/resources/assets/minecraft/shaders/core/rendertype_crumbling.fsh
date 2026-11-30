#version 330
#extension GL_ARB_separate_shader_objects : require

// Nexora carved cracks: the crack overlay is treated as a shallow engraving. Each pixel marches
// a short ray through the crack mask along the view direction (parallax); rays that leave the
// mask before the floor show a grey side wall, the rest show the crack floor. A small disc of
// mask samples darkens pixels near crack edges.

#include <minecraft:fog.glsl>
#include <minecraft:dynamictransforms.glsl>
#include <minecraft:oit.glsl>

uniform sampler2D Sampler0;

layout(location = 0) in float sphericalVertexDistance;
layout(location = 1) in float cylindricalVertexDistance;
layout(location = 2) in vec4 vertexColor;
layout(location = 3) in vec2 texCoord0;
layout(location = 4) in vec3 relPos;

#ifndef OIT_ALPHA_ONLY
layout(location = 0) out vec4 fragColor;
#endif

const float FILLED = 0.1;          // mask alpha that counts as crack
const float CARVE_TEXELS = 0.7;    // engraving depth, in crack texels
const float MAX_SHIFT_TEXELS = 2.5;
const float WALL_RIM = 0.3;        // wall grey at the rim (0.5 is neutral under the 2x blend)
const float WALL_DEEP = 0.6;       // wall grey at the bottom
const float WALL_SHADE = 0.45;
const float FLOOR_SHADE = 0.3;

vec4 calculateFinalColor(vec4 color) {
    #ifdef OIT_ACCUMULATE
    color = sampleColorForAccumulation(color);
    vec4 fogColor = vec4(FogColor.rgb * color.a, FogColor.a);
    #else
    vec4 fogColor = FogColor;
    #endif
    return apply_fog(color, sphericalVertexDistance, cylindricalVertexDistance, FogEnvironmentalStart, FogEnvironmentalEnd, FogRenderDistanceStart, FogRenderDistanceEnd, fogColor);
}

const vec2 DISC[7] = vec2[7](
    vec2(1.0, 0.0), vec2(0.62, 0.78), vec2(-0.22, 0.97), vec2(-0.9, 0.43),
    vec2(-0.9, -0.43), vec2(-0.22, -0.97), vec2(0.62, -0.78)
);

float mask(vec2 uv) {
    return textureLod(Sampler0, uv, 0.0).a;
}

void main() {
    vec2 texel = 1.0 / vec2(textureSize(Sampler0, 0));

    // Face frame from screen-space derivatives (derivatives first, before any discard).
    vec3 dpx = dFdx(relPos);
    vec3 dpy = dFdy(relPos);
    vec2 duvx = dFdx(texCoord0);
    vec2 duvy = dFdy(texCoord0);
    vec3 toEye = normalize(-relPos);
    vec3 n = cross(dpx, dpy);
    float nl = length(n);
    n = nl > 1e-12 ? n / nl : toEye;
    if (dot(n, toEye) < 0.0) n = -n;

    // Cotangent frame: directions in which u and v grow on this face.
    vec3 perpY = cross(dpy, n);
    vec3 perpX = cross(n, dpx);
    vec3 tU = perpY * duvx.x + perpX * duvy.x;
    vec3 tV = perpY * duvx.y + perpX * duvy.y;
    float scale = inversesqrt(max(max(dot(tU, tU), dot(tV, tV)), 1e-20));
    tU *= scale;
    tV *= scale;

    float facing = max(dot(toEye, n), 0.25);
    vec2 inPlane = vec2(dot(toEye, tU), dot(toEye, tV)) / facing;
    vec2 shift = -inPlane * CARVE_TEXELS * texel;
    float shiftLen = length(shift / texel);
    if (shiftLen > MAX_SHIFT_TEXELS) shift *= MAX_SHIFT_TEXELS / shiftLen;

    vec4 base = textureLod(Sampler0, texCoord0, 0.0);
    if (base.a < FILLED) {
        discard;
    }

    // March toward the floor; more steps at grazing angles.
    int steps = int(mix(6.0, 18.0, clamp(1.0 - facing, 0.0, 1.0)));
    float leftAt = -1.0;
    for (int i = 1; i <= steps; i++) {
        float f = float(i) / float(steps);
        if (mask(texCoord0 + shift * f) < FILLED) {
            leftAt = f;
            break;
        }
    }

    // Edge darkening: share of empty mask around this pixel.
    float empty = 0.0;
    for (int k = 0; k < 7; k++) {
        empty += mask(texCoord0 + DISC[k] * 1.6 * texel) < FILLED ? 1.0 : 0.0;
    }
    float edge = smoothstep(0.1, 0.8, empty / 7.0);

    vec4 color;
    if (leftAt >= 0.0) {
        float g = mix(WALL_RIM, WALL_DEEP, smoothstep(0.0, 1.0, leftAt)) * (1.0 - edge * WALL_SHADE);
        color = vec4(vec3(g), 0.9) * vec4(vertexColor.rgb, 1.0);
    } else {
        vec4 floorTexel = textureLod(Sampler0, texCoord0 + shift, 0.0);
        if (floorTexel.a < FILLED) floorTexel = base;
        color = floorTexel * vertexColor;
        color.rgb *= 1.0 - edge * FLOOR_SHADE;
    }

    #ifndef OIT_DEPTH_BOUNDS
    color = color * ColorModulator;
    #endif

    #ifdef OIT_ALPHA_ONLY
    executeAlphaOnlyPhase(gl_FragCoord.z, color.a);
    #else
    fragColor = calculateFinalColor(color);
    #endif
}
