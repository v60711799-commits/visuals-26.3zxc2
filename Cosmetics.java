package dimavis;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.gizmos.*;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

final class Cosmetics {
  static final String[][] OPT={
    {"Нет","Ангел","Демон","Бабочка","Фея","Кристальные"},
    {"Нет","Корона","Цилиндр","Ведьмина","Санта","Рожки","Ушки кота","Двойной нимб"},
    {"Нет","Однотонный","Радуга","Огонь","Галактика","Полоски","Рваный"},
    Neon.CN,{"Нет","Да"},{"Нет","Да"},{"Нет","Да"},{"Нет","Да"},{"Нет","Да"},{"Нет","Да"}};
  static final String[] NAME={"Крылья","Шляпа","Плащ","Цвет","Хвост","Очки","Катана","Питомец","Шарф","Наплечники"};
  static final int[] v=new int[NAME.length];
  static final float[][][] WINGS={
    {{.2f,.3f},{.6f,.75f},{1.2f,.85f},{1.1f,.45f},{.95f,.2f},{.75f,-.05f},{.55f,-.25f},{.3f,-.3f}},
    {{.35f,.55f},{.8f,.9f},{1.35f,.7f},{.95f,.45f},{1.05f,.05f},{.65f,.15f},{.6f,-.35f},{.3f,-.05f}},
    {{.4f,.65f},{.95f,.8f},{1f,.35f},{.45f,.02f},{.8f,-.25f},{.6f,-.65f},{.2f,-.45f}},
    {{.25f,.5f},{.55f,.75f},{.6f,.45f},{.2f,.05f},{.5f,-.2f},{.35f,-.4f}},
    {{.4f,.2f},{1.3f,.9f},{.7f,.15f},{1.25f,.15f},{.6f,-.1f},{.9f,-.55f},{.25f,-.15f}}};
  static Vec3 base; static double sin,cos;

  static void frame(Vec3 pos,float yaw){base=pos; sin=Math.sin(Math.toRadians(yaw)); cos=Math.cos(Math.toRadians(yaw));}
  static Vec3 at(double side,double up,double back){return base.add(cos*side+sin*back,up,sin*side-cos*back);}
  static void line(Vec3 a,Vec3 b,int rgb){Gizmos.line(a,b,0x50000000|rgb,7f); Gizmos.line(a,b,0xFF000000|rgb,2f);}
  static void fill(Vec3 a,Vec3 b,Vec3 c,Vec3 d,int argb){Gizmos.rect(a,b,c,d,GizmoStyle.fill(argb)); Gizmos.rect(d,c,b,a,GizmoStyle.fill(argb));}
  static Vec3 round(double a,double r,double up){return at(Math.cos(a)*r,up,Math.sin(a)*r);}
  static void ring(double r,double up,int rgb){for(int i=0;i<16;i++) line(round(i*Math.PI/8,r,up),round((i+1)*Math.PI/8,r,up),rgb);}
  static void cone(double r,double up,Vec3 tip,int rgb){for(int i=0;i<16;i++) fill(round(i*Math.PI/8,r,up),round((i+1)*Math.PI/8,r,up),tip,tip,0xC0000000|rgb);}

