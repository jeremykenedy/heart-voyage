attribute vec3 path;
attribute vec3 data;
uniform float t, course, density, palette;
uniform vec2 resolution;
varying highp vec3 uv;
varying mediump vec3 tint;
varying mediump vec3 optics;

vec3 color(float u) {
    if(palette<.5) return mix(vec3(.21,.064,1.),vec3(1.,.023,.32),u);
    if(palette<1.5) return mix(vec3(.86,.005,.085),vec3(1.,.145,.025),u);
    return mix(vec3(.16,.19,1.),vec3(.014,1.,.88),u);
}
mat2 turn(float a){
    float c=cos(a),s=sin(a);
    return mat2(c,s,-s,c);
}
void main(){
    float aspect=resolution.x/resolution.y;
    uv=data;
    optics=vec3(0.);
    tint=color(.5);
    if(data.z<-.5) {
        uv.xy=path.xy*vec2(aspect,1.);
        gl_Position=vec4(path.xy,0.,1.);
        return;
    }
    float travel=t*1.05;
    float stepZ=1.39-.285*density;
    float z=mod(path.z*stepZ-travel,stepZ*24.);
    float key=path.z*1.570796;
    vec2 point=path.xy;
    if(data.z>.5){
        z=mod(path.z-travel*(.78+.32*data.z),24.);
        point+=vec2(.09*sin(path.z+t*.54),.11*cos(11.*path.x+t*.41));
        key=path.z;
    }
    vec2 bend=vec2(.146*sin(.41*t+z*.24),.097*cos(.38*t+z*.31));
    float roll=course*(.155*sin(z*.37+.5*t)+.10*sin(.7*t));
    vec2 projected=turn(roll)*point;
    float fade=(1.-smoothstep(5.,19.,z))*smoothstep(.21,.51,z);
    tint=color(.5+.5*sin(key+.74*t+point.x*1.86+point.y*.61));
    optics=vec3(fade,z,key);
    if(data.z>.5){
        vec2 size=vec2(.026+.034*fract(key*41.),.031+.050*fract(key*41.));
        if(data.z>1.75)size=vec2(.134);
        projected+=turn(atan(point.y,point.x)-1.5708)*(size*data.xy);
        optics.x*=smoothstep(.35,1.7,z)*(.62+.38*sin(key*18.+t*2.4));
    }
    if(data.z<.5){
        float a=data.y*6.2831853;
        optics=vec3(fade*(.43+.81/(1.+.0324*z*z)),sin(a*3.+key+t*.54),sin(a*2.+t*.44+key));
    }
    vec2 xy=projected*2.62+bend*z*course;
    gl_Position=vec4(xy/vec2(aspect,1.),0.,max(.045,z));
}
