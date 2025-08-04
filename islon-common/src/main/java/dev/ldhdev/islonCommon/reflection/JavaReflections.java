package dev.ldhdev.islonCommon.reflection;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.*;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;

public class JavaReflections {
    private static final MethodType VOID_METHOD_TYPE;
    private static volatile Object theUnsafe;

    public JavaReflections() {
    }

    public static Class<?> getClass(String className) throws ClassNotFoundException {
        return Class.forName(className);
    }

    public static Optional<Class<?>> getClassOptional(String className) {
        try {
            return Optional.of(Class.forName(className));
        } catch (ClassNotFoundException var2) {
            return Optional.empty();
        }
    }

    public static Object getEnumValueOf(Class<?> enumClass, String enumName) {
        return Enum.valueOf(enumClass.asSubclass(Enum.class), enumName);
    }

    public static Object getEnumValueOf(Class<?> enumClass, String enumName, int fallbackOrdinal) {
        try {
            return getEnumValueOf(enumClass, enumName);
        } catch (IllegalArgumentException var5) {
            IllegalArgumentException e = var5;
            Object[] constants = enumClass.getEnumConstants();
            if (constants.length > fallbackOrdinal) {
                return constants[fallbackOrdinal];
            } else {
                throw e;
            }
        }
    }

    public static ConstructorInvoker getConstructor(Class<?> clazz, Class<?>... params) {
        Constructor[] var2 = clazz.getDeclaredConstructors();
        int var3 = var2.length;

        for(int var4 = 0; var4 < var3; ++var4) {
            Constructor<?> constructor = var2[var4];
            if (Arrays.equals(constructor.getParameterTypes(), params)) {
                constructor.setAccessible(true);
                return (arguments) -> {
                    try {
                        return constructor.newInstance(arguments);
                    } catch (Exception var32) {
                        Exception e = var32;
                        throw new RuntimeException("Cannot invoke constructor " + String.valueOf(constructor), e);
                    }
                };
            }
        }

        throw new IllegalStateException(String.format("Unable to find constructor for %s (%s).", clazz, List.of(params)));
    }

    public static <T> FieldAccessor<T> getField(Class<?> clazz, String name, Class<T> fieldType) {
        return getField(clazz, name, fieldType, 0);
    }

    public static <T> FieldAccessor<T> getField(Class<?> clazz, Class<T> fieldType, int index) {
        return getField(clazz, (String)null, fieldType, index);
    }

    private static <T> FieldAccessor<T> getField(Class<?> clazz, String name, Class<T> fieldType, int index) {
        Field[] var4 = clazz.getDeclaredFields();
        int var5 = var4.length;

        for(int var6 = 0; var6 < var5; ++var6) {
            final Field field = var4[var6];
            if ((name == null || field.getName().equals(name)) && fieldType.isAssignableFrom(field.getType()) && index-- <= 0) {
                field.setAccessible(true);
                return new FieldAccessor<T>() {
                    public T get(Object target) {
                        try {
                            return (T) field.get(target);
                        } catch (IllegalAccessException var3) {
                            IllegalAccessException e = var3;
                            throw new RuntimeException("Cannot access reflection.", e);
                        }
                    }

                    public void set(Object target, Object value) {
                        try {
                            field.set(target, value);
                        } catch (IllegalAccessException var4) {
                            IllegalAccessException e = var4;
                            throw new RuntimeException("Cannot access reflection.", e);
                        }
                    }

                    public boolean hasField(Object target) {
                        return field.getDeclaringClass().isAssignableFrom(target.getClass());
                    }
                };
            }
        }

        if (clazz.getSuperclass() != null) {
            return getField(clazz.getSuperclass(), name, fieldType, index);
        } else {
            throw new IllegalArgumentException("Cannot find field with type " + String.valueOf(fieldType));
        }
    }

    public static <T> FieldAccessor<T> getField(Class<?> clazz, Class<?> returnType, String... fieldNames) {
        if (clazz != null) {
            try {
                String[] var4 = fieldNames;
                int var5 = fieldNames.length;

                for(int var6 = 0; var6 < var5; ++var6) {
                    String fieldName = var4[var6];
                    Field field = clazz.getDeclaredField(fieldName);
                    if (returnType == null || returnType.isAssignableFrom(field.getType())) {
                        field.setAccessible(true);
                        final Field finalField = field;
                        return new FieldAccessor<T>() {
                            public T get(Object target) {
                                try {
                                    return (T) finalField.get(target);
                                } catch (IllegalAccessException var3) {
                                    IllegalAccessException e = var3;
                                    throw new RuntimeException("Cannot access reflection.", e);
                                }
                            }

                            public void set(Object target, Object value) {
                                try {
                                    finalField.set(target, value);
                                } catch (IllegalAccessException var4) {
                                    IllegalAccessException e = var4;
                                    throw new RuntimeException("Cannot access reflection.", e);
                                }
                            }

                            public boolean hasField(Object target) {
                                return finalField.getDeclaringClass().isAssignableFrom(target.getClass());
                            }
                        };
                    }
                }
            } catch (Exception var9) {
            }
        }

        throw new IllegalArgumentException("Cannot find field with names " + Arrays.toString(fieldNames));
    }

