package com.revilo.sparks;
import com.revilo.sparks.core.*;
import java.nio.file.*;
import java.util.*;
/** Executable contract checks, without a game window or test-framework dependency. */
public final class EffectChecks {
 private static void require(boolean condition,String message){if(!condition)throw new AssertionError(message);}
 private static void rejects(Runnable action){try{action.run();}catch(IllegalArgumentException expected){return;}throw new AssertionError("Invalid data was accepted");}
 public static void main(String[] args)throws Exception{
  for(String shape:List.of("aura","point","ring","blade","sphere","cone","helix","beam","disc","orbit","trail")){
   Effect e=Effect.preset(shape);String json=EffectFiles.JSON.toJson(e);require(e.equals(EffectFiles.decode(json)),"JSON round trip: "+shape);
   for(int i=0;i<e.layers().getFirst().points();i++){var p=Geometry.sample(e.layers().getFirst(),i,20);require(Double.isFinite(p.x()+p.y()+p.z()),"Non-finite geometry");}
  }
  var aura=Effect.aura();require(aura.loop()&&aura.layers().size()==1,"Aura preset lost its mid-ember loop");
  require(aura.equals(EffectFiles.decode(EffectFiles.JSON.toJson(aura))),"Aura preset did not round-trip");
  var auraLayer=aura.layers().getFirst();var p0=Geometry.sample(auraLayer,0,0);var p15=Geometry.sample(auraLayer,0,15);
  require(Math.abs(Math.hypot(p0.x(),p0.z())-Math.hypot(p15.x(),p15.z()))>.01,"Aura radius does not pulse");
  require(p15.y()==.05,"Aura ring is not at ground offset .05");
  for(int age=0;age<40;age++){double radius=Geometry.radius(auraLayer,age);int points=Math.max(24,(int)Math.ceil(radius*12));require(Geometry.count(auraLayer,age)==points,"Aura point count differs from supplied formula");for(int i=0;i<points;i++){double angle=2*Math.PI*i/points;var pos=Geometry.sample(auraLayer,i,age);var vel=Geometry.velocity(auraLayer,i,age);require(Math.abs(pos.x()-Math.cos(angle)*radius)<1e-9&&Math.abs(pos.z()-Math.sin(angle)*radius)<1e-9,"Aura circular positions differ");require(Math.abs(vel.x()+Math.sin(angle)*.11)<1e-9&&Math.abs(vel.z()-Math.cos(angle)*.11)<1e-9&&vel.y()==0,"Aura tangential velocity differs");require(Math.abs(pos.x()*vel.x()+pos.z()*vel.z())<1e-9,"Aura motion is not tangential");}}
  require(Math.abs(Geometry.radius(auraLayer,39)-auraLayer.radius())<1e-9&&Geometry.radius(auraLayer,40)==0,"Aura expansion does not reach max radius and restart");
  var paletteEffect=new Effect(1,40,true,List.of(auraLayer,auraLayer,auraLayer));
  var removed=DocumentEdits.removeLayer(Effect.preset("ring"),0);require(removed.layers().isEmpty(),"Last layer cannot be deleted");
  require(PreviewSimulation.snapshot(removed,10).isEmpty(),"Empty effect still renders");
  require(removed.equals(EffectFiles.decode(EffectFiles.JSON.toJson(removed))),"Empty document cannot save/reopen");
  var one=DocumentEdits.color(paletteEffect,1,false,0x112233,0x445566);require(one.layers().get(0).equals(aura.layers().get(0))&&one.layers().get(1).color()==0x112233,"Per-layer colors leaked to other layers");
  var all=DocumentEdits.color(aura,0,true,0x123456,0xABCDEF);require(all.layers().stream().allMatch(l->l.color()==0x123456&&l.end_color()==0xABCDEF),"Global colors did not reach every layer");
  require(all.layers().getFirst().pulse_amplitude()==auraLayer.pulse_amplitude(),"Color edits destroyed animation");
  require(DocumentEdits.removeSprite(aura,"minecraft:generic_0").layers().stream().allMatch(l->l.sprite().isEmpty()),"Sprite removal left references");
  require(DocumentEdits.removeSprite(aura,"minecraft:unassigned").equals(aura),"Removing unused sprite changed effect");
  var camera=new OrbitCamera();
  var original=camera.project(1,2,3);
  camera.rotate(80,50);
  require(!original.equals(camera.project(1,2,3)),"Camera drag did not change projection");
  camera.pan(12,-9);require(camera.panX()==12&&camera.panY()==-9,"Camera pan did not move");
  camera.zoom(100000);require(camera.scale()<=250,"Camera zoom exceeded maximum");
  camera.zoom(-100000);require(camera.scale()>=5,"Camera zoom exceeded minimum");
  camera.rotate(0,100000);var top=camera.project(0,1,0);
  require(Math.abs(top.y())<1e-9,"Top view does not reach vertical angle");
  camera.reset();require(original.equals(camera.project(1,2,3))&&camera.panX()==0&&camera.panY()==0&&camera.scale()==35,"Camera reset failed");
  var previewEffect=Effect.preset("ring");
  var frame=PreviewSimulation.snapshot(previewEffect,15);
  require(!frame.isEmpty(),"Embedded preview is empty during emission");
  require(frame.equals(PreviewSimulation.snapshot(previewEffect,15)),"Pause/scrub snapshot is not deterministic");
  require(!frame.equals(PreviewSimulation.snapshot(previewEffect,25)),"Preview does not advance");
  require(PreviewSimulation.snapshot(previewEffect,100).isEmpty(),"Expired preview particles remain");
  var legacy=EffectFiles.JSON.toJsonTree(previewEffect).getAsJsonObject();
  legacy.getAsJsonArray("layers").get(0).getAsJsonObject().remove("sprite");
  require(EffectFiles.decode(legacy.toString()).layers().getFirst().sprite().isEmpty(),"Legacy effects lost compatibility");
  var custom=EffectFiles.JSON.toJsonTree(previewEffect).getAsJsonObject();
  custom.getAsJsonArray("layers").get(0).getAsJsonObject().addProperty("sprite","minecraft:flame");
  var withSprite=EffectFiles.decode(custom.toString());
  require(EffectFiles.decode(EffectFiles.JSON.toJson(withSprite)).equals(withSprite),"Selected sprite did not round trip");
  require(PreviewSimulation.snapshot(withSprite,10).stream().allMatch(d->d.sprite().equals("minecraft:flame")),"Preview ignores selected sprite");
  String json=EffectFiles.JSON.toJson(Effect.preset("ring"));
  rejects(()->EffectFiles.decode(json.replace("\"schema_version\": 1","\"schema_version\": 2")));
  rejects(()->EffectFiles.decode(json.replace("\"points\": 64","\"points\": 0")));
  rejects(()->EffectFiles.decode(json.replace("\"rate\": 120.0","\"rate\": 999999")));
  rejects(()->EffectFiles.decode(json.replace("\"shape\": \"ring\"","\"shape\": \"unknown\"")));
  rejects(()->EffectFiles.decode(json.replace("\"shape\": \"ring\"","\"unexpected\": 0, \"shape\": \"ring\"")));
  rejects(()->EffectFiles.path(Path.of("."),"../escape"));
  Path dir=Files.createTempDirectory("sparks-contract-");try{EffectFiles.save(dir,"test",Effect.preset("blade"));require(EffectFiles.load(dir,"test").equals(Effect.preset("blade")),"Saved effect differs");}finally{Files.deleteIfExists(dir.resolve("test.json"));Files.delete(dir);}
  System.out.println("Sparks contract checks passed: geometry, round-trip, malformed data, file IO and path containment");
 }
}
