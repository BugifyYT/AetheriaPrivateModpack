import os,re,sys
out=sys.argv[1]
def w(fqn,body):
    p=os.path.join(out,fqn.replace('.','/')+'.java'); os.makedirs(os.path.dirname(p),exist_ok=True)
    pkg,name=fqn.rsplit('.',1); open(p,'w').write(f'package {pkg};\n{body}\n')
N='net.minecraft.'; G=N+'client.gui.'
def cls(f,members='',ext='',kind='class',ann=''):
    n=f.rsplit('.',1)[1]; w(f,f'{ann}public {kind} {n} {ext} {{\n{members}\n}}')
x='{ throw new RuntimeException(); }'
cls(N+'client.MinecraftClient',f'''public net.minecraft.client.font.TextRenderer textRenderer; public net.minecraft.client.gui.screen.Screen currentScreen; public java.io.File runDirectory;
public static MinecraftClient getInstance(){x} public void setScreen(net.minecraft.client.gui.screen.Screen s){x} public void scheduleStop(){x}
public net.minecraft.client.util.Window getWindow(){x} public net.minecraft.client.session.Session getSession(){x} public com.mojang.authlib.GameProfile getGameProfile(){x}
public net.minecraft.client.texture.PlayerSkinProvider getSkinProvider(){x} public net.minecraft.client.sound.SoundManager getSoundManager(){x}''')
cls(N+'client.sound.SoundManager'); cls(N+'client.font.TextRenderer',f'public int getWidth(net.minecraft.text.StringVisitable t){x}')
cls(N+'client.util.Window',f'public int getScaleFactor(){x}'); cls(N+'client.session.Session',f'public String getUsername(){x}')
cls(N+'client.texture.PlayerSkinProvider',f'public java.util.function.Supplier<net.minecraft.entity.player.SkinTextures> supplySkinTextures(com.mojang.authlib.GameProfile p, boolean b){x}')
cls(N+'entity.player.SkinTextures'); cls(N+'client.gl.RenderPipelines','public static com.mojang.blaze3d.pipeline.RenderPipeline GUI_TEXTURED;')
cls('com.mojang.blaze3d.pipeline.RenderPipeline'); cls('com.mojang.authlib.GameProfile'); cls('org.joml.Matrix3x2f','public Matrix3x2f scale(float x,float y){return this;}')
cls('org.joml.Matrix3x2fStack','public Matrix3x2fStack pushMatrix(){return this;} public Matrix3x2fStack popMatrix(){return this;}','extends org.joml.Matrix3x2f')
cls(G+'DrawContext',f'''public void fill(int a,int b,int c,int d,int e){x}
public void drawTexture(com.mojang.blaze3d.pipeline.RenderPipeline p, net.minecraft.util.Identifier id,int x,int y,float u,float v,int w,int h,int rw,int rh,int tw,int th,int color){x}
public void drawText(net.minecraft.client.font.TextRenderer r, net.minecraft.text.Text t,int x,int y,int c,boolean s){x} public org.joml.Matrix3x2fStack getMatrices(){x}''')
cls(G+'PlayerSkinDrawer',f'public static void draw(DrawContext c, net.minecraft.entity.player.SkinTextures t,int x,int y,int s){x}')
cls(G+'Drawable','void render(DrawContext c,int x,int y,float d);',kind='interface')
cls(G+'Element','default boolean keyPressed(net.minecraft.client.input.KeyInput k){return false;}',kind='interface')
cls(G+'Selectable',kind='interface')
cls(G+'widget.Widget','void setX(int x); void setY(int y); int getX(); int getY(); int getWidth(); int getHeight();',kind='interface')
cls(G+'widget.ClickableWidget',f'''public boolean active; public boolean visible;
public ClickableWidget(int x,int y,int w,int h, net.minecraft.text.Text m){{}}
public void render(net.minecraft.client.gui.DrawContext c,int x,int y,float d){x}
protected abstract void renderWidget(net.minecraft.client.gui.DrawContext c,int x,int y,float d);
protected abstract void appendClickableNarrations(net.minecraft.client.gui.screen.narration.NarrationMessageBuilder b);
protected void appendDefaultNarrations(net.minecraft.client.gui.screen.narration.NarrationMessageBuilder b){x}
public void onClick(net.minecraft.client.gui.Click c, boolean d){x}
public void playDownSound(net.minecraft.client.sound.SoundManager s){x}
public net.minecraft.text.Text getMessage(){x} public boolean isHovered(){x} public boolean isFocused(){x}
public void setX(int x){{}} public void setY(int y){{}} public int getX(){x} public int getY(){x} public int getWidth(){x} public int getHeight(){x}''',
 'implements net.minecraft.client.gui.Drawable, net.minecraft.client.gui.Element, net.minecraft.client.gui.Selectable, Widget','abstract class')
