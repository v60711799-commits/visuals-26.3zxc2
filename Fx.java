package dimavis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.particles.*;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.*;

final class Fx {
  static final String[] TYPES={"Сердечки","Звёздочки","Огонь","Души","Ноты","Вишня","Тотем","Криты","Цветная пыль"};
  static final String[] SKY={"Выкл","Молнии","Снег","Звездопад"};
  static final String[] WORLD={"Выкл","Снег","Вишня","Светлячки","Искры","Души","Выбранные"};
  static final float[] SIZE={0.5f,1f,1.5f,2f};
  static final int[] COUNT={4,8,16,32};
  static int type, size=1, count=1, glow=1, sky, world, ticks;
  static Entity victim;

  static ParticleOptions picked(){
    return switch(type){
      case 0->ParticleTypes.HEART; case 1->ParticleTypes.END_ROD; case 2->ParticleTypes.FLAME;
      case 3->ParticleTypes.SOUL_FIRE_FLAME; case 4->ParticleTypes.NOTE; case 5->ParticleTypes.CHERRY_LEAVES;
      case 6->ParticleTypes.TOTEM_OF_UNDYING; case 7->ParticleTypes.CRIT;
      default->new DustParticleOptions(Extra.accent,1f);
    };
  }
  static void spawn(ParticleOptions o,double x,double y,double z,double vx,double vy,double vz){
    var p=Minecraft.getInstance().particleEngine.createParticle(o,x,y,z,vx,vy,vz);
    if(p!=null) p.scale(SIZE[size]);
  }
  static void burst(Entity e){
    victim=e; var r=e.getRandom();
    for(int i=0;i<COUNT[count];i++){
      double x=e.getRandomX(1),y=e.getRandomY(),z=e.getRandomZ(1);
      spawn(picked(),x,y,z,r.nextGaussian()*0.08,r.nextDouble()*0.15,r.nextGaussian()*0.08);
      if(glow==1&&i%2==0) spawn(ParticleTypes.END_ROD,x,y,z,0,0.03,0);
    }
  }
  static void tick(Minecraft c){
    var p=c.player; var r=p.getRandom(); ticks++;
    if(victim!=null&&!victim.isAlive()){ for(int i=0;i<4;i++) burst(victim); if(Neon.on[1]) Neon.strike(victim.position()); victim=null; }
    if(sky==1&&ticks%25==0){double a=r.nextDouble()*Math.PI*2, m=10+r.nextInt(20); Neon.strike(p.position().add(Math.cos(a)*m,0,Math.sin(a)*m));}
    for(int i=0;i<COUNT[count];i++){
      double x=p.getX()+r.nextDouble()*24-12, z=p.getZ()+r.nextDouble()*24-12, y=p.getY()+r.nextDouble()*8;
      if(sky==2) spawn(ParticleTypes.SNOWFLAKE,x,y+4,z,0,-0.12,0);
      if(sky==3&&i==0&&ticks%3==0) spawn(ParticleTypes.END_ROD,x,y+10,z,0.3,-0.25,0.1);
      if(world>0&&i%4==0) spawn(switch(world){
        case 1->ParticleTypes.SNOWFLAKE; case 2->ParticleTypes.CHERRY_LEAVES; case 3->ParticleTypes.FIREFLY;
        case 4->ParticleTypes.ELECTRIC_SPARK; case 5->ParticleTypes.SOUL; default->picked();
      },x,y,z,0,0,0);
    }
  }
  static class Menu extends Screen {
    Menu(){super(Component.literal("Particles"));}
    String label(int i){
      return switch(i){
        case 0->"Частицы: "+TYPES[type]; case 1->"Размер: "+SIZE[size]+"x"; case 2->"Количество: "+COUNT[count];
        case 3->"Свечение: "+(glow==1?"Вкл":"Выкл"); case 4->"Небо: "+SKY[sky]; default->"Мир: "+WORLD[world];
      };
    }
    protected void init(){
      for(int i=0;i<6;i++){int n=i;
        addRenderableWidget(Button.builder(Component.literal(label(n)),b->{
          switch(n){
            case 0->type=(type+1)%TYPES.length; case 1->size=(size+1)%SIZE.length; case 2->count=(count+1)%COUNT.length;
            case 3->glow^=1; case 4->sky=(sky+1)%SKY.length; default->world=(world+1)%WORLD.length;
          }
          b.setMessage(Component.literal(label(n)));
        }).bounds(width/2-100,30+n*24,200,20).build());}
    }
  }
}
