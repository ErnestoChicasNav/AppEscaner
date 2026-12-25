# AppEscaner

App Android que escanea el rostro con la cámara del celular y exporta una malla 3D (STL o PLY) para registro y diseño de aparatos faciales en ortodoncia, cirugía oral y prostodoncia. Proyecto de investigación de la Facultad de Odontología de la Universidad Evangélica de El Salvador.

**Estado:** Hito 0, esqueleto del proyecto con la pantalla de captura. Todavía no reconstruye ni exporta mallas.

## Requisitos acordados con el equipo clínico

| Tema | Requisito |
| --- | --- |
| Función | Solo capturar y exportar; no mide ni analiza dentro de la app |
| Salida | STL o PLY (PLY lleva color, STL no); peso reducido para enviarlo por correo, Teams o Drive |
| Zona | Solo rostro: frente, mejillas, mentón y borde inferior de la mandíbula |
| Captura | Menos de 1 minuto, hasta 5 reintentos, vista previa 3D para aceptar o repetir |
| Condiciones | Rostro en reposo (sonrisa si es posible); sin lentes; sin marcadores ni reglas |
| Equipo mínimo | Celular reciente, por ejemplo Samsung Galaxy A56 |
| Conectividad | Debe funcionar sin internet; el escaneo se guarda hasta exportarlo |
| Precisión | Sin cifra definida todavía; pendiente de acordar con el Dr. Mayorga |

## Arquitectura prevista

Todo corre en el celular. Paquetes bajo `com.uees.facescan`:

| Paquete | Qué hace | Estado |
| --- | --- | --- |
| `capture` | Cámara, guías de encuadre/luz/nitidez y barrido de fotos | Hito 0 |
| `reconstruction` | Genera la malla del rostro (módulo nativo en C++ y modelo de IA) | Pendiente del experimento |
| `mesh` | Recorte del rostro, relleno de huecos, escala en milímetros | Pendiente |
| `preview` | Vista previa 3D con aceptar o repetir | Pendiente |
| `export` | Escritores STL y PLY y menú Compartir de Android | Pendiente |

## Hitos

- [x] **Hito 0.** Esqueleto, permiso de cámara, vista previa, guía de encuadre, aviso de luz y nitidez, barrido que guarda fotos con `metadata.json`.
- [ ] **Hito 1.** Experimento de factibilidad en PC con esas fotos (ver `docs/experimento-factibilidad.md`). Decide el enfoque de reconstrucción.
- [ ] **Hito 2.** Reconstrucción en el celular según el resultado del hito 1.
- [ ] **Hito 3.** Limpieza de malla y exportación STL/PLY.
- [ ] **Hito 4.** Vista previa 3D, aceptar o repetir, compartir y almacenamiento sin internet.
- [ ] **Hito 5.** Optimización y pruebas en el Galaxy A56.

## Cómo ejecutarla

1. En Android Studio: *File > Open* y elige la carpeta del repositorio. Espera a que termine el *Gradle Sync*.
2. Conecta el celular por USB con la depuración USB activada y selecciónalo en la barra superior.
3. Pulsa *Run*. La primera vez, concede el permiso de cámara.
4. Apunta a un rostro (o un maniquí) y pulsa *Iniciar barrido*. Mueve el celular despacio alrededor, de un lado al otro. Termina solo a las 60 fotos o a los 45 segundos, o pulsa *Detener*.

Las versiones de las librerías están fijadas en `gradle/libs.versions.toml` (AGP 8.7.3, Kotlin 2.0.21, CameraX 1.4.0). Android Studio puede ofrecer actualizarlas; acepta solo después de que el proyecto compile bien una vez.

## Sacar las fotos del celular

Cada barrido crea una carpeta con las fotos y un `metadata.json` en:

```
/sdcard/Android/data/com.uees.facescan/files/scans/<fecha_hora>/
```

- **Android Studio:** *View > Tool Windows > Device Explorer*, navega a esa ruta, clic derecho en la carpeta y *Save As...*.
- **Terminal:** `adb pull /sdcard/Android/data/com.uees.facescan/files/scans .`

Cada foto puede pesar varios MB; un barrido completo ronda los cientos de MB.

## Privacidad

Los escaneos contienen rostros de personas. La carpeta `scans/` y `experimentos/` están en `.gitignore` y no deben subirse al repositorio. Usa solo voluntarios con consentimiento informado o maniquíes, y no compartas las fotos por canales sin protección.
