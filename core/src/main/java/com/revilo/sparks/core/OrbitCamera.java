package com.revilo.sparks.core;
/** Editor-only camera; changing the view never changes exported effect geometry. */
public final class OrbitCamera {
 public record Projection(double x,double y,double depth){}
 private double yaw=.55,pitch=.35,zoom=35,panX,panY;
 public void rotate(double dx,double dy){if(!Double.isFinite(dx)||!Double.isFinite(dy))return;yaw=Math.IEEEremainder(yaw+dx*.012,Math.PI*2);pitch=Math.max(-Math.PI/2,Math.min(Math.PI/2,pitch+dy*.012));}
 public void pan(double dx,double dy){if(Double.isFinite(dx)&&Double.isFinite(dy)){panX+=dx;panY+=dy;}}
 public void zoom(double delta){if(Double.isFinite(delta))zoom=Math.max(5,Math.min(250,zoom*Math.pow(1.12,Math.max(-20,Math.min(20,delta)))));}
 public void reset(){yaw=.55;pitch=.35;zoom=35;panX=panY=0;}
 public Projection project(double x,double y,double z){double right=x*Math.cos(yaw)-z*Math.sin(yaw),forward=x*Math.sin(yaw)+z*Math.cos(yaw);return new Projection(right,y*Math.cos(pitch)-forward*Math.sin(pitch),y*Math.sin(pitch)+forward*Math.cos(pitch));}
 public double scale(){return zoom;}public double panX(){return panX;}public double panY(){return panY;}
}
