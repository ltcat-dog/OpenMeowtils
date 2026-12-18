package wtf.tatp.meowtils.asm.api.runtime;

import java.lang.instrument.Instrumentation;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import wtf.tatp.meowtils.asm.api.hook.Hook;
import wtf.tatp.meowtils.asm.api.hook.RedirectHook;
import wtf.tatp.meowtils.asm.api.mappings.MappingEnvironment;
import wtf.tatp.meowtils.libs.asm.Type;

public final class RuntimeHookManager {
   private static volatile Map<String, List<Hook>> active = Collections.emptyMap();
   private static final Map<String, Map<String, RuntimeHookManager.Site>> installed = new HashMap();
   private static final Map<String, RuntimeHookManager.Site> sites = new HashMap();
   private static final Map<String, Throwable> transformErrors = new ConcurrentHashMap();
   private static final Map<String, List<Hook>> unmatchedHooks = new ConcurrentHashMap();
   private static final Map<String, Set<Integer>> redirectOpcodes = new ConcurrentHashMap();
   private static final Set<String> foreign = ConcurrentHashMap.newKeySet();
   private static final Set<String> waiting = new HashSet();
   private static List<RuntimeHookManager.Prepared> lastApplied = Collections.emptyList();
   private static volatile Thread applying;
   private static volatile ClassLoader gameClassLoader;
   private static boolean transformerAdded;
   private static boolean watchTried;

   public static RuntimeHookManager.Prepared prepare(List<Hook> scanned, ClassLoader extensionLoader) throws Exception {
      RuntimeHookManager.Prepared prepared = new RuntimeHookManager.Prepared();
      if (scanned.isEmpty()) {
         return prepared;
      } else if (InstrumentationProvider.get() == null) {
         throw new IllegalStateException("Runtime hooks are unavailable", InstrumentationProvider.failure());
      } else {
         ClassLoader game = extensionLoader.getParent();
         Class var4 = RuntimeHookManager.class;
         synchronized(RuntimeHookManager.class) {
            if (gameClassLoader == null) {
               gameClassLoader = game;
            } else if (gameClassLoader != game) {
               throw new IllegalStateException("Extension loader has a different parent " + game + " (expected " + gameClassLoader + ")");
            }
         }

         Iterator var12 = scanned.iterator();

         while(var12.hasNext()) {
            Hook hook = (Hook)var12.next();
            String handlerName = hook.handlerOwner + "#" + hook.handlerMethod;
            MethodHandle handler = findHandler(hook, extensionLoader);

            MethodType type;
            try {
               type = MethodType.fromMethodDescriptorString(hook.handlerDescriptor, game);
            } catch (Throwable var10) {
               throw new IllegalStateException("Handler " + handlerName + " uses a type from the extension, only use Minecraft, Meowtils, java and primitive types", var10);
            }

            if (!handler.type().equals(type)) {
               throw new IllegalStateException("Handler " + handlerName + " uses a type the extension has its own copy of");
            }

            prepared.hooks.add(hook);
            prepared.handlers.add(handler);
         }

         return prepared;
      }
   }

   public static synchronized RuntimeHookManager.Result apply(List<RuntimeHookManager.Prepared> next) {
      return apply(next, false);
   }

   public static synchronized RuntimeHookManager.Result applyWaiting() {
      return waiting.isEmpty() ? null : apply(lastApplied, true);
   }

