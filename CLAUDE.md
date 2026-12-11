Sokoban — Instrucciones para Claude Code
1. Propósito y alcance
Este repositorio contiene un proyecto académico de Sokoban desarrollado en Java para la materia Patrones de Diseño. La arquitectura se organiza siguiendo MVC (Modelo–Vista–Controlador) y aplica varios patrones de diseño.

Objetivo de estas instrucciones: introducir cambios controlados, fáciles de verificar y de defender académicamente, preservando las reglas del juego, el diseño existente y los patrones ya implementados.
Regla prioritaria: NO realizar refactorizaciones masivas, reestructuraciones de paquetes, cambios arquitectónicos extensos ni renombrados generalizados sin la aprobación explícita del usuario. Una solicitud de corrección puntual no autoriza una refactorización amplia.

Usá el código de la rama abierta como fuente de verdad. Si los nombres, responsabilidades o patrones descriptos aquí no coinciden con la implementación actual, señalá la diferencia antes de actuar. No supongas que propuestas o conversaciones anteriores ya fueron implementadas.
2. Arquitectura MVC y responsabilidades
Modelo (src/sokoban/model/)
- Game: coordina el ciclo de la partida, movimientos, turnos, estados de juego, historial, habilidades temporales y cálculo de puntaje.
- Tablero: administra las reglas espaciales, la posición del jugador, las cajas, los terrenos, las colisiones y la evaluación de condiciones del tablero.
- Jugador: representa la entidad situada en el tablero; mantiene su Posicion.
- box/: contiene Caja y sus subclases, incluida CajaFragil.
- terrain/: contiene Terreno y sus implementaciones, cerraduras y puertas.
- powerup/: define acciones del jugador y decoradores para poderes temporales.
- history/: contiene la administración de recuerdos para deshacer movimientos.
- puntaje/: contiene estrategias, selección y cálculo de puntuaciones.
- event/: contiene contratos de notificación del modelo.
Controlador (src/sokoban/controller/)
- Controlador recibe las solicitudes de interacción, coordina Game, la carga de niveles y la vista.
- VistaJuego es el contrato de vista utilizado por el controlador.
- No trasladar validaciones de movimientos, reglas de victoria, resistencia de cajas ni reglas de power-ups al controlador.
Vista (src/sokoban/view/)
- VentanaPrincipal, VistaTablero, HudPanel y demás componentes muestran el estado y capturan la interacción.
- La vista obtiene información a través de los DTO de src/sokoban/dto/, por ejemplo GameSnapshot y BoardSnapshot.
- La vista no debe decidir si un movimiento es legal, si una caja está rota o si se completó un nivel.
- No modificar animaciones, sprites, controles o pantallas cuando la tarea afecte exclusivamente al modelo, salvo necesidad comprobada.
Carga de niveles (src/sokoban/level/)
- CargadorDeNivel abstrae la carga.
- CargarNivelPorTxt interpreta los archivos de niveles y utiliza RegistroDeCreadores.
- RegistroDeCreadores y los creadores de level/factory/ construyen los elementos del tablero a partir de símbolos.
- Mantener separadas la lectura/validación del formato y las reglas del juego.
Distinción importante: Jugador y ComportamientoBase
- sokoban.model.Jugador mantiene la posición del personaje.
- sokoban.model.powerup.ComportamientoBase implementa el comportamiento básico de AccionesJugador y delega acciones a Tablero.
- No son dos entidades jugador equivalentes. ComportamientoBase es el nombre actual de la clase previamente denominada JugadorBase.
- No fusionar estas clases ni volver a renombrarlas sin autorización explícita y análisis de impacto.
3. Patrones de diseño existentes
Preservar sus participantes, contratos y responsabilidades. No reemplazar un patrón por condicionales extensos o dependencias directas entre clases concretas sin justificación y aprobación.
3.1 Decorator — Power-ups
Clases:
- powerup.AccionesJugador: interfaz del componente (mover, romperMuro, jalarCaja).
- powerup.ComportamientoBase: componente concreto que implementa las acciones sin poderes.
- powerup.PowerUpDecorador: decorador abstracto; implementa AccionesJugador y contiene una referencia componente: AccionesJugador.
- powerup.MartilloDecorador: modifica la capacidad de romper muros interiores; tiene usos y turnos limitados.
- powerup.SuperFuerzaDecorador: permite jalar cajas durante un tiempo limitado.
- Game: coordina la cadena de acciones y actualmente administra los poderes activos.
Reglas: conservar la delegación al componente envuelto y la combinación de decoradores. Los decoradores concretos solo deben sobrescribir las operaciones que amplían; los métodos ya implementados se heredan. No confundir ComportamientoBase con Jugador.

