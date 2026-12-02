package com.revilo.sparks.core;
import java.util.*;
/** Atomic document operations used by editor actions and undo snapshots. */
public final class DocumentEdits {
 private static Effect with(Effect e,List<Effect.Layer> layers){return new Effect(e.schema_version(),e.duration_ticks(),e.loop(),layers);}
 public static Effect removeLayer(Effect e,int index){var layers=new ArrayList<>(e.layers());layers.remove(index);return with(e,layers);}
 private static Effect.Layer copy(Effect.Layer l,int start,int end,String sprite){return new Effect.Layer(l.shape(),l.particle(),start,end,l.radius(),l.points(),l.rate(),l.lifetime(),l.size(),l.gravity(),l.buoyancy(),l.drag(),l.spin(),l.enabled(),sprite,l.pulse_amplitude(),l.pulse_speed(),l.pulse_ticks());}
 public static Effect removeSprite(Effect e,String sprite){return with(e,e.layers().stream().map(l->l.sprite().equals(sprite)?copy(l,l.color(),l.end_color(),""):l).toList());}
 public static Effect color(Effect e,int selected,boolean global,int start,int end){var layers=new ArrayList<>(e.layers());for(int i=0;i<layers.size();i++)if(global||i==selected)layers.set(i,copy(layers.get(i),start,end,layers.get(i).sprite()));return with(e,layers);}
 private DocumentEdits(){}
}
