struct BoneData {
    mat4 transform;
    mat4 normal;
    int  packedLight;
    int  isHidden;
    int  pad0;
    int  pad1;
};

#if __VERSION__ >= 430
layout(std430, binding = 0) readonly buffer BoneBlock {
    BoneData bones[];
};
BoneData readBone(uint id) {
    return bones[id];
}
#else
// The native record is two column-major matrices followed by four integer words.
// Fetch as unsigned integers to preserve the bit patterns of packed light and visibility.
uniform usamplerBuffer boneTable;

vec4 columnAt(int address) {
    return uintBitsToFloat(texelFetch(boneTable, address));
}

BoneData readBone(uint id) {
    int i = int(id) * 9;
    mat4 transform = mat4(columnAt(i), columnAt(i+1), columnAt(i+2), columnAt(i+3));
    mat4 normal = mat4(columnAt(i+4), columnAt(i+5), columnAt(i+6), columnAt(i+7));
    ivec4 flags = ivec4(texelFetch(boneTable, i+8));
    return BoneData(transform, normal, flags.x, flags.y, flags.z, flags.w);
}
#endif
