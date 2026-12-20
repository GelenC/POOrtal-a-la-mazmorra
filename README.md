# Cambios realizados durante la integración y corrección del proyecto

## Rama de Marta

### Clase Juego
- `siguienteTurno()`: cambio de `void` a `boolean`. Se comprueba que el personaje haya consumido sus dos acciones antes de avanzar de turno.
- `activarEnemigos()`: eliminación inmediata de los personajes derrotados durante las activaciones de los enemigos.
- `finalizarRonda()`: se impide continuar la ronda si la partida ha terminado.
- `gestionarAtaque()`: cambio de `void` a `Resultado`, permitiendo consultar el resultado del ataque desde la interfaz.
- Se añaden los métodos `gestionarMovimiento()`, `gestionarDescanso()`, `gestionarEquipamiento()` y `gestionarBusqueda()` para centralizar las acciones del personaje.
- `recuperarReliquia()`: nuevo método que permite recuperar la reliquia cuando muere el personaje que la posee.
### Clase Enemigo
- `atacar()`: se amplían las comprobaciones necesarias para realizar un ataque válido.
- Se sustituye `personajeMasCercano()` por `personajeAlcanzableDesde()`, dando prioridad a los personajes que se encuentran dentro del alcance del ataque.
- `mejorCasilla()`: se incorpora el algoritmo BFS para encontrar caminos que permitan rodear obstáculos y contenedores.
- `activarEnemigos()`: se adapta al nuevo sistema de movimiento y se añade una sobrecarga que permite gestionar inmediatamente la derrota de los personajes desde Juego.
- Se corrigen los mensajes del registro de movimientos y ataques.
### Clase Entidad
- Se añade el atributo `saludMaxima`.
- Se añade un constructor que diferencia la salud máxima de la salud actual.
- `setSalud()`: se impide que la salud sea negativa o supere la salud máxima.
- Se añade el método `getSaludMaxima()`.
### Clase Personaje
- `descansar()`, `equipar()` y `buscar()`: cambio del tipo de retorno de `void` a `boolean` para indicar si la acción se ha realizado correctamente.
- `atacar()`: se incorpora la recarga automática de munición y se amplían las comprobaciones del ataque.
- `descansar()`: se adapta la recuperación de salud, energía y maná a los valores máximos de cada personaje.
- Se añade un constructor que diferencia la salud máxima de la salud actual.

## Rama de Olaya

### Clase Juego
- `calcularPuntuacionTotal()`: se incluye la puntuación de todos los participantes, aunque hayan sido derrotados durante la partida.
- Se añade una lista de participantes independiente de la lista de personajes que siguen vivos.
- `getNombreEquipo()`: se conservan los nombres de ambos jugadores aunque uno haya sido derrotado.
- `finalizarPartida()`: se incorpora el guardado automático del ranking al conseguir una victoria.
- `guardarResultadoRanking()`: nuevo método para almacenar el resultado de la partida.
- Se añaden los atributos `idPartida`, `puntuacionFinal` y `nombreEquipoFinal`.
- `crearArmaCuerpoACuerpo()` y `crearArmaADistancia()`: se adaptan a los constructores de los enemigos y a sus características.
### Clase Ranking
- `registrarPartida()`: se añade una sobrecarga que recibe un identificador único de partida (UUID), evitando registrar dos veces el mismo resultado.
- `guardarRanking()`: se incorpora el guardado mediante un fichero temporal para reducir el riesgo de pérdida de datos.
- `cargarRanking()`: se comprueba que el fichero contiene datos válidos y se ordenan las puntuaciones después de cargarlas.
### Clase RegistroRanking
- Se añade el atributo `idPartida` para identificar de forma única cada partida.
- Se conserva el constructor original de nombre y puntuación por compatibilidad.
### Clase Personaje
- `calcularPuntuacion()`: se incluyen los objetos del inventario y los objetos equipados, evitando contabilizar dos veces un mismo objeto.
### Enumerado EstadoPartida
- Se conserva sin modificaciones.

## Rama de Izan

