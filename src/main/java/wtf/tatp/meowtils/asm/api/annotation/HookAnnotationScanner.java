package wtf.tatp.meowtils.asm.api.annotation;

import java.lang.annotation.Annotation;
import java.util.ArrayList;
import java.util.List;
import wtf.tatp.meowtils.asm.api.HookTarget;
import wtf.tatp.meowtils.asm.api.Inject;
import wtf.tatp.meowtils.asm.api.Invoke;
import wtf.tatp.meowtils.asm.api.ModifyVariable;
import wtf.tatp.meowtils.asm.api.Redirect;
import wtf.tatp.meowtils.asm.api.enums.InjectPoint;
import wtf.tatp.meowtils.asm.api.enums.InvokeShift;
import wtf.tatp.meowtils.asm.api.hook.Hook;
import wtf.tatp.meowtils.asm.api.hook.InjectHook;
import wtf.tatp.meowtils.asm.api.hook.ModifyVariableHook;
import wtf.tatp.meowtils.asm.api.hook.RedirectHook;
import wtf.tatp.meowtils.asm.api.mappings.MappedName;
import wtf.tatp.meowtils.libs.asm.AnnotationVisitor;
import wtf.tatp.meowtils.libs.asm.ClassReader;
import wtf.tatp.meowtils.libs.asm.ClassVisitor;
import wtf.tatp.meowtils.libs.asm.MethodVisitor;
import wtf.tatp.meowtils.libs.asm.Type;

public class HookAnnotationScanner {
   private static final String INJECT_DES = Type.getDescriptor(Inject.class);
   private static final String REDIRECT_DES = Type.getDescriptor(Redirect.class);
   private static final String INVOKE_DES = Type.getDescriptor(Invoke.class);
   private static final String MODIFY_VARIABLE_DES = Type.getDescriptor(ModifyVariable.class);
   public static final String HOOK_TARGET_DES = Type.getDescriptor(HookTarget.class);
   private static final String EXTENSION_INJECT_DES = Type.getDescriptor(wtf.tatp.meowtils.asm.api.extension.Inject.class);
   private static final String EXTENSION_REDIRECT_DES = Type.getDescriptor(wtf.tatp.meowtils.asm.api.extension.Redirect.class);
   private static final String EXTENSION_INVOKE_DES = Type.getDescriptor(wtf.tatp.meowtils.asm.api.extension.Invoke.class);
   private static final String EXTENSION_MODIFY_VARIABLE_DES = Type.getDescriptor(wtf.tatp.meowtils.asm.api.extension.ModifyVariable.class);
   public static final String EXTENSION_HOOK_TARGET_DES = Type.getDescriptor(wtf.tatp.meowtils.asm.api.extension.HookTarget.class);

   public static List<Hook> scanHooks(String internalClassName, byte[] bytes) {
      return scanHooks(internalClassName, bytes, (HookNameResolver)null);
   }

   public static List<Hook> scanHooks(String internalClassName, byte[] bytes, HookNameResolver resolver) {
      try {
         if (bytes == null) {
            throw new IllegalStateException("Could not find bytes for " + internalClassName);
         } else {
            final List<Hook> found = new ArrayList();
            ClassReader cr = new ClassReader(bytes);
            cr.accept(new ClassVisitor(589824) {
               private String owner;
               private MappedName targetClass;

               public void visit(int version, int access, String name, String signature, String superName, String[] interfaces) {
                  this.owner = name;
               }

               public AnnotationVisitor visitAnnotation(String annDesc, boolean visible) {
                  final boolean own = HookAnnotationScanner.HOOK_TARGET_DES.equals(annDesc);
                  if (!own && !HookAnnotationScanner.EXTENSION_HOOK_TARGET_DES.equals(annDesc)) {
                     return null;
                  } else {
                     final String where = "@HookTarget on " + this.owner;
                     final AnnotationValues values = new AnnotationValues(own ? HookTarget.class : wtf.tatp.meowtils.asm.api.extension.HookTarget.class);
                     return new AnnotationVisitor(589824) {
                        public void visit(String name, Object value) {
                           values.put(name, value);
                        }

                        public void visitEnd() {
                           try {
                              targetClass = own ? HookAnnotationScanner.ownTarget(values) : HookAnnotationScanner.extensionTarget(values, HookAnnotationScanner.resolver(resolver));
                           } catch (RuntimeException var2) {
                              throw new IllegalStateException(where + ": " + var2.getMessage(), var2);
                           }
                        }
                     };
                  }
               }

               public MethodVisitor visitMethod(int access, String methodName, String methodDes, String signature, String[] exceptions) {
                  return new MethodVisitor(589824) {
                     public AnnotationVisitor visitAnnotation(String annDesc, boolean visible) {
                        final Class<? extends Annotation> type = HookAnnotationScanner.resolveType(annDesc);
                        if (type == null) {
                           return null;
                        } else {
                           final String where = "@" + type.getSimpleName() + " " + owner + "#" + methodName;
                           if ((access & 8) == 0) {
                              throw new IllegalStateException(where + " must be static");
                           } else {
                              final AnnotationValues values = new AnnotationValues(type);
                              return new AnnotationVisitor(589824) {
                                 public void visit(String name, Object value) {
                                    values.put(name, value);
                                 }

                                 public void visitEnum(String name, String desc, String value) {
                                    values.put(name, value);
                                 }

                                 public void visitEnd() {
                                    if (targetClass == null) {
                                       throw new IllegalStateException("No @HookTarget for " + where);
                                    } else {
                                       HookAnnotationScanner.Handler handler = new HookAnnotationScanner.Handler(owner, methodName, methodDes);

                                       try {
                                          found.add(HookAnnotationScanner.build(type, targetClass, handler, values, resolver));
                                       } catch (RuntimeException var3) {
                                          throw new IllegalStateException(where + ": " + var3.getMessage(), var3);
                                       }
                                    }
                                 }
                              };
                           }
                        }
                     }
                  };
               }
            }, 7);
            return found;
         }
      } catch (Exception var5) {
         throw new RuntimeException("Failed to scan hooks in " + internalClassName + ": " + var5.getMessage(), var5);
      }
   }

