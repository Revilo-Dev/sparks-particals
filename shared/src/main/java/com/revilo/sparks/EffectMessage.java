package com.revilo.sparks;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
public record EffectMessage(String instance,String json,double x,double y,double z,boolean stop) implements CustomPacketPayload {
 public static final Type<EffectMessage> TYPE=new Type<>(Platform.id("sparks:effect"));
 public static final StreamCodec<RegistryFriendlyByteBuf,EffectMessage> CODEC=StreamCodec.of((b,p)->{b.writeUtf(p.instance,64);b.writeUtf(p.json,131072);b.writeDouble(p.x);b.writeDouble(p.y);b.writeDouble(p.z);b.writeBoolean(p.stop);},b->new EffectMessage(b.readUtf(64),b.readUtf(131072),b.readDouble(),b.readDouble(),b.readDouble(),b.readBoolean()));
 @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
}
