package com.revilo.sparks;
import com.revilo.sparks.core.Effect;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import java.util.UUID;
/** Server-thread API. Definitions come from data packs or a bundled mod resource. */
public final class SparksEffects {
 public record Handle(ServerLevel level,String id){public void stop(){for(var player:level.players())PacketDistributor.sendToPlayer(player,new EffectMessage(id,"",0,0,0,true));}}
 public static Handle play(ServerLevel level,String effectId,Vec3 at){try{var id=Platform.id(effectId);var file=Platform.id(id.getNamespace()+":sparks/effects/"+id.getPath()+".json");var resource=level.getServer().getResourceManager().getResource(file).orElseThrow(()->new IllegalArgumentException("Missing effect "+effectId));try(var reader=resource.openAsReader()){StringBuilder text=new StringBuilder();char[] buf=new char[4096];int n;while((n=reader.read(buf))!=-1){text.append(buf,0,n);if(text.length()>131072)throw new IllegalArgumentException("Effect too large");}return play(level,EffectFiles.decode(text.toString()),at);}}catch(java.io.IOException e){throw new IllegalArgumentException("Cannot load "+effectId,e);}}
 public static Handle play(ServerLevel level,Effect effect,Vec3 at){String id=UUID.randomUUID().toString(),json=EffectFiles.JSON.toJson(effect);for(var player:level.players())PacketDistributor.sendToPlayer(player,new EffectMessage(id,json,at.x,at.y,at.z,false));return new Handle(level,id);}
 public static void clear(ServerLevel level){for(var player:level.players())PacketDistributor.sendToPlayer(player,new EffectMessage("*","",0,0,0,true));}
 private SparksEffects(){}
}
