package com.africinvest.utils;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

public class ReflectionService {

  public static Object applyMethod(Object o, String methodName, Class aClass) {
    try {
      Method method = aClass.getMethod(methodName);
      return method.invoke(o);
    } catch (NoSuchMethodException e) {
      throw new RuntimeException(e);
    } catch (InvocationTargetException e) {
      throw new RuntimeException(e);
    } catch (IllegalAccessException e) {
      throw new RuntimeException(e);
    }

  }

}
