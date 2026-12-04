# Task List

Aplicación de consola para gestionar tareas agrupadas en proyectos (Java 8).

## Ejecutar y probar

    ./run       # empaqueta con Maven y arranca la aplicación
    mvn test    # pruebas de sistema y unitarias

## Comandos

| Comando | Efecto |
|---|---|
| `add project <nombre>` | Crea un proyecto |
| `add task <proyecto> [--id <ID>] <descripción>` | Crea una tarea; sin `--id` se numera sola |
| `check <ID>` / `uncheck <ID>` | Marca o desmarca |
| `deadline <ID> <dd-MM-yyyy>` | Asigna o sustituye la fecha límite |
| `today` | Tareas pendientes que vencen hoy, por proyecto |
| `delete <ID>` | Elimina la tarea |
| `view by project` | La antigua `show`, que deja de existir |
| `view by date` | Por día de creación, el más antiguo primero |
| `view by deadline` | Por fecha límite; las tareas sin plazo, al final |
| `help` / `quit` | Ayuda y salida |

## Estructura

    tasks/TaskList        arranque y bucle de lectura
    tasks/console/        CommandInterpreter (texto -> dominio), ConsolePresenter (dominio -> texto)
    tasks/domain/         modelo, vistas y puertos; no conoce la consola ni el reloj del sistema

## Modelo

**Objetos de valor:** `TaskId` (valida letras ASCII y dígitos), `TaskDescription`, `ProjectName`,
`Deadline` (formato estricto, rechaza fechas inexistentes) y `Day`.

**Entidades y colecciones:** `Projects` es la raíz; contiene `Project`, que usa la colección propia
`Tasks`, formada por `Task`. `TaskIdSequence` genera los números.

No hay DTO ni getters que devuelvan primitivos.

## Aislamiento de la infraestructura

El dominio define dos puertos que se implementan fuera (inversión de dependencias):

- `TaskPresenter`: las entidades le narran qué mostrar. `pendingTask` y `completedTask` sustituyen
  a un getter booleano.
- `Calendar`: da el día actual, de modo que las pruebas fijan la fecha.

Solo `TaskList` y `console` leen, escriben o consultan el reloj.

## Extensión

Cada consulta implementa `TaskView`. Una vista nueva es una clase más y, si es un comando, una línea
en el registro de `CommandInterpreter`; `Projects` no cambia. Si la vista necesita un tipo de
encabezado nuevo, también hay que ampliar `TaskPresenter` y sus implementaciones.

**CQS:** los métodos que modifican (`add`, `check`, `schedule`, `delete`) no devuelven nada, y las
consultas (`contains`, `find`) no modifican. Por eso `TaskIdSequence` separa `next` de `advance`.

## Interpretaciones de la regla de primitivos

La regla se aplica a los métodos propios del dominio, con estas excepciones deliberadas
(`NoPrimitivesInDomainTest` comprueba el resto):

- `toString` en los objetos de valor: es la única vía por la que la consola obtiene su texto.
- `equals`, `hashCode` y `compareTo`: contratos de Java necesarios para mapas y ordenación.
- Predicados que devuelven `boolean` (`contains`, `isPendingAndDueOn`...).

Los constructores sí reciben primitivos, como permite el enunciado.

## Decisiones sobre puntos no especificados

- Los ID distinguen mayúsculas y no se pueden repetir. La numeración automática salta los ocupados y
  no reutiliza números ya asignados por ella.
- Una descripción que empiece por la palabra `--id` se interpreta como la opción.
- Dentro de un mismo día o plazo, las tareas salen proyecto a proyecto, en orden de alta.
- La fecha de creación es el día en que se ejecuta `add task`. No hay persistencia.

## Cambios de comportamiento respecto al original

- `show` se sustituye por `view by project`.
- Los ID son texto: `check 007` ya no encuentra la tarea `7`.
- `check abc` informa de que la tarea no existe, en lugar de terminar con una excepción.

## Limitaciones heredadas (no modificadas)

- `add`, `check` o `uncheck` sin argumentos, y `add` con argumentos incompletos, terminan la
  aplicación con una excepción. Lo mismo ocurre si se cierra la entrada sin escribir `quit`.
- Repetir `add project` con un nombre existente vacía ese proyecto.
