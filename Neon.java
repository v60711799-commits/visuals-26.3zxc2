package dimavis;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.*;

final class Neon {
  static final String[] N={"Молния при ударе","Молния при убийстве","Неон-круги прыжка","Волна приземления","Неон-шляпа","Неон-нимб","Кольца на цели","Лента-след","Магический круг","Двойная спираль","Орбиты","Пульс под ногами","Столбы света","Подсветка блока","Хитмаркер","Виньетка","Кино-полосы"};
  static final boolean[] on=new boolean[N.length];
  static { Arrays.fill(on,true); on[9]=on[12]=on[16]=false; }
  static final int[] COLORS={0x8A5CFF,0x3FA9FF,0xFF4FA3,0x37FFE0,0xFF3B3B,0xFFC93C};
  static final String[] CN={"Фиолет","Синий","Розовый","Бирюза","Красный","Золото"};
  static int color, t, mark; static boolean ground=true;
  record Bolt(List<Vec3[]> parts,int born){}
  record Wave(Vec3 pos,int born){}
  static final List<Bolt> bolts=new ArrayList<>();
  static final List<Wave> waves=new ArrayList<>();
  static final Deque<Vec3> trail=new ArrayDeque<>();

  static int argb(int alpha){return alpha<<24|COLORS[color];}
  static void line(Vec3 a,Vec3 b,int alpha,float w){Gizmos.line(a,b,argb(alpha),w);}
  static void glow(Vec3 a,Vec3 b){line(a,b,0x40,7f);line(a,b,0xFF,2f);}
  static void ring(Vec3 c,double r,int n,double rot){
    Vec3 prev=null;
    for(int i=0;i<=n;i++){double a=rot+Math.PI*2*i/n; Vec3 p=c.add(Math.cos(a)*r,0,Math.sin(a)*r); if(prev!=null)glow(prev,p); prev=p;}
  }
  static void path(List<Vec3[]> out,Vec3 a,Vec3 b,double jitter,int depth){
    if(depth==0){out.add(new Vec3[]{a,b});return;}
    var r=Math.random();
    Vec3 m=a.add(b).scale(0.5).add((r-0.5)*jitter,(Math.random()-0.5)*jitter*0.3,(Math.random()-0.5)*jitter);
    path(out,a,m,jitter/2,depth-1); path(out,m,b,jitter/2,depth-1);
    if(depth>2&&Math.random()<0.4) path(out,m,m.add((Math.random()-0.5)*jitter*2,-jitter*0.8,(Math.random()-0.5)*jitter*2),jitter/2,depth-2);
  }
  static void strike(Vec3 at){
    var c=Minecraft.getInstance(); List<Vec3[]> l=new ArrayList<>();
    path(l,at.add((Math.random()-0.5)*8,25,(Math.random()-0.5)*8),at,7,5);
    bolts.add(new Bolt(l,t));
    for(int i=0;i<20;i++) c.level.addParticle(ParticleTypes.ELECTRIC_SPARK,at.x,at.y+0.2,at.z,Math.random()-0.5,Math.random()*0.6,Math.random()-0.5);
    c.player.playSound(SoundEvents.LIGHTNING_BOLT_IMPACT,0.3f,1.5f);
  }
  static void hit(Entity e){ mark=t; if(on[0]) strike(e.position()); }

