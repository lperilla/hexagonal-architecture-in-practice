# Arquitectura hexagonal en la práctica: del diseño al código

Material de la charla técnica **"Arquitectura hexagonal en la práctica: del diseño al código"** (4 de diciembre de 2026).

El caso central es **adoptar una mascota**: un servicio que se migra paso a paso desde un proyecto MVC en capas hasta una arquitectura hexagonal multimódulo, sin cambiar su comportamiento. Alrededor de él hay un pequeño ecosistema de microservicios de una tienda de mascotas.

La charla se organiza en tres bloques:

1. Puertos y adaptadores
2. Buenas y malas prácticas
3. Ventajas y decisiones de diseño

## Esta rama solo tiene documentación

**`main` no contiene código.** El código está en dos ramas que no se fusionan nunca entre sí y que tienen el mismo comportamiento externo (mismos contratos OpenAPI, WSDL y eventos, y mismas respuestas):

| Rama | Contenido | Código |
|---|---|---|
| [`mvc`](https://github.com/lperilla/hexagonal-architecture-in-practice/tree/mvc) | Todos los servicios en arquitectura MVC por capas técnicas, con un único módulo Maven por servicio. Es el punto de partida y el material de malas prácticas | `git switch mvc` |
| [`hexagonal`](https://github.com/lperilla/hexagonal-architecture-in-practice/tree/hexagonal) | Nace de `mvc` (etiqueta `00-start`): la migración paso a paso de `adoption-service` a una arquitectura hexagonal multimódulo y, después, el resto de fases | `git switch hexagonal` |

Cada rama tiene su propio `README.md` con los requisitos, la infraestructura (`compose.yaml`), cómo construir, arrancar y ejecutar la demo.

### Trabajar con las dos ramas a la vez

Una rama no puede estar en dos carpetas a la vez, y al cambiar de rama quedan los `target/` de la anterior. Lo más cómodo es una carpeta por rama (`git worktree`), junto a este repositorio, que se queda en `main`:

```powershell
git worktree add ..\hexagonal-mvc mvc
git worktree add ..\hexagonal-hexagonal hexagonal
```

### Comparar las dos arquitecturas

```bash
git diff mvc hexagonal --stat -- services/adoption-service
git diff mvc hexagonal -- services/adoption-service
```

El mismo caso de uso, `POST /pets/{petId}/adoption` y `AdoptPet`, en las dos ramas:

| Pieza | `mvc` | `hexagonal` |
|---|---|---|
| Regla de negocio | `PetService` compara un `String` del documento de MongoDB y lo cambia con setters | `Pet.adopt()` en `domain`: `Pet` es un record inmutable y adoptar devuelve una mascota nueva |
| Errores | `ResponseStatusException`; el endpoint SOAP traduce códigos HTTP a faults | `PetNotFoundException` y `PetNotAvailableException`, traducidas en `api-rest` y en `api-soap` |
| Persistencia | El documento con `@Data` es el modelo de negocio | `LoadPetPort` y `SavePetPort`, cada uno con su adaptador de MongoDB o en memoria |
| Evento | El servicio usa `RabbitTemplate` directamente | `PublishPetAdoptedPort`, implementado por `RabbitPetAdoptedPublisher` |
| Composición | `@Service` y escaneo de componentes | `AdoptPetService` sin anotaciones, registrado en `boot` |

## Etiquetas de la migración (rama `hexagonal`)

Cada paso crea o completa un módulo Maven. Todas las etiquetas compilan, arrancan y pasan `./mvnw verify`.

| Etiqueta | Qué cambia | Módulos |
|---|---|---|
| `00-start` | Punto de partida: el servicio en capas, con REST y SOAP. Funciona, pero el negocio conoce HTTP, MongoDB y RabbitMQ | Un único módulo |
| `01-domain` | Modelo de dominio con la regla de adopción, en Java puro | `domain` |
| `02-input-port` | Caso de uso, comando y resultado. El servicio antiguo implementa el puerto como paso intermedio | `application` |
| `03-output-ports` | Puertos de salida en el dominio y servicio de aplicación, probado sin Spring | `domain`, `application` |
| `04-mongodb-adapter` | Adaptador de persistencia | `infrastructure` |
| `05-rabbitmq-adapter` | Adaptador de publicación del evento | `infrastructure` |
| `06-rest-adapter` | Contrato OpenAPI, adaptador REST y arranque. Se borra el código acoplado y el endpoint SOAP antiguo pasa a usar el caso de uso | `api-contract`, `api-rest`, `boot` |
| `07-soap-adapter` | Contrato SOAP y adaptador SOAP: el mismo caso de uso, un segundo canal de entrada | `soap-contract`, `api-soap` |
| `08-testing` | Adaptador en memoria, contrato común de persistencia y ArchUnit | `infrastructure`, `boot` |
| `09-final` | Documentación y material de la charla | |

Las fases posteriores se implementan en las dos ramas por separado y terminan con una etiqueta en cada una:

| Fase | `mvc` | `hexagonal` |
|---|---|---|
| 2. `notification-service` | `mvc/fase-2-notificaciones` | `hexagonal/fase-2-notificaciones` |

Para ver un paso concreto, desde la rama `hexagonal`:

```bash
git diff 05-rabbitmq-adapter 06-rest-adapter --stat
git checkout 03-output-ports
```

## Material de la charla

Está en [`docs/`](docs):

| Fichero | Para qué |
|---|---|
| [`docs/charla-arquitectura-hexagonal.html`](docs/charla-arquitectura-hexagonal.html) | La presentación: un único HTML que funciona sin conexión. Flechas para navegar, N para las notas, P para presentar, T para el cronómetro y C para el modo claro u oscuro |
| [`docs/charla-demo-codigo.html`](docs/charla-demo-codigo.html) | Versión resumida de la presentación: guía de la demo de código, con las rutas de GitHub de las ramas `mvc` y `hexagonal` |
| [`docs/guia-teoria-arquitectura-hexagonal.md`](docs/guia-teoria-arquitectura-hexagonal.md) | La guía del ponente: cada concepto con la analogía del restaurante y las preguntas difíciles |
| [`docs/guion-ensayo.md`](docs/guion-ensayo.md) | El guion de ensayo, pantalla a pantalla, con los comandos del código en vivo y qué hacer si algo falla |
| [`docs/ensayo.ps1`](docs/ensayo.ps1) | Funciones de PowerShell para el ensayo y la charla: `. .\docs\ensayo.ps1` y después `Initialize-Charla` |
| [`docs/banner-charla.png`](docs/banner-charla.png) | El cartel de difusión |

`CLAUDE.md` recoge las decisiones de diseño y las reglas del proyecto.
