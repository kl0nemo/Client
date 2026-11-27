layout(set = 1, binding = 0) uniform texture2D atlas_texture;
layout(set = 1, binding = 1) uniform sampler atlas_sampler;
// Level-0 sprite rectangles `(x, y, width, height)` in atlas texels, indexed by
// the vertex's sprite id; index 0 is the missing tile.
layout(set = 1, binding = 2) readonly buffer SpriteRects {
    uvec4 sprite_rects[];
};

vec4 sample_atlas_sprite(vec2 sprite_uv, uint sprite) {
    uvec4 atlas_rect = sprite_rects[sprite];
    vec2 atlas_size = vec2(textureSize(sampler2D(atlas_texture, atlas_sampler), 0));
    vec2 atlas_uv = (vec2(atlas_rect.xy) + sprite_uv * vec2(atlas_rect.zw)) / atlas_size;
    return texture(sampler2D(atlas_texture, atlas_sampler), atlas_uv);
}

// The sprite's atlas rectangle as normalised `(offset, size)`, looked up once
// per vertex (flat) so the fragment stage samples without the storage-buffer
// fetch and `textureSize` per pixel.
vec4 atlas_sprite_rect(uint sprite) {
    uvec4 atlas_rect = sprite_rects[sprite];
    vec2 atlas_size = vec2(textureSize(sampler2D(atlas_texture, atlas_sampler), 0));
    return vec4(vec2(atlas_rect.xy) / atlas_size, vec2(atlas_rect.zw) / atlas_size);
}

vec4 sample_atlas_rect(vec2 sprite_uv, vec4 rect) {
    return texture(sampler2D(atlas_texture, atlas_sampler), rect.xy + sprite_uv * rect.zw);
}