    public static MethodInvoker getMethod(Class<?> clazz, String methodName, Class<?>... params) {
        return getTypedMethod(clazz, methodName, (Class)null, params);
    }

    public static Method getMethodSimply(Class<?> clazz, String method) {
        Method[] var2 = clazz.getMethods();
        int var3 = var2.length;

        for(int var4 = 0; var4 < var3; ++var4) {
            Method m = var2[var4];
            if (m.getName().equals(method)) {
                return m;
            }
        }

        return null;
    }

    public static MethodInvoker getTypedMethod(Class<?> clazz, String methodName, Class<?> returnType, Class<?>... params) {
        Method[] var4 = clazz.getDeclaredMethods();
        int var5 = var4.length;

        for(int var6 = 0; var6 < var5; ++var6) {
            Method method = var4[var6];
            if ((methodName == null || method.getName().equals(methodName)) && returnType == null || method.getReturnType().equals(returnType) && Arrays.equals(method.getParameterTypes(), params)) {
                method.setAccessible(true);
                return (target, arguments) -> {
                    try {
                        return method.invoke(target, arguments);
                    } catch (Exception var42) {
                        Exception e = var42;
                        throw new RuntimeException("Cannot invoke method " + String.valueOf(method), e);
                    }
                };
            }
        }

        if (clazz.getSuperclass() != null) {
            return getMethod(clazz.getSuperclass(), methodName, params);
        } else {
            throw new IllegalStateException(String.format("Unable to find method %s (%s).", methodName, List.of(params)));
        }
    }

    public static <T> T newInstance(Class<T> type) {
        try {
            return type.getConstructor().newInstance();
        } catch (Exception var2) {
            Exception e = var2;
            e.printStackTrace();
            return null;
        }
    }

    public static Class<?> getInnerClass(Class<?> parentClass, Predicate<Class<?>> classPredicate) throws ClassNotFoundException {
        Class[] var2 = parentClass.getDeclaredClasses();
        int var3 = var2.length;

        for(int var4 = 0; var4 < var3; ++var4) {
            Class<?> innerClass = var2[var4];
            if (classPredicate.test(innerClass)) {
                return innerClass;
            }
        }

        throw new ClassNotFoundException("No class in " + parentClass.getCanonicalName() + " matches the predicate.");
    }

    public static Field findField(Class<?> instance, Predicate<Field> predicate) throws NoSuchFieldException {
        return (Field)Arrays.stream(instance.getDeclaredFields()).filter(predicate).findFirst().orElseThrow(NoSuchFieldException::new);
    }

    public static Field findAssignableTypeField(Class<?> instance, Class<?> assignableClass) throws NoSuchFieldException {
        return findField(instance, (field) -> {
            return assignableClass.isAssignableFrom(field.getType());
        });
    }

    public static Field findAssignableGenericField(Class<?> instance, Class<?> assignableClass, Type... argumentTypes) throws NoSuchFieldException {
        return findField(instance, (field) -> {
            if (!assignableClass.isAssignableFrom(field.getType())) {
                return false;
            } else {
                Type patt0$temp = field.getGenericType();
                if (!(patt0$temp instanceof ParameterizedType)) {
                    return false;
                } else {
                    ParameterizedType type = (ParameterizedType)patt0$temp;

                    for(int i = 0; i < argumentTypes.length && type.getActualTypeArguments().length > i; ++i) {
                        if (!type.getActualTypeArguments()[i].equals(argumentTypes[i])) {
                            return false;
                        }
                    }

                    return true;
                }
            }
        });
    }

    public static PacketConstructor findPacketConstructor(Class<?> packetClass, MethodHandles.Lookup lookup) throws Exception {
        try {
            MethodHandle constructor = lookup.findConstructor(packetClass, VOID_METHOD_TYPE);
            Objects.requireNonNull(constructor);
            return constructor::invoke;
        } catch (IllegalAccessException | NoSuchMethodException var7) {
            if (theUnsafe == null) {
                Class var2 = JavaReflections.class;
                synchronized(JavaReflections.class) {
                    if (theUnsafe == null) {
                        Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
                        Field theUnsafeField = unsafeClass.getDeclaredField("theUnsafe");
                        theUnsafeField.setAccessible(true);
                        theUnsafe = theUnsafeField.get((Object)null);
                    }
                }
            }

            MethodType allocateMethodType = MethodType.methodType(Object.class, Class.class);
            MethodHandle allocateMethod = lookup.findVirtual(theUnsafe.getClass(), "allocateInstance", allocateMethodType);
            return () -> {
                return allocateMethod.invoke(theUnsafe, packetClass);
            };
        }
    }

    static {
        VOID_METHOD_TYPE = MethodType.methodType(Void.TYPE);
    }

    public interface ConstructorInvoker {
        Object invoke(Object... var1);
    }

    public interface FieldAccessor<T> {
        T get(Object var1);

        void set(Object var1, Object var2);

        boolean hasField(Object var1);
    }

    public interface MethodInvoker {
        Object invoke(Object var1, Object... var2);
    }

    @FunctionalInterface
    public interface PacketConstructor {
        Object invoke() throws Throwable;
    }
}