   private static RuntimeHookManager.Result apply(List<RuntimeHookManager.Prepared> next, boolean force) {
      RuntimeHookManager.Result result = new RuntimeHookManager.Result();
      lastApplied = next;
      waiting.clear();
      Map<String, Map<String, RuntimeHookManager.Pending>> wanted = new HashMap();
      Map<String, Integer> occurrences = new HashMap();
      Iterator var5 = next.iterator();

      while(var5.hasNext()) {
         RuntimeHookManager.Prepared p = (RuntimeHookManager.Prepared)var5.next();

         for(int i = 0; i < p.hooks.size(); ++i) {
            Hook hook = (Hook)p.hooks.get(i);
            String site = hook.siteKey();
            String key = site + "#" + occurrences.merge(site, 1, Integer::sum);
            ((Map)wanted.computeIfAbsent(hook.resolvedClass(), (k) -> {
               return new LinkedHashMap();
            })).put(key, new RuntimeHookManager.Pending(hook, (MethodHandle)p.handlers.get(i)));
         }
      }

      if (wanted.isEmpty() && installed.isEmpty()) {
         watchChanges();
         return result;
      } else {
         Instrumentation inst = InstrumentationProvider.get();
         if (inst == null) {
            result.error = "No Instrumentation available" + (InstrumentationProvider.failure() != null ? ": " + InstrumentationProvider.failure() : "");
            return result;
         } else {
            if (!transformerAdded) {
               inst.addTransformer(new RuntimeHookTransformer(), true);
               transformerAdded = true;
            }

            Set<String> wantedKeys = new HashSet();
            Iterator var27 = wanted.values().iterator();

            Map loaded;
            while(var27.hasNext()) {
               loaded = (Map)var27.next();
               Iterator var30 = loaded.entrySet().iterator();

               while(var30.hasNext()) {
                  Entry e = (Entry)var30.next();

                  RuntimeHookManager.Site site;
                  try {
                     site = site((String)e.getKey(), ((RuntimeHookManager.Pending)e.getValue()).hook, inst);
                  } catch (Throwable var24) {
                     System.err.println("[Meowtils] Failed to create bridge for " + ((RuntimeHookManager.Pending)e.getValue()).hook.handlerOwner + "#" + ((RuntimeHookManager.Pending)e.getValue()).hook.handlerMethod + ": " + var24);
                     var24.printStackTrace();
                     result.failedClasses.add(simpleName(((RuntimeHookManager.Pending)e.getValue()).hook));
                     continue;
                  }

                  site.setTarget(((RuntimeHookManager.Pending)e.getValue()).handler);
                  wantedKeys.add((String)e.getKey());
               }
            }

            Set<String> classes = new HashSet(installed.keySet());
            classes.addAll(wanted.keySet());
            loaded = loadedClasses(inst, classes);
            Map<String, Map<String, RuntimeHookManager.Site>> previous = new HashMap();
            List<String> retransform = new ArrayList();
            Iterator var34 = classes.iterator();

            while(true) {
               String name;
               Map current;
               while(var34.hasNext()) {
                  name = (String)var34.next();
                  current = (Map)installed.getOrDefault(name, Collections.emptyMap());
                  Map<String, RuntimeHookManager.Site> target = new LinkedHashMap();
                  Iterator var15 = ((Map)wanted.getOrDefault(name, Collections.emptyMap())).keySet().iterator();

                  while(var15.hasNext()) {
                     String key = (String)var15.next();
                     if (wantedKeys.contains(key)) {
                        target.put(key, sites.get(key));
                     }
                  }

                  if (!loaded.containsKey(name)) {
                     put(name, target);
                  } else {
                     boolean changed = !current.keySet().containsAll(target.keySet());
                     Iterator var41 = current.entrySet().iterator();

                     while(var41.hasNext()) {
                        Entry<String, RuntimeHookManager.Site> e = (Entry)var41.next();
                        if (!target.containsKey(e.getKey()) && !((RuntimeHookManager.Site)e.getValue()).fallsBack()) {
                           changed = true;
                        }
                     }

                     if (changed) {
                        if (!force && foreign.contains(name)) {
                           result.skipped.add(simpleName(name, target, current));
                           waiting.add(name);
                        } else {
                           previous.put(name, current);
                           put(name, target);
                           retransform.add(name);
                        }
                     }
                  }
               }

               handInstalled();
               transformErrors.clear();
               unmatchedHooks.clear();
               applying = Thread.currentThread();

               Iterator var38;
               try {
                  var34 = retransform.iterator();

                  label339:
                  while(true) {
                     while(true) {
                        if (!var34.hasNext()) {
                           break label339;
                        }

                        name = (String)var34.next();
                        boolean failed = false;
                        var38 = ((List)loaded.get(name)).iterator();

                        while(var38.hasNext()) {
                           Class c = (Class)var38.next();

                           try {
                              inst.retransformClasses(new Class[]{c});
                           } catch (Throwable var22) {
                              failed = true;
                              System.err.println("[Meowtils] Failed to retransform " + name + " for runtime hooks: " + var22);
                              var22.printStackTrace();
                           }
                        }

                        if (failed) {
                           put(name, (Map)previous.get(name));
                           result.failedClasses.add(simpleName(name, (Map)previous.get(name), Collections.emptyMap()));
                        } else {
                           ++result.retransformed;
                           foreign.remove(name);
                           if (transformErrors.containsKey(name)) {
                              result.failedClasses.add(simpleName(name, (Map)installed.get(name), Collections.emptyMap()));
                           }

                           var38 = ((List)unmatchedHooks.getOrDefault(name, Collections.emptyList())).iterator();

                           while(var38.hasNext()) {
                              Hook hook = (Hook)var38.next();
                              result.unmatched.add(simpleName(hook) + "#" + hook.methodName.mcp);
                           }
                        }
                     }
                  }
               } finally {
                  applying = null;
               }

               handInstalled();
               HashSet inClasses = new HashSet();
               Iterator var36 = installed.values().iterator();

               while(var36.hasNext()) {
                  current = (Map)var36.next();
                  var38 = current.entrySet().iterator();

                  while(var38.hasNext()) {
                     Entry<String, RuntimeHookManager.Site> e = (Entry)var38.next();
                     inClasses.add(e.getKey());
                     if (wantedKeys.contains(e.getKey())) {
                        ++result.hooks;
                     } else if (((RuntimeHookManager.Site)e.getValue()).fallsBack()) {
                        ((RuntimeHookManager.Site)e.getValue()).setTarget((MethodHandle)null);
                     }
                  }
               }

               sites.entrySet().removeIf((ex) -> {
                  if (inClasses.contains(ex.getKey())) {
                     return false;
                  } else {
                     ((RuntimeHookManager.Site)ex.getValue()).setTarget((MethodHandle)null);
                     redirectOpcodes.remove(((RuntimeHookManager.Site)ex.getValue()).hook.handlerOwner);
                     return true;
                  }
               });
               print("Applied " + result.hooks + " runtime hooks, retransformed " + result.retransformed + " classes" + (result.skipped.isEmpty() ? "" : ", skipped " + result.skipped + " (changed by another agent)") + (result.failedClasses.isEmpty() ? "" : ", failed " + result.failedClasses));
               return result;
            }
         }
      }
   }

