package com.revilo.sparks;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.particles.*;
import net.neoforged.neoforge.registries.*;
public final class ModParticles {
 public static final DeferredRegister<ParticleType<?>> TYPES=DeferredRegister.create(Registries.PARTICLE_TYPE,"sparks");
 public static final DeferredHolder<ParticleType<?>,SimpleParticleType> LIGHT=TYPES.register("fire_aura_ember_light",()->new SimpleParticleType(false));
 public static final DeferredHolder<ParticleType<?>,SimpleParticleType> MID=TYPES.register("fire_aura_ember_mid",()->new SimpleParticleType(false));
 public static final DeferredHolder<ParticleType<?>,SimpleParticleType> DARK=TYPES.register("fire_aura_ember_dark",()->new SimpleParticleType(false));
 private ModParticles(){}
}
