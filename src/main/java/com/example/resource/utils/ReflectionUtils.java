package com.example.resource.utils;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.*;
import java.util.stream.Collectors;

import com.example.resource.genericsearcher.exception.BadConfigException;
import org.reflections.Reflections;
import org.reflections.scanners.SubTypesScanner;

public class ReflectionUtils {

  private ReflectionUtils() {}

  public static <K> void setFieldValue(K object, Method method, Object value) {
    try {
      method.invoke(object, value);
    } catch (IllegalAccessException e) {
      throw new BadConfigException(
        String.format("Can not access to setter methode %s, make sure it's public", method.getName()), e);
    } catch (InvocationTargetException e) {
      throw new BadConfigException(String.format(
        "Can not invoke methode %s, make sure it take a single param and that the type of the param much the field type",
        method.getName()), e);
    }
  }

  public static <K> Method getSetterForField(Class<K> kClass, Field field) {
    final String fieldName = String.format("set%s%s", field.getName().substring(0, 1).toUpperCase(),
      field.getName().substring(1));
    try {
      return kClass.getMethod(fieldName, field.getType());
    } catch (NoSuchMethodException e) {
      throw new BadConfigException(
        String.format("The setter %s is missing for class %s", fieldName, kClass.getSimpleName()), e);
    }
  }

  public static <K> Object getValueForField(final K dto, final String field) {
    if (dto == null) {
      return null;
    }
    final String fieldName = String.format("get%s%s", field.substring(0, 1).toUpperCase(), field.substring(1));
    try {
      return dto.getClass().getMethod(fieldName).invoke(dto);
    } catch (NoSuchMethodException e) {
      throw new BadConfigException(
        String.format("The getter %s is missing for class %s", fieldName, dto.getClass().getSimpleName()), e);
    } catch (IllegalAccessException e) {
      throw new BadConfigException(
        String.format("Can not access to getter methode %s, make sure it's public", fieldName), e);
    } catch (InvocationTargetException e) {
      throw new BadConfigException(
        String.format("Can not invoke methode %s, make sure it's properly defined", fieldName), e);
    }
  }

  public static <T> List<Field> getAllFields(Class<T> tClass) {
    final List<Field> fields = new ArrayList<>();
    if (tClass == null || Object.class.equals(tClass)) {
      return fields;
    }
    fields.addAll(Arrays.stream(tClass.getDeclaredFields()).filter(f -> !f.isSynthetic()).collect(Collectors.toList()));
    fields.addAll(getAllFields(tClass.getSuperclass()));
    return fields;
  }

  public static <T> List<Field> getAllNoStaticFields(Class<T> tClass) {
    return getAllFields(tClass).stream().filter(field -> !Modifier.isStatic(field.getModifiers()))
      .collect(Collectors.toList());
  }

  public static <T> T instance(Class<T> tClass) {
    if (tClass == null) {
      return null;
    }
    try {
      return tClass.getConstructor().newInstance();
    } catch (Exception e) {
      throw new BadConfigException(
        "This is technical error caused by the fact that that %s does not have public no param constructor, please contact dev team to fix it",
        tClass.getSimpleName());
    }
  }

  public static Set<Class<?>> findAllClassesForPackage(String packageName) {
    Reflections reflections = new Reflections(packageName, new SubTypesScanner(false));
    return new HashSet<>(reflections.getSubTypesOf(Object.class));
  }

  public static <K, T extends Annotation> Field getFirstFieldAnnotatedWith(Class<K> kClass, Class<T> annotationClass) {
    if (kClass == null || annotationClass == null) {
      return null;
    }
    return Arrays.stream(kClass.getDeclaredFields()).filter(f -> f.isAnnotationPresent(annotationClass)).findFirst()
      .orElse(null);
  }
}
