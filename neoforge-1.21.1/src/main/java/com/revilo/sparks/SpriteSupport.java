package com.revilo.sparks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.particle.*;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.RandomSource;
import java.util.*;
public final class SpriteSupport {
 public static boolean simple(String id){return net.minecraft.core.registries.BuiltInRegistries.PARTICLE_TYPE.get(Platform.id(id)) instanceof net.minecraft.core.particles.SimpleParticleType;}
 public static TextureAtlasSprite sprite(String id){var mc=Minecraft.getInstance();return ((net.minecraft.client.renderer.texture.TextureAtlas)mc.getTextureManager().getTexture(net.minecraft.client.renderer.texture.TextureAtlas.LOCATION_PARTICLES)).getSprite(Platform.id(id));}
 public static String defaultSprite(String particle){try{var id=Platform.id(particle);var resource=Minecraft.getInstance().getResourceManager().getResource(Platform.id(id.getNamespace()+":particles/"+id.getPath()+".json"));if(resource.isPresent())try(var reader=resource.get().openAsReader()){return com.google.gson.JsonParser.parseReader(reader).getAsJsonObject().getAsJsonArray("textures").get(0).getAsString();}}catch(Exception ignored){}return "minecraft:generic_0";}
 public static Particle create(DustParticleOptions options,double x,double y,double z,double vy,String id,boolean aura){var mc=Minecraft.getInstance();var sprite=sprite(id);var set=new SpriteSet(){public TextureAtlasSprite get(int age,int max){return sprite;}public TextureAtlasSprite get(RandomSource random){return sprite;}};Particle particle=aura?new AuraEmberParticle(mc.level,x,y,z,0,vy,0,options,set,true):new SpriteDust(mc.level,x,y,z,0,vy,0,options,set);mc.particleEngine.add(particle);return particle;}
 private static final class SpriteDust extends DustParticle {SpriteDust(net.minecraft.client.multiplayer.ClientLevel level,double x,double y,double z,double vx,double vy,double vz,DustParticleOptions options,SpriteSet sprites){super(level,x,y,z,vx,vy,vz,options,sprites);}}
 public static void screen(net.minecraft.client.gui.screens.Screen screen){Minecraft.getInstance().setScreen(screen);}
 private SpriteSupport(){}
}
