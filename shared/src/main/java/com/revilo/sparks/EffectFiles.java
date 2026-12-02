package com.revilo.sparks;
import com.google.gson.*;
import com.revilo.sparks.core.Effect;
import java.nio.file.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
public final class EffectFiles {
 public static final Gson JSON=new GsonBuilder().setPrettyPrinting().create();
 public static Effect decode(String text){if(text.length()>131072)throw new IllegalArgumentException("Effect exceeds 128 KiB");int depth=0;boolean quoted=false,escaped=false;for(char ch:text.toCharArray()){if(escaped){escaped=false;continue;}if(ch==92&&quoted){escaped=true;continue;}if(ch==34){quoted=!quoted;continue;}if(!quoted){if(ch==123||ch==91){if(++depth>32)throw new IllegalArgumentException("JSON depth exceeds 32");}else if(ch==125||ch==93)depth--;}}try{JsonObject o=JsonParser.parseString(text).getAsJsonObject();for(String key:o.keySet())if(!java.util.Set.of("schema_version","duration_ticks","loop","layers").contains(key))throw new IllegalArgumentException("Unknown field: "+key);for(var element:o.getAsJsonArray("layers")){var layer=element.getAsJsonObject();if(!layer.has("sprite"))layer.addProperty("sprite","");if(!layer.has("pulse_amplitude"))layer.addProperty("pulse_amplitude",0);if(!layer.has("pulse_speed"))layer.addProperty("pulse_speed",0);if(!layer.has("pulse_ticks"))layer.addProperty("pulse_ticks",40);var expected=java.util.Arrays.stream(Effect.Layer.class.getRecordComponents()).map(java.lang.reflect.RecordComponent::getName).collect(java.util.stream.Collectors.toSet());if(!layer.keySet().equals(expected))throw new IllegalArgumentException("layers fields must be exactly "+expected); }return JSON.fromJson(o,Effect.class);}catch(RuntimeException ex){throw new IllegalArgumentException("Invalid effect: "+ex.getMessage(),ex);}}
 public static Path path(Path base,String name){if(!name.matches("[a-z0-9_-]{1,64}"))throw new IllegalArgumentException("Name must contain 1..64 lowercase letters, digits, - or _");return base.resolve(name+".json");}
 public static void save(Path base,String name,Effect effect)throws IOException{Files.createDirectories(base);Path dest=path(base,name),tmp=Files.createTempFile(base,"sparks-",".tmp");try{Files.writeString(tmp,JSON.toJson(effect),StandardCharsets.UTF_8);Files.move(tmp,dest,StandardCopyOption.REPLACE_EXISTING);}finally{Files.deleteIfExists(tmp);}}
 public static Effect load(Path base,String name)throws IOException{Path file=path(base,name);if(Files.size(file)>131072)throw new IOException("Effect exceeds 128 KiB");return decode(Files.readString(file));}
 private EffectFiles(){}
}
