#version 450

#include "fog.glsl"
#include "camera_ubo.glsl"
#include "packing.glsl"
#include "lightmap.glsl"
#include "atlas_sprite.glsl"

// Binding 0: packed section-local terrain vertex.
layout(location = 0) in vec2 in_pos_xy;
layout(location = 1) in float in_pos_z;
layout(location = 2) in uint in_uv;
layout(location = 3) in uint in_sprite;
layout(location = 4) in vec4 in_light_tint;
// Binding 1: per-section instance meta for the indirect terrain passes.
layout(location = 5) in ivec3 in_origin;
layout(location = 6) in float in_visibility;

// mediump: tiled GPUs (Mali) write varyings to memory per vertex; half
// precision halves that traffic. The atlas rectangle stays full precision.
layout(location = 0) out mediump vec2 v_sprite_uv;
layout(location = 1) out mediump vec3 v_color;
layout(location = 3) out mediump float v_visibility;
layout(location = 5) out mediump float v_fog;
layout(location = 7) flat out vec4 v_atlas_rect;

void main() {
    vec3 local = vec3(in_pos_xy, in_pos_z) * POS_RANGE - POS_BIAS;
    vec3 rel = vec3(in_origin - camera_block.xyz) - camera_pos.xyz + local;
    gl_Position = view_proj * vec4(rel, 1.0);
    v_sprite_uv = unpack_sprite_uv(in_uv);
    v_color = terrain_vertex_color(in_light_tint, in_uv);
    // Vanilla `terrain.vsh`: fully visible within 16 blocks, the section's
    // fade by 32.
    const float FULLY_VISIBLE_RANGE = 16.0;
    v_visibility = mix(
        1.0,
        in_visibility,
        clamp((length(rel) - FULLY_VISIBLE_RANGE) / FULLY_VISIBLE_RANGE, 0.0, 1.0)
    );
    v_fog = total_fog_value(rel, fog_env, camera_pos.w, fog_color.w);
    v_atlas_rect = atlas_sprite_rect(in_sprite & ((1u << SPRITE_BITS) - 1u));
}
