# Evidencia 2 — Proxy (Estructural)

- **Clase:** `org.springframework.aop.framework.JdkDynamicAopProxy`
- **Módulo:** `spring-aop`
- **Ruta en el repositorio:** `spring-aop/src/main/java/org/springframework/aop/framework/JdkDynamicAopProxy.java`
- **URL:** https://github.com/spring-projects/spring-framework/blob/main/spring-aop/src/main/java/org/springframework/aop/framework/JdkDynamicAopProxy.java
- **Rama / fecha de consulta:** `main`, 18 de agosto de 2026
- **Licencia del código citado:** Apache License 2.0

## Extracto 1 — Declaración de la clase

```java
final class JdkDynamicAopProxy implements AopProxy, InvocationHandler, Serializable {
```

**Comentario del estudiante:** implementar `InvocationHandler` (JDK) y `AopProxy` (Spring) a la vez
es la firma estructural del patrón: un objeto que representa a otro y que intercepta sus llamadas.

## Extracto 2 — Creación del sustituto (`getProxy`)

```java
@Override
public Object getProxy(@Nullable ClassLoader classLoader) {
    return Proxy.newProxyInstance(determineClassLoader(classLoader), this.cache.proxiedInterfaces, this);
}
```

**Comentario del estudiante:** el proxy se genera sobre `proxiedInterfaces`, de modo que expone
exactamente el mismo contrato que el objetivo. De ahí que sea sustituible por él (LSP).

## Extracto 3 — Intercepción y delegación (`invoke`)

```java
@Override
public @Nullable Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
    TargetSource targetSource = this.advised.targetSource;
    Object target = null;
    try {
        // Get as late as possible to minimize the time we "own" the target,
        // in case it comes from a pool.
        target = targetSource.getTarget();
        Class<?> targetClass = (target != null ? target.getClass() : null);

        List<Object> chain = this.advised.getInterceptorsAndDynamicInterceptionAdvice(method, targetClass);

        if (chain.isEmpty()) {
            retVal = AopUtils.invokeJoinpointUsingReflection(target, method, argsToUse);
        }
        else {
            MethodInvocation invocation =
                    new ReflectiveMethodInvocation(proxy, target, method, args, targetClass, chain);
            retVal = invocation.proceed();
        }
        return retVal;
    }
    finally { /* releaseTarget + restauración de AopContext */ }
}
```

**Comentario del estudiante:** tres elementos del patrón quedan visibles. (a) *Control de acceso*: el
objetivo se obtiene lo más tarde posible vía `TargetSource`. (b) *Comportamiento añadido*:
`invocation.proceed()` recorre la cadena de interceptores (`@Transactional`, `@Cacheable`, seguridad)
antes de alcanzar el método real. (c) *Optimización*: si no hay advice aplicable se invoca al
objetivo directamente, evitando construir el `ReflectiveMethodInvocation`.

**Principio SOLID asociado:** OCP (se añade comportamiento registrando `Advisor`s, sin tocar el bean
ni el proxy) y LSP (el proxy ocupa el lugar del objetivo sin que el cliente lo perciba; la clase
llega a reenviar `equals`/`hashCode` para sostener esa sustituibilidad).