  static void draw(Player p,int t){
    Vec3 pos=p.position(); double h=p.getBbHeight(), y=h-0.4; int col=Neon.COLORS[v[3]];
    frame(pos,p.yBodyRot);
    if(v[0]>0){ float[][] w=WINGS[v[0]-1]; double flap=0.35+0.25*Math.sin(t*0.25);
      for(int s=-1;s<=1;s+=2){ Vec3 root=at(s*0.1,y-0.1,0.2), prev=root;
        for(float[] q:w){Vec3 n=at(s*q[0],y-0.1+q[1],0.2+q[0]*flap); line(prev,n,col); line(root,n,col); fill(root,prev,n,root,0x50000000|col); prev=n;}
        line(prev,root,col);}}
    if(v[2]>0){ var m=p.getDeltaMovement(); double lift=Math.min(Math.sqrt(m.x*m.x+m.z*m.z)*2.5,0.7);
      for(int i=0;i<7;i++) for(int j=0;j<4;j++){
        if(v[2]==6&&i>3+(j*3)%4) continue;
        int rgb=switch(v[2]){case 2->java.awt.Color.HSBtoRGB((i+t*0.3f)/10f,0.8f,1f)&0xFFFFFF; case 3->0xFF0000|(40+i*30)<<8;
          case 4->(i*5+j*7+t/6)%9==0?0xFFFFFF:0x24105A; case 5->i%2==0?col:0x101018; default->col;};
        fill(cape(i,j,lift,t),cape(i,j+1,lift,t),cape(i+1,j+1,lift,t),cape(i+1,j,lift,t),0xE0000000|rgb);}}
    if(v[4]==1){Vec3 prev=at(0,0.75,0.15); for(int i=1;i<=8;i++){Vec3 n=at(Math.sin(t*0.2+i*0.5)*0.05*i,0.75-Math.sin(i*0.4)*0.3,0.15+i*0.09); line(prev,n,col); prev=n;}}
    if(v[6]==1){line(at(-0.35,0.7,0.24),at(0.3,y+0.2,0.24),0xE8F0FF); line(at(0.3,y+0.2,0.24),at(0.45,y+0.35,0.24),0xFF3B3B);}
    if(v[7]==1){frame(at(0.8,y+0.3+Math.sin(t*0.15)*0.1,0),t*9f); ring(0.13,0,col); ring(0.09,0.09,0xFFFFFF); ring(0.09,-0.09,0xFFFFFF); frame(pos,p.yBodyRot);}
    if(v[8]==1){ring(0.3,y+0.05,col); for(int j=0;j<2;j++) line(at(0.1+j*0.08,y,0.28),at(0.15+j*0.1,y-0.5,0.4+Math.sin(t*0.3+j)*0.08),col);}
    if(v[9]==1) for(int s=-1;s<=1;s+=2) for(int i=0;i<3;i++){double x=s*(0.32+i*0.08); line(at(x,y+0.02-i*0.05,-0.18),at(x,y+0.12-i*0.05,0),col); line(at(x,y+0.12-i*0.05,0),at(x,y+0.02-i*0.05,0.18),col);}
    frame(pos,p.yHeadRot); double top=h+0.08;
    if(v[5]==1) for(int s=-1;s<=1;s+=2){Vec3 a=at(s*0.04,h-0.12,-0.27),b=at(s*0.22,h-0.12,-0.27),c=at(s*0.22,h-0.22,-0.27),d=at(s*0.04,h-0.22,-0.27); fill(a,b,c,d,0xD0101018); line(a,b,col); line(b,c,col); line(c,d,col); line(d,a,col);}
    switch(v[1]){
      case 1->{ring(0.3,top,0xFFC93C); for(int i=0;i<8;i++){double a=i*Math.PI/4; line(round(a,0.3,top),round(a+Math.PI/8,0.3,top+0.22),0xFFC93C); line(round(a+Math.PI/8,0.3,top+0.22),round(a+Math.PI/4,0.3,top),0xFFC93C);}}
      case 2->{ring(0.45,top,col); ring(0.27,top+0.08,col); ring(0.27,top+0.45,col); for(int i=0;i<16;i++) fill(round(i*Math.PI/8,0.27,top),round((i+1)*Math.PI/8,0.27,top),round((i+1)*Math.PI/8,0.27,top+0.45),round(i*Math.PI/8,0.27,top+0.45),0xE0101018);}
      case 3->{ring(0.6,top,col); cone(0.32,top,at(0.12,top+0.75,0.1),0x2A1050);}
      case 4->{ring(0.33,top,0xFFFFFF); cone(0.3,top,at(0.35,top+0.45,0.15),0xE02030); frame(at(0.35,top+0.45,0.15),0); ring(0.08,0,0xFFFFFF);}
      case 5->{for(int s=-1;s<=1;s+=2){line(at(s*0.2,top,-0.1),at(s*0.34,top+0.15,-0.1),0xFF3B3B); line(at(s*0.34,top+0.15,-0.1),at(s*0.3,top+0.32,-0.15),0xFF3B3B);}}
      case 6->{for(int s=-1;s<=1;s+=2){Vec3 a=at(s*0.08,top,0),b=at(s*0.28,top,0),c=at(s*0.24,top+0.24,0); fill(a,b,c,c,0xA0000000|col); line(a,c,col); line(c,b,col);}}
      case 7->{ring(0.36,top+0.2,0xFFD75C); ring(0.24,top+0.32+Math.sin(t*0.15)*0.04,col);}
      default->{}
    }
  }
  static Vec3 cape(int i,int j,double lift,int t){return at((j-2)*0.14,base.y*0+1.45-i*0.14*(1-lift*0.4),0.17+i*(0.015+lift*0.13)+Math.sin(t*0.3+i*0.8)*0.008*i);}

  static class Menu extends Screen {
    Menu(){super(Component.literal("Cosmetics"));}
    static Component label(int i){return Component.literal(NAME[i]+": "+OPT[i][v[i]]);}
    protected void init(){
      for(int i=0;i<NAME.length;i++){int n=i;
        addRenderableWidget(Button.builder(label(n),b->{v[n]=(v[n]+1)%OPT[n].length; b.setMessage(label(n));}).bounds(width/2-155+i%2*160,30+i/2*24,150,20).build());}
    }
  }
}