   private static void watchChanges() {
      if (!transformerAdded && !watchTried) {
         watchTried = true;
         Instrumentation inst = InstrumentationProvider.get();
         if (inst != null) {
            inst.addTransformer(new RuntimeHookTransformer(), true);
            transformerAdded = true;
         }
      }
   }

   public static List<Hook> hooksFor(String className) {
      return (List)active.getOrDefault(className, Collections.emptyList());
   }

   public static void redefining(String className) {
      if (applying != Thread.currentThread()) {
         foreign.add(className);
      }

   }

   public static void transformed(String className, List<Hook> unmatched, Map<Hook, Set<Integer>> redirects, Throwable t) {
      if (t != null) {
         transformErrors.put(className, t);
      }

      if (!unmatched.isEmpty()) {
         unmatchedHooks.put(className, unmatched);
      }

      Iterator var4 = redirects.entrySet().iterator();

      while(var4.hasNext()) {
         Entry<Hook, Set<Integer>> e = (Entry)var4.next();
         ((Set)redirectOpcodes.computeIfAbsent(((Hook)e.getKey()).handlerOwner, (k) -> {
            return ConcurrentHashMap.newKeySet();
         })).addAll((Collection)e.getValue());
      }

   }

   public static boolean canSeeBridges(ClassLoader classLoader) {
      for(ClassLoader cl = classLoader; cl != null; cl = cl.getParent()) {
         if (cl == gameClassLoader) {
            return true;
         }
      }

      return false;
   }

