# Análisis de Patrones de Diseño GoF en Spring Framework

**Estudiante:** Gustavo Adolfo Ordoñez Aguilar
**Código:** 02220131054
**Curso:** Patrones de Diseño de Software — Sexto Semestre
**Unidad:** Unidad 1 — Fundamentos de Patrones de Diseño y Buenas Prácticas
**Actividad:** Post-contenido, Parte 2 — Análisis de patrones GoF en Spring
**Fecha:** 18 de agosto de 2026
**Repositorio:** https://github.com/GaoaCorp/Ordonez-post1-u1_patrones

---

## 1. Introducción

Spring Framework constituye uno de los casos de estudio más ricos disponibles para observar patrones de diseño en producción. Su base de código, mantenida de forma continua desde 2002 y hoy distribuida bajo licencia Apache 2.0, resuelve de manera sistemática problemas de acoplamiento, ciclo de vida de objetos y extensibilidad que cualquier aplicación empresarial enfrenta tarde o temprano. Spring Boot, la capa de opinión construida sobre ese núcleo, hereda esas decisiones de diseño y las hace invisibles para el desarrollador: cuando una aplicación anota una clase con `@Service` y recibe sus colaboradores por constructor, está apoyándose en al menos tres patrones GoF sin escribir una sola línea que los mencione.

El presente documento examina el código fuente de Spring Framework con el objetivo de identificar tres patrones del catálogo de Gamma, Helm, Johnson y Vlissides (1995), pertenecientes a categorías distintas, y de explicar por qué el framework los adoptó. Para cada patrón se determina la clase o interfaz concreta donde aparece, el módulo que la contiene, el problema específico que resuelve, la evidencia de código que lo confirma y el principio SOLID que refuerza. El análisis se apoya en la rama `main` del repositorio oficial `spring-projects/spring-framework`, consultada en agosto de 2026, y los extractos de código citados se conservan en la carpeta `evidencia/` de este mismo repositorio.

La selección partió de cinco candidatos localizados mediante búsqueda de código en el repositorio oficial: Singleton en el registro de beans, Factory Method en la jerarquía de `BeanFactory`, Proxy en el módulo de AOP, Template Method en `JdbcTemplate` y Observer en el sistema de eventos de aplicación. Se descartaron Factory Method y Template Method no por debilidad del ejemplo, sino porque los tres finalmente elegidos —Singleton, Proxy y Observer— cubren las tres categorías GoF exigidas y permiten un análisis contrafactual más nítido sobre qué le ocurriría a Spring Boot si prescindiera de cada uno.

---

## 2. Patrón 1 — Singleton (Creacional)

### 2.1 Identificación del patrón

Singleton es un patrón creacional cuyo propósito, según la formulación original del GoF, consiste en garantizar que una clase tenga una sola instancia y proveer un punto de acceso global a ella (Gamma et al., 1995). Su motivación habitual es el control de recursos compartidos: conexiones, cachés, registros de configuración, cualquier objeto cuya duplicación sea costosa o incorrecta.

### 2.2 Ubicación en Spring Framework

La implementación reside en `org.springframework.beans.factory.support.DefaultSingletonBeanRegistry`, del módulo **spring-beans**. Esta clase extiende `SimpleAliasRegistry` e implementa la interfaz `org.springframework.beans.factory.config.SingletonBeanRegistry`, y sirve de clase base para las implementaciones de `BeanFactory`, en particular para `AbstractBeanFactory` y `DefaultListableBeanFactory`, que heredan de ella la gestión común de instancias singleton.

### 2.3 Problema que resuelve en este contexto

Una aplicación Spring Boot típica declara decenas o centenares de beans de infraestructura —fuentes de datos, gestores de transacciones, repositorios, servicios— cuya construcción es costosa y cuyo estado debe ser compartido por todo el contenedor. Sin un mecanismo de instancia única, cada punto de inyección construiría su propio objeto, multiplicando pools de conexiones y rompiendo la coherencia de las cachés.

