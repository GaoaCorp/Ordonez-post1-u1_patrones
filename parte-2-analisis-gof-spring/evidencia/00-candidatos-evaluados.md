# Candidatos a patrón evaluados

Búsqueda realizada sobre la rama `main` de https://github.com/spring-projects/spring-framework
(consulta: agosto de 2026), usando la búsqueda de código de GitHub y la navegación por módulos.

| # | Patrón | Categoría | Clase / interfaz candidata | Módulo | ¿Seleccionado? |
|---|--------|-----------|----------------------------|--------|----------------|
| 1 | Singleton | Creacional | `org.springframework.beans.factory.support.DefaultSingletonBeanRegistry` | spring-beans | **Sí** |
| 2 | Factory Method | Creacional | `org.springframework.beans.factory.BeanFactory#getBean` | spring-beans | No — misma categoría que el #1 |
| 3 | Proxy | Estructural | `org.springframework.aop.framework.JdkDynamicAopProxy` | spring-aop | **Sí** |
| 4 | Template Method | Comportamiento | `org.springframework.jdbc.core.JdbcTemplate#execute` | spring-jdbc | No — misma categoría que el #5 |
| 5 | Observer | Comportamiento | `org.springframework.context.event.SimpleApplicationEventMulticaster` | spring-context | **Sí** |

Criterio de selección: cubrir las tres categorías GoF exigidas (Creacional, Estructural y de
Comportamiento) eligiendo, dentro de cada una, el ejemplo cuya implementación real permite un
análisis contrafactual más claro sobre el impacto en Spring Boot.