  static void tick(Minecraft c){
    var p=c.player; t++;
    Vec3 pos=p.position();
    if(!ground&&p.onGround()&&on[3]) waves.add(new Wave(pos,t));
    if(ground&&!p.onGround()&&p.getDeltaMovement().y>0&&on[2]) waves.add(new Wave(pos,t));
    ground=p.onGround();
    trail.addFirst(pos.add(0,0.1,0)); if(trail.size()>20) trail.removeLast();
    bolts.removeIf(b->t-b.born()>8); waves.removeIf(w->t-w.born()>12);
    try(var ignored=c.collectPerTickGizmos()){
      for(var b:bolts){ int age=t-b.born(); if(age==3) continue; int a=255-age*28;
        for(var s:b.parts()){line(s[0],s[1],a/6,14f);line(s[0],s[1],a/2,6f);Gizmos.line(s[0],s[1],a<<24|0xFFFFFF,2f);}}
      for(var w:waves) ring(w.pos().add(0,0.05,0),(t-w.born())*0.22,32,0);
      var e=Fx.victim;
      if(on[6]&&e!=null&&e.isAlive()){Vec3 m=e.position().add(0,e.getBbHeight()/2,0);
        ring(m.add(0,Math.sin(t*0.2),0),0.7,24,t*0.1); ring(m.add(0,-Math.sin(t*0.2),0),0.7,24,-t*0.1);}
      if(on[7]){Vec3 prev=null; int i=0; for(var q:trail){ if(prev!=null){int a=255-i*12; line(prev,q,a/4,10f); line(prev,q,a,3f);} prev=q; i++;}}
      if(on[8]){Vec3 f=pos.add(0,0.03,0); ring(f,1.3,32,0); ring(f,1.0,3,t*0.05); ring(f,1.0,3,t*0.05+Math.PI/3); ring(f,0.5,6,-t*0.08);}
      if(on[11]) ring(pos.add(0,0.05,0),(t%20)*0.08,24,0);
      if(on[12]) for(int i=0;i<6;i++){double a=i*Math.PI/3+t*0.01; Vec3 q=pos.add(Math.cos(a)*8,0,Math.sin(a)*8); line(q,q.add(0,12,0),0x30,16f); line(q,q.add(0,12,0),0x90,3f);}
      if(on[13]&&c.hitResult instanceof BlockHitResult h&&h.getType()==HitResult.Type.BLOCK){
        var k=h.getBlockPos(); for(int y=0;y<2;y++) ring(new Vec3(k.getX()+0.5,k.getY()+y*1.01,k.getZ()+0.5),0.72,4,Math.PI/4);}
      if(!c.options.getCameraType().isFirstPerson()){
        Cosmetics.draw(p,t);
        Vec3 top=pos.add(0,p.getBbHeight(),0);
        if(on[4]){Vec3 tip=top.add(0,0.35,0); ring(top.add(0,0.02,0),0.65,32,0);
          for(int i=0;i<16;i++){double a=i*Math.PI/8+t*0.05; line(tip,top.add(Math.cos(a)*0.65,0.02,Math.sin(a)*0.65),0x90,2f);}}
        if(on[5]) ring(top.add(0,0.5+Math.sin(t*0.1)*0.05,0),0.35,20,0);
        if(on[9]) for(int s=0;s<2;s++) for(int i=0;i<24;i++){ double a=t*0.15+s*Math.PI+i*0.4;
          glow(pos.add(Math.cos(a)*0.8,i*0.08,Math.sin(a)*0.8),pos.add(Math.cos(a+0.4)*0.8,(i+1)*0.08,Math.sin(a+0.4)*0.8));}
        if(on[10]) for(int i=0;i<3;i++){double a=t*0.2+i*2.09; Vec3 q=pos.add(Math.cos(a),1+Math.sin(a*2)*0.3,Math.sin(a)); ring(q,0.1,6,a);}
      }
    }
  }
  static void hud(GuiGraphicsExtractor g){
    int W=g.guiWidth(),H=g.guiHeight(),x=W/2,y=H/2;
    if(on[15]) for(int i=0;i<6;i++){int c=argb(30-i*5),d=i*4;
      g.fill(0,d,W,d+4,c); g.fill(0,H-d-4,W,H-d,c);}
    if(on[16]){g.fill(0,0,W,H/12,0xFF000000); g.fill(0,H-H/12,W,H,0xFF000000);}
    if(on[14]&&t-mark<6) for(int i=4;i<9;i++) for(int sx=-1;sx<=1;sx+=2) for(int sy=-1;sy<=1;sy+=2) g.fill(x+sx*i,y+sy*i,x+sx*i+1,y+sy*i+1,0xFFFFFFFF);
  }
  static class Menu extends Screen {
    Menu(){super(Component.literal("Neon"));}
    static Component label(int i){return Component.literal(i==N.length?"Цвет: "+CN[color]:(on[i]?"§a● ":"§7○ ")+N[i]);}
    protected void init(){
      for(int i=0;i<=N.length;i++){int n=i;
        addRenderableWidget(Button.builder(label(n),b->{if(n==N.length)color=(color+1)%CN.length; else on[n]=!on[n]; b.setMessage(label(n));}).bounds(width/2-155+i%2*160,10+i/2*22,150,20).build());}
    }
  }
}
