package com.revilo.sparks;
import net.minecraft.resources.Identifier;
public final class Platform {public static Identifier id(String id){return Identifier.parse(id);}public static net.minecraft.commands.arguments.IdentifierArgument effectArgument(){return net.minecraft.commands.arguments.IdentifierArgument.id();}public static String effectValue(com.mojang.brigadier.context.CommandContext<net.minecraft.commands.CommandSourceStack> context){return net.minecraft.commands.arguments.IdentifierArgument.getId(context,"effect").toString();}private Platform(){}}
