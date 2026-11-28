// Injected only into the GPU variants; geometry and adjacency remain GPU resident.
in vec3 position;
in vec3 normal;
flat in uint surfaceCube;
struct SurfaceSolid {vec4 planes[6];vec4 lo;vec4 hi;ivec4 meta;};
layout(std430,binding=4) readonly buffer SurfaceBlock {SurfaceSolid solids[];};
struct SurfaceBvhNode {vec4 lo;vec4 hi;ivec4 links;ivec4 info;};
layout(std430,binding=5) readonly buffer SurfaceNeighbors {SurfaceBvhNode surfaceTree[];};
uniform bool surfaceClipping;
uniform int solidCount;
bool rysmInsideSolid(int other,vec3 unitNormal) {
    if(other==int(surfaceCube))return false;
    SurfaceSolid s=solids[other];
    if(s.meta.z==0 || s.meta.y!=solids[surfaceCube].meta.y)return false;
    if(any(lessThan(position,s.lo.xyz-vec3(1e-6))) || any(greaterThan(position,s.hi.xyz+vec3(1e-6))))return false;
    for(int i=0;i<6;i++) {
        vec4 plane=s.planes[i];
        float epsilon=dot(plane.xyz,unitNormal)>.999 && uint(other)>surfaceCube?-1e-6:1e-6;
        if(dot(plane.xyz,position)-plane.w>epsilon)return false;
    }
    return true;
}
bool rysmInterior() {
    if(!surfaceClipping || surfaceCube==0xffffffffu)return false;
    vec3 unitNormal=normalize(normal);
    // Small groups cost less to scan than to refit and traverse a BVH.
    if(solidCount<=8) {
        for(int other=0;other<solidCount;other++)if(rysmInsideSolid(other,unitNormal))return true;
        return false;
    }
    int node=floatBitsToInt(solids[surfaceCube].lo.w);int end=surfaceTree[node].links.z;
    while(node<end) {
        SurfaceBvhNode n=surfaceTree[node];
        if(any(lessThan(position,n.lo.xyz-vec3(1e-6))) || any(greaterThan(position,n.hi.xyz+vec3(1e-6)))) {node=n.links.z;continue;}
        int other=n.links.w;
        if(other<0){node=n.links.x;continue;}
        node=n.links.z;
        if(rysmInsideSolid(other,unitNormal))return true;
    }
    return false;
}
