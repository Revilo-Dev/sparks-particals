package com.revilo.sparks;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.core.particles.DustParticleOptions;
/** Independently recreated from the Aura behavior/code supplied in the chat. */
public final class AuraEmberParticle extends DustParticle {
 public AuraEmberParticle(ClientLevel level,double x,double y,double z,double vx,double vy,double vz,DustParticleOptions options,SpriteSet sprites,boolean managed){super(level,x,y,z,vx,vy,vz,options,sprites);xd=vx;yd=vy;zd=vz;gravity=0;friction=managed?1:.88f;lifetime=9+random.nextInt(7);quadSize=options.getScale();alpha=.75f;}
 @Override public float getQuadSize(float partial){return quadSize;}
 @Override public void tick(){double px=x,pz=z,speed=Math.hypot(xd,zd);super.tick();if(isAlive()){if(speed>.003&&Math.hypot(x-px,z-pz)<speed*.35){remove();return;}float t=age/(float)lifetime;alpha=.75f*(1-t*t);}}
 @Override public void extract(net.minecraft.client.renderer.state.level.QuadParticleRenderState state,net.minecraft.client.Camera camera,float partial){float size=quadSize,opacity=alpha;try{quadSize=size*2.3f;alpha=opacity*.16f;super.extract(state,camera,partial);quadSize=size;alpha=opacity;super.extract(state,camera,partial);}finally{quadSize=size;alpha=opacity;}}
 @Override protected int getLightCoords(float partial){return 0xF000F0;}
 @Override public SingleQuadParticle.Layer getLayer(){return SingleQuadParticle.Layer.TRANSLUCENT;}
 public static DustParticleOptions options(int color,float size){return new DustParticleOptions(color,size);}
}
