package utils.diagram;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.GenericArrayType;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Parameter;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;
import java.lang.reflect.WildcardType;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.StringJoiner;

/**
 * Reads classes with reflection and turns them into boxes ({@link UmlClass}) and arrows ({@link Relation}).
 */
final class UmlModel {

    enum Kind { INTERFACE, ABSTRACT_CLASS, CLASS, FINAL_CLASS, ENUM, RECORD, ANNOTATION }

    /** Where an inherited method was first declared. Used to colour it (blue = interface, red = abstract class). */
    enum Origin { NONE, INTERFACE, ABSTRACT_CLASS, CLASS }

    /** One line inside a box. {@code tags} is extra grey text such as «override». */
    record Member(String text, boolean isStatic, boolean isAbstract, Origin origin, String tags) {}

    static final class UmlClass {
        final Class<?> clazz;
        final String name;
        final Kind kind;
        final List<Member> fields = new ArrayList<>();
        final List<Member> methods = new ArrayList<>();

        UmlClass(Class<?> clazz) {
            this.clazz = clazz;
            this.name = displayName(clazz);
            this.kind = kindOf(clazz);
        }

        String stereotype() {
            return switch (kind) {
                case INTERFACE -> "«interface»";
                case ABSTRACT_CLASS -> "«abstract»";
                case FINAL_CLASS -> "«final»";
                case ENUM -> "«enum»";
                case RECORD -> "«record»";
                case ANNOTATION -> "«annotation»";
                case CLASS -> null;
            };
        }
    }

    /** {@code child extends/implements parent}. A realization is "class implements interface" (dashed line). */
    record Relation(UmlClass child, UmlClass parent, boolean realization) {}

    final List<UmlClass> types = new ArrayList<>();
    final List<Relation> relations = new ArrayList<>();

    UmlModel(ClassDiagramGenerator.Options options, Class<?>... classes) {
        Map<Class<?>, UmlClass> byClass = new LinkedHashMap<>();
        for (Class<?> c : classes) {
            if (c == null || c == Object.class || c.isPrimitive() || c.isArray() || byClass.containsKey(c)) {
                continue;
            }
            UmlClass type = new UmlClass(c);
            readMembers(type, options);
            byClass.put(c, type);
            types.add(type);
        }

        for (UmlClass type : types) {
            // extends: the nearest ancestor that is part of the diagram
            for (Class<?> s = type.clazz.getSuperclass(); s != null; s = s.getSuperclass()) {
                UmlClass parent = byClass.get(s);
                if (parent != null) {
                    relations.add(new Relation(type, parent, false));
                    break;
                }
            }
            // implements (or "interface extends interface", which is drawn as a solid line)
            for (Class<?> i : type.clazz.getInterfaces()) {
                UmlClass parent = byClass.get(i);
                if (parent != null) {
                    relations.add(new Relation(type, parent, !type.clazz.isInterface()));
                }
            }
        }
    }

    // ------------------------------------------------------------------ members

    private static void readMembers(UmlClass type, ClassDiagramGenerator.Options o) {
        Class<?> c = type.clazz;

        for (Field f : c.getDeclaredFields()) {
            if (f.isSynthetic()) {
                continue;
            }
            if (f.isEnumConstant()) {           // enum constants are always shown - they are the enum
                type.fields.add(new Member(f.getName(), false, false, Origin.NONE, ""));
                continue;
            }
            if (!o.isIncludeFields()) {
                continue;
            }
            int mod = f.getModifiers();
            String text = visibility(mod) + f.getName() + " : " + typeName(f.getGenericType());
            type.fields.add(new Member(text, Modifier.isStatic(mod), false, Origin.NONE,
                    Modifier.isFinal(mod) ? "«final»" : ""));
        }

        List<Member> constructors = new ArrayList<>();
        List<Member> accessors = new ArrayList<>();
        List<Member> others = new ArrayList<>();

        if (o.isIncludeConstructors() && !c.isInterface()) {
            for (Constructor<?> k : c.getDeclaredConstructors()) {
                if (k.isSynthetic()) {
                    continue;
                }
                StringBuilder sb = new StringBuilder(visibility(k.getModifiers())).append(simpleName(c)).append('(');
                if (o.isIncludeParameters()) {
                    appendParameters(sb, k.getParameters(), implicitParameters(c, k));
                }
                constructors.add(new Member(sb.append(')').toString(), false, false, Origin.NONE, ""));
            }
        }

        Method[] methods = c.getDeclaredMethods();
        for (Method m : methods) {
            if (m.isSynthetic() || m.isBridge()) {
                continue;
            }
            if (c.isEnum() && isEnumBoilerplate(m)) {
                continue;
            }
            if (c.isRecord() && isRecordBoilerplate(m)) {
                continue;
            }
            if (!o.isIncludeToString() && m.getName().equals("toString") && m.getParameterCount() == 0) {
                continue;
            }
            boolean accessor = isGetterOrSetter(m);
            if (accessor && !o.isIncludeGettersSetters()) {
                continue;
            }
            (accessor ? accessors : others).add(method(c, m, methods, o));
        }

        type.methods.addAll(constructors);
        type.methods.addAll(accessors);
        type.methods.addAll(others);
    }

