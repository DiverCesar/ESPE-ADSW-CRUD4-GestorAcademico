# Informe de Arquitectura y Defensa Técnica — Sistema Gestor Académico de Estudiantes (CRUD 4)

**Institución:** Universidad de las Fuerzas Armadas ESPE  
**Asignatura:** Análisis y Diseño de Software (NRC: 36838) — Carrera de Ingeniería de Software  
**Autor / Estudiante:** César Luis Galarza Villalva  
**Patrones implementados (exclusivos):** `Mediator`, `Iterator` y `Flyweight`

---

## 1. Resumen Ejecutivo y Contexto Normativo ESPE

El **Sistema Gestor Académico de Estudiantes (CRUD 4)** es una aplicación de escritorio en **Java (Swing + Maven)** construida bajo arquitectura **MVC por capas**, diseñada para administrar calificaciones parciales y emitir reportes institucionales PDF conforme al **Reglamento Interno de Régimen Académico y de Estudiantes de la ESPE**.

### Reglas de dominio y normalización implementadas

| Atributo | Tipo | Regla de validación y normalización |
| :--- | :--- | :--- |
| `id` | `String` | Obligatorio y único. Formato Banner ESPE `^L\d{8}$` (ej. `L00412345`). Se normaliza a mayúsculas preservando ceros iniciales y se rechazan duplicados sin distinguir mayúsculas/minúsculas. |
| `apellidos` | `String` | Obligatorio. Solo letras (incluidas tildes y `ñ`/`Ñ`) y espacios simples, entre 2 y 60 caracteres tras `.trim()` y colapso de espacios múltiples. |
| `nombres` | `String` | Obligatorio. Mismas reglas de validación y normalización que `apellidos`. |
| `email` | `String` | Obligatorio y único. Dominio institucional estricto `@espe.edu.ec` (`^[a-zA-Z0-9._%+-]+@espe\.edu\.ec$`), normalizado a minúsculas. |
| `notaP1`, `notaP2`, `notaP3` | `double` | Obligatorias, ingresadas una por una en el rango `[0.00, 20.00]`. Se acepta coma o punto decimal (normalizando `,` a `.`). |
| `promedio` | `double` | **Solo lectura (calculado):** `(notaP1 + notaP2 + notaP3) / 3.0` mediante `BigDecimal` y `RoundingMode.HALF_UP` a 2 decimales. |
| `resultado` | `String` | **Solo lectura (calculado):** `"Aprobado"` si `promedio >= 14.00`; caso contrario `"No aprobado"`. |

### Resolución de ambigüedades previas
- **Eliminación del campo `edad`:** Se reemplazó por los datos académicos reales (`apellidos`, `nombres`, `email`, `notaP1`, `notaP2`, `notaP3`, `promedio`, `resultado`), eliminando inconsistencias de rangos etarios.
- **Campos de solo lectura:** La restricción *"el usuario no lo edita"* aplica exclusivamente a `promedio` y `resultado`, los cuales se calculan automáticamente en `Estudiante` y se previsualizan en vivo en campos no editables.

---

## 2. Decisiones Arquitectónicas

### 2.1. Restricción estricta de patrones e inyección de dependencias
Para cumplir con la asignación exclusiva de **Mediator + Iterator + Flyweight**, se descartaron explícitamente todos los patrones creacionales y de comportamiento ajenos (`Singleton`, `Builder`, `Factory Method`, `Observer`, `State`, `Command`, `Strategy`, etc.):
- No existe `RepositorioEstudianteSingleton` ni `EstudianteBuilder`.
- En `App.java`, el ensamblaje de `RepositorioEstudiante`, `ControlEstudiante`, `FabricaEstilosEstadoFlyweight`, `GeneradorReportePDF`, `MediadorCRUD` y las vistas Swing se realiza mediante **inyección directa por constructor**.

### 2.2. Cero datos precargados (cero semillas)
`RepositorioEstudiante` inicia vacío (`0` registros). Esto garantiza una demostración limpia desde cero al iniciar la aplicación y permite verificar el flujo completo de creación manual de los 4 estudiantes (2 aprobados y 2 no aprobados) durante la defensa.

