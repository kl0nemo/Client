#version 450

#include "fog.glsl"
#include "atlas_sprite.glsl"
#include "camera_ubo.glsl"

layout(location = 0) in mediump vec2 v_sprite_uv;
layout(location = 1) in mediump vec3 v_color;
layout(location = 3) in mediump float v_visibility;
layout(location = 5) in mediump float v_fog;
layout(location = 7) flat in vec4 v_atlas_rect;

layout(location = 0) out vec4 out_color;

const float WATER_ALPHA = 0.7;

void main() {
    vec4 color = sample_atlas_rect(v_sprite_uv, v_atlas_rect);
    vec3 shaded =
        shade_chunk_surface(color.rgb, v_color, v_visibility, fog_color.rgb, v_fog);
    out_color = vec4(shaded, WATER_ALPHA);
}