### Clase GestorPartidas
- `importarPartida()`: se añade una sobrecarga que permite indicar si es obligatorio que la partida contenga una reliquia.
- `validarPartida()`: nuevo método para comprobar la validez de las partidas importadas.
- `leerPersonaje()`: se incorpora la lectura de la salud máxima, diferenciándola de la salud actual.
- `leerEnemigo()`: se comprueba que la salud importada no supere la salud máxima del tipo de enemigo.
- `leerArma()`: se adapta la creación de alcances cuerpo a cuerpo al constructor del modelo.
- `cargarPartida()`: se comprueba que el fichero contiene una instancia válida de Juego.
- `guardarPartida()`: se comprueba que existe una partida antes de intentar guardarla.
- Se amplían las comprobaciones del formato de los ficheros, coordenadas, obstáculos, objetos, costes y número de jugadores.
- Se incorpora la inicialización de la primera ronda al importar una partida, sin modificar los turnos de las partidas cargadas.
### Clase InicializadorPartida
- `nuevaPartida()`: se incorpora un sistema de generación de tableros que garantiza la accesibilidad de las zonas transitables y los contenedores.
- `intentarNuevaPartida()`: nuevo método para generar un tablero candidato.
- `casillasDisponibles()`: nuevo método para seleccionar posiciones disponibles.
- `calcularCasillasAccesibles()`: nuevo método que utiliza BFS para comprobar la accesibilidad de las casillas.
- `tieneAcceso()` y `tableroAccesible()`: nuevos métodos para comprobar que los contenedores y las zonas transitables sean accesibles.
- `crearPersonajeInicial()`: se adapta al nuevo constructor de Personaje.
- `armaInicial()` y `armaAleatoria()`: se corrige la creación de alcances cuerpo a cuerpo.
- Se incorpora la inicialización de la primera ronda al generar una partida.
### Clase FabricaModelo
- `crearPersonaje()`: se añade una sobrecarga que recibe la salud máxima y la salud actual por separado.
- Se conserva el método original para mantener la compatibilidad con el resto del código.
### Clase FormatoPartidaException
- Se conserva sin modificaciones.

  
## Correcciones relacionadas con los requisitos del enunciado

- Se diferencia la salud máxima de la salud actual de los personajes.
- Se incorpora la recarga automática de munición compatible cuando se agota la munición del arma.
- Se garantiza que descansar consuma una única acción y restaure la energía, el maná y un punto de salud, sin superar los valores máximos.
- Se comprueba que cada personaje realice sus dos acciones antes de finalizar su turno, salvo que termine la partida.
- Se garantiza que los enemigos den prioridad al ataque cuando exista un personaje dentro de su alcance.
- Se calcula la puntuación teniendo en cuenta el inventario y el equipo de todos los participantes.
- Se incorpora automáticamente el resultado de las partidas ganadas al ranking.
- Se adapta la importación de partidas al formato facilitado por el profesor, incluyendo todos los atributos requeridos

-----------------------------------------------------------------------------

DIVISIÓN DE LA INTERFAZ

Persona 1 — Tablero y representación gráfica
Responsable de todo lo relacionado con la visualización y el movimiento de las entidades dentro de la mazmorra.
- Creación del tablero de 8 × 8.
- Incorporación de la imagen de fondo del tablero.
- Creación y posicionamiento de los 64 botones transparentes.
- Representación gráfica de los personajes y enemigos.
- Representación de obstáculos, contenedores y casilla de salida.
- Selección de casillas mediante clics.
- Movimiento animado de los personajes.
- Movimiento animado de los enemigos.
- Actualización de la apariencia del personaje según su armadura equipada.
- Representación de las armas equipadas en ambas manos.
- Eliminación visual de las entidades derrotadas.
- Actualización gráfica del tablero cuando aparecen refuerzos.

Persona 2 — Inventario y equipamiento
Responsable de la interfaz relacionada con los objetos y las características del personaje.
- Visualización del inventario.
- Representación gráfica de los objetos.
- Visualización de las características de armas, armaduras y munición.
- Selección de objetos del inventario.
- Equipamiento de armas en la mano derecha e izquierda.
- Equipamiento y retirada de armaduras.
- Gestión de la munición y recarga de armas.
- Interfaz de búsqueda y recogida de objetos de los contenedores.
- Visualización de la salud, energía, maná y atributos del personaje.
- Visualización de las acciones restantes.

Persona 3 — Combate y gestión de turnos
Responsable de la interacción durante la partida y la ejecución de las acciones de combate.
- Selección del arma con la que atacar.
- Selección del enemigo objetivo, utilizando las coordenadas proporcionadas por el tablero.
- Ejecución de ataques.
- Visualización del resultado de las tiradas.
- Visualización de impactos, críticos, pifias y daño.
- Botón para descansar.
- Botón para finalizar el turno.
- Gestión del cambio de jugador.
- Gestión del cambio de ronda.
- Ejecución de las activaciones de los enemigos.
- Registro de acontecimientos de la partida.
- Detección de victoria y derrota.

Persona 4 — Menús, gestión de partidas y ranking
Responsable de todas las pantallas externas al desarrollo de la partida.
- Diseño del menú principal.
- Pantalla de creación de una nueva partida.
- Selección del número de jugadores.
- Introducción de los nombres de los personajes.
- Importación de partidas desde archivos TXT.
- Guardado de partidas.
- Carga de partidas guardadas.
- Pantalla de victoria.
- Pantalla de derrota.
- Visualización de la puntuación final.
- Pantalla del ranking.
- Navegación entre pantallas.
- Gestión visual de errores al importar, guardar o cargar archivos.