   private static RuntimeHookManager.Site site(String key, Hook hook, Instrumentation inst) throws ReflectiveOperationException {
      RuntimeHookManager.Site site = (RuntimeHookManager.Site)sites.get(key);
      if (site != null) {
         return site;
      } else {
         boolean redirect = hook instanceof RedirectHook;
         HandlerBridge.Call original = redirect ? originalCall((RedirectHook)hook, gameClassLoader) : null;
         Class<?> bridge = HandlerBridge.define(gameClassLoader, hook.handlerDescriptor, redirect, original, inst);
         site = new RuntimeHookManager.Site(hook.withHandler(bridge.getName().replace('.', '/'), "invoke"), bridge, HandlerBridge.fallsBack(hook.handlerDescriptor, redirect, original), redirect);
         sites.put(key, site);
         return site;
      }
   }

   private static HandlerBridge.Call originalCall(RedirectHook hook, ClassLoader game) {
      String owner = hook.targetOwner.resolve(MappingEnvironment.getCurrent()).replace('.', '/');
      String name = hook.targetMethod.resolve(MappingEnvironment.getCurrent());
      String descriptor = hook.targetDescriptor.resolve(MappingEnvironment.getCurrent());
      if (name.startsWith("<")) {
         return null;
      } else {
         try {
            Class<?> type = Class.forName(owner.replace('/', '.'), false, game);
            if (!Modifier.isPublic(type.getModifiers())) {
               return null;
            } else {
               Method method = findMethod(type, name, descriptor, new HashSet());
               if (method != null && Modifier.isPublic(method.getModifiers())) {
                  int opcode = Modifier.isStatic(method.getModifiers()) ? 184 : (type.isInterface() ? 185 : 182);
                  return new HandlerBridge.Call(opcode, owner, name, descriptor);
               } else {
                  return null;
               }
            }
         } catch (Throwable var8) {
            return null;
         }
      }
   }

   private static Method findMethod(Class<?> type, String name, String descriptor, Set<Class<?>> seen) {
      if (type != null && seen.add(type)) {
         Method[] var4 = type.getDeclaredMethods();
         int var5 = var4.length;

         int var6;
         for(var6 = 0; var6 < var5; ++var6) {
            Method m = var4[var6];
            if (m.getName().equals(name) && Type.getMethodDescriptor(m).equals(descriptor)) {
               return m;
            }
         }

         Method inherited = findMethod(type.getSuperclass(), name, descriptor, seen);
         if (inherited != null) {
            return inherited;
         } else {
            Class[] var11 = type.getInterfaces();
            var6 = var11.length;

            for(int var12 = 0; var12 < var6; ++var12) {
               Class<?> i = var11[var12];
               Method m = findMethod(i, name, descriptor, seen);
               if (m != null) {
                  return m;
               }
            }

            return null;
         }
      } else {
         return null;
      }
   }

   private static MethodHandle findHandler(Hook hook, ClassLoader extensionLoader) throws ReflectiveOperationException {
      Class<?> owner = Class.forName(hook.handlerOwner.replace('/', '.'), false, extensionLoader);
      Method[] var3 = owner.getDeclaredMethods();
      int var4 = var3.length;

      for(int var5 = 0; var5 < var4; ++var5) {
         Method m = var3[var5];
         if (m.getName().equals(hook.handlerMethod) && Type.getMethodDescriptor(m).equals(hook.handlerDescriptor)) {
            m.setAccessible(true);
            return MethodHandles.lookup().unreflect(m);
         }
      }

      throw new NoSuchMethodException(hook.handlerOwner + "#" + hook.handlerMethod + hook.handlerDescriptor);
   }

