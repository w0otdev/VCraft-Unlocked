#version 330
#extension GL_ARB_separate_shader_objects : require

#include <minecraft:fog.glsl>
#include <minecraft:globals.glsl>
#include <minecraft:dynamictransforms.glsl>
#include <minecraft:nexora_glint.glsl>

uniform sampler2D Sampler0;

layout(location = 0) in float sphericalVertexDistance;
layout(location = 1) in float cylindricalVertexDistance;
layout(location = 2) in vec2 rawTexCoord0;
layout(location = 3) in vec2 edgeUV;

layout(location = 0) out vec4 fragColor;

const vec2 GLINT_GRID = vec2(64.0, 32.0);
const float TAU = 6.28318530718;
const float ARMOR_MARKER_ALPHA = 254.0 / 255.0;

bool vcraft_isCustomArmorGlint() {
    ivec2 size = textureSize(Sampler0, 0);
    vec4 marker = texelFetch(Sampler0, size - ivec2(1, 1), 0);
    return abs(marker.a - ARMOR_MARKER_ALPHA) < (0.5 / 255.0);
}

vec2 vcraft_vanillaUv() {
    return (TextureMat * vec4(rawTexCoord0, 0.0, 1.0)).xy;
}

vec2 vcraft_armorUv() {
    mat4 textureMat = TextureMat;
    textureMat[3] /= 4.0;
    return (textureMat * vec4(rawTexCoord0, 0.0, 1.0)).xy;
}

vec4 vcraft_sampleSmoothDiscrete(vec2 uv) {
    vec2 texelPos = uv * GLINT_GRID;
    vec2 base = floor(texelPos);
    vec2 blend = smoothstep(vec2(0.18), vec2(0.82), fract(texelPos));

    vec2 uv00 = fract(base / GLINT_GRID);
    vec2 uv10 = fract((base + vec2(1.0, 0.0)) / GLINT_GRID);
    vec2 uv01 = fract((base + vec2(0.0, 1.0)) / GLINT_GRID);
    vec2 uv11 = fract((base + vec2(1.0, 1.0)) / GLINT_GRID);

    vec4 s00 = texture(Sampler0, uv00);
    vec4 s10 = texture(Sampler0, uv10);
    vec4 s01 = texture(Sampler0, uv01);
    vec4 s11 = texture(Sampler0, uv11);

    vec4 smoothColor = mix(
        mix(s00, s10, blend.x),
        mix(s01, s11, blend.x),
        blend.y
    ) * ColorModulator;

    vec4 posterized = floor(smoothColor * 8.0) / 8.0;
    return mix(posterized, smoothColor, 0.35);
}

float vcraft_armorPulse(vec2 uv) {
    float phase = fract(dot(fract(uv), vec2(0.65, 0.35)));
    return 0.72 + 0.28 * (0.5 - 0.5 * cos(TAU * phase));
}

float vcraft_fogFade() {
    return (1.0 - total_fog_value(
        sphericalVertexDistance,
        cylindricalVertexDistance,
        FogEnvironmentalStart,
        FogEnvironmentalEnd,
        FogRenderDistanceStart,
        FogRenderDistanceEnd
    )) * GlintAlpha;
}

void main() {
    bool customArmorGlint = vcraft_isCustomArmorGlint();
    vec2 texCoord0 = customArmorGlint ? vcraft_armorUv() : vcraft_vanillaUv();
    vec4 color = customArmorGlint
        ? vcraft_sampleSmoothDiscrete(texCoord0)
        : texture(Sampler0, texCoord0) * ColorModulator;

    if (customArmorGlint) {
        float edge = edginess(edgeUV);
        float edgeBoost = 1.0 / (pow(edge, 4.0) * 7.0);
        float pulse = vcraft_armorPulse(texCoord0);
        color.rgb *= edgeBoost * pulse;
        color.a *= mix(0.82, 1.0, pulse);
    }

    if (color.a < 0.1) {
        discard;
    }

    float fade = vcraft_fogFade();

    fragColor = vec4(color.rgb * fade, color.a);
}