La solución de Spring introduce, sin embargo, un matiz que resulta central para el análisis y que suele pasarse por alto: el framework **no** aplica el Singleton clásico del GoF, aquel que impone constructor privado y método estático `getInstance()`. Esa variante ata la unicidad a la clase misma, lo cual la vuelve global al cargador de clases, imposible de sustituir en pruebas y difícil de destruir de forma ordenada. Spring desplaza la responsabilidad de la unicidad desde la clase hacia el contenedor: la instancia es única **por registro**, identificada por nombre de bean, y una misma clase puede tener instancias distintas en dos contenedores distintos. El resultado conserva la garantía que interesa —una instancia compartida— y elimina el precio que el Singleton clásico cobra en acoplamiento y en capacidad de prueba.

La alternativa directa, que sería que cada clase de servicio gestionara su propia instancia estática, obligaría además a cada una a resolver por su cuenta la seguridad frente a hilos y las referencias circulares durante la inicialización. `DefaultSingletonBeanRegistry` centraliza ambos problemas en un único lugar auditable.

### 2.4 Evidencia de código

El siguiente extracto corresponde a la declaración de las cachés del registro y al método `getSingleton(String, boolean)`:

```java
/** Cache of singleton objects: bean name to bean instance. */
private final Map<String, Object> singletonObjects = new ConcurrentHashMap<>(256);

/** Creation-time registry of singleton factories: bean name to ObjectFactory. */
private final Map<String, ObjectFactory<?>> singletonFactories = new ConcurrentHashMap<>(16);

/** Cache of early singleton objects: bean name to bean instance. */
private final Map<String, Object> earlySingletonObjects = new ConcurrentHashMap<>(16);

protected @Nullable Object getSingleton(String beanName, boolean allowEarlyReference) {
    // Quick check for existing instance without full singleton lock.
    Object singletonObject = this.singletonObjects.get(beanName);
    if (singletonObject == null && isSingletonCurrentlyInCreation(beanName)) {
        singletonObject = this.earlySingletonObjects.get(beanName);
        // ... resolución de referencia temprana bajo bloqueo
    }
    return singletonObject;
}
```

*Fuente:* `spring-beans/src/main/java/org/springframework/beans/factory/support/DefaultSingletonBeanRegistry.java`, rama `main`, agosto de 2026. Extracto reproducido bajo licencia Apache 2.0.

Tres observaciones sostienen la identificación del patrón. Primero, la clave de unicidad es el `beanName` y no la clase: el mapa `singletonObjects` asocia nombre a instancia, lo que confirma que la identidad del singleton es responsabilidad del registro. Segundo, el uso de `ConcurrentHashMap` junto con el `ReentrantLock` declarado como `singletonLock` resuelve explícitamente la creación concurrente, que es el punto débil histórico de las implementaciones ingenuas del patrón. Tercero, la existencia de `earlySingletonObjects` y `singletonFactories` revela un refinamiento propio de Spring: exponer una referencia temprana e incompleta permite resolver dependencias circulares entre singletons, algo que el patrón canónico no contempla.

El método `addSingleton(String, Object)` cierra el ciclo al registrar la instancia definitiva mediante `putIfAbsent` y lanzar `IllegalStateException` si el nombre ya estaba ocupado, garantía explícita de que no habrá dos instancias registradas bajo la misma clave.

### 2.5 Principio SOLID que refuerza

El patrón refuerza principalmente el **Principio de Responsabilidad Única (SRP)**. Al concentrar en `DefaultSingletonBeanRegistry` la totalidad de la lógica de ciclo de vida —creación, caché, detección de creación en curso y destrucción ordenada—, ninguna clase de negocio necesita ocuparse de su propia unicidad; su único motivo de cambio sigue siendo la regla de negocio que implementa.

De forma derivada refuerza el **Principio de Inversión de Dependencias (DIP)**: como el contenedor es quien decide cuántas instancias existen, las clases de alto nivel reciben sus colaboradores como abstracciones inyectadas en lugar de invocar un `getInstance()` estático que las ataría a una implementación concreta. Es precisamente la diferencia entre el Singleton gestionado por contenedor y el Singleton clásico lo que hace posible esa inversión.

---

## 3. Patrón 2 — Proxy (Estructural)

### 3.1 Identificación del patrón

Proxy es un patrón estructural que proporciona un sustituto o representante de otro objeto para controlar el acceso a él (Gamma et al., 1995). El sustituto expone la misma interfaz que el objeto real, de modo que el cliente no distingue entre uno y otro, y aprovecha esa posición intermedia para añadir comportamiento antes o después de delegar la llamada.

