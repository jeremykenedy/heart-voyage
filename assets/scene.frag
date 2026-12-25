precision highp float;
uniform float brightness,t,course,palette;
varying highp vec3 uv;
varying mediump vec3 tint;
varying mediump vec3 optics;
float falloff(float r){return 1./(1.+r*r);}
float hash(vec2 p){
    vec3 h=fract(p.xyx*.1031);
    h+=dot(h,h.yzx+33.33);
    return fract((h.x+h.y)*h.z);
}
void main(){
    vec3 c;
    if(uv.z<-.5){
        vec2 q=uv.xy-course*vec2(.11*sin(.41*t),.075*cos(.38*t));
        float r=length(q);
        float a=atan(q.y,q.x);
        float rays=sin(12.*a+.5*t)*sin(31.*a-1.8*r+.28*t);
        float haze=.018+(.13+.032*rays)*falloff(r*1.7);
        c=vec3(.008,.003,.023)+tint*haze;
        c+=.007*(hash(gl_FragCoord.xy)-.5);
    }else if(uv.z<.5){
        float x=uv.x;

        float v=optics.y;
        float k=abs(x);
        float w=1.-smoothstep(.69,1.,k);
        float rim=falloff((k-.212)*96.);
        float reflection=falloff((x-.083*v)*54.);
        float groove=falloff((k-.37)*94.);
        float gold=falloff((k-.465)*114.);
        float hot=falloff(optics.z*8.);
        float cut=1.-smoothstep(.19,.222,k);
        vec3 shell=mix(tint,vec3(1.),.22);
        c=tint*(.24*falloff(k*5.)+.072*falloff(k*2.));
        c+=shell*(rim*.78+groove*.28+gold*.17);
        c+=cut*(tint*(.35+.56*reflection)+vec3(.26,.17,.21)*reflection);
        c+=vec3(1.,.63,.87)*(reflection*.63+rim*.27)*(.46+hot);
        c+=tint*hot*.4*falloff(x*7.);
        c*=w*optics.x;
    }else{
        vec2 p=uv.xy;
        float r=length(p);
        float f=falloff(5.*r);
        float core=1.-smoothstep(.04,.23,r);
        if(uv.z>1.75){
            f+=.19*falloff(p.x*48.)+.19*falloff(p.y*48.);
            core=falloff(r*17.);
        }
        c=(tint*f*1.3+core*vec3(1.,.84,.97))*optics.x*(1.-smoothstep(.52,1.,r));
    }
    gl_FragColor=vec4(c*brightness,1.);
}
