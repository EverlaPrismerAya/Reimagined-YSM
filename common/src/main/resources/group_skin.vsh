#version 430 core
layout(location=0) in vec3 Position;
layout(location=1) in vec2 UV0;
layout(location=2) in vec4 Normal;
layout(location=3) in uint BoneId;
layout(location=4) in float Cullable;
layout(location=5) in uint CubeId;
struct BoneData {mat4 transform;mat4 normal;ivec4 flags;};
layout(std430,binding=0) readonly buffer BoneBlock {BoneData bones[];};
uniform mat4 Projection;
uniform vec4 color;
uniform samplerBuffer atlasLayout;
uniform int atlasSize,atlasTriangles,atlasBand;
uniform bool materialPass;
uniform int outlineSteps;
uniform vec2 outlinePixelStep;
out vec3 position;
out vec2 uv;
out vec4 vertexColor;
out vec3 normal;
flat out uint surfaceCube;
flat out uint cullable;
void main() {
    BoneData b=bones[BoneId];
    position=(b.transform*vec4(Position,1)).xyz;
    normal=normalize(mat3(b.normal)*Normal.xyz);
    uv=UV0;vertexColor=color;
    surfaceCube=CubeId;cullable=uint(Cullable);
    gl_Position=Projection*vec4(position,1);
    if(materialPass) {
        int triangle=gl_VertexID/3+atlasBand*atlasTriangles;
        int corner=gl_VertexID%3;
        vec4 mapping=texelFetch(atlasLayout,triangle);
        vec2 pixel=mapping.x<0?vec2(corner==1?-mapping.x-2:0,corner==2?mapping.y-2:0):UV0*mapping.xy;
        gl_Position=vec4((pixel+mapping.zw)/float(atlasSize)*2-1,0,1);
    }
    if(outlineSteps>0 && !materialPass) {
        int side=outlineSteps*2+1;int offset=gl_InstanceID;int center=outlineSteps*side+outlineSteps;
        if(offset>=center)offset++;
        gl_Position.xy+=vec2(offset%side-outlineSteps,offset/side-outlineSteps)*outlinePixelStep*gl_Position.w;
        gl_Position.z+=.00001*gl_Position.w;
    }
    if(b.flags.y!=0) gl_Position=vec4(2,2,2,1);
}
