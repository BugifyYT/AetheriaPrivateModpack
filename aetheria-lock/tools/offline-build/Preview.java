import com.aetheria.lock.ui.*;
import com.aetheria.lock.ui.Canvas; import com.aetheria.lock.ui.Canvas.Font; import com.aetheria.lock.ui.Canvas.Art;
import java.awt.*; import java.awt.geom.*; import java.awt.image.BufferedImage; import java.io.*; import javax.imageio.ImageIO;

public class Preview implements Canvas {
    static final String R="../../src/main/resources/assets/aetherialock";
    final Graphics2D g; Preview(Graphics2D g){this.g=g;}
    static java.awt.Font face(Font f){ try{ return java.awt.Font.createFont(java.awt.Font.TRUETYPE_FONT,new File(R+"/font/hanken_"+(f==Font.BUTTON?"bold":"medium")+".ttf")).deriveFont((float)f.size);}catch(Exception e){throw new RuntimeException(e);} }
    public void fill(int a,int b,int c,int d,int argb){ g.setColor(new Color(argb,true)); g.fillRect(a,b,c-a,d-b); }
    public void image(Art art,int x,int y,int w,int h,int argb){ try{ var old=g.getComposite(); g.setComposite(AlphaComposite.SrcOver.derive((argb>>>24)/255f));
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, art==Art.WORDMARK?RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR:RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(ImageIO.read(new File(R+"/textures/"+art.file+".png")),x,y,w,h,null); g.setComposite(old);}catch(IOException e){throw new UncheckedIOException(e);} }
    public void text(String t,Font f,int x,int base,int argb){ g.setFont(face(f)); g.setColor(new Color(argb,true)); g.drawString(t,x,base); }
    public int textWidth(String t,Font f){ return g.getFontMetrics(face(f)).stringWidth(t); }

    static void shot(String name,int w,int h,int guiScale,boolean unlocked) throws Exception {
        Layout l=Layout.of(w/guiScale,h/guiScale,guiScale);
        var img=new BufferedImage(w,h,BufferedImage.TYPE_INT_RGB); var g=img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.scale(l.scale()*guiScale,l.scale()*guiScale);
        var c=new Preview(g); long age=5000;
        Painter.scene(c,l.width(),l.height(),123456);
        Painter.navigation(c,l.width(),age);
        Painter.hero(c,l,LauncherInfo.line(new File("fake/minecraft"),"1.21.11"),age);
        int y=l.buttonTop(), x=56;
        Painter.button(c,Painter.Style.PRIMARY,"Play",x,y,164,58,0,false,true,1); x+=180;
        if(unlocked) for(String s:new String[]{"Singleplayer","Multiplayer"}){ Painter.button(c,Painter.Style.GLASS,s,x,y,172,58,0,false,true,1); x+=184; }
        Painter.button(c,Painter.Style.GLASS,"Exit Game",x,y,148,58,0,false,true,1);
        int nx=68+c.textWidth("Home",Font.BODY)+29;
        for(String s:new String[]{"Settings","Language","Accessibility Settings"}){ int tw=c.textWidth(s,Font.BODY); Painter.button(c,Painter.Style.NAV,s,nx-8,8,tw+16,34,0,false,true,1); nx+=tw+29; }
        String cr="Copyright Mojang AB. Do not distribute!"; int cw=c.textWidth(cr,Font.SMALL)+8;
        Painter.button(c,Painter.Style.CREDIT,cr,l.width()-cw-12,l.height()-30,cw,22,0,false,true,1);
        int tx=l.width()-28-c.textWidth("buggy212",Font.BODY); c.text("buggy212",Font.BODY,tx,Font.BODY.baseline(24),-1); c.fill(tx-32,13,tx-10,35,0xFF3A2A22);
        ImageIO.write(img,"png",new File(name));
    }
    static void check(boolean ok,String what){ if(!ok) throw new AssertionError(what); System.out.println("pass "+what); }
    public static void main(String[] a) throws Exception {
        new File("fake/minecraft").mkdirs();
        try(var p=new PrintWriter("fake/instance.cfg")){ p.println("[General]\nManagedPackVersionName=1.1.0\ntotalTimePlayed=18000"); }
        check(LauncherInfo.line(new File("fake/minecraft/."),"1.21.11").equals("Modpack 1.1.0 on Minecraft 1.21.11, played for 5 hours"),"launcher info line, relative game dir");
        check(LauncherInfo.line(new File("/nonexistent/x"),"1.21.11").equals("Minecraft 1.21.11"),"no instance.cfg falls back");
        for(int[] s:new int[][]{{854,480,2},{1280,720,3},{1920,1080,4},{2560,1440,2},{3440,1440,3},{800,900,2},{640,480,2}}){
            Layout l=Layout.of(s[0]/s[2],s[1]/s[2],s[2]);
            check(56+164+16+2*184+148 < l.width() && l.height()>400, "bottom row fits at "+s[0]+"x"+s[1]+" (design "+l.width()+"x"+l.height()+")");
        }
        shot("preview_1919x1032.png",1919,1032,3,false);
        shot("preview_unlocked_1280x720.png",1280,720,2,true);
        shot("preview_854x480.png",854,480,2,false);
    }
}
