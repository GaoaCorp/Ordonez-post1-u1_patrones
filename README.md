# Post-contenido — Unidad 1: Fundamentos de Patrones de Diseño y Buenas Prácticas

**Estudiante:** Gustavo Adolfo Ordoñez Aguilar · **Código:** 02220131054
**Curso:** Patrones de Diseño de Software — Sexto Semestre
**Repositorio:** https://github.com/GaoaCorp/Ordonez-post1-u1_patrones

## Descripción

Repositorio del post-contenido de la Unidad 1 de Patrones de Diseño de Software. Contiene dos partes:
la refactorización SOLID de un God Object (`parte-1-refactorizacion-solid/`) y el análisis de patrones
GoF en el código fuente de Spring Framework (`parte-2-analisis-gof-spring/`).

```
Ordonez-post1-u1_patrones/
├── parte-1-refactorizacion-solid/     proyecto Maven ejecutable
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/patrones/u1/
│       │   ├── legacy/OrderProcessor.java   (God Object original, línea base)
│       │   └── *.java                       (diseño refactorizado)
│       └── test/java/com/patrones/u1/OrderServiceTest.java
├── parte-2-analisis-gof-spring/
│   ├── documento-analisis.md
│   └── evidencia/
└── README.md
```

---

## Parte 1 — Refactorización SOLID

### Análisis de Violaciones SOLID

La clase de partida, `OrderProcessor`, concentra cinco responsabilidades y viola tres principios de
forma simultánea. Se conserva en el paquete `com.patrones.u1.legacy` como línea base de comparación.

| Principio | Método/Sección afectada | Descripción de la violación |
|-----------|-------------------------|-----------------------------|
| **SRP** | `calculateTotal` + `applyDiscount` + `saveOrder` + `sendEmail` + `printReport` | La clase reúne cinco motivos de cambio independientes: la regla fiscal (`calculateTotal`), la política comercial de descuentos (`applyDiscount`), el mecanismo de almacenamiento (`saveOrder`), el canal de notificación (`sendEmail`) y el formato de presentación (`printReport`). Un cambio en la tasa de IVA, una migración de la lista en memoria a JDBC o un rediseño del reporte obligan a modificar y volver a probar el mismo archivo, con riesgo de regresión en responsabilidades no relacionadas. La cohesión es nula: ningún par de métodos comparte estado ni propósito, salvo el campo `orders`, que solo usa la mitad de ellos. |
| **OCP** | `applyDiscount` (cadena `if/else` sobre `customerType`) | La política de descuentos se decide con una cadena de condicionales sobre un `String`. Incorporar una categoría nueva —por ejemplo `CORPORATIVO`— exige abrir el archivo, añadir una rama y recompilar la clase, es decir, **modificarla** en lugar de **extenderla**. La cadena crece de forma lineal con cada categoría, concentra en un solo método reglas que pertenecen a dominios comerciales distintos y hace imposible probar una política de forma aislada. La comparación con `equals` sobre literales agrega además un acoplamiento frágil a valores mágicos no validados. |
| **DIP** | Toda la clase (dependencias internas sin abstracciones) | La clase de alto nivel implementa los detalles de bajo nivel en lugar de depender de abstracciones. `saveOrder` instancia y manipula directamente un `ArrayList` como almacén, `sendEmail` escribe en `System.out` como canal de notificación y `taxRate` es un literal embebido. No existe ninguna interfaz que permita sustituir el mecanismo de persistencia o el medio de notificación, ni punto de inyección alguno: el consumidor no puede reemplazar colaboradores. La consecuencia práctica es que la lógica de negocio resulta imposible de probar sin ejecutar sus efectos secundarios. |

### Diseño refactorizado

| Clase / interfaz | Tipo | Responsabilidad única | Principio |
|---|---|---|---|
| `PriceCalculator` | interfaz | Contrato del cálculo del total | DIP |
| `TaxCalculator` | clase | Aplicar la tasa de impuesto | SRP |
| `DiscountStrategy` | interfaz | Contrato de la política de descuento | OCP |
| `VipDiscount` / `RegularDiscount` / `NoDiscount` | clases | Una política de descuento cada una | OCP |
| `OrderRepository` | interfaz | Contrato de persistencia | DIP |
| `InMemoryOrderRepository` | clase | Persistir en memoria | SRP |
| `OrderNotifier` | interfaz | Contrato de notificación | DIP |
| `EmailNotifier` | clase | Notificar por correo | SRP |
| `OrderReporter` | clase | Presentar el reporte | SRP |
| `OrderService` | clase | Orquestar el procesamiento | DIP |
| `Main` | clase | Raíz de composición y demostración | — |

