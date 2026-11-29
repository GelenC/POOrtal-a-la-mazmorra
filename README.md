# POO-rtal a la mazmorra

## Implementado:

### Personajes
- Creación de personajes y gestión de atributos.
- Movimiento entre casillas.
- Ataque a enemigos.
- Equipamiento de armas y armaduras.
- Descanso y recuperación de recursos.
- Búsqueda de objetos en contenedores.
- Control de acciones restantes.
- Modificación de atributos mediante objetos mágicos.

### Objetos y combate
- Armas de potencia, destreza y magia.
- Armaduras normales y mágicas.
- Munición y reliquias.
- Costes de energía y maná.
- Ataques cuerpo a cuerpo y a distancia.
- Cálculo de impactos, críticos, pifias y daño.
- Rotura de armas y pérdida de munición.
- Cálculo del valor de los objetos en oro.

### Inventario y contenedores
- Añadir, buscar y eliminar objetos.
- Transferencia de objetos al inventario.
- Detección de reliquias.
- Cálculo del valor total del inventario.

---

## Funcionalidades en desarrollo

| Componente | Estado actual |
|---|---|
| Enemigos | Clases y características creadas. Falta su comportamiento. |
| Tablero | Matriz de 8×8 y gestión básica de casillas implementadas. |
| Juego | Estructura inicial, gestión de ataques y eliminación de entidades implementadas. |

---

## Tareas pendientes

### 1. Enemigos
- Implementar movimiento.
- Implementar ataque a personajes.
- Buscar y perseguir al personaje más cercano.
- Gestionar las activaciones por turno.
- Completar la configuración de sus armas.

### 2. Inicialización de la partida
- Configurar uno o dos personajes.
- Generar las posiciones de entrada y salida.
- Generar los 8 obstáculos.
- Generar los 4 contenedores y sus objetos.
- Colocar la reliquia aleatoriamente.
- Generar los enemigos iniciales.
- Asignar las armas iniciales.

### 3. Desarrollo de la partida
- Gestionar rondas y turnos.
- Restablecer las acciones de los personajes.
- Gestionar la aparición de nuevos enemigos.
- Comprobar las condiciones de victoria y derrota.
- Finalizar la partida.

### 4. Puntuación y ranking
- Calcular y almacenar la puntuación individual.
- Calcular la puntuación total de la partida.
- Crear RegistroRanking y Ranking.
- Ordenar y almacenar las puntuaciones.
- Permitir consultar el ranking.

### 5. Gestión de partidas
- Importar partidas desde archivos de texto.
- Implementar la serialización.
- Guardar partidas.
- Cargar partidas guardadas.

### 6. Interfaz de usuario
- Crear el menú principal.
- Visualizar el tablero.
- Mostrar personajes, enemigos e inventarios.
- Mostrar acciones restantes y resultados de ataques.
- Permitir ejecutar todas las acciones del juego.




