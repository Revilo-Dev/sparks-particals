package com.revilo.sparks;
import net.neoforged.fml.common.Mod;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.arguments.StringArgumentType;
@Mod("sparks")
public final class SparksMod {
 public SparksMod(IEventBus bus){ModParticles.TYPES.register(bus);bus.addListener(this::network);NeoForge.EVENT_BUS.addListener(this::commands);if(FMLEnvironment.getDist()==Dist.CLIENT){SparksClient.initialize();bus.addListener(AuraProviders::register);}}
 private void network(RegisterPayloadHandlersEvent e){e.registrar("1").playToClient(EffectMessage.TYPE,EffectMessage.CODEC,(p,c)->c.enqueueWork(()->SparksClient.receive(p)));}
 private void commands(RegisterCommandsEvent e){SparksCommands.register(e.getDispatcher(),Commands.hasPermission(Commands.LEVEL_GAMEMASTERS));}
}