### 3.2 Ubicación en Spring Framework

La implementación analizada es `org.springframework.aop.framework.JdkDynamicAopProxy`, del módulo **spring-aop**. La clase se declara como `final class` de visibilidad de paquete e implementa simultáneamente `AopProxy`, la abstracción interna de Spring para fábricas de proxy, y `java.lang.reflect.InvocationHandler`, el contrato de la biblioteca estándar para proxies dinámicos. Su contraparte para clases sin interfaz es `CglibAopProxy`, y la selección entre ambas la realiza `DefaultAopProxyFactory`.

### 3.3 Problema que resuelve en este contexto

Spring Boot debe aplicar comportamiento transversal —gestión de transacciones con `@Transactional`, seguridad con `@PreAuthorize`, caché con `@Cacheable`, métricas, reintentos— sobre clases de negocio que no deberían saber nada de esos asuntos. El problema es que ese comportamiento no puede insertarse en el cuerpo de los métodos sin contaminar el dominio, y tampoco puede resolverse por herencia, porque exigiría que cada servicio extendiera una clase base de infraestructura y agotaría la única extensión disponible en Java.

El Proxy resuelve la tensión colocando un objeto intermedio que implementa las mismas interfaces que el bean real. Cuando el contenedor detecta que un bean es candidato a advice, no entrega la instancia original al punto de inyección sino el proxy; este intercepta cada invocación, ejecuta la cadena de interceptores configurada y delega finalmente en el objetivo. La clase de negocio permanece limpia y comprobable de forma aislada, y la decisión de envolverla se toma en tiempo de configuración.

Contrafactualmente, sin este patrón Spring tendría dos caminos, ambos peores. El primero, tejido en tiempo de compilación al estilo de AspectJ, introduciría un paso de build adicional y volvería opaca la relación entre el código escrito y el ejecutado. El segundo, exigir que cada método transaccional abriera y cerrara la transacción explícitamente, reintroduciría en cada servicio la responsabilidad de infraestructura que el framework promete eliminar, con la consiguiente duplicación de bloques `try/catch/finally` y el riesgo permanente de olvidar un `rollback`.

### 3.4 Evidencia de código

El método `invoke` concentra la mecánica del patrón:

```java
@Override
public @Nullable Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
    TargetSource targetSource = this.advised.targetSource;
    Object target = null;
    try {
        // El proxy obtiene el objetivo real lo más tarde posible.
        target = targetSource.getTarget();
        Class<?> targetClass = (target != null ? target.getClass() : null);

        // Cadena de interceptores aplicable a este método concreto.
        List<Object> chain = this.advised.getInterceptorsAndDynamicInterceptionAdvice(method, targetClass);

        if (chain.isEmpty()) {
            // Sin advice: invocación reflexiva directa sobre el objetivo.
            retVal = AopUtils.invokeJoinpointUsingReflection(target, method, argsToUse);
        }
        else {
            // Con advice: se construye la invocación y se recorre la cadena.
            MethodInvocation invocation =
                    new ReflectiveMethodInvocation(proxy, target, method, args, targetClass, chain);
            retVal = invocation.proceed();
        }
        return retVal;
    }
    finally { /* liberación del objetivo y restauración del contexto */ }
}
```

*Fuente:* `spring-aop/src/main/java/org/springframework/aop/framework/JdkDynamicAopProxy.java`, rama `main`, agosto de 2026. Extracto abreviado, reproducido bajo licencia Apache 2.0.

El fragmento muestra los tres elementos que definen un Proxy. El sustituto se crea en `getProxy(ClassLoader)` mediante `Proxy.newProxyInstance(...)` sobre el arreglo `proxiedInterfaces`, lo que garantiza que el objeto devuelto sea sustituible por el original desde el punto de vista del cliente. El control de acceso aparece en la obtención tardía del objetivo a través de `TargetSource`, comentada en el propio código fuente con la intención de minimizar el tiempo durante el cual el proxy retiene el objeto, algo relevante cuando el objetivo proviene de un pool. Y el comportamiento añadido se materializa en `invocation.proceed()`, que recorre la cadena de interceptores antes de alcanzar el método real.

