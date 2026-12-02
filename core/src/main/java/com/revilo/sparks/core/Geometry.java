package com.revilo.sparks.core;
/** Shared Aura formula follows the user-supplied spawnAuraPulseRing example. */
public final class Geometry {
 public record Point(double x,double y,double z){}
 public static boolean aura(Effect.Layer l){return l.shape().equals("aura");}
 public static double radius(Effect.Layer l,int age){if(!aura(l))return l.radius()*l.pulseScale(age);int phase=Math.floorMod(age,l.pulse_ticks());return l.radius()*phase/(l.pulse_ticks()-1.0);}
 public static int count(Effect.Layer l,int age){return aura(l)?Math.max(24,(int)Math.ceil(radius(l,age)*12)):(int)(Math.floor((age+1)*l.rate()/20)-Math.floor(age*l.rate()/20));}
 public static int first(Effect.Layer l,int age){return aura(l)?0:(int)Math.floor(age*l.rate()/20);}
 public static Point velocity(Effect.Layer l,int index,int age){if(!aura(l))return new Point(0,l.buoyancy(),0);double angle=Math.PI*2*index/count(l,age);return new Point(-Math.sin(angle)*l.spin(),0,Math.cos(angle)*l.spin());}
 public static int lifetime(Effect.Layer l,int index){return aura(l)?Math.max(1,l.lifetime()-3+Math.floorMod(index,7)):l.lifetime();}
 public static Point sample(Effect.Layer l,int index,int age){double t=aura(l)?index/(double)count(l,age):(index%l.points())/(double)l.points(),a=t*Math.PI*2+(aura(l)?0:age*l.spin()),r=radius(l,age);return switch(l.shape()){
 case "aura" -> new Point(Math.cos(a)*r,.05,Math.sin(a)*r);
 case "point" -> new Point(0,0,0);
 case "blade" -> {double b=(t-.5)*Math.PI*1.4+age*l.spin();yield new Point(Math.cos(b)*r,Math.sin(b)*r,0);}
 case "sphere" -> {double y=1-2*(t+.5/l.points()),s=Math.sqrt(Math.max(0,1-y*y)),b=index*2.399963;yield new Point(Math.cos(b)*s*r,y*r,Math.sin(b)*s*r);}
 case "beam","trail" -> new Point(0,0,t*r*2);
 case "helix" -> new Point(Math.cos(a)*r,t*r*2,Math.sin(a)*r);
 case "cone" -> new Point(Math.cos(a)*r*t,t*r,Math.sin(a)*r*t);
 case "disc" -> new Point(Math.cos(a)*r*Math.sqrt(t),0,Math.sin(a)*r*Math.sqrt(t));
 default -> new Point(Math.cos(a)*r,0,Math.sin(a)*r);};}
 private Geometry(){}
}
