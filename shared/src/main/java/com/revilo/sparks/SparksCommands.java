package com.revilo.sparks;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
import java.util.function.Predicate;
public final class SparksCommands {
 public static void register(CommandDispatcher<CommandSourceStack> dispatcher,Predicate<CommandSourceStack> permission){
  dispatcher.register(Commands.literal("sparks").requires(permission)
   .then(Commands.literal("play").then(Commands.argument("effect",Platform.effectArgument()).executes(c->spawn(c.getSource(),Platform.effectValue(c),c.getSource().getPosition()))))
   .then(Commands.literal("particle")
    .then(Commands.literal("spawn").executes(c->spawn(c.getSource(),"sparks:aura",c.getSource().getPosition()))
     .then(Commands.argument("effect",Platform.effectArgument()).executes(c->spawn(c.getSource(),Platform.effectValue(c),c.getSource().getPosition()))
      .then(Commands.argument("position",Vec3Argument.vec3()).executes(c->spawn(c.getSource(),Platform.effectValue(c),Vec3Argument.getVec3(c,"position"))))))
    .then(Commands.literal("clear").executes(c->{SparksEffects.clear(c.getSource().getLevel());c.getSource().sendSuccess(()->Component.literal("Cleared Sparks particles and emitters in this dimension"),false);return 1;}))));
 }
 private static int spawn(CommandSourceStack source,String id,Vec3 position){try{var handle=SparksEffects.play(source.getLevel(),id,position);source.sendSuccess(()->Component.literal("Spawned "+id+" ("+handle.id()+")"),false);return 1;}catch(Exception e){source.sendFailure(Component.literal(e.getMessage()==null?"Unable to spawn effect":e.getMessage()));return 0;}}
 private SparksCommands(){}
}