   private static void put(String className, Map<String, RuntimeHookManager.Site> classSites) {
      if (classSites != null && !classSites.isEmpty()) {
         installed.put(className, classSites);
      } else {
         installed.remove(className);
      }

   }

   private static void handInstalled() {
      Map<String, List<Hook>> h = new HashMap();
      Iterator var1 = installed.entrySet().iterator();

      while(var1.hasNext()) {
         Entry<String, Map<String, RuntimeHookManager.Site>> e = (Entry)var1.next();
         List<Hook> hooks = new ArrayList();
         Iterator var4 = ((Map)e.getValue()).values().iterator();

         while(var4.hasNext()) {
            RuntimeHookManager.Site site = (RuntimeHookManager.Site)var4.next();
            hooks.add(site.hook);
         }

         h.put(e.getKey(), Collections.unmodifiableList(hooks));
      }

      active = h;
   }

   private static String simpleName(Hook hook) {
      return simpleName(hook.targetClass.mcp);
   }

   private static String simpleName(String className, Map<String, RuntimeHookManager.Site> a, Map<String, RuntimeHookManager.Site> b) {
      Iterator var3 = Arrays.asList(a, b).iterator();

      Map m;
      do {
         if (!var3.hasNext()) {
            return simpleName(className);
         }

         m = (Map)var3.next();
      } while(m == null || m.isEmpty());

      return simpleName(((RuntimeHookManager.Site)m.values().iterator().next()).hook);
   }

   private static String simpleName(String name) {
      return name.substring(Math.max(name.lastIndexOf(47), name.lastIndexOf(46)) + 1);
   }

   private static Map<String, List<Class<?>>> loadedClasses(Instrumentation inst, Set<String> names) {
      Map<String, List<Class<?>>> result = new HashMap();
      if (names.isEmpty()) {
         return result;
      } else {
         Class[] var3 = inst.getAllLoadedClasses();
         int var4 = var3.length;

         for(int var5 = 0; var5 < var4; ++var5) {
            Class<?> c = var3[var5];
            if (!c.isArray() && !c.isPrimitive()) {
               String name = c.getName().replace('.', '/');
               if (names.contains(name) && canSeeBridges(c.getClassLoader()) && inst.isModifiableClass(c)) {
                  ((List)result.computeIfAbsent(name, (k) -> {
                     return new ArrayList();
                  })).add(c);
               }
            }
         }

         return result;
      }
   }

   private static void print(String message) {
      System.out.println("[Meowtils] " + message);
   }

   public static final class Result {
      public int hooks;
      public int retransformed;
      public final List<String> failedClasses = new ArrayList();
      public final List<String> unmatched = new ArrayList();
      public final List<String> skipped = new ArrayList();
      public String error;
   }

   public static final class Prepared {
      private final List<Hook> hooks = new ArrayList();
      private final List<MethodHandle> handlers = new ArrayList();

      public int size() {
         return this.hooks.size();
      }

      public boolean isEmpty() {
         return this.hooks.isEmpty();
      }
   }

   private static final class Pending {
      final Hook hook;
      final MethodHandle handler;

      Pending(Hook hook, MethodHandle handler) {
         this.hook = hook;
         this.handler = handler;
      }
   }

   private static final class Site {
      final Hook hook;
      final Class<?> bridge;
      private final boolean bridgeFallsBack;
      private final boolean redirect;

      Site(Hook hook, Class<?> bridge, boolean bridgeFallsBack, boolean redirect) {
         this.hook = hook;
         this.bridge = bridge;
         this.bridgeFallsBack = bridgeFallsBack;
         this.redirect = redirect;
      }

      void setTarget(MethodHandle target) {
         HandlerBridge.setTarget(this.bridge, target);
      }

      boolean fallsBack() {
         if (!this.bridgeFallsBack) {
            return false;
         } else if (!this.redirect) {
            return true;
         } else {
            Set<Integer> opcodes = (Set)RuntimeHookManager.redirectOpcodes.get(this.hook.handlerOwner);
            return opcodes == null || !opcodes.contains(183);
         }
      }
   }
}
