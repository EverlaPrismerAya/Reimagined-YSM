package net.everla.ysmJsLib;

import com.google.gson.*;
import org.mozilla.javascript.*;
import java.util.*;

/** Each instance owns its JS scope; Java objects are never wrapped for script access. */
public final class ScriptRuntime {
    private static final com.sun.management.ThreadMXBean ALLOCATIONS = java.lang.management.ManagementFactory.getThreadMXBean() instanceof com.sun.management.ThreadMXBean bean && bean.isThreadAllocatedMemorySupported() ? bean : null;
    private static long allocated(){return ALLOCATIONS==null?0:ALLOCATIONS.getThreadAllocatedBytes(Thread.currentThread().getId());}
    private static final ContextFactory FACTORY = new ContextFactory() {
        protected Context makeContext() {
            Context cx=super.makeContext();cx.setOptimizationLevel(-1);cx.setLanguageVersion(Context.VERSION_ES6);
            cx.setInstructionObserverThreshold(256);cx.setClassShutter(name -> false);cx.setMaximumInterpreterStackDepth(128);
            return cx;
        }
        protected void observeInstructionCount(Context cx,int count) {
            int left=(int)cx.getThreadLocal(ScriptRuntime.class)-count;
            cx.putThreadLocal(ScriptRuntime.class,left);
            if(left<0 || System.nanoTime()>(long)cx.getThreadLocal("deadline") || allocated()-(long)cx.getThreadLocal("allocated")>(long)cx.getThreadLocal("allocationLimit"))throw new BudgetExceeded();
        }
    };
    private static final String LIMITS = """
        (function(global) {
            const A = Array;
            const limit = 65536;
            const textLimit = 1048576;
            function fail() { throw new RangeError('RYSM script data limit exceeded'); }
            function array() {
                if(arguments.length === 1 && typeof arguments[0] === 'number' && arguments[0] > limit) fail();
                if(arguments.length > limit) fail();
                return A.apply(null, arguments);
            }
            array.prototype = A.prototype;
            array.isArray = A.isArray;
            global.Array = array;
            A.prototype.constructor = array;
            ['push','unshift','splice','concat','fill','map','filter','slice','join','sort','reverse','reduce','reduceRight','forEach','every','some','indexOf','lastIndexOf','includes'].forEach(function(name) {
                const original = A.prototype[name];
                if(!original) return;
                A.prototype[name] = function() {
                    if(this.length > limit || arguments.length + this.length > limit) fail();
                    if(name === 'join') {
                        const separator = arguments.length ? String(arguments[0]) : ',';
                        let size = separator.length * this.length;
                        for(let i=0;i<this.length;i++) { size += String(this[i]).length; if(size>textLimit)fail(); }
                    }
                    if(name === 'concat') {
                        let size=this.length;
                        for(let i=0;i<arguments.length;i++)size += A.isArray(arguments[i]) ? arguments[i].length : 1;
                        if(size>limit)fail();
                    }
                    const result = original.apply(this, arguments);
                    if(A.isArray(result) && result.length > limit) fail();
                    return result;
                };
            });
            ['repeat','padStart','padEnd','concat','split'].forEach(function(name) {
                const original = String.prototype[name];
                if(!original)return;
                String.prototype[name] = function() {
                    if(this.length>textLimit)fail();
                    if(name==='repeat' && this.length * Number(arguments[0]) > textLimit)fail();
                    if((name==='padStart'||name==='padEnd') && Number(arguments[0])>textLimit)fail();
                    if(name==='concat') { let size=this.length; for(let i=0;i<arguments.length;i++)size+=String(arguments[i]).length; if(size>textLimit)fail(); }
                    const result=original.apply(this,arguments);
                    if(A.isArray(result)&&result.length>limit)fail();
                    return result;
                };
            });
        })(this);
        """;
    static final class BudgetExceeded extends Error {}
    public record Molang(org.mozilla.javascript.Function function,double fallback,boolean sync) {}
    public final Map<String,JsonObject> groups=new LinkedHashMap<>();
    public final Map<String,JsonObject> cosmic=new LinkedHashMap<>();
    public final Map<String,Molang> molang=new LinkedHashMap<>();
    private final List<org.mozilla.javascript.Function> updates=new ArrayList<>();
    private record Pose(org.mozilla.javascript.Function function,boolean interpolate) {}
    private final List<Pose> poses=new ArrayList<>();
    private record Program(Map<String,ScriptDeclarations.Entry> declarations,List<Script> scripts) {}
    private static final Map<String,java.lang.ref.WeakReference<Program>> PROGRAMS=new HashMap<>();
    private final Program program;
    private static synchronized Program cachedProgram(String digest){PROGRAMS.values().removeIf(ref->ref.get()==null);var ref=PROGRAMS.get(digest);return ref==null?null:ref.get();}
    private static synchronized void cacheProgram(String digest,Program program){PROGRAMS.put(digest,new java.lang.ref.WeakReference<>(program));}
    private final Set<String> evaluating=new HashSet<>();
    private final Set<String> warned=new HashSet<>();
    private ScriptableObject scope;
    private Scriptable state;
    private boolean registering=true;
    public boolean logKeyBindingsRequested;
    public final ScriptBundle bundle;
    public ScriptRuntime(ScriptBundle bundle) {
        this.bundle=bundle;
        Program program=cachedProgram(bundle.digest);
        Program[] loaded={program};
        var declarations=program==null?ScriptDeclarations.read(bundle):program.declarations();
        Program cached=program;
        run(cx -> {
            scope=cx.initSafeStandardObjects();
            ScriptableObject.getFunctionPrototype(scope).delete("constructor");
            cx.evaluateString(scope, LIMITS, "rysmjs-limits",1,null);
            for(String key:List.of("eval","Function","Packages","java","javax","org","com","getClass","RegExp"))ScriptableObject.deleteProperty(scope,key);
            var api=object(cx);
            define(api,"model",this::model);
            api.sealObject();ScriptableObject.defineProperty(scope,"Rysm",api,ScriptableObject.READONLY|ScriptableObject.PERMANENT);
            JsonArray scripts=bundle.manifest().getAsJsonArray("scripts");
            if(scripts==null || scripts.size()>64)throw new IllegalArgumentException("Expected at most 64 script entries");
            var compiled=new ArrayList<Script>();
            if(cached!=null) {for(Script script:cached.scripts())script.exec(cx,scope);}
            else for(JsonElement script:scripts) {
                String path="rysm/"+script.getAsString();
                try {ScriptBundle.checkPath(path);}catch(Exception e){throw new IllegalArgumentException(e);}
                String source=bundle.text(path);
                var env=new CompilerEnvirons();env.setLanguageVersion(Context.VERSION_ES6);
                new Parser(env).parse(source,path,1).visit(node->{
                    if(node instanceof org.mozilla.javascript.ast.RegExpLiteral)throw new IllegalArgumentException("Regular expressions are unavailable in model scripts");
                    if(node instanceof org.mozilla.javascript.ast.ArrayLiteral a && a.getElements().size()>65536)throw new IllegalArgumentException("Array literal too large");
                    return true;
                });
                Script executable=cx.compileString(source,path,1,null);compiled.add(executable);executable.exec(cx,scope);
            }
            if(!molang.keySet().equals(declarations.keySet()))throw new IllegalArgumentException("Molang declarations must register unconditionally at load time");
            for(var entry:molang.entrySet()) {
                var declared=declarations.get(entry.getKey());var actual=entry.getValue();
                if(declared.sync()!=actual.sync() || declared.fallback()!=actual.fallback())throw new IllegalArgumentException("Molang declaration mismatch: "+entry.getKey());
            }
            if(molang.values().stream().filter(Molang::sync).count()>ScriptSync.MAX_VALUES)throw new IllegalArgumentException("At most 64 synchronized Molang values");
            if(cached==null){loaded[0]=new Program(Map.copyOf(declarations),List.copyOf(compiled));cacheProgram(bundle.digest,loaded[0]);}
            registering=false;state=cx.newObject(scope);return null;
        });
        this.program=loaded[0];
    }
    private Object model(Object[] args) {
        if(!registering)throw new IllegalStateException("Registration is closed");
        if((args.length!=2 && args.length!=3) || !(args[0] instanceof CharSequence) || !(args[1] instanceof org.mozilla.javascript.Function f))
            throw new IllegalArgumentException("Expected Rysm.model(eventName, callback)");
        String type=Context.toString(args[0]);
        if(type.equals("tick") || type.equals("pose")) {
            boolean interpolate=false;
            if(args.length==3) {
                if(!type.equals("pose") || !(args[2] instanceof Scriptable options))throw new IllegalArgumentException("Options are only available for pose");
                for(Object key:options.getIds())if(!key.equals("interpolate"))throw new IllegalArgumentException("Unknown pose option: "+key);
                Object value=ScriptableObject.getProperty(options,"interpolate");
                if(value!=Scriptable.NOT_FOUND) {if(!(value instanceof Boolean))throw new IllegalArgumentException("interpolate must be boolean");interpolate=(Boolean)value;}
            }
            var function=callback(new Object[]{f});
            if(type.equals("tick"))updates.add(function);else poses.add(new Pose(function,interpolate));return null;
        }
        if(args.length!=2)throw new IllegalArgumentException("Unexpected event options");
        var event=object(Context.getCurrentContext());
        switch(type) {
            case "group_modifier" -> define(event,"modify",this::modifyGroup);
            case "molang" -> define(event,"register",this::registerMolang);
            case "cosmic" -> define(event,"register",values->{register(cosmic,values);return null;});
            case "load" -> define(event,"logKeyBindings",values->{if(registering)logKeyBindingsRequested=true;return null;});
            default -> throw new IllegalArgumentException("Unknown model event: "+type);
        }
        event.sealObject();f.call(Context.getCurrentContext(),scope,scope,new Object[]{event});return null;
    }
    private Object modifyGroup(Object[] values) {
        if(!registering)throw new IllegalStateException("Registration is closed");
        if(values.length<1 || values.length>2)throw new IllegalArgumentException("Expected group name and optional properties");
        String group=name(values[0]);
        if(!groups.containsKey(group) && groups.size()>=512)throw new IllegalArgumentException("Too many registrations");
        groups.computeIfAbsent(group,key->new JsonObject());
        if(values.length==2)mergeGroup(group,properties(values[1]));
        var builder=object(Context.getCurrentContext());
        for(String key:List.of("physics","end","collider","glow","item","facingCamera","cosmic","outline","frameAnimation","extraCulling"))
            define(builder,key,options -> {
                if(!registering)throw new IllegalStateException("Registration is closed");
                if(options.length>1)throw new IllegalArgumentException("Expected one effect value");
                var patch=new JsonObject();
                Object value=options.length==0?Boolean.TRUE:options[0];
                if(value instanceof Boolean b)patch.addProperty(key,b);
                else patch.add(key,properties(value));
                mergeGroup(group,patch);return builder;
            });
        builder.sealObject();return builder;
    }
    private Object registerMolang(Object[] args) {
        if(!registering)throw new IllegalStateException("Registration is closed");
        if(args.length<2 || args.length>3 || !(args[1] instanceof org.mozilla.javascript.Function f))throw new IllegalArgumentException("Expected Molang callback");
        String name=name(args[0]);
        if(!name.matches("[a-z_][a-z0-9_]*"))throw new IllegalArgumentException("Molang name must be a lowercase identifier without rysmjs. prefix");
        double fallback=0;
        boolean sync=false;
        if(args.length>2 && args[2] instanceof Scriptable options) {
            Object v=ScriptableObject.getProperty(options,"fallback");if(v!=Scriptable.NOT_FOUND)fallback=finite(v);
            Object s=ScriptableObject.getProperty(options,"sync");
            if(s!=Scriptable.NOT_FOUND){if(!(s instanceof Boolean))throw new IllegalArgumentException("sync must be boolean");sync=(Boolean)s;}
        }
        if(sync && f instanceof NativeFunction fn && fn.getLength()>1)throw new IllegalArgumentException("Synchronized Molang cannot accept numeric arguments");
        if(molang.putIfAbsent(name,new Molang(f,fallback,sync))!=null)throw new IllegalArgumentException("Duplicate Molang: "+name);
        if(molang.size()>256)throw new IllegalArgumentException("Too many Molang registrations");return null;
    }
    private org.mozilla.javascript.Function callback(Object[] args) {
        if(!registering)throw new IllegalStateException("Registration is closed");
        if(args.length!=1 || !(args[0] instanceof org.mozilla.javascript.Function f) || updates.size()+poses.size()>=64)
            throw new IllegalArgumentException("Expected callback (maximum 64)");return f;
    }
    private JsonObject properties(Object value) {
        if(!(value instanceof Scriptable))throw new IllegalArgumentException("Expected properties object");
        String text=Context.toString(NativeJSON.stringify(Context.getCurrentContext(),scope,value,null,null));
        if(text.length()>65536)throw new IllegalArgumentException("Registration too large");
        return JsonParser.parseString(text).getAsJsonObject();
    }
    private void mergeGroup(String name,JsonObject patch) {
        var merged=groups.get(name).deepCopy();
        for(var entry:patch.entrySet()) {
            String key=entry.getKey();var value=entry.getValue();
            if(value.isJsonObject() && merged.has(key) && merged.get(key).isJsonObject())
                for(var field:value.getAsJsonObject().entrySet())merged.getAsJsonObject(key).add(field.getKey(),field.getValue());
            else merged.add(key,value);
        }
        if(merged.toString().length()>65536)throw new IllegalArgumentException("Registration too large");
        groups.put(name,merged);
    }
    private void register(Map<String,JsonObject> target,Object[] args) {
        if(!registering)throw new IllegalStateException("Registration is closed");
        if(args.length!=2 || !(args[1] instanceof Scriptable))throw new IllegalArgumentException("Expected name and properties");
        String name=name(args[0]);
        if(target.putIfAbsent(name,properties(args[1]))!=null)throw new IllegalArgumentException("Duplicate registration: "+name);
        if(target.size()>512)throw new IllegalArgumentException("Too many registrations");
    }
    private static String name(Object value) {
        String name=Context.toString(value);
        if(name.isBlank() || name.length()>256 || name.contains("/") || name.contains("\\") || name.contains(".."))throw new IllegalArgumentException("Invalid registration name");return name;
    }
    public static double finite(Object value) {
        double v=value instanceof Boolean b?(b?1:0):Context.toNumber(value);
        if(!Double.isFinite(v))throw new IllegalArgumentException("Expected finite number");return v;
    }
    public ScriptableObject object(Context cx) {return (ScriptableObject)cx.newObject(scope);}
    public void define(Scriptable target,String name,java.util.function.Function<Object[],Object> body) {
        var fn=new BaseFunction(scope,ScriptableObject.getFunctionPrototype(scope)) {
            public Object call(Context cx,Scriptable s,Scriptable self,Object[] args) {return body.apply(args);}
        };
        ScriptableObject.defineProperty(target,name,fn,ScriptableObject.READONLY|ScriptableObject.PERMANENT);
    }
    public void readonly(ScriptableObject target,String name,java.util.function.Supplier<Object> value) {
        var getter=new BaseFunction(scope,ScriptableObject.getFunctionPrototype(scope)) {
            public Object call(Context cx,Scriptable s,Scriptable self,Object[] args){return value.get();}
        };
        target.setGetterOrSetter(name,0,getter,false);target.setAttributes(name,ScriptableObject.PERMANENT);
    }
    public ScriptableObject snapshot(Map<String,?> values) {return snapshot(values,out->{});}
    public ScriptableObject snapshot(Map<String,?> values,java.util.function.Consumer<ScriptableObject> methods) {
        var out=object(Context.getCurrentContext());
        for(var e:values.entrySet()) {
            Object v=e.getValue();
            if(v instanceof Map m && !(v instanceof Scriptable))v=snapshot(m);
            if(!(v instanceof String || v instanceof Number || v instanceof Boolean || v instanceof Scriptable))throw new IllegalArgumentException("Unsupported bridge value");
            ScriptableObject.defineProperty(out,e.getKey(),v,ScriptableObject.READONLY|ScriptableObject.PERMANENT);
        }
        methods.accept(out);out.sealObject();return out;
    }
    public Object run(java.util.function.Function<Context,Object> work) {
        return FACTORY.call(cx -> {
            boolean outer=cx.getThreadLocal(ScriptRuntime.class)==null;
            if(outer){cx.putThreadLocal(ScriptRuntime.class,200000);cx.putThreadLocal("deadline",System.nanoTime()+(registering?2_000_000_000L:100_000_000L));cx.putThreadLocal("allocated",allocated());cx.putThreadLocal("allocationLimit",registering?128L*1024*1024:32L*1024*1024);}
            try{return work.apply(cx);}finally{if(outer){cx.removeThreadLocal(ScriptRuntime.class);cx.removeThreadLocal("deadline");cx.removeThreadLocal("allocated");cx.removeThreadLocal("allocationLimit");}}
        });
    }
    public double evaluateQuery(String name,Object[] args,boolean owner,java.util.function.Function<Context,Scriptable> context) {
        var declaration=molang.get(name);return owner?evaluate(name,args,context):declaration==null?0:declaration.fallback();
    }
    public void tick(boolean owner,java.util.function.Function<Context,Scriptable> context){if(owner)callbacks(false,context);}
    public double evaluate(String name,Object[] args,java.util.function.Function<Context,Scriptable> context) {
        Molang m=molang.get(name);if(m==null)return 0;
        if(args.length>32 || Arrays.stream(args).anyMatch(a->!(a instanceof Number n)||!Double.isFinite(n.doubleValue()))) {
            warn(name,new IllegalArgumentException("Expected at most 32 finite numeric arguments"));return m.fallback;
        }
        if(m.sync && args.length!=0){warn(name,new IllegalArgumentException("Synchronized Molang takes no arguments"));return m.fallback;}
        if(!evaluating.add(name)){warn(name,new IllegalStateException("Molang cycle"));return m.fallback;}
        try {
            return (double)run(cx -> {
                Object[] all=new Object[args.length+1];all[0]=context.apply(cx);System.arraycopy(args,0,all,1,args.length);
                return finite(m.function.call(cx,scope,scope,all));
            });
        } catch(BudgetExceeded|RuntimeException e){warn(name,e);return m.fallback;}
        finally{evaluating.remove(name);}
    }
    public void callbacks(boolean pose,java.util.function.Function<Context,Scriptable> context) {
        if(pose){poses(context,value->{});return;}
        if(updates.isEmpty())return;
        try {run(cx -> {for(var f:updates)f.call(cx,scope,scope,new Object[]{context.apply(cx)});return null;});}
        catch(BudgetExceeded|RuntimeException e){warn("update",e);}
    }
    public void poses(java.util.function.Function<Context,Scriptable> context,java.util.function.Consumer<Boolean> before) {
        if(poses.isEmpty())return;
        try {run(cx -> {for(var pose:poses){before.accept(pose.interpolate());pose.function().call(cx,scope,scope,new Object[]{context.apply(cx)});}return null;});}
        catch(BudgetExceeded|RuntimeException e){warn("pose",e);}
    }
    public ScriptableObject game(java.util.function.Consumer<String> output) {
        var game=object(Context.getCurrentContext());
        ScriptableObject.putProperty(game,"model",snapshot(Map.of("state",state)));
        define(game,"print",args->{output.accept(message(args));return null;});
        return game;
    }
    private String message(Object[] args) {
        var text=new StringBuilder();
        for(Object arg:args) {
            if(!text.isEmpty())text.append(' ');
            Object value=arg instanceof Scriptable?NativeJSON.stringify(Context.getCurrentContext(),scope,arg,null,null):arg;
            text.append(Context.toString(value));
            if(text.length()>4096){text.setLength(4096);break;}
        }
        return text.toString();
    }
    public Scriptable state(){return state;}
    public void warn(String callback,Throwable e) {
        if(warned.add(callback))org.slf4j.LoggerFactory.getLogger("rysmjs").warn("[rysmjs {} {}] {}",bundle.digest,callback,e.toString());
    }
}