Vale la pena notar la optimización de la rama `chain.isEmpty()`: cuando ningún advice aplica al método, Spring evita construir el objeto `ReflectiveMethodInvocation` y llama al objetivo directamente. Es una decisión de rendimiento que no altera la naturaleza del patrón, pero que ilustra cómo una implementación madura matiza la forma canónica sin abandonarla.

### 3.5 Principio SOLID que refuerza

El patrón refuerza de manera directa el **Principio Abierto/Cerrado (OCP)**: añadir un nuevo comportamiento transversal significa registrar un `Advisor` adicional en la cadena de interceptores, sin modificar ni el bean de negocio ni la clase del proxy.

Refuerza también el **Principio de Sustitución de Liskov (LSP)**, y este es el punto que hace viable todo el mecanismo: como el proxy implementa exactamente las interfaces del objetivo, puede ocupar su lugar en cualquier punto de inyección sin que el cliente perciba diferencia alguna. Que la clase se ocupe explícitamente de reenviar `equals` y `hashCode` cuando el objetivo no los define es evidencia de cuán en serio toma Spring esa sustituibilidad. En segundo plano opera además el SRP, puesto que la responsabilidad transaccional o de seguridad queda fuera de la clase de dominio.

---

## 4. Patrón 3 — Observer (Comportamiento)

### 4.1 Identificación del patrón

Observer es un patrón de comportamiento que define una dependencia de uno a muchos entre objetos, de forma que cuando el sujeto cambia de estado todos sus dependientes son notificados y actualizados automáticamente (Gamma et al., 1995). Su valor reside en desacoplar quien produce un hecho de quienes reaccionan a él.

### 4.2 Ubicación en Spring Framework

El sistema de eventos vive en el módulo **spring-context**. La abstracción del observador es `org.springframework.context.ApplicationListener`, el sujeto observable se expresa mediante `org.springframework.context.ApplicationEventPublisher`, y la distribución concreta la ejecuta `org.springframework.context.event.SimpleApplicationEventMulticaster`, que extiende `AbstractApplicationEventMulticaster`. Los eventos son subtipos de `org.springframework.context.ApplicationEvent`.

### 4.3 Problema que resuelve en este contexto

Cuando una aplicación registra un usuario debe, además de guardarlo, enviar un correo de bienvenida, escribir una entrada de auditoría, actualizar métricas y quizá publicar un mensaje en una cola. Si el servicio de registro invoca directamente a cada uno de esos colaboradores, su lista de dependencias crece con cada requisito nuevo y su código debe modificarse cada vez, aunque la regla de negocio del registro no haya cambiado en absoluto.

El patrón invierte la relación: el servicio publica un evento que describe lo ocurrido y desconoce por completo quién lo escucha. Los interesados se declaran de forma independiente, mediante una implementación de `ApplicationListener` o, en Spring Boot, mediante un método anotado con `@EventListener`. El framework usa este mismo mecanismo internamente para su propio ciclo de vida, publicando eventos como `ContextRefreshedEvent` o `ApplicationReadyEvent` a los que cualquier componente puede suscribirse sin que el contenedor tenga que conocerlo.

Sin Observer, Spring Boot no dispondría de ningún punto de extensión para el arranque: cada integración que necesitara ejecutar lógica al levantar el contexto tendría que modificar la clase del contenedor o encadenarse artificialmente como dependencia de otro bean, y el orden de ejecución quedaría amarrado al grafo de inyección en lugar de al ciclo de vida real de la aplicación.

### 4.4 Evidencia de código

El método `multicastEvent` recorre los observadores registrados y les entrega el evento:

```java
@Override
public void multicastEvent(ApplicationEvent event, @Nullable ResolvableType eventType) {
    ResolvableType type = (eventType != null ? eventType : ResolvableType.forInstance(event));
    Executor executor = getTaskExecutor();
    // Iteración sobre los observadores compatibles con el tipo de evento.
    for (ApplicationListener<?> listener : getApplicationListeners(event, type)) {
        if (executor != null && listener.supportsAsyncExecution()) {
            executor.execute(() -> invokeListener(listener, event));   // notificación asíncrona
        }
        else {
            invokeListener(listener, event);                            // notificación síncrona
        }
    }
}

private void doInvokeListener(ApplicationListener listener, ApplicationEvent event) {
    listener.onApplicationEvent(event);   // método update() del Observer canónico
    // ... tratamiento de ClassCastException para listeners definidos como lambda
}
```

