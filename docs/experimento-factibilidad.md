# Experimento de factibilidad (Hito 1)

## Objetivo

Averiguar, con fotos tomadas por el propio celular, si la fotogrametría multivista puede dar una malla de rostro con la exactitud que pida el equipo clínico, y qué hace falta para que quede en milímetros reales sin marcadores ni sensor de profundidad. El resultado decide el enfoque de reconstrucción del Hito 2.

## Materiales

- Un maniquí de cabeza (preferible a una persona: no se mueve y no hay datos personales).
- Celular de pruebas (Galaxy S20 FE) con el Hito 0 instalado.
- Calibrador digital (pie de rey) para las medidas de referencia.
- 8 a 10 etiquetas pequeñas o puntos marcados sobre el maniquí (frente, nariz, comisuras, mentón, ángulos mandibulares).
- Un PC con COLMAP. La reconstrucción densa de COLMAP necesita una GPU NVIDIA (CUDA); si tu PC no la tiene, avísame y vemos alternativas.
- MeshLab o CloudCompare para medir sobre la malla.

## Procedimiento

1. **Referencia.** Mide con el calibrador todas las distancias entre las etiquetas (por ejemplo, 15 distancias repartidas por la cara) y anótalas en una tabla.
2. **Captura.** Con la app, haz un barrido de unos 30 a 45 s alrededor del maniquí, con luz uniforme y sin reflejos fuertes. Repite 3 veces. Prueba también con luz más baja una vez.
3. **Copia las fotos al PC** (ver README, *Sacar las fotos del celular*) a una carpeta `experimentos/` fuera de Git.
4. **Reconstruye** en COLMAP (reconstrucción automática o paso a paso) y genera la malla.
5. **Escala.** Una malla de fotogrametría sale sin escala real. Aplica un único factor de escala usando una sola distancia de referencia.
6. **Mide** en la malla las demás distancias y compáralas con las del calibrador.

## Qué registrar

| Dato | Para qué |
| --- | --- |
| Error medio, error máximo y desviación de las distancias (mm) | Comparar con la tolerancia que se acuerde |
| Variación entre las 3 repeticiones | Ver si el método es repetible |
| Efecto de la luz baja | Ver cuánto sufre en el consultorio |
| Número de fotos usadas y tiempo de reconstrucción en el PC | Estimar si cabe en 1 minuto en el celular |
| Zonas con huecos o deformaciones (mandíbula, barba) | Anticipar la limpieza de malla |

## Cómo se decide

- **Si el error es aceptable y la reconstrucción es lenta:** la fotogrametría sirve en calidad; el reto es hacerla en menos de 1 minuto en el celular (aceleración, menos fotos o modelo de IA).
- **Si el error es aceptable solo después de escalar con una distancia conocida:** falta una fuente de escala en la app. Se evalúan ARCore (poses y profundidad) o una referencia dentro del encuadre.
- **Si el error no es aceptable:** se evalúa un enfoque híbrido con IA o se replantea el requisito de precisión con el equipo clínico.

La tolerancia de precisión la define el Dr. Mayorga; hasta entonces estos resultados sirven solo como línea base.