Limitación actual a tener en cuenta: PowerUpDecorador.desde(...) utiliza un switch sobre los tipos de poder; TipoPowerUp y algunos componentes de vista también conocen los tipos existentes. Al agregar un poder, revisar estos puntos. No reemplazar este mecanismo por un registro/fábrica nuevo sin aprobación.
3.2 State — Caja frágil
Clases:
- box.CajaFragil: contexto que almacena la resistencia y su EstadoCajaFragil.
- box.EstadoCajaFragil: interfaz de estados.
- box.EstadoIntacta, box.EstadoAgrietada, box.EstadoRota: estados concretos.
- box.Caja: abstracción de los distintos tipos de caja.
Reglas: respetar el deterioro por movimientos, las transiciones de estado y las restricciones de jalado según el estado. Mantener coherentes la lógica de dominio, las copias de cajas y la representación visual.
3.3 Memento — Deshacer movimientos
Clases:
- Tablero: genera y restaura recuerdos del estado espacial (originador principal).
- BoardMemento: guarda la instantánea necesaria para restaurar posiciones, cajas, aperturas, muros modificados, poderes y contadores.
- history.MoveHistory: mantiene el historial de BoardMemento (cuidador).
- Game: coordina el registro previo a acciones válidas y la restauración de la partida.
Reglas: no cambiar la semántica de deshacer ni los límites del historial sin pedido explícito. Evitar que MoveHistory interprete o modifique directamente el estado interno de Tablero. Toda nueva mecánica mutable debe analizar si requiere guardarse/restaurarse en el Memento.
3.4 Observer — Notificaciones y cerraduras
Partida / vista:
- Game: sujeto; mantiene List<GameListener> y notifica con GameSnapshot.
- event.GameListener: interfaz observadora (onGameChanged(GameSnapshot)).
- view.VentanaPrincipal: observador concreto que implementa GameListener.
Cerraduras / puertas:
- terrain.Lock: sujeto que notifica al abrirse.
- terrain.LockListener: interfaz observadora (onLockOpened()).
- terrain.Door: observador concreto que implementa LockListener.
Reglas: conservar las notificaciones mediante interfaces, sin hacer que el modelo dependa de las clases concretas de la vista. Cuidar la coherencia de las suscripciones y de la restauración mediante Memento.
3.5 Strategy — Políticas de puntaje
Clases:
- puntaje.PoliticaPuntaje: interfaz de estrategia (calcular, nombre).
- puntaje.PoliticaPuntajeTradicional, puntaje.PoliticaPuntajeEficiencia, puntaje.PoliticaPuntajeSinAyudas: estrategias concretas.
- puntaje.CalculadorPuntaje: contexto; usa una PoliticaPuntaje intercambiable.
- puntaje.SelectorPoliticaPuntaje: selecciona la política según reglas configuradas.
- puntaje.AnalizadorNivel: extrae características del nivel para la selección.
- Game: selecciona la política al iniciar el nivel y obtiene el resultado al completarlo.
Reglas: mantener separados el algoritmo de puntuación, la selección de política y la coordinación de la partida. No insertar las fórmulas directamente en Game. La política elegida al iniciar el nivel no debe cambiar durante ese intento sin un requerimiento explícito.
3.6 Factory Method — Creación de elementos del nivel
Clases:
- level/factory/CreadorCaja y creadores concretos: CreadorCajaNormal, CreadorCajaFragil, CreadorCajaLlave.
- level/factory/CreadorTerreno y sus implementaciones concretas.
- level/factory/CreadorPowerUp y sus implementaciones, como CreadorMartillo y CreadorSuperFuerza.
- level/factory/RegistroDeCreadores: registra y selecciona creadores según el símbolo leído.
- level/CargarNivelPorTxt: cliente del registro; no instancia directamente las subclases concretas de Caja o Terreno.
Reglas: no introducir new CajaNormal(...), new CajaFragil(...) u otras creaciones específicas dentro del cargador para resolver nuevos símbolos. Preferir los contratos y creadores existentes; registrar nuevas implementaciones cuando el requerimiento lo pida.
3.7 Copias polimórficas de cajas
- Caja.copiar() está implementado por las clases concretas y se usa para conservar estados en Memento.
- Esto tiene afinidad con la idea de Prototype, pero no afirmar que existe una arquitectura Prototype independiente sin verificarla en la rama actual.
- De igual manera, no presentar Command como patrón implementado solo porque existe un historial de undo: el mecanismo verificado es Memento.
4. Reglas generales de desarrollo
1. Priorizar cambios mínimos y localizados. Resolver el requerimiento antes de proponer mejoras no solicitadas.
2. Preservar MVC. Reglas de negocio en el modelo; coordinación en el controlador; presentación e interacción visual en la vista.
3. Respetar SOLID y GRASP como criterios de diseño, en especial SRP, OCP, DIP, Experto en Información, Alta Cohesión, Bajo Acoplamiento y Variaciones Protegidas. No afirmar que el proyecto cumple todos los principios de forma absoluta.
4. Utilizar las abstracciones existentes antes de crear nuevas interfaces, clases, capas o servicios.
5. Favorecer polimorfismo y delegación. Evitar instanceof, switch o if sobre tipos concretos cuando el diseño ya brinda un contrato apropiado. No reescribir automáticamente los switch existentes.
6. No cambiar contratos públicos, firmas, visibilidades, estructuras de datos o paquetes por preferencia estilística. Solo si es indispensable para la tarea, explicando el impacto.
7. No renombrar clases o métodos para “mejorar nomenclatura” sin pedido expreso; preservar el nombre actual ComportamientoBase.
8. No agregar dependencias, frameworks ni patrones de diseño por iniciativa propia si el problema puede resolverse con las herramientas actuales.
9. No modificar niveles .txt, reglas de victoria, resistencia, poderes, puntajes, historial ni recursos gráficos fuera del alcance solicitado. Si un cambio impacta alguna de esas mecánicas, advertirlo antes.
10. Conservar el estilo Java y los paquetes existentes. Respetar convenciones del proyecto y evitar cambios de formato masivos.
11. Comprobar invariantes y casos límite: movimientos bloqueados, cajas rotas, cantidad de destinos, deshacer, expiración/combinación de poderes, carga de niveles y estados visuales cuando correspondan.
12. No inventar resultados de pruebas. Localizar primero el mecanismo real de compilación/test del repositorio; informar los comandos ejecutados y sus resultados. No presuponer que existe Maven, Gradle o JUnit.
5. Flujo de trabajo obligatorio
Paso A — Analizar antes de editar
- Leer los archivos afectados, sus dependencias y pruebas relevantes.
- Determinar el comportamiento actual y el comportamiento solicitado.
- Identificar el conjunto mínimo de archivos a modificar.
- Advertir si el requerimiento es ambiguo, contradice reglas actuales o puede romper patrones, MVC o pruebas.
- No atribuir al código funcionalidades que solo se discutieron como propuestas.
Paso B — Proponer el plan
Antes de editar, explicar brevemente:
1. Qué problema se detectó.
2. Qué archivos y métodos se modificarían.
3. Cómo se preservarán MVC, los patrones existentes y las reglas no involucradas.
4. Qué pruebas y casos límite se revisarán.
5. Si el cambio es puntual o implica una refactorización.
Si la petición está formulada como análisis, revisión o planificación, no modificar ningún archivo. Si el usuario pide implementar directamente un cambio pequeño y acotado, puede realizarse después del análisis, siempre dentro del alcance autorizado. Si aparece un impacto mayor al esperado, detener las ediciones y solicitar aprobación.
Paso C — Aprobaciones necesarias
Requieren aprobación explícita PREVIA, sin excepciones por conveniencia:
- Refactorizaciones masivas o cambios transversales a múltiples módulos.
- Rediseños de arquitectura MVC o de las relaciones principales.
- Fusionar, separar o reemplazar clases importantes.
- Renombrados generalizados, movimientos de carpetas y cambios de paquetes.
- Sustituir patrones existentes o introducir una nueva arquitectura de patrones.
- Cambios incompatibles en APIs o contratos públicos.
- Reemplazar bibliotecas, sistema de compilación o estructura del repositorio.
- Cambiar mecánicas ajenas al requerimiento original.
No tratar una autorización para arreglar un bug como autorización para “limpiar”, “modernizar” o reorganizar el proyecto completo. Ante dudas sobre el alcance, proponer la alternativa mínima y consultar antes de ampliar.
Paso D — Implementar de forma controlada
- Modificar únicamente archivos necesarios y mantener un diff pequeño y legible.
- No editar archivos generados o recursos no relacionados.
- No sobrescribir cambios preexistentes de otras personas; revisar git status y el diff antes de actuar.
- No ejecutar comandos destructivos como git reset --hard, git clean -fd, borrados masivos o cambios irreversibles sin aprobación explícita.
- No crear commits, cambiar ramas, hacer push, abrir PR o fusionar ramas sin autorización explícita.
Paso E — Verificar y reportar
- Compilar y ejecutar las pruebas relevantes con los comandos disponibles del proyecto.
- Agregar o actualizar pruebas cuando cambien reglas de negocio.
- Comprobar especialmente las regresiones de patrones relacionados (por ejemplo, State + Memento o Decorator + Game).
- Revisar el diff final y verificar que no hubo modificaciones fuera del alcance.
- Presentar un resumen que incluya: archivos modificados, motivo de cada cambio, comportamiento resultante, pruebas ejecutadas/resultados, limitaciones y pendientes.
- Si no se pudo ejecutar una prueba o verificar una condición, decirlo de forma explícita.
6. Estilo de comunicación
- Responder en español, con explicaciones técnicas claras y concisas.
- Conservar los nombres reales de clases, métodos y paquetes al describir el código.
- Para cambios de arquitectura, acompañar la explicación con un UML Mermaid cuando aporte claridad.
- Distinguir siempre implementación actual, propuesta de modificación y refactorización opcional.
- Priorizar una solución correcta, mantenible, pequeña y defendible en el examen por encima de una reescritura idealizada.