import java.io.*; import java.nio.file.*; import java.util.*; import java.util.jar.*; import java.util.zip.*;
import jdk.internal.org.objectweb.asm.*; import jdk.internal.org.objectweb.asm.commons.*; import jdk.internal.org.objectweb.asm.tree.*;

/** Remaps Yarn-named classes to intermediary and fails on any Minecraft member Yarn does not know. */
public class Remap {
    static Map<String,String> classes=new HashMap<>(), members=new HashMap<>(), supers=new HashMap<>();
    static Map<String,List<String>> parents=new HashMap<>();
    static List<String> errors=new ArrayList<>(); static Set<String> mapped=new TreeSet<>();
    static List<String[]> raw=new ArrayList<>(); static Map<String,String> inter=new HashMap<>();

    static void load(Path dir) throws IOException {
        try(var s=Files.walk(dir)){ for(Path p:s.filter(f->f.toString().endsWith(".mapping")).toList()){
            Deque<String[]> stack=new ArrayDeque<>();
            for(String line:Files.readAllLines(p)){
                int depth=0; while(depth<line.length()&&line.charAt(depth)=='\t')depth++;
                String[] t=line.trim().split(" ");
                if(t[0].equals("CLASS")){ while(stack.size()>depth)stack.pop();
                    String obf=t[1], named=t.length>2?t[2]:t[1];
                    if(depth>0){ String[] o=stack.peek(); obf=obf.contains("/")?obf:o[0]+"$"+obf; named=o[1]+"$"+named; }
                    stack.push(new String[]{obf,named}); classes.put(named,obf);
                } else if((t[0].equals("METHOD")||t[0].equals("FIELD")) && t.length==4){
                    while(stack.size()>depth)stack.pop();
                    raw.add(new String[]{stack.peek()[1],t[1],t[2],t[3]});
                }
            }
        }}
        for(String[] r:raw) members.put(r[0]+" "+r[2]+" "+r[3], r[1]); // owner(named) name desc(intermediary)
    }
    static Set<String> declared=new HashSet<>();
    static boolean inStubParent(String owner,String name,String desc){
        for(String p:parents.getOrDefault(owner,List.of())){
            if(p.startsWith("net/minecraft/")&&declared.contains(p+" "+name+" "+desc))return true;
            if(inStubParent(p,name,desc))return true; }
        return false; }
    static String find(String owner,String name,String desc){
        String hit=members.get(owner+" "+name+" "+desc); if(hit!=null)return hit;
        for(String p:parents.getOrDefault(owner,List.of())){ String r=find(p,name,desc); if(r!=null)return r; }
        return null;
    }
    static boolean minecraft(String owner){
        if(owner.startsWith("net/minecraft/"))return true;
        for(String p:parents.getOrDefault(owner,List.of())) if(minecraft(p))return true;
        return false;
    }
    public static void main(String[] args) throws IOException {
        load(Path.of(args[0])); Path stubs=Path.of(args[1]), mod=Path.of(args[2]), res=Path.of(args[3]), out=Path.of(args[4]);
        for(Path root:List.of(stubs,mod)) try(var s=Files.walk(root)){ for(Path p:s.filter(f->f.toString().endsWith(".class")).toList()){
            ClassReader r=new ClassReader(Files.readAllBytes(p)); List<String> l=new ArrayList<>();
            if(r.getSuperName()!=null)l.add(r.getSuperName()); l.addAll(List.of(r.getInterfaces())); parents.put(r.getClassName(),l);
            r.accept(new ClassVisitor(Opcodes.ASM9){ @Override public MethodVisitor visitMethod(int a,String n,String d,String g,String[] e){ declared.add(r.getClassName()+" "+n+" "+d); return null; } },0); }}
        Map<String,String> strings=new HashMap<>();
        Remapper mapper=new Remapper(){
            @Override public String map(String n){ String m=classes.get(n); if(m==null&&n.startsWith("net/minecraft/"))errors.add("unknown class "+n); return m==null?n:m; }
            String plain(String desc){ // descriptor in intermediary, without recording errors twice
                StringBuilder b=new StringBuilder(); var x=java.util.regex.Pattern.compile("L([^;]+);").matcher(desc);
                while(x.find())x.appendReplacement(b,java.util.regex.Matcher.quoteReplacement("L"+classes.getOrDefault(x.group(1),x.group(1))+";")); x.appendTail(b); return b.toString(); }
            String member(String owner,String name,String desc){
                if(!minecraft(owner)||name.startsWith("<")||name.startsWith("lambda$")||name.startsWith("aetheria$"))return name;
                // Text.getString comes from com.mojang.brigadier.Message, a library that is not obfuscated
                if(owner.equals("net/minecraft/text/Text")&&name.equals("getString")&&desc.equals("()Ljava/lang/String;"))return name;
                String hit=find(owner,name,plain(desc));
                if(hit!=null){mapped.add(owner+"."+name+desc+" -> "+hit);return hit;}
                if(!owner.startsWith("com/aetheria/")) errors.add("unmapped "+owner+"."+name+" "+desc);
                else if(inStubParent(owner,name,desc)) errors.add("override not found in mappings "+owner+"."+name+desc);
                return name; }
            @Override public String mapMethodName(String o,String n,String d){ return member(o,n,d); }
            @Override public String mapFieldName(String o,String n,String d){ return member(o,n,d); }
            @Override public Object mapValue(Object v){ if(v instanceof String s&&strings.containsKey(s))return strings.get(s); return super.mapValue(v); }
        };
        // mixin annotation strings
        strings.put("setScreen(Lnet/minecraft/client/gui/screen/Screen;)V", find("net/minecraft/client/MinecraftClient","setScreen","(Lnet/minecraft/class_437;)V")+"(Lnet/minecraft/class_437;)V");
        strings.put("render(Lnet/minecraft/client/gui/DrawContext;IIF)V", find("net/minecraft/client/gui/Drawable","render","(Lnet/minecraft/class_332;IIF)V")+"(Lnet/minecraft/class_332;IIF)V");
        strings.put("addDrawableChild", find("net/minecraft/client/gui/screen/Screen","addDrawableChild","(Lnet/minecraft/class_364;)Lnet/minecraft/class_364;"));
        strings.put("onPress", find("net/minecraft/client/gui/widget/PressableWidget","onPress","(Lnet/minecraft/class_11907;)V"));
        strings.put("remove", find("net/minecraft/client/gui/screen/Screen","remove","(Lnet/minecraft/class_364;)V"));
        if(strings.containsValue(null)||strings.values().stream().anyMatch(v->v.startsWith("null")))errors.add("mixin target unresolved "+strings);
        Map<String,byte[]> entries=new TreeMap<>();
        try(var s=Files.walk(mod)){ for(Path p:s.filter(f->f.toString().endsWith(".class")).toList()){
            ClassReader r=new ClassReader(Files.readAllBytes(p)); ClassWriter w=new ClassWriter(0);
            r.accept(new ClassRemapper(w,mapper),0); entries.put(r.getClassName()+".class",w.toByteArray()); }}
        try(var s=Files.walk(res)){ for(Path p:s.filter(Files::isRegularFile).toList()) entries.put(res.relativize(p).toString().replace('\\','/'),Files.readAllBytes(p)); }
        if(!errors.isEmpty()){ errors.forEach(System.out::println); System.exit(1); }
        Manifest man=new Manifest(); man.getMainAttributes().putValue("Manifest-Version","1.0");
        man.getMainAttributes().putValue("Fabric-Mapping-Namespace","intermediary"); man.getMainAttributes().putValue("Fabric-Minecraft-Version","1.21.11");
        ByteArrayOutputStream mb=new ByteArrayOutputStream(); man.write(mb);
        try(ZipOutputStream z=new ZipOutputStream(Files.newOutputStream(out))){
            entries.put("META-INF/MANIFEST.MF",mb.toByteArray());
            for(var e:entries.entrySet()){ ZipEntry ze=new ZipEntry(e.getKey()); ze.setTime(315532800000L); z.putNextEntry(ze); z.write(e.getValue()); } }
        mapped.forEach(System.out::println); System.out.println("OK "+mapped.size()+" member mappings, "+entries.size()+" entries");
    }
}