    private static Member method(Class<?> c, Method m, Method[] siblings, ClassDiagramGenerator.Options o) {
        int mod = m.getModifiers();
        StringBuilder sb = new StringBuilder(visibility(mod)).append(m.getName()).append('(');
        if (o.isIncludeParameters()) {
            appendParameters(sb, m.getParameters(), 0);
        }
        sb.append(')');
        if (m.getReturnType() != void.class) {
            sb.append(" : ").append(typeName(m.getGenericReturnType()));
        }

        Origin origin = origin(c, m);
        if (origin == Origin.NONE) {
            // generic methods (e.g. compareTo(T)) are overridden through a compiler-made "bridge" method
            for (Method bridge : siblings) {
                if (bridge.isBridge() && bridge.getName().equals(m.getName())
                        && bridge.getParameterCount() == m.getParameterCount()) {
                    origin = origin(c, bridge);
                    if (origin != Origin.NONE) {
                        break;
                    }
                }
            }
        }

        List<String> tags = new ArrayList<>();
        if (origin != Origin.NONE) {
            tags.add("«override»");
        }
        if (Modifier.isFinal(mod)) {
            tags.add("«final»");
        }
        return new Member(sb.toString(), Modifier.isStatic(mod), Modifier.isAbstract(mod), origin, String.join(" ", tags));
    }

    /** Finds where an overridden method comes from: an interface wins, otherwise the topmost superclass. */
    private static Origin origin(Class<?> c, Method m) {
        int mod = m.getModifiers();
        if (Modifier.isStatic(mod) || Modifier.isPrivate(mod)) {
            return Origin.NONE;
        }
        for (Class<?> i : allInterfaces(c)) {
            Method im = declared(i, m);
            if (im != null && !Modifier.isStatic(im.getModifiers()) && !Modifier.isPrivate(im.getModifiers())) {
                return Origin.INTERFACE;
            }
        }
        Origin found = Origin.NONE;
        for (Class<?> s = c.getSuperclass(); s != null; s = s.getSuperclass()) {
            Method sm = declared(s, m);
            if (sm != null && !Modifier.isStatic(sm.getModifiers()) && !Modifier.isPrivate(sm.getModifiers())) {
                found = Modifier.isAbstract(sm.getModifiers()) ? Origin.ABSTRACT_CLASS : Origin.CLASS;
            }
        }
        return found;
    }

    private static Method declared(Class<?> owner, Method m) {
        try {
            return owner.getDeclaredMethod(m.getName(), m.getParameterTypes());
        } catch (NoSuchMethodException e) {
            return null;
        }
    }

    private static Set<Class<?>> allInterfaces(Class<?> c) {
        Set<Class<?>> result = new LinkedHashSet<>();
        Deque<Class<?>> todo = new ArrayDeque<>();
        for (Class<?> k = c; k != null; k = k.getSuperclass()) {
            todo.addAll(Arrays.asList(k.getInterfaces()));
        }
        while (!todo.isEmpty()) {
            Class<?> i = todo.pop();
            if (result.add(i)) {
                todo.addAll(Arrays.asList(i.getInterfaces()));
            }
        }
        return result;
    }

    private static boolean isEnumBoilerplate(Method m) {
        if (!Modifier.isStatic(m.getModifiers())) {
            return false;
        }
        return (m.getName().equals("values") && m.getParameterCount() == 0)
                || (m.getName().equals("valueOf") && m.getParameterCount() == 1
                && m.getParameterTypes()[0] == String.class);
    }

