package com.revilo.sparks;
import net.minecraft.client.gui.GuiGraphics;
public final class SparksScreen extends EditorScreenBase {
 @Override public void renderBackground(GuiGraphics g,int x,int y,float dt){}
 @Override public void render(GuiGraphics g,int mouseX,int mouseY,float partialTick){
  // Finish the world background/blur before submitting any editor pixels.
  super.renderBackground(g,mouseX,mouseY,partialTick);
  g.flush();
  paint(new Canvas(){
   public void fill(int x,int y,int right,int bottom,int color){g.fill(x,y,right,bottom,color);}
   public void text(String text,int x,int y,int color){g.drawString(font,text,x,y,color);}
   public void sprite(String id,int x,int y,int size,int color){g.blit(x,y,0,size,size,SpriteSupport.sprite(id),((color>>16)&255)/255f,((color>>8)&255)/255f,(color&255)/255f,((color>>>24)&255)/255f);}
   public void clip(int x,int y,int right,int bottom){g.enableScissor(x,y,right,bottom);}
   public void unclip(){g.disableScissor();}
  });
  for(var widget:renderables)widget.render(g,mouseX,mouseY,partialTick);
 }
 @Override public boolean mouseClicked(double x,double y,int button){return cameraPress(x,y,button)||super.mouseClicked(x,y,button);}
 @Override public boolean mouseDragged(double x,double y,int button,double dx,double dy){return cameraDrag(dx,dy)||super.mouseDragged(x,y,button,dx,dy);}
 @Override public boolean mouseReleased(double x,double y,int button){return cameraRelease()||super.mouseReleased(x,y,button);}
}
