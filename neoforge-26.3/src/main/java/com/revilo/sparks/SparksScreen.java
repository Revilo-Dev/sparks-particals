package com.revilo.sparks;
import net.minecraft.client.gui.GuiGraphicsExtractor;
public final class SparksScreen extends EditorScreenBase {
 @Override public void extractBackground(GuiGraphicsExtractor g,int x,int y,float dt){}
 @Override public void extractRenderState(GuiGraphicsExtractor g,int mouseX,int mouseY,float partialTick){
  // Blur only previously extracted world/background content, then isolate the editor stratum.
  super.extractBackground(g,mouseX,mouseY,partialTick);
  g.nextStratum();
  paint(new Canvas(){
   public void fill(int x,int y,int right,int bottom,int color){g.fill(x,y,right,bottom,color);}
   public void text(String text,int x,int y,int color){g.text(font,text,x,y,color);}
   public void sprite(String id,int x,int y,int size,int color){g.blitSprite(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED,SpriteSupport.sprite(id),x,y,size,size,color);}
   public void clip(int x,int y,int right,int bottom){g.enableScissor(x,y,right,bottom);}
   public void unclip(){g.disableScissor();}
  });
  for(var widget:renderables)widget.extractRenderState(g,mouseX,mouseY,partialTick);
 }
 private int cameraButton(net.minecraft.client.input.MouseButtonEvent e){return e.button()==com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT?0:e.button()==com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_RIGHT?1:e.button()==com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_MIDDLE?2:-1;}
 @Override public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent e,boolean twice){return cameraPress(e.x(),e.y(),cameraButton(e))||super.mouseClicked(e,twice);}
 @Override public boolean mouseDragged(net.minecraft.client.input.MouseButtonEvent e,double dx,double dy){return cameraDrag(dx,dy)||super.mouseDragged(e,dx,dy);}
 @Override public boolean mouseReleased(net.minecraft.client.input.MouseButtonEvent e){return cameraRelease()||super.mouseReleased(e);}
}
