package com.revilo.sparks;
import net.minecraft.resources.ResourceLocation;
public final class Platform {public static ResourceLocation id(String id){return ResourceLocation.parse(id);}public static net.minecraft.commands.arguments.ResourceLocationArgument effectArgument(){return net.minecraft.commands.arguments.ResourceLocationArgument.id();}public static String effectValue(com.mojang.brigadier.context.CommandContext<net.minecraft.commands.CommandSourceStack> context){return net.minecraft.commands.arguments.ResourceLocationArgument.getId(context,"effect").toString();}private Platform(){}}