*Fuente:* `spring-context/src/main/java/org/springframework/context/event/SimpleApplicationEventMulticaster.java`, rama `main`, agosto de 2026. Extracto abreviado, reproducido bajo licencia Apache 2.0.

La correspondencia con la estructura canónica es casi literal. `getApplicationListeners(event, type)` cumple la función de la colección de observadores que el sujeto mantiene; el bucle es la operación `notify()`; y `listener.onApplicationEvent(event)` es el `update()` del catálogo GoF. El propio Javadoc de la clase declara que multiplexa todos los eventos hacia todos los listeners registrados, dejando a cada uno la decisión de ignorar los que no le conciernen, que es la formulación del patrón expresada en prosa.

Dos añadidos distinguen la implementación de Spring de la versión de libro. El primero es la resolución por tipo genérico mediante `ResolvableType`, que permite filtrar los observadores compatibles antes de notificar y evita que cada listener tenga que comprobar el tipo con `instanceof`. El segundo es el `Executor` opcional: la misma estructura soporta notificación síncrona o asíncrona según la configuración, sin que el publicador se entere. El `ErrorHandler` configurable completa el cuadro, al impedir que un observador defectuoso interrumpa la cadena de notificación de los demás.

### 4.5 Principio SOLID que refuerza

El patrón refuerza el **Principio Abierto/Cerrado (OCP)**: sumar una reacción nueva a un hecho existente consiste en registrar un listener adicional, y la clase que publica el evento no se modifica jamás.

Refuerza igualmente el **Principio de Inversión de Dependencias (DIP)**, porque publicador y suscriptores dependen ambos de abstracciones —`ApplicationEvent` y `ApplicationListener`— y no el uno del otro; la dirección de la dependencia deja de apuntar del módulo de alto nivel hacia los detalles. Como consecuencia el SRP también se preserva: el servicio de registro conserva un único motivo de cambio, que es la regla de registro, mientras que auditoría, correo y métricas evolucionan por separado.

---

## 5. Conclusiones

El recorrido por `DefaultSingletonBeanRegistry`, `JdkDynamicAopProxy` y `SimpleApplicationEventMulticaster` muestra que los patrones no aparecen en Spring como adorno académico sino como respuesta a presiones concretas de diseño, y que el framework los adapta sin pudor cuando la forma canónica resulta insuficiente: el Singleton se traslada de la clase al contenedor para no sacrificar la capacidad de prueba, el Proxy incorpora un atajo cuando la cadena de interceptores está vacía, y el Observer suma resolución genérica de tipos y ejecución asíncrona que el catálogo de 1995 no contemplaba. La lección para el diseño propio es doble. Por un lado, que cada patrón identificado apunta hacia uno o varios principios SOLID, lo que confirma que patrones y principios operan en niveles distintos pero convergentes: los principios indican qué propiedad debe tener el diseño y los patrones ofrecen una estructura probada para conseguirla. Por otro, que el valor de conocer el catálogo no está en aplicarlo al pie de la letra sino en reconocer el problema que cada patrón fue creado para resolver, condición sin la cual la adaptación deliberada se vuelve indistinguible de la implementación incorrecta.

---

## 6. Referencias

Gamma, E., Helm, R., Johnson, R., & Vlissides, J. (1995). *Design patterns: Elements of reusable object-oriented software*. Addison-Wesley.

Martin, R. C. (2017). *Clean architecture: A craftsman's guide to software structure and design*. Prentice Hall.

Refactoring Guru. (s. f.). *Design patterns*. Recuperado el 18 de agosto de 2026, de https://refactoring.guru/design-patterns

Spring Team. (s. f.). *Spring Boot reference documentation*. VMware Tanzu. Recuperado el 18 de agosto de 2026, de https://docs.spring.io/spring-boot/reference/

Spring Team. (2026). *Spring Framework source code* [Código fuente]. GitHub. https://github.com/spring-projects/spring-framework
