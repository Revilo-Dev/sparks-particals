package com.revilo.sparks.core;
import java.util.*;
/** Bounded deterministic snapshots make pause, scrubbing and hot editing independent of world ticks. */
public final class PreviewSimulation {
 public record Dot(double x,double y,double z,double size,int color,String sprite,String particle,double alpha,boolean halo){}
 public static List<Dot> snapshot(Effect effect,int tick){var dots=new ArrayList<Dot>();for(var l:effect.layers()){if(!l.enabled()||(!Geometry.aura(l)&&l.rate()==0))continue;int start=Math.max(0,tick-l.lifetime()-2);for(int birth=start;birth<=tick;birth++){if(!effect.loop()&&birth>=effect.duration_ticks())continue;int emissionTick=effect.loop()?birth%effect.duration_ticks():birth;int first=Geometry.first(l,emissionTick),end=first+Geometry.count(l,emissionTick);for(int index=first;index<end;index++){if(dots.size()>=2500)return List.copyOf(dots);int age=tick-birth,life=Geometry.lifetime(l,index);if(age>=life)continue;var p=Geometry.sample(l,index,emissionTick);var velocity=Geometry.velocity(l,index,emissionTick);double vx=velocity.x(),vy=velocity.y(),vz=velocity.z(),x=p.x(),y=p.y(),z=p.z();for(int n=0;n<age;n++){x+=vx;y+=vy;z+=vz;vx*=1-l.drag();vz*=1-l.drag();vy=(vy-l.gravity()+l.buoyancy())*(1-l.drag());}double a=age/(double)life;int color=0;for(int shift:new int[]{0,8,16})color|=(int)(((l.color()>>shift)&255)*(1-a)+((l.end_color()>>shift)&255)*a)<<shift;dots.add(new Dot(x,y,z,l.size()*l.pulseScale(emissionTick),color,l.sprite(),l.particle(),Geometry.aura(l)?.75*(1-a*a):1,Geometry.aura(l)));}}}return List.copyOf(dots);}
 private PreviewSimulation(){}
}