   private static Class<? extends Annotation> resolveType(String annDesc) {
      if (INJECT_DES.equals(annDesc)) {
         return Inject.class;
      } else if (REDIRECT_DES.equals(annDesc)) {
         return Redirect.class;
      } else if (INVOKE_DES.equals(annDesc)) {
         return Invoke.class;
      } else if (MODIFY_VARIABLE_DES.equals(annDesc)) {
         return ModifyVariable.class;
      } else if (EXTENSION_INJECT_DES.equals(annDesc)) {
         return wtf.tatp.meowtils.asm.api.extension.Inject.class;
      } else if (EXTENSION_REDIRECT_DES.equals(annDesc)) {
         return wtf.tatp.meowtils.asm.api.extension.Redirect.class;
      } else if (EXTENSION_INVOKE_DES.equals(annDesc)) {
         return wtf.tatp.meowtils.asm.api.extension.Invoke.class;
      } else {
         return EXTENSION_MODIFY_VARIABLE_DES.equals(annDesc) ? wtf.tatp.meowtils.asm.api.extension.ModifyVariable.class : null;
      }
   }

   private static Hook build(Class<? extends Annotation> type, MappedName targetClass, HookAnnotationScanner.Handler h, AnnotationValues a, HookNameResolver resolver) {
      if (type == Inject.class) {
         return buildInject(targetClass, h, a);
      } else if (type == Redirect.class) {
         return buildRedirect(targetClass, h, a);
      } else if (type == Invoke.class) {
         return buildInvoke(targetClass, h, a);
      } else if (type == ModifyVariable.class) {
         return buildModifyVariable(targetClass, h, a);
      } else {
         HookNameResolver r = resolver(resolver);
         if (type == wtf.tatp.meowtils.asm.api.extension.Inject.class) {
            return buildExtensionInject(targetClass, h, a, r);
         } else if (type == wtf.tatp.meowtils.asm.api.extension.Redirect.class) {
            return buildExtensionRedirect(targetClass, h, a, r);
         } else if (type == wtf.tatp.meowtils.asm.api.extension.Invoke.class) {
            return buildExtensionInvoke(targetClass, h, a, r);
         } else if (type == wtf.tatp.meowtils.asm.api.extension.ModifyVariable.class) {
            return buildExtensionModifyVariable(targetClass, h, a, r);
         } else {
            throw new IllegalStateException("Unhandled annotation type: " + type);
         }
      }
   }

   private static MappedName ownTarget(AnnotationValues a) {
      return mapped(a.getString("normal"), a.getString("intermediary"), a.getString("vanilla"));
   }

   private static Hook buildInject(MappedName targetClass, HookAnnotationScanner.Handler h, AnnotationValues a) {
      return new InjectHook(targetClass, mapped(a.getString("mcp"), a.getString("srg"), a.getString("intermediary"), a.getString("vanilla")), mapped(a.getString("desNormal"), a.getString("desIntermediary"), a.getString("desVanilla")), (InjectPoint)a.getEnum("at", InjectPoint.class), h.owner, h.name, h.descriptor, (MappedName)null, (MappedName)null, (MappedName)null, a.getBoolean("cancellable"), a.getBoolean("passArgs"), a.getBoolean("passThis"), (InvokeShift)null);
   }

   private static Hook buildInvoke(MappedName targetClass, HookAnnotationScanner.Handler h, AnnotationValues a) {
      return new InjectHook(targetClass, mapped(a.getString("mcp"), a.getString("srg"), a.getString("intermediary"), a.getString("vanilla")), mapped(a.getString("desNormal"), a.getString("desIntermediary"), a.getString("desVanilla")), (InjectPoint)null, h.owner, h.name, h.descriptor, mapped(a.getString("invokeOwnerNormal"), a.getString("invokeOwnerIntermediary"), a.getString("invokeOwnerVanilla")), mapped(a.getString("invokeMcp"), a.getString("invokeSrg"), a.getString("invokeIntermediary"), a.getString("invokeVanilla")), mapped(a.getString("invokeDesNormal"), a.getString("invokeDesIntermediary"), a.getString("invokeDesVanilla")), a.getBoolean("cancellable"), a.getBoolean("passArgs"), a.getBoolean("passThis"), (InvokeShift)a.getEnum("shift", InvokeShift.class));
   }