Tres decisiones merecen mención explícita:

1. **La cadena `if/else` desapareció por completo.** La elección de la política de descuento se toma
   en la raíz de composición (`Main`), no dentro del servicio. Añadir una categoría nueva significa
   crear una clase que implemente `DiscountStrategy`, sin tocar ninguna clase existente.
2. **DIP se aplicó en sentido estricto.** `OrderService` no depende de `TaxCalculator`,
   `InMemoryOrderRepository` ni `EmailNotifier`, sino de las interfaces `PriceCalculator`,
   `OrderRepository` y `OrderNotifier`. Por eso las pruebas de `OrderServiceTest` pueden sustituir el
   repositorio y el notificador por dobles de prueba sin base de datos ni servidor de correo: esa
   sustituibilidad es la verificación práctica de que la inversión quedó bien hecha.
3. **`NoDiscount` funciona como objeto nulo.** Evita comprobaciones de `null` en el servicio y
   mantiene el flujo libre de condicionales.

### Cómo ejecutarlo

```bash
cd parte-1-refactorizacion-solid
mvn compile
mvn exec:java -Dexec.mainClass="com.patrones.u1.Main"
mvn test        # opcional: ejecuta OrderServiceTest
```

Salida esperada:

```
[DB] Orden guardada: ORD-001
[EMAIL] Enviando a vip@mail.com confirmacion de orden ORD-001
[DB] Orden guardada: ORD-002
[EMAIL] Enviando a reg@mail.com confirmacion de orden ORD-002
[DB] Orden guardada: ORD-003
[EMAIL] Enviando a std@mail.com confirmacion de orden ORD-003
=== Reporte de Ordenes ===
  ORD-001:354.02
  ORD-002:226.10
  ORD-003:71.40
```

Comprobación aritmética: `ORD-001` suma 350.00, con IVA del 19 % asciende a 416.50 y el descuento VIP
del 15 % lo deja en 354.02. `ORD-002` suma 200.00 → 238.00 → 226.10 con el 5 % de descuento regular.
`ORD-003` suma 60.00 → 71.40 sin descuento.

---

## Parte 2 — Análisis de Patrones GoF en Spring

| # | Patrón | Categoría | Clase en Spring | Módulo | SOLID reforzado |
|---|--------|-----------|-----------------|--------|-----------------|
| 1 | Singleton | Creacional | `org.springframework.beans.factory.support.DefaultSingletonBeanRegistry` | spring-beans | SRP, DIP |
| 2 | Proxy | Estructural | `org.springframework.aop.framework.JdkDynamicAopProxy` | spring-aop | OCP, LSP |
| 3 | Observer | Comportamiento | `org.springframework.context.event.SimpleApplicationEventMulticaster` | spring-context | OCP, DIP |

Análisis completo en [`parte-2-analisis-gof-spring/documento-analisis.md`](parte-2-analisis-gof-spring/documento-analisis.md).
Extractos de código fuente y candidatos evaluados en
[`parte-2-analisis-gof-spring/evidencia/`](parte-2-analisis-gof-spring/evidencia/).

---

## Herramientas utilizadas

- Java 17, Apache Maven 3.8+, VS Code (Extension Pack for Java), Git y GitHub
- JUnit 5 para las pruebas de la Parte 1
- Código fuente de Spring Framework, rama `main` (investigación de la Parte 2)

## Conclusiones

La refactorización de `OrderProcessor` dejó claro que los principios SOLID no se aplican de forma
aislada: separar responsabilidades (SRP) fue lo que hizo posible extraer la interfaz
`DiscountStrategy` (OCP), y solo con esas abstracciones ya definidas tuvo sentido invertir las
dependencias del servicio (DIP). La verificación de que el trabajo quedó bien hecho no fue estética
sino funcional, porque las pruebas de `OrderService` pudieron escribirse sin infraestructura alguna,
algo imposible con la clase original. El análisis de Spring Framework mostró después esos mismos
principios operando a escala, y con un matiz que resultó ser la lección más útil de la actividad: el
framework adapta los patrones en lugar de copiarlos, y traslada el Singleton de la clase al contenedor
justamente para no perder la capacidad de prueba que la refactorización de la Parte 1 había ganado. El
aprendizaje central es que patrones y principios operan en niveles complementarios —los principios
dicen qué propiedad debe tener el diseño y los patrones ofrecen una estructura probada para
conseguirla—, de modo que conocer el catálogo sirve poco si no se reconoce primero el problema que
cada patrón fue creado para resolver.
