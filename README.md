# java-mvc-campeonato

[![CI](https://github.com/Whiteherobot/java-mvc-campeonato/actions/workflows/ci.yml/badge.svg)](https://github.com/Whiteherobot/java-mvc-campeonato/actions/workflows/ci.yml)

Gestión de un campeonato de fútbol en Java Swing con MVC y `JTable`. Surgió de
la Prueba 03.01 de Programación Orientada a Objetos (junio de 2022), cuyo tema
era un sistema de registro de partidos.

![Tabla de posiciones](docs/posiciones.png)

- **Equipos**: nombre (sin repetir), entrenador y ciudad.
- **Calendario**: cada partido tiene local, visitante, fecha, hora y estadio. Un
  equipo no puede jugar contra sí mismo ni tener dos partidos el mismo día.
- **Resultados**: solo se registran en partidos cuya hora ya pasó, y se pueden
  corregir.
- **Posiciones**: la tabla se calcula a partir de los resultados (PJ, PG, PE,
  PP, GF, GC, DG y puntos). La victoria vale 3 puntos y el empate 1. El orden se
  define por puntos, luego diferencia de gol y luego goles a favor.

![Calendario y resultados](docs/partidos.png)

## Cómo correrlo

Necesitas JDK 17 o superior. El proyecto trae el wrapper de Maven.

```bash
./mvnw verify                            # compila y corre las pruebas
java -jar target/mvc-campeonato-1.0.0.jar
```

Arranca con un campeonato de ejemplo a mitad de temporada: tres fechas jugadas y
una por jugar. Los equipos y los entrenadores son ficticios.

## Estructura

```
src/main/java/campeonato/
├── modelo/       Equipo, Partido, Resultado y Posicion (con el criterio de orden)
├── servicio/     Repositorio genérico y Campeonato (calendario, resultados y tabla)
├── controlador/  EquipoControl y PartidoControl
└── vista/        Posiciones, Partidos y Equipos (este último sobre un PanelCrud común)
```

Las fechas salen de un `Clock`, así que las pruebas pueden mover el tiempo para
verificar qué partidos ya se jugaron. Corren en GitHub Actions con Java 17 y 21.

## Qué cambió desde la entrega

En 2022, `Partido` tenía código, dirección, sede y entrenador, pero no tenía
equipos ni resultado (y el entrenador es un dato del equipo, no del partido).
El formulario además arrastraba opciones del ejercicio de facturas, como
"Consumidor final" o "Desea imprimir". En 2026 se rehízo como un campeonato,
manteniendo el registro de partidos con MVC y `JTable` de la prueba original.

## Autor

Michael Lata ([@Whiteherobot](https://github.com/Whiteherobot)). Licencia MIT.

## Licencia

MIT. Ver [LICENSE](LICENSE).
