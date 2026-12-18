package com.voice.admin;

import com.tngtech.archunit.core.domain.JavaMethod;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.core.importer.Location;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import org.springframework.web.bind.annotation.RestController;

import java.lang.reflect.GenericArrayType;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.WildcardType;
import java.util.HashSet;
import java.util.Set;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.methods;

/**
 * Controller 不把数据对象当作接口的入参或返回值。
 */
@AnalyzeClasses(packages = "com.voice.admin", importOptions = ControllerArchitectureTest.MainClassesOnly.class)
class ControllerArchitectureTest {

    /** 对外方法的参数和返回值，包括泛型参数，都不能是 dataobject。 */
    @ArchTest
    static final ArchRule controllersDoNotExposeDataObjects = methods()
            .that().areDeclaredInClassesThat().areAnnotatedWith(RestController.class)
            .and().arePublic()
            .should(notExposeDataObject());

    private static ArchCondition<JavaMethod> notExposeDataObject() {
        return new ArchCondition<>("不把 dataobject 当作对外模型") {
            @Override
            public void check(JavaMethod method, ConditionEvents events) {
                if (exposesDataObject(method)) {
                    events.add(SimpleConditionEvent.violated(method, method.getFullName() + " 把 dataobject 用作对外模型"));
                }
            }
        };
    }

    private static boolean exposesDataObject(JavaMethod method) {
        try {
            java.lang.reflect.Method reflected = method.reflect();
            if (reflected.isSynthetic() || reflected.isBridge()) {
                return false;
            }
            if (!reflected.getDeclaringClass().getName().equals(method.getOwner().getName())) {
                return false;
            }
            if (mentionsDataObject(reflected.getGenericReturnType(), new HashSet<>())) {
                return true;
            }
            for (Type type : reflected.getGenericParameterTypes()) {
                if (mentionsDataObject(type, new HashSet<>())) {
                    return true;
                }
            }
            return false;
        } catch (RuntimeException ex) {
            if (isDataObject(method.getRawReturnType().getPackageName())) {
                return true;
            }
            return method.getRawParameterTypes().stream().anyMatch(type -> isDataObject(type.getPackageName()));
        }
    }

    private static boolean mentionsDataObject(Type type, Set<Type> seen) {
        if (type == null || !seen.add(type)) {
            return false;
        }
        if (type instanceof Class<?> clazz) {
            if (clazz.isArray()) {
                return mentionsDataObject(clazz.getComponentType(), seen);
            }
            return isDataObject(clazz.getPackageName());
        }
        if (type instanceof ParameterizedType parameterized) {
            if (mentionsDataObject(parameterized.getRawType(), seen)) {
                return true;
            }
            for (Type argument : parameterized.getActualTypeArguments()) {
                if (mentionsDataObject(argument, seen)) {
                    return true;
                }
            }
            return false;
        }
        if (type instanceof GenericArrayType array) {
            return mentionsDataObject(array.getGenericComponentType(), seen);
        }
        if (type instanceof WildcardType wildcard) {
            for (Type bound : wildcard.getUpperBounds()) {
                if (mentionsDataObject(bound, seen)) {
                    return true;
                }
            }
            for (Type bound : wildcard.getLowerBounds()) {
                if (mentionsDataObject(bound, seen)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean isDataObject(String packageName) {
        return "dataobject".equals(packageName)
                || packageName.endsWith(".dataobject")
                || packageName.contains(".dataobject.");
    }

    /**
     * 只分析当前模块编译出的主类。
     */
    public static final class MainClassesOnly implements ImportOption {
        @Override
        public boolean includes(Location location) {
            return location.asURI().toString().contains("/target/classes/");
        }
    }
}
