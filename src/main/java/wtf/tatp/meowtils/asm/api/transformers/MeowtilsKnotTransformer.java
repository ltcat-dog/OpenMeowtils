package wtf.tatp.meowtils.asm.api.transformers;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

public final class MeowtilsKnotTransformer implements InvocationHandler {
   private final Object mixinTransformer;
   private final ClassLoader classLoader;

   private MeowtilsKnotTransformer(Object mixinTransformer, ClassLoader classLoader) {
      this.mixinTransformer = mixinTransformer;
      this.classLoader = classLoader;
   }

   public static void install(ClassLoader knotClassLoader) throws ReflectiveOperationException {
      Field delegateField = knotClassLoader.getClass().getDeclaredField("delegate");
      delegateField.setAccessible(true);
      Object delegate = delegateField.get(knotClassLoader);
      Field transformerField = delegate.getClass().getDeclaredField("mixinTransformer");
      transformerField.setAccessible(true);
      Object original = transformerField.get(delegate);
      if (original == null) {
         throw new IllegalStateException("Knot mixin transformer is not initialized yet");
      } else {
         Class.forName(MeowtilsTransformer.class.getName(), true, knotClassLoader);
         Class<?> type = transformerField.getType();
         Object proxy = Proxy.newProxyInstance(type.getClassLoader(), new Class[]{type}, new MeowtilsKnotTransformer(original, knotClassLoader));
         transformerField.set(delegate, proxy);
         System.out.println("[Meowtils] Installed transformer into " + delegate.getClass().getName());
      }
   }

   public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
      Object result;
      try {
         result = method.invoke(this.mixinTransformer, args);
      } catch (InvocationTargetException var6) {
         throw var6.getCause();
      }

      if (result != null && "transformClassBytes".equals(method.getName())) {
         String internalName = ((String)args[1]).replace('.', '/');
         return MeowtilsTransformer.transform(internalName, (byte[])((byte[])result), this.classLoader);
      } else {
         return result;
      }
   }
}
