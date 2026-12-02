package com.revilo.sparks;

import com.google.gson.*;
import com.revilo.sparks.core.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.*;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import java.nio.file.Path;
import java.util.*;
import java.util.function.DoubleConsumer;

/** Widget and document logic shared by both Minecraft rendering adapters. */
public abstract class EditorScreenBase extends Screen {
    public interface Canvas {
        void fill(int x,int y,int right,int bottom,int color);
        void text(String text,int x,int y,int color);
        void sprite(String id,int x,int y,int size,int color);
        void clip(int x,int y,int right,int bottom);
        void unclip();
    }
    private enum Tab { PRESETS, PARTICLES, SPRITES, LAYERS, EDIT, COLORS }
    private Effect effect=Effect.preset("ring"),savedEffect=Effect.empty();
    private boolean globalColors;
    private final Deque<Effect> undo=new ArrayDeque<>(),redo=new ArrayDeque<>();
    private Tab tab=Tab.EDIT;
    private String project="my_effect",query="",status="Ready",lastEdit="";
    private int selected,page,tick,side,leftWidth,viewportBottom;
    private boolean playing=true,dirty,addParticle;
    private long lastChange;
    private final OrbitCamera camera=new OrbitCamera();
    private boolean cameraDragging,cameraPanning;
    private ValueSlider timeline;
    private List<String> particles=List.of(),sprites=List.of();
    private List<PreviewSimulation.Dot> dots=List.of();
    private boolean snapshotDirty=true;
    protected EditorScreenBase(){super(Component.literal("Sparks Studio"));}
    private Path folder(String type){return minecraft.gameDirectory.toPath().resolve("sparks").resolve(type);}
    private Effect.Layer layer(){if(effect.layers().isEmpty()){selected=0;return Effect.preset("ring").layers().getFirst();}selected=Math.max(0,Math.min(selected,effect.layers().size()-1));return effect.layers().get(selected);}
    private void button(String title,int x,int y,int w,Runnable action){
        addRenderableWidget(Button.builder(Component.literal(title),b->{try{action.run();}catch(Exception e){status=e.getMessage();}}).bounds(x,y,w,20).build());
    }
    @Override protected void init(){catalog();rebuild();}
    private void rebuild(){
        clearWidgets();side=Math.min(270,Math.max(212,width/2));leftWidth=width-side-18;viewportBottom=height-90;
        EditBox name=addRenderableWidget(new EditBox(font,12,9,Math.max(40,leftWidth-104),20,Component.literal("Project name")));
        name.setMaxLength(64);name.setValue(project);name.setResponder(s->project=s);
        button("Save",12,36,42,()->save(false));button("Open",58,36,42,this::open);button("Export",104,36,48,()->save(true));
        int cw=(leftWidth-16)/4;
        button("Play",12,height-80,cw,()->{if(tick>=endTick())tick=0;playing=true;snapshotDirty=true;});
        button("Pause",16+cw,height-80,cw,()->playing=false);button("Restart",20+2*cw,height-80,cw,()->{tick=0;playing=true;snapshotDirty=true;});
        button("Undo",leftWidth-88,9,44,()->history(false));button("Redo",leftWidth-40,9,44,()->history(true));
        button(effect.loop()?"Loop: on":"Loop: off",24+3*cw,height-80,cw,()->{replace(new Effect(1,effect.duration_ticks(),!effect.loop(),effect.layers()),"loop");rebuild();});
        timeline=addRenderableWidget(new ValueSlider(12,height-54,leftWidth-4,"Time",0,endTick(),tick,true,v->{tick=(int)v;playing=false;snapshotDirty=true;}));
        button("Discard",12,height-30,54,this::discard);
        int sx=leftWidth+20,tw=(side-8)/3;
        for(Tab value:Tab.values()){button(value==tab?"["+label(value)+"]":label(value),sx+(value.ordinal()%3)*tw,9+(value.ordinal()/3)*23,tw-2,()->{tab=value;page=0;query="";rebuild();});}
        if(tab==Tab.EDIT)properties(sx);else if(tab==Tab.COLORS)colors(sx);else browser(sx);
        button("Reset view",158,36,Math.max(44,leftWidth-150),camera::reset);
        snapshotDirty=true;
    }
    private static String label(Tab t){return switch(t){case PRESETS->"Shape";case PARTICLES->"Parts";case SPRITES->"Sprites";case LAYERS->"Layers";case EDIT->"Edit";case COLORS->"Colors";};}
    private void catalog(){
        particles=BuiltInRegistries.PARTICLE_TYPE.keySet().stream().map(Object::toString).filter(id->id.equals("minecraft:dust")||isSimple(id)).sorted().toList();
        TreeSet<String> found=new TreeSet<>();
        // Only textures referenced by particle definitions are known to be stitched into the particle atlas.
        minecraft.getResourceManager().listResources("particles",id->id.getPath().endsWith(".json")).forEach((id,res)->{
            try(var reader=res.openAsReader()) {JsonObject json=JsonParser.parseReader(reader).getAsJsonObject();if(json.has("textures"))for(var item:json.getAsJsonArray("textures"))found.add(Platform.id(item.getAsString()).toString());}catch(Exception ignored){}
        });
        sprites=List.copyOf(found);
    }
    private boolean isSimple(String id){return SpriteSupport.simple(id);}
    private void browser(int x){
        int w=side-12,y=61;
        if(tab==Tab.PARTICLES||tab==Tab.SPRITES){
            EditBox search=addRenderableWidget(new EditBox(font,x,y,w-54,20,Component.literal("Search resources")));search.setValue(query);
            search.setResponder(s->{query=s;page=0;});button("Find",x+w-50,y,48,this::rebuild);y+=25;
            if(tab==Tab.PARTICLES){button(addParticle?"Selection: add layer":"Selection: replace layer",x,y,w,()->{addParticle=!addParticle;rebuild();});y+=25;}
            if(tab==Tab.SPRITES){button("Remove sprite from layer",x,y,w,()->{edit("sprite","");rebuild();});y+=25;}
        }
        List<String> all=switch(tab){
            case PRESETS->List.of("aura","point","ring","blade","sphere","beam","cone","helix","disc","orbit","trail");
            case PARTICLES->particles.stream().filter(s->s.contains(query.toLowerCase(Locale.ROOT))).toList();
            case SPRITES->sprites.stream().filter(s->s.contains(query.toLowerCase(Locale.ROOT))).toList();
            case LAYERS->java.util.stream.IntStream.range(0,effect.layers().size()).mapToObj(i->(i+1)+" · "+effect.layers().get(i).particle()).toList();
            default->List.of();};
        int rows=Math.max(1,(height-y-64)/23),pages=Math.max(1,(all.size()+rows-1)/rows);page=Math.min(page,pages-1);
        for(int i=page*rows;i<Math.min(all.size(),(page+1)*rows);i++){
            String resource=all.get(i);int index=i;String shown=font.plainSubstrByWidth(resource,w-54-(tab==Tab.SPRITES?24:0));
            button(shown,x+(tab==Tab.SPRITES?24:0),y+(i-page*rows)*23,w-48-(tab==Tab.SPRITES?24:0),()->{
                switch(tab){
                    case PRESETS->{if(resource.equals("aura")){replace(Effect.aura(),"aura preset");selected=0;tick=0;playing=true;rebuild();}else edit("shape",resource);}
                    case PARTICLES->{if(addParticle)addLayer();edit("particle",resource);}
                    case SPRITES->{if(!layer().particle().equals("minecraft:dust"))edit("particle","minecraft:dust");edit("sprite",resource);}
                    case LAYERS->{selected=index;tab=Tab.EDIT;page=0;rebuild();}
                    default->{}
                }
            });
            if(tab==Tab.LAYERS)button("Delete",x+w-44,y+(i-page*rows)*23,44,()->deleteLayer(index));
            if(tab==Tab.SPRITES)button("X",x+w-22,y+(i-page*rows)*23,22,()->{replace(DocumentEdits.removeSprite(effect,resource),"remove sprite");rebuild();status="Removed sprite assignments from effect";});
        }
        button("<",x,height-55,28,()->{page=Math.max(0,page-1);rebuild();});button(">",x+32,height-55,28,()->{page++;rebuild();});
        button("+ Layer",x+68,height-55,64,()->{addLayer();rebuild();});
        if(tab==Tab.LAYERS)button("Delete selected",x+136,height-55,Math.max(60,w-136),()->deleteLayer(selected));
        status=all.size()+" resources · page "+(page+1)+" / "+pages;
    }
    private void addLayer(){var layers=new ArrayList<>(effect.layers());layers.add(layer());replace(new Effect(1,effect.duration_ticks(),effect.loop(),layers),"add layer");selected=layers.size()-1;}
    private void properties(int x){
        int w=side-12;
        if(effect.layers().isEmpty()){button("+ Add first layer",x,64,w,()->{addLayer();rebuild();});return;}
        button("Layer "+(selected+1)+" / "+effect.layers().size()+" · "+layer().shape(),x,61,w-58,()->{tab=Tab.LAYERS;page=0;rebuild();});
        button(layer().enabled()?"On":"Off",x+w-54,61,54,()->{edit("enabled",!layer().enabled());rebuild();});
        String[][] groups={{"radius","points","rate"},{"size","lifetime","spin"},{"gravity","buoyancy","drag"},{"pulse_ticks","pulse_amplitude","spin"}};
        double[][] mins={{0,1,0},{.01,1,-1},{-1,-.1,0},{2,0,-1}},maxs={{8,256,1000},{4,200,1},{1,.1,1},{240,.95,1}};
        page=Math.min(page,3);int rowY=86;boolean dust=layer().particle().equals("minecraft:dust")||layer().particle().startsWith("sparks:fire_aura_ember_");
        JsonObject object=EffectFiles.JSON.toJsonTree(layer()).getAsJsonObject();
        for(int i=0;i<3;i++){
            String key=groups[page][i];boolean integral=key.equals("points")||key.equals("lifetime")||key.equals("pulse_ticks");
            int y=rowY+i*27;double initial=object.get(key).getAsDouble();
            EditBox input=addRenderableWidget(new EditBox(font,x+w-57,y,57,20,Component.literal(key+" value")));
            input.setValue(format(initial,integral));
            ValueSlider slider=addRenderableWidget(new ValueSlider(x,y,w-63,key,mins[page][i],maxs[page][i],initial,integral,v->{edit(key,integral?(Number)(int)v:v);input.setValue(format(v,integral));}));
            input.setResponder(s->{try{double value=Double.parseDouble(s);if(!Double.isFinite(value)||(integral&&value!=Math.rint(value)))throw new IllegalArgumentException("Invalid "+key);edit(key,integral?(Number)(int)value:value);slider.sync(value);}catch(Exception e){status="Enter a valid "+key;}});
            boolean available=(dust||Set.of("radius","points","rate","spin","buoyancy").contains(key))&&!(Geometry.aura(layer())&&Set.of("points","rate","pulse_amplitude").contains(key));input.setEditable(available);slider.active=available;
        }
        button("<",x,height-55,26,()->{page=(page+3)%4;rebuild();});button(">",x+30,height-55,26,()->{page=(page+1)%4;rebuild();});
        button("Duplicate",x+64,height-55,68,()->{addLayer();rebuild();});
        button("Sprites",x+136,height-55,60,()->{tab=Tab.SPRITES;page=0;rebuild();});
    }
    private void deleteLayer(int index){if(effect.layers().isEmpty())return;replace(DocumentEdits.removeLayer(effect,index),"delete layer");selected=Math.max(0,Math.min(selected,effect.layers().size()-1));rebuild();}
    private void discard(){SpriteSupport.screen(new net.minecraft.client.gui.screens.ConfirmScreen(accepted->{if(accepted){replace(savedEffect,"discard");dirty=false;selected=0;tick=0;playing=false;}SpriteSupport.screen(this);},Component.literal("Discard effect changes?"),Component.literal("Restore the last saved version, or clear a new effect. Undo can recover this action.")));}
    private void colors(int x){int w=side-12;if(effect.layers().isEmpty()){button("+ Add first layer",x,64,w,()->{addLayer();rebuild();});return;}
        button(globalColors?"Scope: all layers":"Scope: selected layer",x,61,w,()->{globalColors=!globalColors;rebuild();});
        button("Layer "+(selected+1)+" / "+effect.layers().size(),x,85,w,()->{selected=(selected+1)%effect.layers().size();rebuild();});
        EditBox start=addRenderableWidget(new EditBox(font,x,113,w/2-4,20,Component.literal("Start RGB hex")));
        EditBox end=addRenderableWidget(new EditBox(font,x+w/2,113,w/2-4,20,Component.literal("End RGB hex")));
        start.setValue(String.format("%06X",layer().color()));end.setValue(String.format("%06X",layer().end_color()));
        start.setTooltip(Tooltip.create(Component.literal("Start color · RRGGBB")));end.setTooltip(Tooltip.create(Component.literal("End color · RRGGBB")));
        Runnable update=()->{try{if(!start.getValue().matches("#?[a-fA-F0-9]{6}")||!end.getValue().matches("#?[a-fA-F0-9]{6}"))return;replace(DocumentEdits.color(effect,selected,globalColors,Integer.parseInt(start.getValue().replace("#",""),16),Integer.parseInt(end.getValue().replace("#",""),16)),"colors:"+globalColors+":"+selected);}catch(Exception ex){status="Enter six hex digits per color";}};
        start.setResponder(s->update.run());end.setResponder(s->update.run());
        int[] palette={0xFFAD33,0xFF4433,0x47DFFF,0x9163FF,0x5CFF88,0xFFFFFF};
        for(int i=0;i<palette.length;i++){int color=palette[i];button(String.format("#%06X",color),x+(i%2)*(w/2),139+(i/2)*22,w/2-4,()->{replace(DocumentEdits.color(effect,selected,globalColors,color,color),"palette:"+globalColors+":"+selected);rebuild();});}
    }
    private static String format(double value,boolean integral){return integral?Integer.toString((int)value):String.format(Locale.ROOT,"%.3f",value);}
    private void edit(String key,Object value){
        if(effect.layers().isEmpty())addLayer();
        JsonObject root=EffectFiles.JSON.toJsonTree(effect).getAsJsonObject();JsonObject object=root.getAsJsonArray("layers").get(selected).getAsJsonObject();
        if(value instanceof Number n)object.addProperty(key,n);else if(value instanceof Boolean b)object.addProperty(key,b);else object.addProperty(key,value.toString());
        replace(EffectFiles.decode(root.toString()),selected+":"+key);
    }
    private void replace(Effect next,String key){
        if(next.equals(effect))return;long now=System.currentTimeMillis();
        if(!key.equals(lastEdit)||now-lastChange>500){undo.push(effect);if(undo.size()>100)undo.removeLast();}
        lastEdit=key;lastChange=now;redo.clear();effect=next;dirty=true;snapshotDirty=true;status="Live preview updated";
    }
    private void history(boolean forward){var from=forward?redo:undo;var to=forward?undo:redo;if(from.isEmpty())return;to.push(effect);effect=from.pop();selected=Math.max(0,Math.min(selected,effect.layers().size()-1));lastEdit="";dirty=true;rebuild();}
    private void save(boolean export){try{EffectFiles.save(folder(export?"exports":"projects"),project,effect);if(!export){savedEffect=effect;dirty=false;}status=(export?"Exported ":"Saved ")+project;}catch(Exception e){status=e.getMessage();}}
    private void open(){if(dirty){SpriteSupport.screen(new net.minecraft.client.gui.screens.ConfirmScreen(accepted->{if(accepted)openSaved();SpriteSupport.screen(this);},Component.literal("Replace unsaved changes?"),Component.literal("Open the named saved effect instead of this draft.")));}else openSaved();}
    private void openSaved(){try{replace(EffectFiles.load(folder("projects"),project),"open");selected=0;savedEffect=effect;dirty=false;rebuild();status="Opened "+project;}catch(Exception e){status=e.getMessage();}}
    private int endTick(){return effect.duration_ticks()+effect.layers().stream().mapToInt(l->l.lifetime()+(Geometry.aura(l)?3:0)).max().orElse(0);}
    @Override public void tick(){if(playing){tick++;if(tick>=endTick()){if(effect.loop())tick=0;else{tick=endTick();playing=false;}}snapshotDirty=true;}if(timeline!=null){timeline.maximum(endTick());timeline.sync(tick);}}
    @Override public void onClose(){if(dirty){SpriteSupport.screen(new net.minecraft.client.gui.screens.ConfirmScreen(accepted->SpriteSupport.screen(accepted?null:this),Component.literal("Close without saving?"),Component.literal("Unsaved effect edits will be lost.")));}else super.onClose();}
    @Override public boolean isPauseScreen(){return false;}
    @Override public void removed(){SparksClient.stopPreview();}
    protected void paint(Canvas g){
        g.fill(0,0,width,height,0xFF0E1119);g.fill(8,63,leftWidth+8,viewportBottom,0xFF151D2B);g.fill(leftWidth+14,0,width,height-26,0xFF1B2230);
        g.clip(9,64,leftWidth+7,viewportBottom-1);
        int cx=(leftWidth+16)/2,cy=(viewportBottom+63)/2;
        for(int i=-8;i<=8;i++){g.fill(cx+i*24,64,cx+i*24+1,viewportBottom,0xFF202B3D);g.fill(9,cy+i*24,leftWidth+7,cy+i*24+1,0xFF202B3D);}
        if(snapshotDirty){dots=PreviewSimulation.snapshot(effect,tick);snapshotDirty=false;}
        double fit=camera.scale()/Math.max(1,layer().radius()/2);var sorted=new ArrayList<>(dots);sorted.sort(Comparator.comparingDouble(p->camera.project(p.x(),p.y(),p.z()).depth()));
        Map<String,String> defaultSprites=new HashMap<>();
        for(var p:sorted){var projection=camera.project(p.x(),p.y(),p.z());int x=cx+(int)(projection.x()*fit+camera.panX()),y=cy-(int)(projection.y()*fit)+(int)camera.panY();int size=Math.max(2,Math.min(100,(int)(p.size()*12*camera.scale()/35)));String sprite=p.sprite().isEmpty()?defaultSprites.computeIfAbsent(p.particle(),SpriteSupport::defaultSprite):p.sprite();if(p.halo()){int halo=(int)(size*2.3);g.sprite(sprite,x-halo/2,y-halo/2,halo,((int)(255*p.alpha()*.16)<<24)|p.color());}g.sprite(sprite,x-size/2,y-size/2,size,((int)(255*p.alpha())<<24)|p.color());}
        g.unclip();g.text("PREVIEW  ·  "+dots.size()+" particles",18,68,0xFF9DB1CE);
        g.text(font.plainSubstrByWidth("Drag: orbit | Wheel: zoom | Right drag: pan",leftWidth-20),18,viewportBottom-13,0xFF89A3BF);
        g.text(String.format(Locale.ROOT,"%.2fs / %.2fs",tick/20.0,endTick()/20.0),72,height-27,0xFFB6C6DA);
        g.text(font.plainSubstrByWidth((dirty?"* ":"")+status,width-84),72,height-13,0xFF89A3BF);
        if(tab==Tab.COLORS&&!effect.layers().isEmpty()){int x=leftWidth+20;g.text("Start RGB",x,104,0xFFB6C6DA);g.text("End RGB",x+(side-12)/2,104,0xFFB6C6DA);g.fill(x+70,103,x+80,111,0xFF000000|layer().color());g.fill(x+(side-12)/2+70,103,x+(side-12)/2+80,111,0xFF000000|layer().end_color());}
        if(tab==Tab.SPRITES){int x=leftWidth+20,y=111,rows=Math.max(1,(height-y-64)/23);var filtered=sprites.stream().filter(s->s.contains(query.toLowerCase(Locale.ROOT))).toList();for(int i=page*rows;i<Math.min(filtered.size(),(page+1)*rows);i++)g.sprite(filtered.get(i),x,y+(i-page*rows)*23+2,16,0xFFFFFFFF);}
    }
    private boolean inPreview(double x,double y){return x>=9&&x<leftWidth+7&&y>=64&&y<viewportBottom;}
    protected final boolean cameraPress(double x,double y,int button){if(!inPreview(x,y)||button<0||button>2)return false;cameraDragging=true;cameraPanning=button!=0;clearFocus();return true;}
    protected final boolean cameraDrag(double dx,double dy){if(!cameraDragging)return false;if(cameraPanning)camera.pan(dx,dy);else camera.rotate(dx,dy);return true;}
    protected final boolean cameraRelease(){boolean captured=cameraDragging;cameraDragging=false;return captured;}
    @Override public boolean mouseScrolled(double x,double y,double sx,double sy){if(inPreview(x,y)){camera.zoom(sy);return true;}return super.mouseScrolled(x,y,sx,sy);}
    private static final class ValueSlider extends AbstractSliderButton {
        private final String label;private final double min;private double max;private final boolean integer;private final DoubleConsumer consumer;
        ValueSlider(int x,int y,int width,String label,double min,double max,double initial,boolean integer,DoubleConsumer consumer){super(x,y,width,20,Component.empty(),Math.max(0,Math.min(1,(initial-min)/(max-min))));this.label=label;this.min=min;this.max=max;this.integer=integer;this.consumer=consumer;updateMessage();}
        private double number(){double n=min+value*(max-min);return integer?Math.rint(n):n;}
        void maximum(double n){max=n;}
        void sync(double n){value=Math.max(0,Math.min(1,(n-min)/(max-min)));updateMessage();}
        @Override protected void updateMessage(){setMessage(Component.literal(label+" "+format(number(),integer)));}
        @Override protected void applyValue(){consumer.accept(number());}
    }
}
