package de.uniks.stp25.utils;

import org.junit.platform.commons.util.ReflectionUtils;

import java.lang.reflect.Field;

public class TestUtils {
    public static void injectPrivateField(Object fieldOwnerClassInstance, String fieldNameToBeInjected, Object injectedValue) {
        /*make private field fieldNameToBeInjected in fieldOwnerClassInstance accessible via Reflection API*/
        Field field = ReflectionUtils.findFields(fieldOwnerClassInstance.getClass(), f -> f.getName().equals(fieldNameToBeInjected),
                ReflectionUtils.HierarchyTraversalMode.TOP_DOWN).getFirst();
        field.setAccessible(true);
        try {
            field.set(fieldOwnerClassInstance, injectedValue);               // set private field to injectedValue
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }
}