cls(G+'widget.PressableWidget','public PressableWidget(){super(0,0,0,0,null);} public abstract void onPress(net.minecraft.client.input.AbstractInput i);','extends ClickableWidget','abstract class')
cls(G+'widget.ButtonWidget',f'''public static Builder builder(net.minecraft.text.Text t, PressAction a){x}
public static class Builder {{ public Builder dimensions(int a,int b,int c,int d){x} public ButtonWidget build(){x} }}
public interface PressAction {{ void onPress(ButtonWidget b); }}''','extends PressableWidget','abstract class')
cls(G+'Click','','implements net.minecraft.client.input.AbstractInput')
cls(N+'client.input.AbstractInput','default boolean isEnterOrSpace(){return false;}',kind='interface')
cls(N+'client.input.KeyInput','','implements AbstractInput')
cls(G+'screen.narration.NarrationMessageBuilder',kind='interface')
cls(G+'screen.Screen',f'''public int width; public int height;
protected <T extends net.minecraft.client.gui.Element & net.minecraft.client.gui.Drawable & net.minecraft.client.gui.Selectable> T addDrawableChild(T t){x}
protected void remove(net.minecraft.client.gui.Element e){x}''')
for s in ('TitleScreen','GameMenuScreen','world.CreateWorldScreen','world.SelectWorldScreen','multiplayer.ConnectScreen'):
    cls(G+'screen.'+s,f'public {s.split(".")[-1]}(){{}}','extends net.minecraft.client.gui.screen.Screen')
cls(G+'screen.multiplayer.MultiplayerScreen','public MultiplayerScreen(net.minecraft.client.gui.screen.Screen p){}','extends net.minecraft.client.gui.screen.Screen')
cls(N+'client.realms.gui.screen.RealmsMainScreen','','extends net.minecraft.client.gui.screen.Screen')
T=N+'text.'
cls(T+'StringVisitable',kind='interface'); cls(T+'TextContent',kind='interface')
cls(T+'TranslatableTextContent',f'public String getKey(){x}','implements TextContent')
cls(T+'Text',f'''static MutableText literal(String s){x} TextContent getContent(); String getString();''','extends StringVisitable','interface')
cls(T+'MutableText',f'public MutableText setStyle(Style s){x} public TextContent getContent(){x} public String getString(){x}','implements Text')
cls(T+'Style',f'public static Style EMPTY; public Style withFont(StyleSpriteSource s){x}')
cls(T+'StyleSpriteSource','record Font(net.minecraft.util.Identifier id) implements StyleSpriteSource {}',kind='interface')
cls(N+'util.Identifier',f'public static Identifier of(String a,String b){x}')
F='net.fabricmc.'
cls(F+'api.ClientModInitializer','void onInitializeClient();',kind='interface')
cls(F+'fabric.api.event.Event',f'public void register(T t){x}','',ann='') if False else w(F+'fabric.api.event.Event','public abstract class Event<T> { public abstract void register(T t); }')
cls(F+'fabric.api.client.event.lifecycle.v1.ClientTickEvents','public static net.fabricmc.fabric.api.event.Event<EndTick> END_CLIENT_TICK; public interface EndTick { void onEndTick(net.minecraft.client.MinecraftClient c); }')
cls(F+'fabric.api.client.screen.v1.ScreenEvents','public static net.fabricmc.fabric.api.event.Event<AfterInit> AFTER_INIT; public interface AfterInit { void afterInit(net.minecraft.client.MinecraftClient c, net.minecraft.client.gui.screen.Screen s, int w, int h); }')
cls(F+'fabric.api.client.screen.v1.Screens',f'public static java.util.List<net.minecraft.client.gui.widget.ClickableWidget> getButtons(net.minecraft.client.gui.screen.Screen s){x}')
cls('org.lwjgl.glfw.GLFW',f'''public static final int GLFW_PRESS=1,GLFW_KEY_P=80,GLFW_KEY_LEFT_SHIFT=340,GLFW_KEY_LEFT_CONTROL=341,GLFW_KEY_LEFT_ALT=342,GLFW_KEY_RIGHT_SHIFT=344,GLFW_KEY_RIGHT_CONTROL=345,GLFW_KEY_RIGHT_ALT=346;
public static long glfwGetCurrentContext(){x} public static int glfwGetKey(long w,int k){x}''')
M='org.spongepowered.asm.mixin.'
R='@java.lang.annotation.Retention(java.lang.annotation.RetentionPolicy.RUNTIME) '
w(M+'Mixin','public @interface Mixin { Class<?>[] value() default {}; }')
w(M+'injection.At',R+'public @interface At { String value(); }')
w(M+'injection.ModifyVariable',R+'public @interface ModifyVariable { String[] method(); At at(); boolean argsOnly() default false; }')
w(M+'injection.Inject',R+'public @interface Inject { String[] method(); At[] at(); boolean cancellable() default false; }')
w(M+'gen.Invoker',R+'public @interface Invoker { String value() default ""; }')
w(M+'injection.callback.CallbackInfo','public class CallbackInfo { public void cancel(){} }')
