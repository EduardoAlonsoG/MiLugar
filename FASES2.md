# FASES2.md · MiLugar · Cierre funcional

> Proyecto final de **Desarrollo de Aplicaciones Móviles Nativas** · 7CV1
> Eduardo García Alonso y Edgar Iván Pérez Hernández
> Plan creado el 7 de diciembre de 2026

---

## 0. Cómo usar este archivo

`FASES.md` cubre las Fases 1 a 5, que ya están escritas. Este archivo es la **continuación**: lleva
la app de «funciona con datos de prueba» a «funciona de verdad», con todo lo que quedó pendiente.

- **`CLAUDE.md`** sigue mandando en identidad, recursos y convenciones.
- **`FASES.md`** sigue mandando en el alcance (tabla 2.1) y en las decisiones técnicas `D0.1` a
  `D5.10`, que también aplican aquí.
- **Este archivo** manda en el alcance de los lotes C y en sus decisiones propias (`DC.1` en
  adelante).

Los lotes se llaman **C.0 a C.16** («cierre funcional») para no chocar con la Fase 6 de `FASES.md`,
que sigue reservada para GPS y mapas. Igual que en `FASES.md`: cada lote es un prompt para una
sesión propia, se compila y se prueba antes de pasar al siguiente, y nunca se empieza un lote sin
pedirlo.

**La regla de oro no cambia:** sólo se usa lo visto en clase. Todo lo de este plan usa Firebase
(Lección 10) y las herramientas de las fases anteriores. Lo que podría no haberse visto está
marcado como decisión en la sección 3.

---

## 1. Alcance

### 1.1 Lo que entra

