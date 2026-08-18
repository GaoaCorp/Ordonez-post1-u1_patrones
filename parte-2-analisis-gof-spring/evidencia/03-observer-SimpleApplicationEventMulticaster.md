# Evidencia 3 — Observer (Comportamiento)

- **Clase:** `org.springframework.context.event.SimpleApplicationEventMulticaster`
- **Interfaces relacionadas:** `org.springframework.context.ApplicationListener`,
  `org.springframework.context.ApplicationEventPublisher`, `org.springframework.context.ApplicationEvent`
- **Módulo:** `spring-context`
- **Ruta en el repositorio:** `spring-context/src/main/java/org/springframework/context/event/SimpleApplicationEventMulticaster.java`
- **URL:** https://github.com/spring-projects/spring-framework/blob/main/spring-context/src/main/java/org/springframework/context/event/SimpleApplicationEventMulticaster.java
- **Rama / fecha de consulta:** `main`, 18 de agosto de 2026
- **Licencia del código citado:** Apache License 2.0

## Extracto 1 — Javadoc de la clase

> "Multicasts all events to all registered listeners, leaving it up to the listeners to ignore
> events that they are not interested in."

**Comentario del estudiante:** el propio Javadoc describe la relación uno-a-muchos entre sujeto y
observadores, que es la definición del patrón expresada en prosa.

## Extracto 2 — Notificación a los observadores (`multicastEvent`)

```java
@Override
public void multicastEvent(ApplicationEvent event, @Nullable ResolvableType eventType) {
    ResolvableType type = (eventType != null ? eventType : ResolvableType.forInstance(event));
    Executor executor = getTaskExecutor();
    for (ApplicationListener<?> listener : getApplicationListeners(event, type)) {
        if (executor != null && listener.supportsAsyncExecution()) {
            executor.execute(() -> invokeListener(listener, event));
        }
        else {
            invokeListener(listener, event);
        }
    }
}
```

**Comentario del estudiante:** `getApplicationListeners(event, type)` es la colección de observadores
del patrón canónico y el bucle es la operación `notify()`. El `Executor` opcional permite notificación
síncrona o asíncrona sin que el publicador se entere.

## Extracto 3 — Invocación del observador (`doInvokeListener`)

```java
private void doInvokeListener(ApplicationListener listener, ApplicationEvent event) {
    try {
        listener.onApplicationEvent(event);
    }
    catch (ClassCastException ex) {
        // Possibly a lambda-defined listener which we could not resolve the generic event type for
        // -> let's suppress the exception.
    }
}
```

**Comentario del estudiante:** `onApplicationEvent(event)` corresponde al método `update()` del
Observer del GoF. El `ErrorHandler` configurable en `invokeListener` evita que un observador
defectuoso interrumpa la notificación al resto.

**Principio SOLID asociado:** OCP (agregar una reacción es registrar un listener nuevo; el publicador
no cambia) y DIP (publicador y suscriptores dependen de `ApplicationEvent` y `ApplicationListener`,
no el uno del otro).
