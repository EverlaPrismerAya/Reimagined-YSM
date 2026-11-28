uniform bool silhouetteMaskEnabled, silhouetteAtlas;
uniform sampler2D silhouetteMask;
uniform vec4 silhouetteViewport;
uniform mat4 silhouetteProjection;
bool rysmOutlineMasked() {
    if(!silhouetteMaskEnabled)return false;
    vec2 uv;
    if(silhouetteAtlas) {vec4 p=silhouetteProjection*vec4(position,1);uv=p.xy/p.w*.5+.5;}
    else uv=(gl_FragCoord.xy-silhouetteViewport.xy)/silhouetteViewport.zw;
    return texture(silhouetteMask,uv).r>.5;
}
