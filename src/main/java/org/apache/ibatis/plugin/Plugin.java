/*
 *    Copyright 2009-2023 the original author or authors.
 *
 *    Licensed under the Apache License, Version 2.0 (the "License");
 *    you may not use this file except in compliance with the License.
 *    You may obtain a copy of the License at
 *
 *       https://www.apache.org/licenses/LICENSE-2.0
 *
 *    Unless required by applicable law or agreed to in writing, software
 *    distributed under the License is distributed on an "AS IS" BASIS,
 *    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *    See the License for the specific language governing permissions and
 *    limitations under the License.
 */
package org.apache.ibatis.plugin;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.apache.ibatis.reflection.ExceptionUtil;
import org.apache.ibatis.util.MapUtil;

/**
 * 由类定义中 implements InvocationHandler可知这是一个代理类
 * @author Clinton Begin
 */
public class Plugin implements InvocationHandler {

  // 被拦截的对象本身
  private final Object target;

  // 拦截器
  private final Interceptor interceptor;

  // 该拦截器interceptor要拦截的方法的方法签名
  // key:要拦截的类 value:这个要拦截的类当中要拦截的方法
  private final Map<Class<?>, Set<Method>> signatureMap;

  /**
   *
   * @param target 被代理的类,  由于官网说mybatis允许拦截的类只有四种,因此推测,调用这个方法的地方就是这四个类
   * @param interceptor 对应的拦截器
   * @param signatureMap 被代理的类要拦截的方法签名(类名-->方法名-->方法参数)
   */
  private Plugin(Object target, Interceptor interceptor, Map<Class<?>, Set<Method>> signatureMap) {
    this.target = target;
    this.interceptor = interceptor;
    this.signatureMap = signatureMap;
  }

  /**
   * @description 如果目标类的方法并不在拦截器要拦截的方法列表当上,则返回目标类本身;否则,返回代理类
   * @param target 目标类
   * @param interceptor 拦截器
   * @return
   */
  public static Object wrap(Object target, Interceptor interceptor) {
    // 1. 获取该拦截器要拦截的类及方法签名信息
    Map<Class<?>, Set<Method>> signatureMap = getSignatureMap(interceptor);
    // 2. 获取目标对象的类型信息
    Class<?> type = target.getClass();
    // 3. 获取目标对象要被拦截的方法集合
    Class<?>[] interfaces = getAllInterfaces(type, signatureMap);
    // 4. 如果目标对象中没有要拦截的方法,则返回目标对象本身;否则,通过JDK动态代理返回代理对象
    if (interfaces.length > 0) {
      return Proxy.newProxyInstance(type.getClassLoader(), interfaces, new Plugin(target, interceptor, signatureMap));
    }
    return target;
  }

  /**
   * JDK动态代理 实现接口invocationHandler里的invoke方法
   * @param proxy the proxy instance that the method was invoked on
   *
   * @param method the {@code Method} instance corresponding to
   * the interface method invoked on the proxy instance.  The declaring
   * class of the {@code Method} object will be the interface that
   * the method was declared in, which may be a superinterface of the
   * proxy interface that the proxy class inherits the method through.
   *
   * @param args an array of objects containing the values of the
   * arguments passed in the method invocation on the proxy instance,
   * or {@code null} if interface method takes no arguments.
   * Arguments of primitive types are wrapped in instances of the
   * appropriate primitive wrapper class, such as
   * {@code java.lang.Integer} or {@code java.lang.Boolean}.
   *
   * @return
   * @throws Throwable
   */
  @Override
  public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
    try {
      // 1. 获取当前要调用的方法所在的类
      Set<Method> methods = signatureMap.get(method.getDeclaringClass());
      // 2. 判断传入的该方法是否要拦截(因为这个类里的所有方法并不是都要拦截)
      if (methods != null && methods.contains(method)) {
        // 2.1 调用interceptor接口的intercept方法(其实就是调用我们自定义的拦截器的拦截方法) --增强方法
        return interceptor.intercept(new Invocation(target, method, args));
      }
      // 3. 调用原方法的逻辑--原始方法
      return method.invoke(target, args);
    } catch (Exception e) {
      throw ExceptionUtil.unwrapThrowable(e);
    }
  }

  /**
   * 获取这个 拦截器 要拦截哪些 类 及这些类下的哪些 方法
   *
   * 解释:
   * ----Mybatis里的拦截器就是通过注解来标识的(由下面的代码也可以看)
   * ----这个函数就是解析我们使用mybatis拦截器的时候的那个@Intercepts注解
   * @param interceptor 拦截器
   * @return
   */
  private static Map<Class<?>, Set<Method>> getSignatureMap(Interceptor interceptor) {
    // 获取Intercepts注解(因为@Signature注解包含在@Intercepts注解里)
    Intercepts interceptsAnnotation = interceptor.getClass().getAnnotation(Intercepts.class);
    // issue #251
    if (interceptsAnnotation == null) {
      throw new PluginException(
          "No @Intercepts annotation was found in interceptor " + interceptor.getClass().getName());
    }
    Signature[] sigs = interceptsAnnotation.value();
    Map<Class<?>, Set<Method>> signatureMap = new HashMap<>();
    // 遍历signature数组
    for (Signature sig : sigs) {
      Set<Method> methods = MapUtil.computeIfAbsent(signatureMap, sig.type(), k -> new HashSet<>());
      try {
        Method method = sig.type().getMethod(sig.method(), sig.args());
        methods.add(method);
      } catch (NoSuchMethodException e) {
        throw new PluginException("Could not find method on " + sig.type() + " named " + sig.method() + ". Cause: " + e,
            e);
      }
    }
    return signatureMap;
  }

  /**
   *
   * @param type
   * @param signatureMap
   * @return
   */
  private static Class<?>[] getAllInterfaces(Class<?> type, Map<Class<?>, Set<Method>> signatureMap) {
    Set<Class<?>> interfaces = new HashSet<>();
    while (type != null) {
      for (Class<?> c : type.getInterfaces()) {
        if (signatureMap.containsKey(c)) {
          interfaces.add(c);
        }
      }
      type = type.getSuperclass();
    }
    return interfaces.toArray(new Class<?>[0]);
  }

}