### 2.3. Separación limpia por capas (MVC)
- `modelo` (`Estudiante`): Entidad de dominio responsable de almacenar el estado y recalcular automáticamente `promedio` y `resultado`.
- `datos` (`RepositorioEstudiante`, `ColeccionEstudiantes`, `IteradorEstudiantes`, `IteradorTodosEstudiantes`, `IteradorNoAprobados`): Almacenamiento en memoria y recorridos encapsulados.
- `logica` (`ControlEstudiante`, `MediadorAcademico`, `MediadorCRUD`): Reglas de validación normativa ESPE y coordinación desacoplada entre componentes.
- `presentacion` (`EstiloEstadoFlyweight`, `FabricaEstilosEstadoFlyweight`, `VentanaPrincipalGUI`, `PanelFormularioEstudiante`, `PanelTablaEstudiantes`, `PanelBarraAcciones`): Interfaz Swing minimalista con paleta institucional ESPE (`#005A32`, `#F8FAFC`, `#FFFFFF`).
- `reportes` (`GeneradorReportePDF`): Exportación PDF con OpenPDF (`2.0.3`) manteniendo consistencia visual exacta con la interfaz gráfica.

---

## 3. Detalle de los 3 Patrones Implementados

### 3.1. Patrón `Mediator`
- **Problema que resuelve:** Evita el acoplamiento muchos-a-muchos entre el formulario, la tabla con filtros, la barra de botones, las validaciones de negocio y el generador de PDF.
- **Participantes y ubicación:**
  - `ec.edu.espe.gestoracademico.logica.MediadorAcademico` (Interfaz Mediador)
  - `ec.edu.espe.gestoracademico.logica.MediadorCRUD` (Mediador Concreto)
  - `ec.edu.espe.gestoracademico.presentacion.PanelFormularioEstudiante` (Colega 1)
  - `ec.edu.espe.gestoracademico.presentacion.PanelTablaEstudiantes` (Colega 2)
  - `ec.edu.espe.gestoracademico.presentacion.PanelBarraAcciones` (Colega 3)
- **Funcionamiento:** Ningún panel conoce a los demás paneles ni invoca a `ControlEstudiante`. Cada panel notifica eventos semánticos al `MediadorAcademico` (`notificarGuardar()`, `notificarActualizar()`, `notificarEliminar()`, `notificarSeleccionTabla(id)`, `notificarCambioFiltro(filtro)`, `notificarLimpiar()`, `notificarExportarPdfNoAprobados()`), y `MediadorCRUD` centraliza la orquestación.

### 3.2. Patrón `Iterator`
- **Problema que resuelve:** Permite recorrer la colección de estudiantes desde la tabla Swing y desde el generador de reportes PDF sin exponer el `ArrayList` interno de `RepositorioEstudiante`, encapsulando además el filtrado de estudiantes reprobados.
- **Participantes y ubicación:**
  - `ec.edu.espe.gestoracademico.datos.ColeccionEstudiantes` (Agregado)
  - `ec.edu.espe.gestoracademico.datos.RepositorioEstudiante` (Agregado Concreto)
  - `ec.edu.espe.gestoracademico.datos.IteradorEstudiantes` (Iterador)
  - `ec.edu.espe.gestoracademico.datos.IteradorTodosEstudiantes` (Iterador Concreto completo)
  - `ec.edu.espe.gestoracademico.datos.IteradorNoAprobados` (Iterador Concreto filtrado)
- **Funcionamiento:** `PanelTablaEstudiantes` y `GeneradorReportePDF` consumen exclusivamente la interfaz `IteradorEstudiantes` (`tieneSiguiente()` y `siguiente()`).

### 3.3. Patrón `Flyweight`
- **Problema que resuelve:** Evita instanciar repetidamente objetos de estilo visual (colores de fondo, texto, borde y etiqueta formal) por cada fila en la `JTable` y por cada celda de estado en el reporte PDF.
- **Participantes y ubicación:**
  - `ec.edu.espe.gestoracademico.presentacion.EstiloEstadoFlyweight` (Flyweight inmutable con estado intrínseco)
  - `ec.edu.espe.gestoracademico.presentacion.FabricaEstilosEstadoFlyweight` (Fábrica / Pool caché)
