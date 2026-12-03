# Sistema de Gestión de Información de Producción Apícola

UEB Apícola Pinar del Río · Empresa Apicuba — Ingeniería de Software III

Aplicación de escritorio en **Java Swing** (sin JavaFX). Los mensajes de alerta se muestran con **JOptionPane** («Mensaje de alerta!!»). Implementa exactamente los 9 casos de uso del sistema (CUS-01 a CUS-09) y las 18 pantallas (S01 a S18) del documento *Casos de uso de sistema Apicuba*, con los mensajes literales, los métodos de validación MV-1 a MV-13 y el modelo de datos de la sección 8.

## Requisitos y ejecución

* JDK 8 o superior (probado con Java 8 como destino y Java 21 para ejecutar).
* La base de datos es **Apache Derby embebida** (`lib/derby.jar`): no hay que instalar ningún servidor.

| Acción | Windows | Linux |
| --- | --- | --- |
| Ejecutar | `ejecutar.bat` (o doble clic en `Apicuba.jar`) | `./ejecutar.sh` |
| Recompilar | `compilar.bat` | `./compilar.sh` |

La primera vez que se ejecuta se crea la carpeta `datos/` junto a `Apicuba.jar` con la base de datos, los catálogos (sección 2.2) y los datos de prueba (sección 1 de *Pruebas Apicuba*). Para volver al estado inicial basta con borrar la carpeta `datos/`.

**NetBeans / IntelliJ:** crear un proyecto Java con fuentes existentes apuntando a `src/`, añadir `lib/derby.jar` como biblioteca y ejecutar `apicuba.Main`.

## Cuentas de prueba

| Usuario | Contraseña | Rol / estado |
| --- | --- | --- |
| informatica.jperez | Apicuba2026 | Personal de Informática |
| ueb.lgomez | Ueb2026pr | Responsable de la UEB |
| ciapi.mtorres | Ciapi2026v | Especialista CIAPI/UPR |
| apicuba.adiaz | Meta2030ap | Especialista Apicuba |
| ueb.rruiz | Ruiz2026ab | Responsable de la UEB (Inactivo) |
| ciapi.prueba | Prueba2026x | Especialista CIAPI/UPR (2 intentos fallidos) |

## Correspondencia entre casos de uso, pantallas y código

| Caso de uso | Pantallas (`apicuba.vista`) | Lógica (`apicuba.negocio`) |
| --- | --- | --- |
| CUS-06 Autenticarse | S01Autenticacion | ServicioAutenticacion |
| CUS-07 Gestionar Cuentas de Usuario | S02MenuInformatica, S03GestionCuentas, S04Cuenta | ServicioCuentas |
| CUS-08 Gestionar Productores | S05GestionProductores, S06Productor | ServicioProductores |
| CUS-01 Registrar Datos de Producción | S07RegistrosProduccion, S08RegistrarProduccion, S09AcuseRecibo | ServicioRegistro |
| CUS-02 Consolidar Información (include CUS-01) | S10MenuResponsable, S11ConsolidarProduccion | ServicioConsolidacion |
| CUS-03 Validar Información | S12MenuEspecialistaCiapi, S13ValidarProduccion | ServicioValidacion |
| CUS-05 Solicitar Corrección (extend CUS-03) | S14SolicitarCorreccion | ServicioValidacion.solicitarCorreccion |
| CUS-04 Generar Reportes Comparativos | S15MenuEspecialistaApicuba, S16ReporteComparativo | ServicioReportes |
| CUS-09 Gestionar Proyecciones 2030 | S17GestionProyecciones, S18Proyeccion | ServicioProyecciones |

Cada pantalla declara sus elementos con la letra de la especificación (A, B, C…) y cada servicio marca en comentarios la línea del curso normal o el curso alterno que ejecuta.

Otras piezas:

* `negocio/Validaciones` — métodos MV-1 a MV-9 y perfiles de texto libre TL-1 a TL-5.
* `util/Texto` — normalización y conjunto de caracteres CP-1 (sección 2.6).
* `util/BCrypt` — hash con sal de las contraseñas (MV-9).
* Código de verificación de la firma: SHA-256 según MV-11.
* `util/PdfSimple` — exportación del reporte a PDF A4 horizontal (sin bibliotecas externas).
* `datos/` — un DAO por tabla, `EsquemaBD` (sección 8.2) y `DatosIniciales`.
* `bd/esquema.sql` — el mismo esquema en un script SQL, para el informe.

## Notas para ejecutar el plan de pruebas

Las 69 pruebas del documento se ejecutaron contra la lógica del sistema y **todas dan el resultado esperado**. Las pruebas 6 (aspecto de S01) y 38 (fallo de impresión) son de interfaz y se comprueban a mano. Algunas condiciones de ejecución dependen del orden:

1. **Pruebas 12 a 15** usan el carné 85061512345, que la **prueba 8** registra. Si se ejecuta la 8 antes, el sistema responde «Ya existe una cuenta registrada con ese carné de identidad.» (el carné se valida en la línea 9, antes que el usuario y la contraseña). Ejecute las pruebas 9 a 15 antes de la 8.
2. **Prueba 44** (Cancelar al enviar) necesita el período 10/2026 sin consolidar: ejecútela antes de la 39.
3. Para que REG-2026-0418 esté «En Corrección» (pruebas 37 y 39), el período 10/2026 ya tuvo una consolidación devuelta. Por eso, al volver a consolidarlo, el sistema genera **CON-2026-10-B**, como indica el curso alterno 4 de CUS-02. En las pruebas 46 a 49 y 52 la consolidación pendiente se llama CON-2026-10-B.
4. **Pruebas 47 a 49 y 52** necesitan CON-2026-10-B pendiente: ejecútelas antes de la 46. La **prueba 45** requiere que antes se haya ejecutado la 53, y la **51** que no quede ninguna consolidación pendiente (después de la 46 y la 53).