| Pendiente | Hoy | Lote |
|---|---|---|
| Errores encontrados al probar las Fases 2 a 5 | Por reportar | C.0 |
| Modelo de datos y reglas para lo nuevo | No existe | C.1 |
| Editar perfil y saludo con nombre | «Próximamente» y saludo fijo | C.2 |
| Cambiar contraseña | «Próximamente» | C.3 |
| Vehículos de la cuenta | Una tarjeta fija en el XML | C.4 |
| Agregar vehículo | «Próximamente» | C.5 |
| Spinner con vehículos reales | Tres placas fijas | C.6 |
| Cajones en Firestore | `CajonesDemo` (deuda #3) | C.7 |
| Disponibilidad por fecha y horario | Libre/Ocupado fijo | C.8 |
| Apartar sin traslapes | Nada lo impide (deuda #4) | C.9 |
| Estado y cancelación de reservas | Siempre «Activa» (deuda #5) | C.10 |
| Pantalla de Notificaciones | «Próximamente» | C.11 |
| Contáctanos | «Próximamente» | C.12 |
| Calificación guardada | No se guarda | C.13 |
| Mapa con ocupación real (opcional) | Puntos fijos | C.14 |
| «Recordar mis datos» | Casilla sin efecto | C.15 |
| Quitar datos de prueba y cerrar | — | C.16 |

### 1.2 Lo que queda fuera: todo lo que depende de mandar un correo

Por decisión del equipo, esto se deja para después y **no se contempla en ningún lote**:

- **Recuperar contraseña real** (`sendPasswordResetEmail`). `RecuperarPasswordActivity` sigue
  simulando el envío.
- **Verificar el correo institucional** al crear la cuenta (`sendEmailVerification`).
- **Cambiar el correo de la cuenta**: Firebase exige confirmarlo por correo.
- **Contacto por correo** desde Contáctanos: se hace por teléfono o por un formulario que se guarda
  en Firebase.

**Cambiar contraseña sí entra** (C.3): Firebase la cambia pidiendo la contraseña actual, sin correo.

### 1.3 Lo que no se contempla por otras razones

- **Recordatorio antes de que empiece la reserva:** necesitaría `AlarmManager`, que no se vio, y
  `WorkManager` está prohibido (tabla 2.1 de `FASES.md`).
- **Leer la placa de la foto (OCR):** la cámara de `PlacaActivity` sólo muestra la vista previa; la
  placa se escribe a mano.
- **GPS y Google Maps:** son la Fase 6 de `FASES.md`, cuando haya lección.

---

## 2. Estado de los lotes

| Bloque | Lotes | Estado |
|---|---|---|
| 0 · Estabilizar | C.0, C.1 | C.0 espera la lista de errores; C.1 escrito (ver 2.1) |
| 3 · Cajones y reservas reales | C.7 a C.10 | Escrito; falta probarlo en el teléfono |
| 2 · Vehículos | C.4 a C.6 | Escrito; falta probarlo en el teléfono |
| 1 · Perfil | C.2, C.3 | Escrito; falta probarlo en el teléfono |
| 4 · Pantallas que faltan | C.11 a C.14 | Escrito; falta probarlo en el teléfono |
| 5 · Cierre | C.15, C.16 | Escrito; falta probarlo en el teléfono |
| 6 · Mapa interactivo | C.17 | Escrito; `lote` asignado en Firestore; falta probarlo en el teléfono |

**Orden recomendado:** C.0 → C.1 → Bloque 3 → Bloque 2 → Bloque 1 → Bloque 4 → Bloque 5. El
Bloque 3 va antes porque sin él las reservas se traslapan y nunca cambian de estado; el Spinner del
C.6 se apoya en el flujo de apartar ya corregido.

### 2.1 Bitácora

- **7 dic 2026 · C.0:** sin lista de errores todavía; se hará cuando el equipo termine las pruebas
  de la página «Pruebas de MiLugar».
- **7 dic 2026 · C.0, error 1:** al abrir la selección con el FAB, «Sincronizando lugares…» giraba
  sin terminar. Causa: era la demostración del Lote 3.1, un `ProgressBar` indeterminado que no
  estaba ligado a ninguna carga y sólo se ocultaba con CANCELAR. Se quitó la fila
  (`llSincronizacion`), su botón y las cadenas `accion_cancelar` y `msg_sincronizando`. La carga
  real ya la indica `pbCargando` en `NivelFragment`, que sigue evidenciando el circular y el `GONE`
  de D3.2.
- **7 dic 2026 · C.0, error 2:** «Buscar cajones» mostraba «0 cajones» y «Todavía no hay cajones
  cargados». Causa: la colección `cajones` no existe en Firestore; la carga del C.7 nunca llegó y su
  código ya se había borrado. Se vuelve a poner la carga, **temporal**: `data/CargaCajones.kt`, el
  elemento «Cargar cajones» del menú de la selección (sólo en debug) y sus cadenas. Ahora el aviso
  dice si Firestore rechazó la escritura por las reglas. Pasos: abrir la regla de escritura de
  `cajones`, tocar «Cargar cajones», revisar en la consola los 100 documentos, regresar la regla a
  `if false` y borrar la carga temporal. **Hecho:** la consola muestra los 100 cajones y la carga
  temporal se borró. La primera vez Firestore la rechazó por las reglas; se pegaron completas las
  de `firebase/firestore.rules` con la escritura de `cajones` abierta un momento.
- **7 dic 2026 · C.1:** escrito. Modelos, repositorios y reglas en `firebase/`. Compila y pasa lint.
  Las reglas nuevas ya están publicadas en la consola.
- **7 dic 2026 · C.7:** hecho. `CajonRepository` lee los cajones de Firestore y `NivelFragment` ya
  no usa `CajonesDemo`; «Buscar cajones» vuelve a leerlos al terminar. La carga única (DC.2) escribió
  los 100 cajones, `A-01` a `B-50`, desde un elemento temporal del menú, sólo en debug. Después se
  borraron `CajonesDemo`, el elemento temporal, la función de carga y sus cadenas (incluidas
  `zonas_demo`, `serie_nivel_1`, `serie_nivel_2` y `formato_clave_cajon`). La regla de escritura de
  `cajones` vuelve a `if false`. Mientras no llegue el C.8, todos los cajones salen «Libre»: la
  ocupación ya no viene de `CajonesDemo` (A-03 deja de salir ocupado).
- **7 dic 2026 · C.8:** escrito. Sin fecha ni hora, las pestañas de nivel piden elegirlas. Con
  ellas, `NivelFragment` lee los cajones y luego las ocupaciones del día (`OcupacionRepository`), y
  marca «Ocupado» cada cajón con un bloque que se cruza con el horario. Al volver de
  `FechaHoraActivity` se limpia el cajón elegido y se recalcula; un número de consulta descarta
  respuestas viejas. **Todavía no se puede verificar desde la app:** nadie escribe en `ocupaciones`
  hasta el C.9, así que todo sale «Libre». Para probarlo antes, creen a mano en la consola un
  documento `ocupaciones/A-02_20261208` con `cajon` «A-02», `fecha` «08/12/2026» y `bloques`, un
  arreglo con un mapa `{folio, inicio: 600, fin: 720}` (de 10:00 a 12:00).
- **7 dic 2026 · C.9:** escrito. `ReservaRepository.apartar()` usa `runTransaction` (DC.1): lee la
  ocupación del cajón y el día, y sólo si ningún bloque se cruza escribe el bloque y la reserva en un
  paso. Si alguien ganó el cajón: «Ese lugar se acaba de ocupar. Elige otro.», se limpia la
  selección y se recalcula la lista. Con la reserva guardada se registra un aviso
  `reserva_confirmada`. Sale `guardar()`, que ya nadie usaba, y `ReservaRepository` toma el getter
  de `db` (quita el aviso StaticFieldLeak). Desde aquí ya se puede verificar el C.8 sin crear
  documentos a mano. **Limitación:** el folio sigue siendo aleatorio (1 a 9999 por año); si choca
  con el de otra cuenta, las reglas rechazan la escritura y sale «No se pudo guardar la reserva».
- **7 dic 2026 · C.10:** escrito. `Reserva.estadoAl()` calcula Activa, En curso o Concluida con la
  hora del teléfono (DC.8); Cancelada sale del documento. Chips desde recursos: Activa
  `bg_chip_libre`, En curso `bg_chip_en_curso` (`seleccionado`, nuevo), Concluida
  `bg_chip_concluida` (`text_muted`, nuevo) y Cancelada `bg_chip_ocupado`. Tocar una reserva Activa
  abre «¿Cancelar esta reserva?» (`D2.7`); al aceptar, `ReservaRepository.cancelar()` cambia el
  estado y quita su bloque en una transacción, se registra el aviso `reserva_cancelada`
  (`AvisoRepository.registrarDeReserva()`, que ahora usa también el C.9) y se recalculan las
  pestañas de nivel. Deudas #4 y #5 de `FASES.md` resueltas. **Ojo:** las reservas guardadas antes
  del C.9 no tienen bloque en `ocupaciones`; se cancelan igual, sólo no hay bloque que quitar.
- **7 dic 2026 · C.4:** escrito. `VehiculosActivity` muestra un `RecyclerView` (`VehiculoAdapter`,
  `card_vehiculo.xml`) con los vehículos de `usuarios/{uid}/vehiculos`, con `ProgressBar` y mensaje
  si no hay ninguno; se recarga en `onResume()`. La tarjeta conserva por dentro el `RelativeLayout`
  de la Fase 1. Eliminar mantiene el diálogo del Lote 2.4, ahora con la placa, y DESHACER vuelve a
  guardar el vehículo tal como estaba. Tocar una tarjeta lo marca como principal (chip «Principal»,
  que reutiliza `bg_chip_en_curso`). Salen las cadenas fijas `vehiculo_modelo`, `vehiculo_placas` y
  `vehiculo_color`. **Para probarlo antes del C.5**, que es el que agrega vehículos, creen uno a mano
  en la Realtime Database: `usuarios/{uid}/vehiculos/ABC-123` con `placa` «ABC-123», `modelo`,
  `color` y `principal` true (el `uid` sale en Authentication → Usuarios).
- **7 dic 2026 · C.5:** escrito. `AgregarVehiculoActivity` (`ConstraintLayout`, sin barra inferior,
  con flecha de regreso) pide placa, modelo, color y la casilla «Es mi vehículo principal». La placa
  no puede ir vacía ni repetirse en la cuenta; modelo y color también se piden. «Usar cámara» abre
  `PlacaActivity` con `startActivityForResult`, que regresa la placa en `Extras.PLACA`; abierta
  desde «Registrar placa» de Mis vehículos sigue igual que en la Fase 3. El primer vehículo de la
  cuenta queda como principal aunque no se marque la casilla; si se marca y ya había otros, se
  desmarcan. Sale `VehiculoRepository.existe()`: la placa se revisa contra la lista, que también se
  necesita para el principal. **Pendiente para el C.16:** «Registrar placa» de Mis vehículos quedó
  redundante con «Usar cámara».
- **7 dic 2026 · C.6:** escrito. El `Spinner` de la selección se llena en `onResume()` con las
  placas de la cuenta, la principal primero, y conserva la que ya estaba elegida. Sin vehículos, en
  su lugar sale «Todavía no registras ningún vehículo» con el botón «Agregar vehículo», y «Apartar»
  pide registrar uno. La confirmación recibe la placa elegida, ya sin el respaldo `valor_placa`.
  Sale el `string-array` `vehiculos_demo`.
- **7 dic 2026 · C.2:** escrito. `EditarPerfilActivity` prellena nombre, boleta y carrera con
  `leerPerfil()`; el correo sólo se muestra, con una nota (sección 1.2). Guarda con
  `AuthRepository.actualizarDatos()`, que usa `updateChildren()` y no `setValue()`, porque en
  `usuarios/{uid}` también viven los vehículos (DC.5) y `setValue()` los borraría. El perfil la abre
  con `startActivityForResult` y, con `RESULT_OK`, muestra «Cambios guardados» (pendiente del Lote
  2.1) y recarga el nombre. El menú principal saluda «Hola, <primer nombre>» y lo vuelve a leer en
  `onResume()`.
- **7 dic 2026 · C.3:** escrito. `CambiarPasswordActivity` pide la actual, la nueva y su
  confirmación; valida vacías, mínimo 6, que coincidan y que la nueva no sea igual a la actual.
  `AuthRepository.cambiarPassword()` reautentica con `EmailAuthProvider.getCredential()` y llama
  `updatePassword()`. **No manda ningún correo.** Mensajes propios para contraseña actual
  incorrecta (llega como `FirebaseAuthInvalidCredentialsException`), contraseña débil, demasiados
  intentos y sin conexión. Al terminar, el perfil muestra «Contraseña cambiada»; la sesión sigue
  abierta.
- **7 dic 2026 · C.11:** escrito. `NotificacionesActivity` (secundaria, con flecha de regreso)
  muestra en un `RecyclerView` (`AvisoAdapter`, `card_aviso.xml`) los avisos de la cuenta, del más
  reciente al más antiguo, con `ProgressBar` y mensaje si no hay ninguno. Título, detalle e icono
  salen de recursos según el tipo: confirmada con `ic_confirmado`, cancelada con `ic_reservaciones`
  teñido de `ocupado`. La fecha del aviso usa los formatos de `FechaHoraActivity`. Se abre desde el
  renglón Notificaciones del menú principal y desde la campana del menú de opciones. La notificación
  del sistema del Lote 2.5 no cambia.
- **7 dic 2026 · C.12:** escrito. `ContactanosActivity` (secundaria) muestra teléfono, ubicación y
  horario desde `strings.xml`; «Llamar» abre el marcador con `ACTION_DIAL` (DC.4) y avisa si el
  dispositivo no tiene marcador. El formulario (asunto y mensaje) se guarda con `MensajeRepository`
  junto con el UID, el nombre del perfil y el correo de la sesión. **No manda correos.** Se abre
  desde el renglón del menú principal y desde el drawer. **Pendiente del equipo:** el teléfono
  (`telefono_contacto` y `uri_telefono_contacto`) es el conmutador general del IPN y el horario es
  provisional; hay que poner los reales. Lint: un `UseKtx` nuevo por `Uri.parse()`, que se deja
  igual que en `TutorialActivity` porque es lo visto en clase.
- **7 dic 2026 · C.13:** escrito. `CalificacionActivity` gana el comentario opcional `etComentario`
  y guarda con `CalificacionRepository` en `calificaciones/{uid}`, una por cuenta: volver a enviar
  la reemplaza. Al entrar muestra las estrellas y el comentario anteriores; mientras llegan, el
  botón está desactivado. El Snackbar de agradecimiento con OK del Lote 3.5 sale sólo si se guardó.
- **7 dic 2026 · C.14:** escrito. Los nueve puntos de `MapaActivity` son los cajones A-01 a A-09.
  `pintarLugares()` los pinta libres, lee las ocupaciones de hoy y pinta ocupado cada cajón con un
  bloque que cubra el minuto actual; si la lectura falla, avisa y se quedan libres. `onRestart()`
  del Lote 2.2 sigue repintando. La descripción de cada punto incluye la clave del cajón. Se
  borraron el punto azul, su entrada en la leyenda, `dot_seleccionado` y las cadenas `seleccionado`
  y `desc_lugar_seleccionado`; el color `seleccionado` sigue en uso por el chip «En curso». Resuelve
  el pendiente #4 de `CLAUDE.md`.
- **7 dic 2026 · C.15:** escrito. Según DC.3, el Login pierde la casilla `cbRecordarme` y la cadena
  `recordar_datos`; «¿Olvidaste tu contraseña?» toma el margen superior que daba la casilla. El
  `CheckBox` de Lesson 5 sigue evidenciado en `AgregarVehiculoActivity` (`cbPrincipal`).
- **7 dic 2026 · C.16:** escrito. Datos de prueba: salen `perfil_nombre` y `perfil_correo` (sólo
  quedaban en `tools:text`) y `msg_placa_guardada`; `valor_placa` pasa a `hint_placa`, porque sólo
  servía de ejemplo de formato en los campos de placa; `vehiculos_demo` ya había salido en el C.6.
  «Registrar placa» de Mis vehículos se quitó por repetido: la cámara se abre desde «Usar cámara» de
  Agregar vehículo, y `PlacaActivity` siempre regresa la placa. Lint de 17 a 9 avisos:
  `mipmap-anydpi-v26` pasa a `mipmap-anydpi` (minSdk 27), y se suprimen con su razón escrita
  `CustomSplashScreen` (Splash es la pantalla 1 del maquetado), `ObsoleteSdkInt` del canal (D2.6),
  `DiscouragedApi` de las dos pantallas verticales fijas, `Overdraw` del Splash, `UnusedResources`
  de `black` (paleta documentada) y `AlwaysShowAction` de la `BottomAppBar`. Quedan a propósito
  siete avisos de versiones más nuevas (las versiones están fijadas en `CLAUDE.md`; subirlas a mitad
  de semestre es un riesgo sin beneficio para la entrega) y dos `UseKtx` por `Uri.parse()`, que es
  lo visto en clase. Tablas de `CLAUDE.md` al día: pantallas 17 a 21, recursos y navegación.
- **7 dic 2026 · C.17:** escrito, a partir del prompt `prompt-mapa-interactivo.md` y del dibujo
  `campus-escom-3d.svg` que trajo el equipo. «Buscar en el mapa» abre `MapaCampusActivity` (campus
  con los cuatro estacionamientos y sus libres) y de ahí `DetalleLoteActivity` (los cajones del
  estacionamiento); «Continuar» regresa el cajón a la selección como si se tocara en la lista.
  Diferencias con el prompt, por la regla de oro y lo que ya existe: no hay ViewModel (tabla 2.1 de
  `FASES.md`), el resultado viaja con `startActivityForResult`, el zoom es con botones (DC.11) y el
  detalle se arma con vistas, no con `Canvas` (DC.12). El SVG se convirtió con un script a
  `res/drawable/mapa_campus.xml`; sus 24 textos no caben en un `VectorDrawable` y se ponen como
  `TextView` encima. La regla de disponibilidad salió de `NivelFragment` a
  `OcupacionRepository.marcarDisponibles()`, que ahora usan la lista y el mapa. Los cajones ganan el
  campo `lote` (DC.10); para asignarlo hay una carga **temporal** (`data/CargaLotes.kt` y
  «Asignar estacionamientos» en el menú de la selección, sólo en debug), con la regla de escritura
  de `cajones` abierta un momento, igual que en el C.0. Mientras no se asigne, el mapa dice que los
  cajones no tienen estacionamiento y los cuatro salen deshabilitados. El `MapaActivity` de la
  tabla (A-01 a A-09) no cambia.
- **7 dic 2026 · C.17, asignación:** el equipo asignó el campo `lote` a los 100 cajones desde la
  carga temporal. Se borraron `data/CargaLotes.kt`, «Asignar estacionamientos» del menú y sus
  cadenas; el código de la selección queda como antes de la carga.
- **7 dic 2026 · C.17, ajustes del equipo:** tres cambios pedidos antes de probar en el celular.
  (1) «Mis reservas» se ordena por estado: En curso, Activa, Cancelada y Concluida
  (`Reserva.ORDEN_ESTADOS`). (2) Las pestañas «Nivel 1» y «Nivel 2» de la selección se cambian por
  una por estacionamiento: Oriente, Sur, Poniente 1 y Poniente 2, más «Mis reservas». Salen de
  `GeometriaCampus.LOTES`; `NivelFragment` pasa a `LoteFragment` (lee con
  `CajonRepository.delLote`), `NivelPagerAdapter` a `SeleccionPagerAdapter` y `fragment_nivel` a
  `fragment_lote`; `delNivel` se borró. Los IDs `tabNiveles` y `vpNiveles` se conservan. (3) El
  mapa de la barra inferior (`MapaActivity`) deja la cuadrícula `TableLayout` y muestra el dibujo
  del campus, sólo informativo, con los libres de cada estacionamiento hoy a la hora actual. Para
  no repetirlo, el dibujo pasó de `MapaCampusActivity` al `<include>` `vista_mapa_campus` y a
  `ui/DibujoCampus.kt`, que usan las dos pantallas; la cuenta de libres por estacionamiento es
  `OcupacionRepository.libresPorLote()`. Se borraron la cuadrícula, `MiLugar.CeldaMapa`,
  `dot_disponible`, `dot_ocupado`, `edificio_a`, `edificio_c`, `margen_celda`, `alto_celda_mapa`,
  `tab_nivel_1` y `tab_nivel_2`. `TableLayout` sigue en `ConfirmacionActivity` y
  `FechaHoraActivity`.
- **7 dic 2026 · Logo:** el equipo trajo el logo (cajón abierto con palomita sobre azul marino) y
  se puso en todos lados sin tocar código, salvo una línea: el icono de la app
  (`ic_launcher_background` e `ic_launcher_foreground`, adaptativo y monocromático), el logo de
  Splash, Login y el drawer (`ic_logo_milugar`) y el icono chico de los avisos
  (`ic_logo_notificacion`, en `Notificaciones.kt`). Los vectores se midieron del PNG; sus colores
  son `logo_crema` y `logo_ambar`, sólo para el logo. Se borraron los WebP por densidad del icono
  predeterminado, que con `minSdk` 27 no se usaban. Cierra la deuda #6 de `FASES.md`.
- **7 dic 2026 · Barra de estado:** se veía morada encima de la barra «MiLugar». Era el
  `colorPrimaryDark` por defecto de Material Components, con el que `CoordinatorLayout` y
  `DrawerLayout` pintan la barra de estado; ahora es `navy_primary`. En Android 15+, donde
  `statusBarColor` se ignora, la ventana tiene una franja navy arriba (`bg_ventana`) e iconos
  claros; Login, Recuperar contraseña y Bienvenida usan `Theme.MiLugar.PantallaClara` (barra
  blanca, iconos oscuros). Sin cambios en Kotlin.

---

## 3. Decisiones

### 3.1 Decisiones pendientes del equipo

Mientras el equipo no diga otra cosa, los lotes siguen la opción **recomendada**.

| # | Tema | Recomendada | Alternativa |
|---|---|---|---|
| DC.1 | Evitar que dos personas aparten el mismo cajón | **Transacción de Firestore** (`runTransaction`): revisa y guarda en un solo paso | Revisar y luego guardar en dos pasos, con un riesgo pequeño de choque, si las transacciones no se vieron en clase |
| DC.2 | Cargar los 100 cajones a Firestore | **Abrir la escritura de `cajones` un momento, cargarlos una vez desde la app y cerrarla** | Dejar el catálogo en el código, porque los cajones no cambian, y guardar en Firebase sólo las ocupaciones |
| DC.3 | Casilla «Recordar mis datos» | **Quitarla**, porque Firebase ya recuerda la sesión y para otra cosa haría falta `SharedPreferences`, que no está en los temas vistos | Usar `SharedPreferences` para prellenar el correo, si se vio |
| DC.4 | Botón «Llamar» en Contáctanos | **Intent implícito `ACTION_DIAL`** (Lección 7): abre el marcador con el número escrito, sin permisos | Mostrar sólo el número como texto |

### 3.2 Decisiones técnicas

**DC.5 · Vehículos dentro del perfil.** Se guardan en la Realtime Database, en
`usuarios/{uid}/vehiculos/{placa}`. Las reglas que ya protegen `usuarios/{uid}` los cubren sin
cambios. La clave es la placa en mayúsculas, así que una cuenta no puede registrar dos veces la
misma.

**DC.6 · Una ocupación por cajón y por día.** La disponibilidad no es una propiedad fija del cajón:
depende de la fecha y del horario. Se guarda en Firestore, en `ocupaciones/{cajón}_{yyyyMMdd}`, con
la lista de bloques apartados ese día (folio, minuto de entrada y minuto de salida). Así, saber si
un cajón está libre de 10:00 a 12:00 es leer un solo documento y revisar si algún bloque se cruza.
El bloque **no guarda el UID**, porque cualquier cuenta con sesión puede leer las ocupaciones.

**DC.7 · Reservas que pasan de medianoche.** Si una reserva de las 22:00 dura 3 horas, su bloque
termina en el minuto 1500 del mismo día (más de 1440). Se revisa contra las reservas de ese día,
pero no contra las del día siguiente. Es una limitación conocida; el estacionamiento de la ESCOM no
opera de madrugada.

**DC.8 · El estado de la reserva se calcula al mostrarla.** En Firestore sólo se guarda `activa` o
`cancelada`. «En curso» y «Concluida» se calculan en la app comparando la fecha y el horario con la
hora del teléfono, así nadie tiene que actualizar el documento cuando pasa el tiempo.

**DC.10 · Cada cajón dice en qué estacionamiento está.** El mapa interactivo (C.17) agrupa los
cajones en los cuatro estacionamientos del dibujo del campus. `nivel` (serie A o B) y `zona`
(alumnos, docentes, visitas) no sirven para eso, así que `Cajon` gana el campo `lote` con el id del
grupo del SVG: `lote-oriente`, `lote-sur`, `lote-poniente-1` o `lote-poniente-2`. Reparto inicial,
según lo dibujado: Oriente A-01 a A-50, Sur B-01 a B-34, Poniente 1 B-35 a B-42 y Poniente 2 B-43 a
B-50. Se eligió un campo en Firestore y no derivarlo de la clave, para que las cantidades salgan de
los datos y no del código.

**DC.11 · Zoom del mapa con botones.** Pellizcar con dos dedos necesita `ScaleGestureDetector`, que
no se vio en clase. El mapa del campus se acerca y aleja con botones + y −, y se recorre con
`ScrollView` y `HorizontalScrollView`. El zoom llega hasta 2 veces el ancho de la pantalla: el
`VectorDrawable` se pinta en un bitmap del tamaño de la vista y más grande gastaría demasiada
memoria.

**DC.12 · El detalle del estacionamiento se arma con vistas.** Una vista propia con `Canvas` y
`onDraw()` no se vio en clase. Cada cajón es un `TextView` creado en código dentro de filas de
`LinearLayout`, como los círculos del `MapaActivity` de la Fase 1. La geometría de las filas vive en
`model/GeometriaCampus.kt`, el único archivo que hay que tocar cuando se midan los lugares reales.

**DC.9 · Las reglas viven también en el repositorio.** Las reglas de seguridad se publican a mano en
la consola, pero su texto vigente se guarda en `firebase/firestore.rules` y
`firebase/database.rules.json`, para que el equipo copie siempre la misma versión.

---

## 4. Modelo de datos

### 4.1 Realtime Database

```
usuarios/
  {uid}/                   Usuario: nombre, boleta, correo, carrera
    vehiculos/
      {placa}/             Vehiculo: placa, modelo, color, principal
```

### 4.2 Cloud Firestore

| Colección | Documento | Contenido | Quién lo usa |
|---|---|---|---|
| `reservas` | `{folio}` | `Reserva` (ya existe) | C.9, C.10 |
| `cajones` | `{clave}` | `Cajon`: clave, nivel, zona, lote (DC.10) | C.7, C.8, C.17 |
| `ocupaciones` | `{clave}_{yyyyMMdd}` | `Ocupacion`: cajon, fecha y lista de `Bloque` (folio, inicio, fin) | C.8, C.9, C.10 |
| `avisos` | id automático | `Aviso`: uid, tipo, folio, cajon, texto, creado | C.9, C.10, C.11 |
| `calificaciones` | `{uid}` | `Calificacion`: uid, estrellas, comentario, fecha | C.13 |
| `mensajes` | id automático | `Mensaje`: uid, nombre, correo, asunto, texto, enviado | C.12 |

Todos los modelos usan `var` y valores predeterminados (`D5.5`).

---

## 5. Reglas de seguridad

**Manual: se publican en la consola de Firebase.** El texto vigente está en `firebase/` (DC.9).

- **Realtime Database:** no cambia. Los vehículos quedan dentro de `usuarios/{uid}`.
- **Firestore:** se agregan `ocupaciones`, `avisos`, `calificaciones` y `mensajes`. Copien el
  contenido completo de `firebase/firestore.rules` en la pestaña **Reglas** de Firestore y pulsen
  **Publicar**.

Puntos a tener en cuenta:

- `ocupaciones` la puede leer y escribir cualquier cuenta con sesión, porque para saber si un cajón
  está libre hay que ver las reservas de los demás. Por eso los bloques no guardan el UID (DC.6).
- `mensajes` sólo se puede crear, nunca leer desde la app: los lee el equipo en la consola.
- `cajones` sigue con la escritura cerrada. En el C.7 se abre unos minutos para la carga (DC.2) y se
  vuelve a cerrar; el lote dice cómo.

---

## 6. Lotes

### Bloque 0 · Estabilizar

#### Lote C.0 · Corrección de errores

> Lee `CLAUDE.md`, `FASES.md` y `FASES2.md`. Corrige los errores de la lista que te paso, uno por
> uno, sin agregar funciones nuevas. Para cada uno, di la causa y el archivo que cambiaste.
> Compila con `assembleDebug` y corre `lintDebug` al terminar.

**Verificar:** cada error de la lista ya no ocurre en el teléfono.

#### Lote C.1 · Modelo de datos y reglas

> Crea los modelos `Vehiculo`, `Ocupacion` (con su `Bloque`), `Aviso`, `Calificacion` y `Mensaje`
> en `model/`, con `var` y valores predeterminados (`D5.5`). Pasa `Cajon` al mismo formato. Crea en
> `data/` los repositorios `VehiculoRepository` (Realtime Database, DC.5), `OcupacionRepository`,
> `AvisoRepository`, `CalificacionRepository` y `MensajeRepository` (Firestore), con las
> operaciones que usarán los lotes siguientes, todas asíncronas con funciones de respuesta (`D5.7`).
> **No conectes nada a las pantallas.** Escribe las reglas en `firebase/firestore.rules` y
> `firebase/database.rules.json` (DC.9).

**Verificar:** compila y la app funciona exactamente igual que antes. Las reglas nuevas quedan
publicadas en la consola.

### Bloque 3 · Cajones y reservas reales

#### Lote C.7 · Cajones en Firestore

> Agrega a `CajonRepository` (nuevo) la lectura de la colección `cajones` y una función de carga
> única que escriba los 100 cajones que hoy genera `CajonesDemo`, con la clave como id del
> documento. Para ejecutarla, agrega temporalmente un elemento «Cargar cajones» al menú de opciones
> de `SeleccionLugarActivity`, sólo en la versión `debug`. `NivelFragment` deja de leer
> `CajonesDemo` y lee de Firestore, con el `ProgressBar` mientras llega la respuesta. Cuando la
> carga funcione, borra `CajonesDemo`, el elemento temporal y sus cadenas.
>
> **Pasos manuales:** antes de cargar, cambia en la consola `allow write: if false` de `cajones` por
> `allow write: if request.auth != null`, publica, carga desde la app y regresa la regla a
> `if false`.

**Verificar:** la colección `cajones` tiene 100 documentos; las pestañas muestran los mismos cajones
que antes; con la regla otra vez cerrada, la app sigue leyéndolos.

#### Lote C.8 · Disponibilidad por fecha y horario

> En `SeleccionLugarActivity`, la fecha y la hora se eligen **antes** que el cajón. Mientras no haya
> fecha y hora, las pestañas de nivel muestran un mensaje que pide elegirlas. Con fecha y horario
> elegidos, `NivelFragment` lee las ocupaciones de ese día (`OcupacionRepository`) y marca como
> «Ocupado» cada cajón con un bloque que se cruce con el horario elegido (DC.6). Al cambiar la fecha
> o el horario, se recalcula. La búsqueda del Lote 4.4 sigue funcionando sobre el resultado.

**Verificar:** después de apartar A-02 de 10:00 a 12:00, A-02 sale ocupado de 11:00 a 13:00 y libre
de 12:00 a 14:00 el mismo día, y libre cualquier horario de otro día.

#### Lote C.9 · Apartar sin traslapes

> Al confirmar el apartado, usa una transacción de Firestore (DC.1) que lea el documento de
> ocupación del cajón y el día, revise que ningún bloque se cruce con el nuevo, y si está libre
> escriba en un solo paso el bloque nuevo y el documento de la reserva. Si alguien más ganó el
> cajón, no se escribe nada y se muestra «Ese lugar se acaba de ocupar. Elige otro.», y la lista se
> recalcula. Al guardarse, registra un aviso de tipo «reserva confirmada» (`AvisoRepository`). El
> resto del flujo (notificación y confirmación) no cambia.

**Verificar:** con dos teléfonos o dos cuentas, apartar el mismo cajón y horario casi al mismo
tiempo: sólo una reserva queda guardada y la otra recibe el aviso.

#### Lote C.10 · Estado y cancelación de reservas

> En `MisReservasFragment`, cada tarjeta muestra uno de cuatro estados calculados al mostrarla
> (DC.8): Activa, En curso, Concluida o Cancelada, con su color de chip desde recursos. Al tocar una
> reserva Activa se abre un `AlertDialog` «¿Cancelar esta reserva?» (`D2.7`); al aceptar, en una
> transacción se cambia `estado` a `cancelada` y se quita su bloque de la ocupación, y se registra
> un aviso de tipo «reserva cancelada». Las reservas En curso, Concluidas o Canceladas no se pueden
> cancelar.

**Verificar:** una reserva cancelada sale como Cancelada y su cajón vuelve a aparecer libre en ese
horario; una reserva de ayer sale Concluida.

### Bloque 2 · Vehículos

#### Lote C.4 · Mis vehículos real

> `VehiculosActivity` sustituye la tarjeta fija por un `RecyclerView` con los vehículos de la cuenta
> (`VehiculoRepository`), con un `VehiculoAdapter` y su `card_vehiculo.xml`. Muestra el `ProgressBar`
> mientras cargan y un mensaje si no hay ninguno. Eliminar conserva el diálogo del Lote 2.4 y el
> Snackbar con DESHACER, que ahora vuelve a guardar el vehículo. Tocar una tarjeta lo marca como
> principal.

**Verificar:** los vehículos sobreviven a cerrar la app; DESHACER los restaura en la base.

#### Lote C.5 · Agregar vehículo

> Crea `AgregarVehiculoActivity` (`ConstraintLayout`) con placa, modelo, color y la casilla
> «Vehículo principal». Valida que la placa no esté vacía ni repetida en la cuenta. El botón «Usar
> cámara» abre `PlacaActivity` con `startActivityForResult` y regresa con la placa escrita ahí, en
> `Extras.PLACA`. Enlázala desde «Agregar vehículo» de Mis vehículos.

**Verificar:** un vehículo nuevo aparece en Mis vehículos; una placa repetida muestra un mensaje.

#### Lote C.6 · Spinner con vehículos reales

> El `Spinner` de `SeleccionLugarActivity` se llena con las placas de la cuenta, con la principal
> primero. Si no hay vehículos, se muestra un mensaje con el botón «Agregar vehículo» y no se puede
> apartar. Borra el `string-array` `vehiculos_demo`.

**Verificar:** la confirmación muestra la placa elegida; sin vehículos, la app pide registrar uno.

### Bloque 1 · Perfil

#### Lote C.2 · Editar perfil

> Crea `EditarPerfilActivity` (`ConstraintLayout`) con nombre, boleta y carrera, prellenados con
> `AuthRepository.leerPerfil()`. El correo se muestra pero no se edita (sección 1.2). Al guardar,
> valida campos vacíos, guarda y regresa al perfil con el Snackbar «Cambios guardados», pendiente
> desde el Lote 2.1. El saludo del menú principal pasa de «Hola, bienvenido» a «Hola, <nombre>».

**Verificar:** el nombre nuevo aparece en el perfil, en el menú y en la Realtime Database.

#### Lote C.3 · Cambiar contraseña

> Crea `CambiarPasswordActivity` (`ConstraintLayout`) con contraseña actual, nueva y confirmación.
> Valida que no estén vacías, que la nueva tenga al menos 6 caracteres y que las dos nuevas
> coincidan. Reautentica con `EmailAuthProvider.getCredential(correo, actual)` y luego llama
> `updatePassword(nueva)`. Mensajes concretos para contraseña actual incorrecta y contraseña débil.

**Verificar:** después de cambiarla, cerrar sesión y entrar con la nueva funciona y con la anterior
no.

### Bloque 4 · Pantallas que faltan

#### Lote C.11 · Notificaciones

> Crea `NotificacionesActivity` con un `RecyclerView` de los avisos de la cuenta
> (`AvisoRepository`), del más reciente al más antiguo, con icono y texto según el tipo. Enlázala
> desde el renglón Notificaciones del menú principal y desde el elemento del menú de opciones.

**Verificar:** apartar y cancelar una reserva deja dos avisos, en ese orden inverso.

#### Lote C.12 · Contáctanos

> Crea `ContactanosActivity` con el teléfono, la ubicación y el horario de atención de la ESCOM en
> `strings.xml`, un botón «Llamar» con `ACTION_DIAL` (DC.4) y un formulario (asunto y mensaje) que
> se guarda con `MensajeRepository`. Enlázala desde el menú principal y el drawer.
>
> **El equipo define el teléfono y el horario reales.**

**Verificar:** «Llamar» abre el marcador con el número; el mensaje aparece en la colección
`mensajes`.

#### Lote C.13 · Calificación guardada

> `CalificacionActivity` gana un campo de comentario opcional y guarda con
> `CalificacionRepository`, una calificación por cuenta. Al entrar, muestra la anterior si existe.

**Verificar:** cerrar y volver a entrar muestra las mismas estrellas y el comentario.

#### Lote C.14 · Mapa con ocupación real (opcional)

> Los 9 puntos de `MapaActivity` representan los cajones A-01 a A-09. En lugar del arreglo fijo,
> `pintarLugares()` lee las ocupaciones de hoy y pinta cada punto ocupado si tiene un bloque que
> cubra la hora actual. Conserva `onRestart()` del Lote 2.2. El punto azul («seleccionado») deja de
> usarse.

**Verificar:** apartar A-01 para esta hora lo pinta de rojo al volver al mapa.

### Bloque 5 · Cierre

#### Lote C.15 · «Recordar mis datos»

> Según DC.3: quita la casilla `cbRecordarme` del Login y su cadena.

#### Lote C.16 · Limpieza y cierre

> Quita los datos de prueba que ya no se usan (`valor_placa`, perfil fijo, `vehiculos_demo` si
> quedó). Corre `lintDebug` y corrige lo que salga. Actualiza la deuda de la sección 7, la tabla de
> estado de este archivo, y las tablas de pantallas, recursos y navegación de `CLAUDE.md`.

### Bloque 6 · Mapa interactivo

#### Lote C.17 · Elegir el cajón en el mapa del campus

> Agrega «Buscar en el mapa» entre «Buscar cajones» y el progreso de la búsqueda. Abre
> `MapaCampusActivity` con la fecha y el horario elegidos: el campus (`mapa_campus`, convertido del
> SVG) con un área táctil por estacionamiento que muestra sus libres y queda gris si no tiene. Al
> tocarla abre `DetalleLoteActivity`, que dibuja los cajones del estacionamiento con vistas (DC.12)
> según `GeometriaCampus`, verdes si están libres y rojos si no. Tocar uno verde lo elige;
> «Continuar» revisa que siga libre y lo regresa a la selección con `startActivityForResult`. La
> disponibilidad sale de `OcupacionRepository.marcarDisponibles()`, la misma que usa la lista.

**Verificar:** con el campo `lote` asignado, el mapa muestra los libres de cada estacionamiento;
elegir un cajón en el detalle lo deja como «Cajón elegido» en la selección, y «Apartar» funciona
igual que desde la lista. Un estacionamiento sin libres no responde al toque.

---

## 7. Tareas manuales del equipo

| Tarea | Cuándo | Estado |
|---|---|---|
| Publicar `firebase/firestore.rules` en la consola | Después del C.1 | Hecho |
| Abrir y cerrar la escritura de `cajones` para la carga | Durante el C.7 | Carga hecha; confirmar que la regla volvió a `if false` |
| Definir el teléfono y el horario reales de contacto (`telefono_contacto`, `uri_telefono_contacto`, `horario_atencion`) | Antes de entregar | Pendiente: hoy son el conmutador del IPN y un horario provisional |
| Generar el icono de la app (deuda #6) | Cuando quieran | Hecho: vectores a partir del logo del equipo |
| Poner el video en `app/src/main/res/raw/tutorial_milugar.mp4` y avisar para cambiar a `R.raw` | Cuando lo tengan | Pendiente |
| Confirmar la fecha de fin de semestre (`FIN_SEMESTRE_*` en `FechaHoraActivity`) | Antes de entregar | Pendiente |
| Probar en el teléfono los lotes C.2 a C.16 y mandar la lista de errores (C.0) | Ahora | Pendiente |
| Abrir la escritura de `cajones`, tocar «Asignar estacionamientos» y cerrarla; avisar para borrar la carga temporal | Para probar el C.17 | Asignación hecha y carga borrada; confirmar que la regla volvió a `if false` |
| Medir los lugares reales de cada estacionamiento y ajustar `model/GeometriaCampus.kt` | Cuando puedan | Pendiente |

---

## 8. Deuda que queda después de los lotes C

1. Todo lo que depende de mandar correos (sección 1.2): recuperar contraseña, verificar el correo,
   cambiar el correo y contacto por correo.
2. Recordatorio antes de la reserva (sección 1.3).
3. Reservas que cruzan la medianoche no se comparan con el día siguiente (DC.7).
4. No hay pruebas automatizadas.
5. El folio es aleatorio (1 a 9999 por año). Si choca con el de otra cuenta, las reglas rechazan la
   escritura y la persona tiene que volver a intentar (bitácora del C.9).
6. Los mapas del campus (`MapaActivity` y `MapaCampusActivity`, C.17) muestran los 100 cajones,
   pero el reparto entre estacionamientos (DC.10) y la geometría de las filas son una aproximación
   hasta que se midan los lugares reales.
7. Nueve avisos de lint que se dejan a propósito (bitácora del C.16).
