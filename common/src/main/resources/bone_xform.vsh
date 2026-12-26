// Each instance reads one four-vertex quad. Every corner needs the same three
// positions to match the culling decision made by bone_xform.csh.
layout(location = 0) in uvec4 positionU[4];
layout(location = 4) in uvec4 vNormalBone[4];

uniform mat4 u_modelView;
uniform vec4 u_color;
uniform int u_packedOverlay;

// Minecraft's 36-byte entity format, captured without rasterizing.
flat out uvec4 positionColor;
flat out uvec4 uvOverlayLight;
flat out uint packedNormal;

bool culled(mat4 transform) {
    vec3 a = (transform * vec4(uintBitsToFloat(positionU[0].xyz), 1)).xyz;
    vec3 b = (transform * vec4(uintBitsToFloat(positionU[1].xyz), 1)).xyz;
    vec3 c = (transform * vec4(uintBitsToFloat(positionU[2].xyz), 1)).xyz;
    return determinant(mat3(a, b, c)) >= 0.0;
}

void main() {
    uvec4 tail = vNormalBone[gl_VertexID];
    uint packedFlags = tail.z;
    BoneData bone = readBone(packedFlags & 0xffffu);
    vec3 pos = vec3(2.0);
    vec3 normal = vec3(0.0, 0.0, 1.0);
    if (bone.isHidden == 0 && ((packedFlags >> 24) == 0u || !culled(u_modelView * bone.transform))) {
        pos = (bone.transform * vec4(uintBitsToFloat(positionU[gl_VertexID].xyz), 1.0)).xyz;
        ivec3 xyz = ivec3(tail.y << 22, tail.y << 12, tail.y << 2) >> 22;
        normal = normalize(mat3(bone.normal) * (vec3(xyz) / 511.0));
    }
    uvec4 color = uvec4(clamp(u_color, 0.0, 1.0) * 255.0 + 0.5);
    positionColor = uvec4(floatBitsToUint(pos), color.r | (color.g << 8) | (color.b << 16) | (color.a << 24));
    uvOverlayLight = uvec4(positionU[gl_VertexID].w, tail.x, uint(u_packedOverlay), uint(bone.packedLight) & 0x00f000f0u);
    ivec3 n = ivec3(clamp(normal, -1.0, 1.0) * 127.0 + sign(normal) * 0.5);
    packedNormal = (uint(n.x) & 255u) | ((uint(n.y) & 255u) << 8) | ((uint(n.z) & 255u) << 16);
    gl_Position = vec4(pos, 1.0);
}