- **Estado intrínseco vs. extrínseco:**
  - *Intrínseco (compartido):* `etiqueta` (`"Aprobado"` / `"No aprobado"`), `colorFondo` (`#DCFCE7` / `#FEE2E2`), `colorTexto` (`#166534` / `#991B1B`), `colorBorde` (`#86EFAC` / `#FCA5A5`), `descripcionCorta`.
  - *Extrínseco (por estudiante al renderizar):* `id`, `apellidos`, `nombres`, `promedio`.
- **Escalabilidad (`Iterator` + `Flyweight` para 100–1000+ registros):** Al listar o exportar cientos o miles de estudiantes, `IteradorNoAprobados` avanza secuencialmente sin copiar ni exponer estructuras internas, mientras `FabricaEstilosEstadoFlyweight` reutiliza **como máximo 2 instancias** en memoria (`cantidadEstilosEnCache() <= 2`), manteniendo un consumo constante de objetos visuales tanto en Swing como en OpenPDF.

---

## 4. Diagrama de Clases UML (Mermaid)

```mermaid
classDiagram
    class App {
        +main(String[] args) void
    }

    class Estudiante {
        -String id
        -String apellidos
        -String nombres
        -String email
        -double notaP1
        -double notaP2
        -double notaP3
        -double promedio
        -String resultado
        +calcularPromedio(double, double, double) double
        +determinarResultado(double) String
    }

    class ColeccionEstudiantes {
        <<interface>>
        +crearIteradorTodos() IteradorEstudiantes
        +crearIteradorNoAprobados() IteradorEstudiantes
    }

    class IteradorEstudiantes {
        <<interface>>
        +tieneSiguiente() boolean
        +siguiente() Estudiante
    }

    class RepositorioEstudiante {
        -List~Estudiante~ estudiantes
        +agregar(Estudiante) void
        +actualizar(Estudiante) boolean
        +eliminarPorId(String) boolean
        +buscarPorId(String) Optional~Estudiante~
        +crearIteradorTodos() IteradorEstudiantes
        +crearIteradorNoAprobados() IteradorEstudiantes
    }

    class IteradorTodosEstudiantes {
        -List~Estudiante~ estudiantes
        -int posicion
        +tieneSiguiente() boolean
        +siguiente() Estudiante
    }

    class IteradorNoAprobados {
        -List~Estudiante~ estudiantes
        -int posicion
        +tieneSiguiente() boolean
        +siguiente() Estudiante
    }

    class ControlEstudiante {
        -RepositorioEstudiante repositorio
        +registrar(...) Estudiante
        +actualizar(...) Estudiante
        +eliminar(String) void
        +obtenerIteradorTodos() IteradorEstudiantes
        +obtenerIteradorNoAprobados() IteradorEstudiantes
    }

    class MediadorAcademico {
        <<interface>>
        +notificarGuardar() void
        +notificarActualizar() void
        +notificarEliminar() void
        +notificarSeleccionTabla(String) void
        +notificarCambioFiltro(String) void
        +notificarLimpiar() void
        +notificarExportarPdfNoAprobados() void
    }

    class MediadorCRUD {
        -ControlEstudiante controlEstudiante
        -GeneradorReportePDF generadorReportePDF
        -PanelFormularioEstudiante panelFormulario
        -PanelTablaEstudiantes panelTabla
        -PanelBarraAcciones panelBarraAcciones
        -VentanaPrincipalGUI ventanaPrincipal
    }

    class EstiloEstadoFlyweight {
        -String etiqueta
        -Color colorFondo
        -Color colorTexto
        -Color colorBorde
        -String descripcionCorta
        +formatearEstadoEstudiante(String, String, String, double) String
    }

    class FabricaEstilosEstadoFlyweight {
        -Map~String, EstiloEstadoFlyweight~ poolEstilos
        +obtenerEstilo(String) EstiloEstadoFlyweight
        +cantidadEstilosEnCache() int
    }

    class PanelFormularioEstudiante
    class PanelTablaEstudiantes
    class PanelBarraAcciones
    class VentanaPrincipalGUI

    class GeneradorReportePDF {
        -FabricaEstilosEstadoFlyweight fabricaEstilos
        +generarReporteNoAprobados(File, ColeccionEstudiantes, int) int
    }

    App --> MediadorCRUD
    App --> ControlEstudiante
    App --> FabricaEstilosEstadoFlyweight
    App --> GeneradorReportePDF

    ColeccionEstudiantes <|.. RepositorioEstudiante
    IteradorEstudiantes <|.. IteradorTodosEstudiantes
    IteradorEstudiantes <|.. IteradorNoAprobados
    RepositorioEstudiante --> Estudiante
    RepositorioEstudiante ..> IteradorTodosEstudiantes
    RepositorioEstudiante ..> IteradorNoAprobados

    ControlEstudiante --> RepositorioEstudiante
    MediadorAcademico <|.. MediadorCRUD
    MediadorCRUD --> ControlEstudiante
    MediadorCRUD --> GeneradorReportePDF
    MediadorCRUD --> PanelFormularioEstudiante
    MediadorCRUD --> PanelTablaEstudiantes
    MediadorCRUD --> PanelBarraAcciones
    MediadorCRUD --> VentanaPrincipalGUI

    PanelFormularioEstudiante --> MediadorAcademico
    PanelFormularioEstudiante --> FabricaEstilosEstadoFlyweight
    PanelTablaEstudiantes --> MediadorAcademico
    PanelTablaEstudiantes --> FabricaEstilosEstadoFlyweight
    PanelTablaEstudiantes ..> IteradorEstudiantes
    PanelBarraAcciones --> MediadorAcademico

    FabricaEstilosEstadoFlyweight o-- EstiloEstadoFlyweight
    GeneradorReportePDF ..> ColeccionEstudiantes
    GeneradorReportePDF ..> IteradorEstudiantes
    GeneradorReportePDF --> FabricaEstilosEstadoFlyweight
```

