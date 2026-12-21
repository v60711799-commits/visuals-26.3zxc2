package dimavis;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.*;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.particles.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import org.lwjgl.sdl.SDLScancode;

public class Visuals implements ClientModInitializer {
  static final String[] N={"Watermark","Keystrokes","Potions","Armor HUD","Module List","Full Bright","Jump Circles","China Hat","Target Render","Hit Particles","Clock","Direction","Speed","Biome","Light Level","CPS","Session","RAM","Totem Count","Gapple Count","Pearl Count","Death Point","Target HUD","Combo","Crosshair","Low HP Alert","Rainbow","Trail","Halo","Wings","Aura","Fireflies","Hit Sound"};
  static final boolean[] on=new boolean[N.length];
  final List<double[]> circles=new ArrayList<>();
  Entity target; int targetTicks,t; boolean ground,gave;

  public void onInitializeClient(){
    Arrays.fill(on,true); on[6]=on[7]=on[8]=on[26]=on[28]=on[29]=on[30]=on[31]=false;
    KeyMapping open=KeyMappingHelper.registerKeyMapping(new KeyMapping("Visuals Menu",InputConstants.Type.KEYBOARD,SDLScancode.SDL_SCANCODE_RSHIFT,KeyMapping.Category.MISC));
    HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("dimavis","hud"),(g,d)->hud(g));
    AttackEntityCallback.EVENT.register((p,level,hand,e,hit)->{
      if(level.isClientSide()){
        target=e; targetTicks=100; Extra.hit(); Neon.hit(e);
        if(on[9]) Fx.burst(e);
      }
      return InteractionResult.PASS;
    });
    ClientTickEvents.END_CLIENT_TICK.register(c->{
      while(open.consumeClick()) c.gui.setScreen(new Menu());
      var p=c.player; if(p==null){circles.clear();target=null;return;}
      t++; Extra.tick(c); Fx.tick(c); Neon.tick(c);
      if(on[5]&&!p.hasEffect(MobEffects.NIGHT_VISION)){p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION,-1,0,false,false,false));gave=true;}
      if(!on[5]&&gave){p.removeEffect(MobEffects.NIGHT_VISION);gave=false;}
      if(on[6]&&ground&&!p.onGround()&&p.getDeltaMovement().y>0) circles.add(new double[]{p.getX(),p.getY()+0.05,p.getZ(),0});
      ground=p.onGround();
      circles.removeIf(a->{a[3]++; ring(c,a[0],a[1],a[2],a[3]*0.2,24,0x8A5CFF); return a[3]>=10;});
      if(on[7]&&t%2==0&&!c.options.getCameraType().isFirstPerson())
        for(int i=0;i<4;i++) ring(c,p.getX(),p.getY()+p.getBbHeight()+0.3-i*0.08,p.getZ(),0.05+i*0.18,6+i*5,0xFF5CA8);
      if(on[8]&&target!=null&&target.isAlive()&&targetTicks-->0)
        ring(c,target.getX(),target.getY()+target.getBbHeight()*(0.5+0.45*Math.sin(t*0.2)),target.getZ(),0.7,16,0x5CE1FF);
    });
  }
  void ring(Minecraft c,double x,double y,double z,double r,int n,int color){
    for(int i=0;i<n;i++){double a=Math.PI*2*i/n;
      c.level.addParticle(new DustParticleOptions(color,0.5f),x+Math.cos(a)*r,y,z+Math.sin(a)*r,0,0,0);}
  }
  void line(GuiGraphicsExtractor g,String s,int x,int y){
    var f=Minecraft.getInstance().font;
    g.fill(x-3,y-2,x+f.width(s)+3,y+10,0x90101018);
    g.fill(x-3,y-2,x-2,y+10,Extra.accent);
    g.text(f,s,x,y,0xFFFFFFFF,true);
  }
  void key(GuiGraphicsExtractor g,String s,KeyMapping k,int x,int y,int w){
    g.fill(x,y,x+w,y+18,k.isDown()?Extra.accent:0x90101018);
    var f=Minecraft.getInstance().font;
    g.text(f,s,x+(w-f.width(s))/2,y+5,0xFFFFFFFF,true);
  }
  void hud(GuiGraphicsExtractor g){
    var c=Minecraft.getInstance(); var p=c.player; if(p==null)return;
    int W=g.guiWidth(),H=g.guiHeight(),y=22;
    if(on[0]){var info=c.getConnection().getPlayerInfo(p.getUUID());
      line(g,"Visuals | "+c.getFps()+" fps | "+(info==null?0:info.getLatency())+" ms | "+p.getBlockX()+" "+p.getBlockY()+" "+p.getBlockZ(),6,6);}
    y=Extra.hud(g,this); Neon.hud(g);
    if(on[1]){var o=c.options; int b=H-90;
      key(g,"W",o.keyUp,26,b,18);key(g,"A",o.keyLeft,6,b+20,18);key(g,"S",o.keyDown,26,b+20,18);key(g,"D",o.keyRight,46,b+20,18);
      key(g,"LMB",o.keyAttack,6,b+40,28);key(g,"RMB",o.keyUse,36,b+40,28);key(g,"SPACE",o.keyJump,6,b+60,58);}
    if(on[2]) for(var e:p.getActiveEffects()){ if(e.isInfiniteDuration())continue; int s=e.getDuration()/20;
      line(g,e.getEffect().value().getDisplayName().getString()+" "+(e.getAmplifier()+1)+"  "+s/60+":"+String.format("%02d",s%60),6,y); y+=14;}
    if(on[3]){int x=W/2+100;
      for(var slot:new EquipmentSlot[]{EquipmentSlot.HEAD,EquipmentSlot.CHEST,EquipmentSlot.LEGS,EquipmentSlot.FEET}){
        var i=p.getItemBySlot(slot); if(i.isEmpty())continue;
        g.item(i,x,H-30);
        if(i.isDamageableItem()) g.text(c.font,(100-i.getDamageValue()*100/i.getMaxDamage())+"%",x,H-10,0xFFFFFFFF,true);
        x+=24;}}
    if(on[4]){int my=6; for(int i=0;i<N.length;i++) if(on[i]&&my<H-40){line(g,N[i],W-c.font.width(N[i])-6,my); my+=13;}}
  }
  static class Menu extends Screen {
    Menu(){super(Component.literal("Visuals"));}
    static Component label(int i){return Component.literal((on[i]?"§a● ":"§7○ ")+N[i]);}
    protected void init(){
      for(int i=0;i<N.length;i++){int n=i;
        addRenderableWidget(Button.builder(label(n),b->{on[n]=!on[n];b.setMessage(label(n));}).bounds(width/2-171+i%3*115,8+i/3*20,112,18).build());}
      addRenderableWidget(Button.builder(Component.literal("§dЧастицы..."),b->minecraft.gui.setScreen(new Fx.Menu())).bounds(width/2-171,228,112,18).build());
      addRenderableWidget(Button.builder(Component.literal("§bНеон..."),b->minecraft.gui.setScreen(new Neon.Menu())).bounds(width/2-56,228,112,18).build());
      addRenderableWidget(Button.builder(Component.literal("§6Косметика..."),b->minecraft.gui.setScreen(new Cosmetics.Menu())).bounds(width/2+59,228,112,18).build());
    }
  }
}
