package com.codurance.training.tasks.domain;

import org.junit.Test;

import java.io.File;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import static java.util.Collections.emptyList;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Vigila la regla de la frontera: ningún método propio del dominio recibe primitivos, cadenas o
 * colecciones, ni los devuelve. Excepciones: toString, equals, hashCode, compareTo y los predicados
 * que responden boolean.
 */
public final class NoPrimitivesInDomainTest {
    @Test
    public void domain_methods_speak_the_language_of_the_domain() throws Exception {
        List<String> offences = new ArrayList<>();
        File[] files = new File(Projects.class.getResource("Projects.class").toURI())
                .getParentFile().listFiles();
        int inspected = 0;
        for (File file : files) {
            String name = file.getName().replace(".class", "");
            if (!file.getName().endsWith(".class") || name.contains("Test")
                    || name.contains("$") || name.equals("RecordingPresenter")) {
                continue;
            }
            inspected++;
            for (Method method : Class.forName(getClass().getPackage().getName() + "." + name).getDeclaredMethods()) {
                if (isOwn(method) && breaksTheRule(method)) {
                    offences.add(name + "." + method.getName());
                }
            }
        }
        assertTrue(inspected > 10);
        assertEquals(emptyList(), offences);
    }

    private static boolean isOwn(Method method) {
        return !method.isSynthetic() && !Modifier.isPrivate(method.getModifiers())
                && !method.getName().matches("toString|equals|hashCode|compareTo");
    }

    private static boolean breaksTheRule(Method method) {
        for (Class<?> parameter : method.getParameterTypes()) {
            if (isRaw(parameter)) {
                return true;
            }
        }
        Class<?> result = method.getReturnType();
        return result != void.class && result != boolean.class && isRaw(result);
    }

    private static boolean isRaw(Class<?> type) {
        return type.isPrimitive() || type.isArray() || type == String.class
                || Collection.class.isAssignableFrom(type) || Map.class.isAssignableFrom(type);
    }
}