---

## 5. Guía Rápida de Ejecución y Demostración

### 5.1. Ejecución desde terminal
```bash
cd /home/devcesar/Documents/ESPE-ADSW-CRUD4-GestorAcademico
mvn clean test
mvn exec:java
```
O mediante el paquete JAR autocontenido:
```bash
mvn package
java -jar target/gestor-academico-1.0.0.jar
```

### 5.2. Ejecución desde Visual Studio Code
1. Abrir la carpeta `/home/devcesar/Documents/ESPE-ADSW-CRUD4-GestorAcademico` en VS Code.
2. Esperar a que *Extension Pack for Java* importe el proyecto Maven.
3. Abrir `src/main/java/ec/edu/espe/gestoracademico/App.java` y hacer clic en **Run** sobre `main`.

### 5.3. Guion de demostración manual (4 estudiantes)
Al iniciar, la tabla aparece vacía (`0 registros`). Ingresar manualmente los 4 estudiantes uno por uno:

1. **Estudiante 1 (Aprobado):** `L00412345` | `Galarza Villalva` | `César Luis` | `clgalarza@espe.edu.ec` | P1: `17.50` | P2: `16.00` | P3: `18.00` -> Promedio `17.17` (**Aprobado**)
2. **Estudiante 2 (Aprobado):** `L00412346` | `Mendoza Paredes` | `Ana Lucía` | `almendoza@espe.edu.ec` | P1: `14.00` | P2: `14.00` | P3: `14.00` -> Promedio `14.00` (**Aprobado**)
3. **Estudiante 3 (No aprobado):** `L00412347` | `Torres Castillo` | `Diego Andrés` | `datorres@espe.edu.ec` | P1: `11.50` | P2: `12.00` | P3: `13.00` -> Promedio `12.17` (**No aprobado**)
4. **Estudiante 4 (No aprobado):** `L00412348` | `Quispe Morales` | `Sofía Belén` | `sbquispe@espe.edu.ec` | P1: `10.00` | P2: `13.50` | P3: `12.50` -> Promedio `12.00` (**No aprobado**)

Luego:
1. Probar los filtros `Todos` (4), `Aprobados` (2) y `No aprobados` (2).
2. Seleccionar un registro de la tabla, modificar una nota y pulsar **Actualizar** para comprobar el recálculo automático.
3. Pulsar **Exportar PDF (No aprobados)**, guardar como `Reporte_No_Aprobados_ESPE.pdf` y verificar que el PDF muestre únicamente a los estudiantes con estado `"No aprobado"`, encabezado institucional verde `#005A32` y pie de resumen reglamentario (`14.00 / 20.00`).
