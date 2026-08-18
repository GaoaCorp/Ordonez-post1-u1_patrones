# Evidencia 1 — Singleton (Creacional)

- **Clase:** `org.springframework.beans.factory.support.DefaultSingletonBeanRegistry`
- **Módulo:** `spring-beans`
- **Ruta en el repositorio:** `spring-beans/src/main/java/org/springframework/beans/factory/support/DefaultSingletonBeanRegistry.java`
- **URL:** https://github.com/spring-projects/spring-framework/blob/main/spring-beans/src/main/java/org/springframework/beans/factory/support/DefaultSingletonBeanRegistry.java
- **Rama / fecha de consulta:** `main`, 18 de agosto de 2026
- **Licencia del código citado:** Apache License 2.0

> Nota sobre las referencias de línea: los números de línea del repositorio cambian entre
> versiones, por lo que la evidencia se referencia por **declaración de campo y firma de método**,
> que son estables.

## Extracto 1 — Cachés del registro (declaración de campos)

```java
/** Cache of singleton objects: bean name to bean instance. */
private final Map<String, Object> singletonObjects = new ConcurrentHashMap<>(256);

/** Creation-time registry of singleton factories: bean name to ObjectFactory. */
private final Map<String, ObjectFactory<?>> singletonFactories = new ConcurrentHashMap<>(16);

/** Cache of early singleton objects: bean name to bean instance. */
private final Map<String, Object> earlySingletonObjects = new ConcurrentHashMap<>(16);
```

**Comentario del estudiante:** la unicidad se indexa por `beanName`, no por clase. Esto confirma que
Spring implementa un *container-managed singleton* y no el Singleton clásico con constructor privado
y `getInstance()` estático.

## Extracto 2 — Registro de la instancia definitiva (`addSingleton`)

```java
protected void addSingleton(String beanName, Object singletonObject) {
    Object oldObject = this.singletonObjects.putIfAbsent(beanName, singletonObject);
    if (oldObject != null) {
        throw new IllegalStateException("Could not register object [...] " +
                "under bean name '" + beanName + "': there is already object [...] bound");
    }
    this.singletonFactories.remove(beanName);
    this.earlySingletonObjects.remove(beanName);
    this.registeredSingletons.add(beanName);
}
```

**Comentario del estudiante:** `putIfAbsent` más el lanzamiento de `IllegalStateException` es la
garantía explícita de instancia única bajo un mismo nombre. Los dos `remove` posteriores limpian las
cachés intermedias usadas para resolver referencias circulares.

## Extracto 3 — Recuperación con referencia temprana (`getSingleton`)

```java
protected @Nullable Object getSingleton(String beanName, boolean allowEarlyReference) {
    // Quick check for existing instance without full singleton lock.
    Object singletonObject = this.singletonObjects.get(beanName);
    if (singletonObject == null && isSingletonCurrentlyInCreation(beanName)) {
        singletonObject = this.earlySingletonObjects.get(beanName);
        // ... si procede, se resuelve desde singletonFactories bajo this.singletonLock
    }
    return singletonObject;
}
```

**Comentario del estudiante:** la lectura rápida sin bloqueo sobre un `ConcurrentHashMap` y el
posterior `ReentrantLock` (`singletonLock`) resuelven la creación concurrente, que es la debilidad
histórica de las implementaciones ingenuas del patrón.

**Principio SOLID asociado:** SRP de forma directa (el ciclo de vida vive en una sola clase) y DIP de
forma derivada (los beans reciben colaboradores inyectados en lugar de invocar `getInstance()`).