    /** equals / hashCode / toString that the compiler writes for a record (they are final; hand-written ones usually are not). */
    private static boolean isRecordBoilerplate(Method m) {
        if (!Modifier.isFinal(m.getModifiers())) {
            return false;
        }
        String name = m.getName();
        return (name.equals("toString") || name.equals("hashCode")) && m.getParameterCount() == 0
                || name.equals("equals") && m.getParameterCount() == 1 && m.getParameterTypes()[0] == Object.class;
    }

    /** Parameters the compiler adds by itself (enum name/ordinal, the outer object of an inner class). */
    private static int implicitParameters(Class<?> c, Constructor<?> k) {
        Class<?>[] p = k.getParameterTypes();
        if (c.isEnum() && p.length >= 2 && p[0] == String.class && p[1] == int.class) {
            return 2;
        }
        if (c.isMemberClass() && !Modifier.isStatic(c.getModifiers()) && p.length >= 1 && p[0] == c.getDeclaringClass()) {
            return 1;
        }
        return 0;
    }

    private static boolean isGetterOrSetter(Method method) {
        String name = method.getName();
        if ((name.startsWith("get") || name.startsWith("is") || name.startsWith("has"))
                && method.getParameterCount() == 0
                && method.getReturnType() != void.class) {
            return true;
        }
        return name.startsWith("set")
                && method.getParameterCount() == 1
                && method.getReturnType() == void.class;
    }

    // ------------------------------------------------------------------ text helpers

    /** Note: real parameter names need {@code javac -parameters}; otherwise they are arg0, arg1... */
    private static void appendParameters(StringBuilder sb, Parameter[] params, int skip) {
        for (int i = skip; i < params.length; i++) {
            if (i > skip) {
                sb.append(", ");
            }
            Parameter p = params[i];
            String name = p.isNamePresent() ? p.getName() : "arg" + (i - skip);
            String type = typeName(p.getParameterizedType());
            if (p.isVarArgs() && type.endsWith("[]")) {
                type = type.substring(0, type.length() - 2) + "...";
            }
            sb.append(name).append(" : ").append(type);
        }
    }

    private static String visibility(int modifiers) {
        if (Modifier.isPublic(modifiers)) {
            return "+";
        } else if (Modifier.isPrivate(modifiers)) {
            return "-";
        } else if (Modifier.isProtected(modifiers)) {
            return "#";
        }
        return "~";
    }

    static String typeName(Type t) {
        if (t instanceof Class<?> c) {
            return c.isArray() ? typeName(c.getComponentType()) + "[]" : simpleName(c);
        }
        if (t instanceof ParameterizedType p) {
            StringJoiner args = new StringJoiner(", ", "<", ">");
            for (Type a : p.getActualTypeArguments()) {
                args.add(typeName(a));
            }
            return typeName(p.getRawType()) + args;
        }
        if (t instanceof GenericArrayType g) {
            return typeName(g.getGenericComponentType()) + "[]";
        }
        if (t instanceof TypeVariable<?> v) {
            return v.getName();
        }
        if (t instanceof WildcardType w) {
            if (w.getLowerBounds().length > 0) {
                return "? super " + typeName(w.getLowerBounds()[0]);
            }
            Type[] upper = w.getUpperBounds();
            return upper.length == 0 || upper[0] == Object.class ? "?" : "? extends " + typeName(upper[0]);
        }
        return t.getTypeName();
    }

    private static String simpleName(Class<?> c) {
        String s = c.getSimpleName();
        return s.isEmpty() ? c.getName() : s;
    }

    private static String displayName(Class<?> c) {
        TypeVariable<?>[] params = c.getTypeParameters();
        if (params.length == 0) {
            return simpleName(c);
        }
        StringJoiner names = new StringJoiner(", ", "<", ">");
        for (TypeVariable<?> p : params) {
            names.add(p.getName());
        }
        return simpleName(c) + names;
    }

    private static Kind kindOf(Class<?> c) {
        if (c.isAnnotation()) {
            return Kind.ANNOTATION;
        }
        if (c.isInterface()) {
            return Kind.INTERFACE;
        }
        if (c.isEnum()) {
            return Kind.ENUM;
        }
        if (c.isRecord()) {
            return Kind.RECORD;
        }
        if (Modifier.isAbstract(c.getModifiers())) {
            return Kind.ABSTRACT_CLASS;
        }
        if (Modifier.isFinal(c.getModifiers())) {
            return Kind.FINAL_CLASS;
        }
        return Kind.CLASS;
    }
}
