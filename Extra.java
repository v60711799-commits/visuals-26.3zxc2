package dimavis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.particles.*;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.*;
import java.util.*;

final class Extra {
  static int accent=0xFF8A5CFF, combo, comboTicks, ticks;
  static String death;
  static boolean was;
  static final Deque<Integer> clicks=new ArrayDeque<>();
  static boolean on(int i){return Visuals.on[i];}

  static void hit(){
    combo++; comboTicks=60;
    var p=Minecraft.getInstance().player;
    if(on(32)&&p!=null) p.playSound(SoundEvents.EXPERIENCE_ORB_PICKUP,0.4f,1.6f);
  }
  static void dust(double x,double y,double z,int color){
    Minecraft.getInstance().level.addParticle(new DustParticleOptions(color,0.6f),x,y,z,0,0,0);
  }
  static void tick(Minecraft c){
    var p=c.player; ticks++;
    accent=on(26)?java.awt.Color.HSBtoRGB(ticks%200/200f,0.6f,1f):0xFF8A5CFF;
    if(--comboTicks<=0) combo=0;
    boolean down=c.options.keyAttack.isDown();
    if(down&&!was) clicks.add(ticks);
    was=down;
    while(!clicks.isEmpty()&&ticks-clicks.peek()>=20) clicks.poll();
    if(p.getHealth()<=0) death=p.getBlockX()+" "+p.getBlockY()+" "+p.getBlockZ();
    var r=p.getRandom();
    if(on(31)&&ticks%4==0) c.level.addParticle(ParticleTypes.FIREFLY,p.getX()+r.nextDouble()*12-6,p.getY()+r.nextDouble()*4,p.getZ()+r.nextDouble()*12-6,0,0,0);
    if(on(27)&&p.getDeltaMovement().horizontalDistanceSqr()>0.005) dust(p.getX(),p.getY()+0.1,p.getZ(),accent);
    if(c.options.getCameraType().isFirstPerson()) return;
    double top=p.getY()+p.getBbHeight();
    if(on(28)&&ticks%2==0) for(int i=0;i<16;i++){double a=i*Math.PI/8; dust(p.getX()+Math.cos(a)*0.35,top+0.45,p.getZ()+Math.sin(a)*0.35,0xFFD75C);}
    if(on(30)) for(int i=0;i<3;i++){double a=ticks*0.25+i*2.09; dust(p.getX()+Math.cos(a),p.getY()+1+Math.sin(a)*0.5,p.getZ()+Math.sin(a),accent);}
    if(on(29)&&ticks%3==0){
      double yaw=Math.toRadians(p.yBodyRot), sx=Math.cos(yaw), sz=Math.sin(yaw), bx=Math.sin(yaw)*0.3, bz=-Math.cos(yaw)*0.3;
      for(int i=1;i<=8;i++) for(int side=-1;side<=1;side+=2) for(int j=0;j<3;j++){
        double w=side*i*0.13;
        dust(p.getX()+bx+sx*w,p.getY()+1.2+Math.sin(i*0.35)*0.5-j*0.15*(1+i*0.1),p.getZ()+bz+sz*w,accent);}
    }
  }
  static int count(Item item){
    var inv=Minecraft.getInstance().player.getInventory(); int n=0;
    for(int i=0;i<inv.getContainerSize();i++){var s=inv.getItem(i); if(s.is(item)) n+=s.getCount();}
    return n;
  }
  static void add(List<String> l,int id,String s){if(on(id))l.add(s);}
  static int hud(GuiGraphicsExtractor g,Visuals v){
    var c=Minecraft.getInstance(); var p=c.player; int W=g.guiWidth(),H=g.guiHeight(),y=22;
    List<String> a=new ArrayList<>(),b=new ArrayList<>(),d=new ArrayList<>(),e=new ArrayList<>();
    add(a,10,java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm")));
    add(a,16,"Session "+ticks/1200+" min");
    add(b,11,p.getDirection().getName());
    var m=p.getDeltaMovement(); add(b,12,String.format("%.1f b/s",Math.sqrt(m.x*m.x+m.z*m.z)*20));
    add(d,13,c.level.getBiome(p.blockPosition()).unwrapKey().map(k->k.identifier().getPath()).orElse("?"));
    add(d,14,"Light "+c.level.getMaxLocalRawBrightness(p.blockPosition()));
    add(e,15,"CPS "+clicks.size());
    var rt=Runtime.getRuntime(); add(e,17,"RAM "+(rt.totalMemory()-rt.freeMemory())/1048576+" MB");
    List<String> items=new ArrayList<>();
    add(items,18,"Totem "+count(Items.TOTEM_OF_UNDYING));
    add(items,19,"Gapple "+count(Items.GOLDEN_APPLE));
    add(items,20,"Pearl "+count(Items.ENDER_PEARL));
    for(var l:List.of(a,b,d,e,items)) if(!l.isEmpty()){v.line(g,String.join(" | ",l),6,y); y+=13;}
    if(on(21)&&death!=null){v.line(g,"Death: "+death,6,y); y+=13;}
    if(on(23)&&combo>1) v.line(g,"Combo x"+combo,W/2+12,H/2+8);
    if(on(22)&&v.targetTicks>0&&v.target instanceof LivingEntity t&&t.isAlive()){
      int x=W/2+12,ty=H/2+24;
      v.line(g,t.getName().getString()+"  "+(int)t.getHealth()+" HP",x,ty);
      g.fill(x,ty+12,x+80,ty+15,0x90101018);
      g.fill(x,ty+12,x+(int)(80*Math.min(1,t.getHealth()/t.getMaxHealth())),ty+15,accent);
    }
    if(on(24)){int x=W/2,cy=H/2;
      g.fill(x-6,cy,x-2,cy+1,accent); g.fill(x+3,cy,x+7,cy+1,accent);
      g.fill(x,cy-6,x+1,cy-2,accent); g.fill(x,cy+3,x+1,cy+7,accent);}
    if(on(25)&&p.getHealth()<=6){int red=0x80FF2030;
      g.fill(0,0,W,4,red); g.fill(0,H-4,W,H,red); g.fill(0,4,4,H-4,red); g.fill(W-4,4,W,H-4,red);}
    return y;
  }
}
