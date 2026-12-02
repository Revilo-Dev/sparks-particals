package com.revilo.sparks;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
public final class AuraProviders {
 public static void register(RegisterParticleProvidersEvent event){
  event.registerSpriteSet(ModParticles.LIGHT.get(),sprites->(type,level,x,y,z,vx,vy,vz,random)->new AuraEmberParticle(level,x,y,z,vx,vy,vz,AuraEmberParticle.options(0xFFB829,.065f),sprites,false));
  event.registerSpriteSet(ModParticles.MID.get(),sprites->(type,level,x,y,z,vx,vy,vz,random)->new AuraEmberParticle(level,x,y,z,vx,vy,vz,AuraEmberParticle.options(0xF56308,.05f),sprites,false));
  event.registerSpriteSet(ModParticles.DARK.get(),sprites->(type,level,x,y,z,vx,vy,vz,random)->new AuraEmberParticle(level,x,y,z,vx,vy,vz,AuraEmberParticle.options(0x9E2101,.04f),sprites,false));
 }
 private AuraProviders(){}
}