   private static Hook buildRedirect(MappedName targetClass, HookAnnotationScanner.Handler h, AnnotationValues a) {
      return new RedirectHook(targetClass, mapped(a.getString("mcp"), a.getString("srg"), a.getString("intermediary"), a.getString("vanilla")), mapped(a.getString("desNormal"), a.getString("desIntermediary"), a.getString("desVanilla")), mapped(a.getString("targetOwnerNormal"), a.getString("targetOwnerIntermediary"), a.getString("targetOwnerVanilla")), mapped(a.getString("targetMcp"), a.getString("targetSrg"), a.getString("targetIntermediary"), a.getString("targetVanilla")), mapped(a.getString("targetDesNormal"), a.getString("targetDesIntermediary"), a.getString("targetDesVanilla")), h.owner, h.name, h.descriptor, a.getInt("ordinal"));
   }

   private static Hook buildModifyVariable(MappedName targetClass, HookAnnotationScanner.Handler h, AnnotationValues a) {
      return new ModifyVariableHook(targetClass, mapped(a.getString("mcp"), a.getString("srg"), a.getString("intermediary"), a.getString("vanilla")), mapped(a.getString("desNormal"), a.getString("desIntermediary"), a.getString("desVanilla")), h.owner, h.name, h.descriptor, a.getInt("ordinal"));
   }

   private static MappedName mapped(String normal, String intermediary, String vanilla) {
      return new MappedName(normal, normal, intermediary, vanilla);
   }

   private static MappedName mapped(String mcp, String srg, String intermediary, String vanilla) {
      return new MappedName(mcp, srg, intermediary, vanilla);
   }

   private static HookNameResolver resolver(HookNameResolver resolver) {
      if (resolver == null) {
         throw new IllegalStateException("Extension annotations can't be used by own hooks, use the ones in wtf.tatp.meowtils.asm.api");
      } else {
         return resolver;
      }
   }

   private static MappedName extensionTarget(AnnotationValues a, HookNameResolver r) {
      String type = a.getClassName("value");
      String name = a.getString("name");
      if (type == null == name.isEmpty()) {
         throw new IllegalStateException("Give either a class or a name");
      } else {
         return type != null ? r.runtimeType(type) : r.type(name);
      }
   }

   private static Hook buildExtensionInject(MappedName targetClass, HookAnnotationScanner.Handler h, AnnotationValues a, HookNameResolver r) {
      HookNameResolver.Method method = r.method(targetClass.mcp, a.getString("method"), true);
      return new InjectHook(targetClass, method.name, method.descriptor, (InjectPoint)a.getEnum("at", InjectPoint.class), h.owner, h.name, h.descriptor, (MappedName)null, (MappedName)null, (MappedName)null, a.getBoolean("cancellable"), a.getBoolean("passArgs"), a.getBoolean("passThis"), (InvokeShift)null);
   }

   private static Hook buildExtensionInvoke(MappedName targetClass, HookAnnotationScanner.Handler h, AnnotationValues a, HookNameResolver r) {
      HookNameResolver.Method method = r.method(targetClass.mcp, a.getString("method"), true);
      HookNameResolver.Call call = r.call(a.getString("target"));
      return new InjectHook(targetClass, method.name, method.descriptor, (InjectPoint)null, h.owner, h.name, h.descriptor, call.owner, call.method.name, call.method.descriptor, a.getBoolean("cancellable"), a.getBoolean("passArgs"), a.getBoolean("passThis"), (InvokeShift)a.getEnum("shift", InvokeShift.class));
   }

   private static Hook buildExtensionRedirect(MappedName targetClass, HookAnnotationScanner.Handler h, AnnotationValues a, HookNameResolver r) {
      HookNameResolver.Method method = r.method(targetClass.mcp, a.getString("method"), true);
      HookNameResolver.Call call = r.call(a.getString("target"));
      return new RedirectHook(targetClass, method.name, method.descriptor, call.owner, call.method.name, call.method.descriptor, h.owner, h.name, h.descriptor, a.getInt("ordinal"));
   }

   private static Hook buildExtensionModifyVariable(MappedName targetClass, HookAnnotationScanner.Handler h, AnnotationValues a, HookNameResolver r) {
      HookNameResolver.Method method = r.method(targetClass.mcp, a.getString("method"), true);
      return new ModifyVariableHook(targetClass, method.name, method.descriptor, h.owner, h.name, h.descriptor, a.getInt("ordinal"));
   }

   private static final class Handler {
      final String owner;
      final String name;
      final String descriptor;

      Handler(String owner, String name, String descriptor) {
         this.owner = owner;
         this.name = name;
         this.descriptor = descriptor;
      }
   }
}
