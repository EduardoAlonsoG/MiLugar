# FASES.md · MiLugar · Plan completo de desarrollo

> Proyecto final de **Desarrollo de Aplicaciones Móviles Nativas** · 7CV1
> Eduardo García Alonso y Edgar Iván Pérez Hernández
> Profesora: Morales Guitrón Sandra Luz

---

## 0. Cómo usar este archivo

Este documento vive en la raíz del proyecto, junto a `CLAUDE.md`, y **reemplaza al antiguo
`FASE2.md`**, que ya puede borrarse. Reúne las cinco fases de desarrollo del proyecto en un
solo lugar: lo que ya está hecho, lo que falta y el orden en que se construye.

`CLAUDE.md` es la fuente de verdad sobre identidad, configuración, paleta, estilos, nombres de
recursos y convenciones. **Este archivo manda sobre `CLAUDE.md` en dos cosas:** el alcance, es
decir qué se puede usar y desde cuándo (tabla 2.1), y las decisiones técnicas correctivas
(sección 3). Los dos archivos ya están reconciliados entre sí: si encuentras una contradicción
que no sea una de esas dos, es un error y hay que reportarlo antes de codificar.

**Para Claude Code:** cada fase trae un plan por lotes. Cada lote es un prompt listo para
copiar y pegar, pensado para ejecutarse en una sesión propia. No intentes varios lotes de
golpe: cada uno se compila y se corre en el emulador antes de pasar al siguiente. Los prompts
hacen referencia a las decisiones técnicas por su identificador (`D0.1`, `D3.4`, etc.); búscalas
en la sección 3 antes de escribir código.

**Continuación:** lo que quedó pendiente después de la Fase 5 se planea en **`FASES2.md`** (lotes
C.0 a C.16). Las decisiones `D0.1` a `D5.10` de este archivo también aplican ahí.

**Regla que no cambia nunca:** sólo se usa lo visto en clase. Lo que entra al temario entra al
proyecto, y no antes. La sección 2 dice qué estaba prohibido en cada momento y en qué fase deja
de estarlo.

---

## 1. Identidad del proyecto

### 1.1 Configuración base

| Dato | Valor |
|---|---|
| Nombre | MiLugar |
| Package / applicationId | `com.escom.milugar` |
| minSdk | 27 |
| targetSdk / compileSdk | 37 |
| Android Gradle Plugin | 9.4.1, con Kotlin integrado (no se declara el plugin `kotlin-android`) |
| Lenguaje | Kotlin |
| Acceso a vistas | ViewBinding (ver `D0.1`) |
| Tema | `Theme.MiLugar`, padre `Theme.MaterialComponents.DayNight.NoActionBar` |
| Material Components | 1.12.0 |

> **Consecuencia del tema `NoActionBar`:** la aplicación no tiene ActionBar. Toda pantalla que
> necesite menú de opciones, `SearchView` o `ActionBarDrawerToggle` debe declarar una
> `androidx.appcompat.widget.Toolbar` en su layout y registrarla con `setSupportActionBar(toolbar)`.
> Ver `D0.5`.

MiLugar gestiona los cajones de estacionamiento de la ESCOM: el alumno consulta qué lugares
hay libres, aparta uno para una fecha y un horario, registra sus vehículos y consulta sus
reservas.

### 1.2 Convenciones de nombres

**IDs de vistas:** prefijo por tipo, camelCase.

```
tvTitulo, tvSubtitulo          TextView
etUsuario, etPassword          EditText
btnIngresar, btnCrearCuenta    Button
ivLogo, ivAvatar               ImageView
rgLugares, rbLugarA1           RadioGroup / RadioButton
cbRecordarme                   CheckBox
llContenedor, clRaiz           LinearLayout / ConstraintLayout
tlMapa, trFila1                TableLayout / TableRow
rvCajones                      RecyclerView
spVehiculo                     Spinner
sbDuracion                     SeekBar
```

**Archivos de layout:** `activity_<pantalla>.xml` en snake_case.
**Clases:** `<Pantalla>Activity` en PascalCase.
**Fragments:** `<Contenido>Fragment`.
**Adaptadores:** `<Modelo>Adapter`.
**Dimensiones repetidas:** van en `dimens.xml` (`espaciado_lateral` = 16dp,
`radio_esquina` = 8dp).

Todo layout debe tener constraints completos. Cero avisos de *Missing Constraints* antes de
entregar.

### 1.3 Inventario de pantallas

Son dieciocho entradas: dieciséis Activities y dos fragments. El maquetado en Figma cubrió nueve
Activities; las demás se construyen conforme las lecciones dan las herramientas para hacerlo.
Al cierre del Lote 0 sólo existen las nueve de la Fase 1 (ver sección 2.3).

| # | Pantalla | Activity / Fragment | Se construye en |
|---|---|---|---|
| 1 | Splash | `SplashActivity` | Fase 1 |
| 2 | Iniciar sesión | `LoginActivity` | Fase 1, real en Fase 5 |
| 3 | Recuperar contraseña | `RecuperarPasswordActivity` | Fase 1 |
| 4 | Menú principal | `MenuPrincipalActivity` | Fase 1, gana el drawer en Fase 4 |
| 5 | Mapa de cajones | `MapaActivity` | Fase 1; desde el Lote C.17 de `FASES2.md` es la vista previa del campus |
| 6 | Selección y reserva | `SeleccionLugarActivity` | Fase 1, evoluciona en 3, 4 y 5 |
| 7 | Lista de cajones | `NivelFragment` | Fase 4, sustituye al `RadioGroup` |
| 8 | Confirmación | `ConfirmacionActivity` | Fase 1, recibe datos reales en Fase 2 |
| 9 | Mis vehículos | `VehiculosActivity` | Fase 1 |
| 10 | Perfil | `PerfilActivity` | Fase 1 |
| 11 | Fecha y hora | `FechaHoraActivity` | Fase 3 |
| 12 | Calificación | `CalificacionActivity` | Fase 3 |
| 13 | Reglamento | `ReglamentoActivity` | Fase 3 |
| 14 | Tutorial | `TutorialActivity` | Fase 3 |
| 15 | Registrar placa | `PlacaActivity` | Fase 3 |
| 16 | Mis reservas | `MisReservasFragment` | Fase 4, con datos en Fase 5 |
| 17 | Crear cuenta | `CrearCuentaActivity` | Fase 5 |
| 18 | Bienvenida | `BienvenidaActivity` | Fase 5 |

### 1.4 Flujo de navegación al cierre del proyecto

```
SplashActivity ──(3 s)──> LoginActivity
LoginActivity  ──> CrearCuentaActivity ──> BienvenidaActivity ──> MenuPrincipalActivity
               ──> RecuperarPasswordActivity
               ──> MenuPrincipalActivity        (si auth.currentUser != null, Fase 5)

MenuPrincipalActivity   (Drawer + BottomAppBar + FAB desde la Fase 4)
  ├── Mapa ──> MapaActivity (vista previa del campus desde el C.17, informativa)
  │              └── "Seleccionar lugar" ──> SeleccionLugarActivity
  ├── Mis vehículos ──> VehiculosActivity ──> PlacaActivity (TextureView)
  ├── Perfil ──> PerfilActivity ──> CalificacionActivity (RatingBar)
  ├── Reglamento ──> ReglamentoActivity (WebView)
  ├── Tutorial ──> TutorialActivity (VideoView)
  └── Cerrar sesión ──> auth.signOut() ──> LoginActivity

SeleccionLugarActivity  (Toolbar + SearchView + TabLayout + ViewPager2 desde la Fase 4)
  ├── tab "Nivel 1" / "Nivel 2" ──> NivelFragment (RecyclerView de cajones)
  ├── tab "Mis reservas" ──> MisReservasFragment (consulta a Firestore)
  ├── Spinner de vehículo
  ├── "Elegir fecha y hora" ──> FechaHoraActivity (ida y vuelta)
  └── "Apartar" ──> AlertDialog ──> ConfirmacionActivity + notificación
```

---

## 2. Estado de las fases

| Fase | Lección | Práctica | Tema | Estado |
|---|---|---|---|---|
| 1 | 5 y 6 | 7 y 8 | Interfaz, layouts, estilos, temas y menús | Cerrada |
| 2 | 7 | 9 | Snackbar, ciclo de vida, intents, diálogos y notificaciones | Cerrada (ver 2.4) |
| 3 | 8 | 10 | Widgets de interfaz | Cerrada (ver 2.5) |
| 4 | 9 | 11 | Componentes de navegación | Cerrada (ver 2.6) |
| 5 | 10 | 12 | Firebase Authentication y Database | Código escrito; falta la parte manual (ver 2.7) |
| 6 | 11 | por confirmar | GPS y Google Maps | Prevista, ver sección 9 |

**Importante:** los reportes de las prácticas 9 a 12 ya se entregaron, pero el código no se
implementó al mismo ritmo. Este archivo existe justamente para ponerlo al corriente. Si una fase
ya está implementada en el proyecto, su sección sirve como referencia de lo que debería haber
quedado; si no, su plan por lotes es lo que hay que ejecutar.

### 2.1 Reglas de alcance y cuándo cambian

| Restricción | Vigente desde | Se levanta en |
|---|---|---|
| Nada de Jetpack Compose, sólo XML | Fase 1 | Nunca |
| Nada de Room, Retrofit, ViewModel, LiveData | Fase 1 | Nunca |
| Nada de corrutinas ni `WorkManager` | Fase 1 | Nunca |
| Nada de `RecyclerView` ni `CardView` | Fase 1 | **Fase 4** |
| Nada de `Fragment` | Fase 1 | **Fase 4** |
| Nada de red ni persistencia, datos estáticos | Fase 1 | **Fase 5** |

> **Excepción de red en la Fase 3.** El `WebView` de `ReglamentoActivity` carga una página por
> `https` y necesita el permiso `INTERNET`. Es tema de la Lección 8, así que entra en la Fase 3.
> La restricción de la tabla se refiere a que la aplicación lea o guarde **sus propios datos** por
> red, y eso sigue prohibido hasta Firebase.

Cuando una restricción se levanta, el código viejo que la respetaba **se sustituye**, no se deja
conviviendo con el nuevo. La lista estática de cajones desaparece en la Fase 4; los datos en
memoria desaparecen en la Fase 5.

### 2.2 Lote 0 · Auditoría del estado real

**Este es el primer lote que hay que correr, antes que cualquier otro.** Los reportes de las
prácticas 9 a 12 ya se entregaron, pero el código no fue al mismo ritmo, así que nadie sabe con
certeza qué está implementado. Prompt:

> Lee `CLAUDE.md` y `FASES.md` completos. **No escribas ni modifiques código todavía.** Recorre el
> proyecto y entrégame un reporte en texto con:
>
> 1. Qué Activities existen y cuáles de la sección 1.3 de `FASES.md` faltan.
> 2. Qué hay en `res/values/colors.xml`, `styles.xml` y `dimens.xml`, y si los nombres coinciden
>    con la sección 6 de `CLAUDE.md`.
> 3. Qué drawables y qué menús existen en `res/`.
> 4. Si alguna pantalla declara una `Toolbar` con `setSupportActionBar()`, o si ninguna la tiene
>    (ver `D0.5`).
> 5. Si queda algún `kotlinx.android.synthetic`, algún `android:onClick` o algún texto quemado.
> 6. Qué dependencias hay en el `build.gradle` del módulo, con sus versiones.
> 7. Qué fases de la tabla 2 parecen ya implementadas, con la evidencia en que te basas.
>
> Termina diciendo por qué lote conviene empezar y qué encontraste que no cuadra con los dos
> documentos.

**Verificar:** el reporte coincide con lo que ustedes recuerdan haber implementado. Si no, hay que
actualizar `FASES.md` antes de seguir.

### 2.3 Resultado del Lote 0 (29 de noviembre de 2026)

**Sólo la Fase 1 está implementada.** De las fases 2 a 5 no hay nada en el código: ni `Snackbar`,
ni `AlertDialog`, ni `util/`, ni las Activities de la Fase 3, ni fragments, ni Firebase. Se
empieza por el **Lote 2.0**.

Lo que ya existe y los lotes deben respetar en lugar de rehacer:

- Las cinco pantallas con barra superior (`MenuPrincipal`, `Mapa`, `SeleccionLugar`,
  `Confirmacion`, `Vehiculos`) ya declaran su `Toolbar` y la registran con `setSupportActionBar()`
  (`D0.5`). `PerfilActivity` no tiene Toolbar porque no la necesita.
- `NavegacionInferior.kt` contiene tres funciones de extensión compartidas:
  `configurarNavegacionInferior()`, `mostrarProximamente()` y `cerrarSesion()`. Esta última ya
  abre `LoginActivity` con `FLAG_ACTIVITY_NEW_TASK or FLAG_ACTIVITY_CLEAR_TASK`.
- Queda un solo `android:onClick`, en `activity_login.xml` (Crear cuenta). Se migra cuando se toque
  Login (`D0.2`).
- Todos los mensajes son `Toast`. La Fase 2 los sustituye por `Snackbar`.
- Las dependencias se declaran en el catálogo `gradle/libs.versions.toml` (`D0.7`).

Decisiones que el equipo tomó en esta auditoría:

| Tema | Decisión |
|---|---|
| `compileSdk` / `targetSdk` | 37, como ya está en el `build.gradle.kts`. |
| Pantalla después de iniciar sesión | `MenuPrincipalActivity`, también desde `BienvenidaActivity`. |
| Formato de las claves de cajón | `A-01`: letra de serie, guion y dos dígitos. |
| Correo válido para registrarse | Termina en `@alumno.ipn.mx` o en `@ipn.mx`, porque también usan la app docentes y personal. |
| Icono de la notificación | Se reutiliza `ic_bell`; no se crea `ic_notificacion`. |

### 2.4 Cierre de la Fase 2 (29 de noviembre de 2026)

Los Lotes 2.0 a 2.6 quedaron implementados y el equipo los verificó en el emulador. El código no
se compiló desde Claude Code porque esa máquina no tiene el SDK. Detalles que conviene conocer
antes de las fases siguientes, porque se apartan un poco de la letra de los lotes:

- **Cerrar sesión siempre pregunta.** `confirmarCerrarSesion()` en `NavegacionInferior.kt` envuelve
  a `cerrarSesion()` en el diálogo del Lote 2.4. La usan Perfil y el menú de opciones del menú
  principal; el drawer del Lote 4.7 debe usarla también.
- **El permiso de notificaciones se pide antes de terminar el apartado.** Si falta, el botón Sí
  del diálogo lo pide, y `SeleccionLugarActivity.onRequestPermissionsResult()` termina el
  apartado con cualquier respuesta. `Notificaciones.notificarReserva()` sólo revisa el permiso;
  no lo pide.
- **El `PendingIntent` usa `FLAG_IMMUTABLE or FLAG_UPDATE_CURRENT`.** Sin la segunda bandera, una
  segunda reserva abría la confirmación con el folio de la anterior.
- **El folio es aleatorio** (`MLG-AAAA-NNNN` con NNNN al azar), porque sin persistencia no hay
  consecutivo. En la Fase 5 puede repensarse.
- **La clave del lugar viaja en el `android:tag`** de cada `RadioButton`, tomada de
  `clave_a01` a `clave_a05`. Desaparece con el `RadioGroup` en el Lote 4.3.
- **Los puntos del mapa** tienen los IDs `vLugar1` a `vLugar9`. `pintarLugares()` les asigna color
  y `contentDescription` desde el arreglo `ESTADOS_LUGARES`.
- **Pendiente:** el Snackbar «Cambios guardados» de Perfil, hasta que exista Editar perfil (deuda #1).

### 2.5 Cierre de la Fase 3 (29 de noviembre de 2026)

Los Lotes 3.0 a 3.9 quedaron escritos. A partir del Lote 3.3 el equipo pidió avanzar sin probar
lote por lote: **la Fase 3 está pendiente de probarse en el emulador y en un teléfono físico**, y
el código no se compiló desde Claude Code. Lo que se aparta de la letra de los lotes:

- **Ida y vuelta con `startActivityForResult`.** `SeleccionLugarActivity` abre
  `FechaHoraActivity` con el código `CODIGO_FECHA_HORA` y recibe `Extras.FECHA`, `Extras.HORA` y
  `Extras.HORAS` en `onActivityResult()`. Los dos métodos están obsoletos en AndroidX; se
  conservaron porque son el mecanismo de la lección. Sin fecha y hora no se puede apartar.
- **La selección de lugar sólo se limpia al volver de la confirmación** (bandera
  `reservaEnviada`), no al volver de Fecha y hora.
- **Fin del semestre: 22 de enero de 2027**, en las constantes `FIN_SEMESTRE_*` de
  `FechaHoraActivity`. Es una fecha supuesta: hay que ajustarla al calendario oficial del IPN.
  Limita el `CalendarView` y también el `DatePickerDialog`.
- **El reglamento es la normatividad interna del IPN**
  (`url_reglamento`), porque la ESCOM no publica un reglamento de estacionamiento en línea y los de
  otras escuelas son PDF, que el `WebView` no muestra.
- **El video se carga por nombre** (`android.resource://paquete/raw/tutorial_milugar`) y no con
  `R.raw.tutorial_milugar`, para que el proyecto compile mientras el archivo no exista. Si falta,
  se muestra «El video del tutorial no está disponible». **Cuando el video esté en `res/raw`,
  cambien a la forma con `R.raw`:** además de ser la del lote, evita que la optimización de la
  versión `release` elimine el recurso por no verlo referenciado.
- **La cámara usa `android.hardware.Camera`**, obsoleta pero sin la complejidad de Camera2. La
  pantalla de Placa quedó fija en vertical y la vista previa se gira 90°. La cámara se suelta en
  `onPause()` y se recupera en `onResume()`. El `RatingBar` se llama `rtbCalificacion` para no
  chocar con el prefijo `rb` de los `RadioButton`.
- **Accesos definitivos (Lote 3.9):** Reglamento y Tutorial como renglones del menú principal,
  Calificar el servicio como renglón del perfil y Registrar placa como botón en Mis vehículos. Se
  crearon tres vectores escritos a mano: `ic_reglamento`, `ic_tutorial` e `ic_calificar`. Las
  cinco Activities volvieron a `exported="false"`.

### 2.6 Cierre de la Fase 4 (29 de noviembre de 2026)

Los Lotes 4.0 a 4.8 quedaron escritos, **sin compilar ni probar**, igual que la Fase 3. Lo que se
aparta de la letra de los lotes:

- **Lote 4.1:** el menú de opciones lleva acciones sobre la pantalla (`menu_seleccion.xml`), no
  destinos. La explicación está en el propio lote.
- **Lote 4.2:** el FAB va al extremo derecho de la barra, no al centro. La barra está en
  `barra_inferior.xml` con `<merge>`; las vistas se obtienen con
  `BarraInferiorBinding.bind(binding.root)` dentro de `configurarNavegacionInferior()`. La
  `BottomAppBar` no resalta el destino actual. El contenido de cada pantalla deja libre
  `margen_barra_inferior` (88dp) abajo, para la barra y el FAB que sobresale.
- **Lote 4.3:** al tocar una tarjeta, `NivelFragment` llama a
  `SeleccionLugarActivity.elegirCajon()`, que la marca como elegida y la muestra en
  `tvCajonElegido`; un cajón ocupado se puede tocar pero no se elige y avisa con «Ese lugar ya
  está apartado». Se borraron el `RadioGroup`, sus cadenas, el estilo `MiLugar.OpcionLugar` y el
  selector `res/color/texto_opcion.xml`. La confirmación muestra el nivel y la zona debajo de la
  clave.
- **Lote 4.4:** el `SearchView` filtra las pestañas de nivel que ya existen y deja el texto en
  `SeleccionLugarActivity.textoBusqueda`, que las pestañas leen al crearse. `normalizar()` está en
  `util/Busqueda.kt`. Cada pestaña muestra cuántos cajones quedaron.
- **Lote 4.5:** las pestañas ya se ven desde que se abre la pantalla; la búsqueda del Lote 3.1 las
  oculta mientras corre y las vuelve a mostrar al terminar.
- **Lote 4.6:** los vehículos del `Spinner` salen del `string-array` `vehiculos_demo`.
- **Lote 4.7:** el regreso con el drawer abierto usa `OnBackPressedDispatcher` (`D4.11`).
  «Mis reservaciones», desde el drawer, el menú principal y el perfil, abre la selección de lugar
  en la pestaña Mis reservas, con la clave nueva `Extras.PESTANA`. Contáctanos y Notificaciones
  siguen en «Próximamente».
- **Raíces de los layouts:** las seis pantallas post-login tienen `CoordinatorLayout` como raíz;
  en el menú principal va dentro del `DrawerLayout`. Los layouts originales de la Fase 1 siguen
  dentro, así que los cinco layouts de Lesson 6 siguen apareciendo.
- **Qué revisar al probar:** en Android 15 o superior (dibujo de borde a borde), que la
  `BottomAppBar` no quede con espacio de más ni pegada a la barra de gestos; y que el FAB no tape
  el botón «Volver al inicio» de la confirmación ni el de «Seleccionar lugar» del mapa.

### 2.7 Estado de la Fase 5 (29 de noviembre de 2026)

El código de los Lotes 5.0 a 5.5 y la parte de código del 5.6 y el 5.7 quedaron escritos, **sin
compilar ni probar**. **El proyecto no compila hasta que exista `app/google-services.json`:** el
plugin `google-services` lo exige. Falta la parte manual que Claude Code no puede hacer:

1. Los seis pasos del Lote 5.0 en la consola de Firebase, incluido descargar
   `google-services.json` a `app/`.
2. Publicar las reglas del Lote 5.6, **con la corrección de `create`** que está en ese lote.
3. Si la Realtime Database se crea en una región distinta de Estados Unidos, revisar que
   `google-services.json` traiga su dirección (`firebase_url`); si no, `getInstance()` no la
   encuentra.

Lo que se apartó de la letra de los lotes:

- **Modelos con `var`** (corrección de `D5.5`).
- **Crear cuenta pide también la carrera o área**, con un `Spinner`, porque `Usuario` tiene ese
  campo y el formulario del lote no lo pedía. Acepta `@alumno.ipn.mx` y `@ipn.mx` (decisión del
  Lote 0). Si el perfil no se guarda, la cuenta ya existe y se sigue a la bienvenida.
- **Después de iniciar sesión, y desde la bienvenida, se va al menú principal**, no al mapa
  (decisión del Lote 0). La bienvenida abre el menú con `NEW_TASK | CLEAR_TASK`.
- **`signOut()` vive en `cerrarSesion()`** de `NavegacionInferior.kt`, que ya usaban el perfil, el
  menú de opciones y el drawer.
- **El perfil se lee de la base al abrir la pantalla.** Mientras llega, se ve el correo de la
  sesión; el nombre y el correo fijos de la Fase 1 quedaron sólo como vista previa (`tools:text`).
- **La reserva se guarda antes de notificar y de abrir la confirmación.** Si Firestore falla, se
  avisa y no se avanza.
- **Mis reservas tiene su propio adaptador** (`ReservaAdapter`, `card_reserva.xml`), se recarga cada
  vez que la pestaña vuelve a verse y ordena en Kotlin (ver el Lote 5.5).
- **Reglas de Firestore corregidas** (ver el Lote 5.6).
- **El permiso denegado** se detecta en `util/ErroresFirebase.kt` y se avisa con «No tienes permiso
  para ver esa información».

---

## 3. Decisiones técnicas obligatorias

Esta sección es correctiva. Son puntos donde el manual del curso ya no compila o no funciona con
las versiones actuales del SDK, más errores que ya costaron tiempo en el proyecto. Respétalas
aunque el manual diga otra cosa, y respétalas en todas las fases, no sólo en la que las
introdujo.

### 3.0 Permanentes

**D0.1 · Nada de `kotlin-android-extensions`.** El manual lo pide en todas las lecciones. Ese
plugin fue retirado y el proyecto no compila con él. Se usa **ViewBinding**.

```kotlin
private lateinit var binding: ActivitySeleccionLugarBinding

override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    binding = ActivitySeleccionLugarBinding.inflate(layoutInflater)
    setContentView(binding.root)
}
```

**D0.2 · `setOnClickListener` en lugar de `android:onClick`.** `CLAUDE.md` permite
`android:onClick` porque se enseñó en Lesson 5, pero la convención del proyecto es engancharlo
desde Kotlin: con ViewBinding, un nombre mal escrito falla al compilar y no cuando el usuario toca
el botón. El código de la Fase 1 que todavía lo use se migra conforme se toque esa pantalla, no
todo de golpe.

**D0.3 · Nada quemado en el código.** Textos en `strings.xml`, colores en `colors.xml`,
medidas repetidas en `dimens.xml`. Esto incluye los mensajes de Snackbar, los títulos de
diálogos y los textos de las notificaciones.

**D0.4 · Prefijos de recursos.** Cadenas nuevas con prefijo según su uso: `msg_` para mensajes,
`dlg_` para diálogos, `notif_` para notificaciones, `menu_` para elementos de menú,
`tab_` para pestañas, `accion_` para botones de acción.

**D0.5 · El tema no tiene ActionBar.** `Theme.MiLugar` hereda de
`Theme.MaterialComponents.DayNight.NoActionBar`. Eso significa que `onCreateOptionsMenu()` **no se
llama** si la pantalla no declara una `androidx.appcompat.widget.Toolbar` y la registra:

```kotlin
setSupportActionBar(binding.toolbar)
```

Aplica al menú de opciones, al `SearchView` y al `ActionBarDrawerToggle`. Si algo de eso "no
aparece" sin dar error, lo primero que hay que revisar es si falta la Toolbar.

**D0.6 · No inventes nombres de recursos.** Antes de crear un color, un drawable o un estilo,
revisa la sección 6 de `CLAUDE.md`. El color de acción de los Snackbar es `blue_action`, no
`acento`; el rojo de cerrar sesión es `destructive`. Crear un duplicado con otro nombre rompe la
consistencia visual y es difícil de detectar después. Los iconos de la barra inferior ya existen
desde la Fase 1 (`ic_inicio`, `ic_mapa`, `ic_vehiculo` en singular, `ic_perfil`) y el de la
notificación es `ic_bell`.

**D0.7 · Dependencias en el catálogo de versiones.** El proyecto declara sus dependencias en
`gradle/libs.versions.toml` y las consume como `libs.<nombre>`. Las que se agregan en fases
posteriores van ahí también, aunque el manual y los fragmentos de este archivo las escriban en
línea como `implementation("grupo:artefacto:versión")`. Mezclar los dos estilos deja versiones
repartidas en dos lugares.

### 3.1 Fase 2 · Lección 7

**D2.1 · Nunca llamar `onDestroy()` a mano.** El manual escribe
`fun shutdown(view: View) { onDestroy() }`. Eso no destruye la Activity, sólo ejecuta el cuerpo
del método, y provoca el cierre abrupto que aparece en el propio manual. Para cerrar una pantalla
se usa `finish()`, y el sistema invoca el callback solo.

**D2.2 · El `Snackbar` necesita una vista válida.** `Snackbar.make()` sube por el árbol buscando
un `CoordinatorLayout`. Pasar una vista suelta puede hacer que el mensaje no aparezca. **Siempre
pasar `binding.root`.**

```kotlin
Snackbar.make(binding.root, getString(R.string.msg_reserva_ok), Snackbar.LENGTH_LONG)
    .setAction(R.string.accion_ok) { }
    .setActionTextColor(ContextCompat.getColor(this, R.color.blue_action))
    .show()
```

**D2.3 · Las claves de los extras van centralizadas.** Este fue un error real: `"cajón"` con
acento en una Activity y `"cajon"` sin acento en la otra. El dato llega nulo y no marca ningún
error. Prohibido escribir una clave como literal.

```kotlin
// com/escom/milugar/util/Extras.kt
object Extras {
    const val LUGAR   = "extra_lugar"
    const val NIVEL   = "extra_nivel"
    const val ZONA    = "extra_zona"
    const val PLACA   = "extra_placa"
    const val FECHA   = "extra_fecha"
    const val HORA    = "extra_hora"
    const val HORAS   = "extra_horas"
    const val FOLIO   = "extra_folio"
    const val UID     = "extra_uid"
}
```

**D2.4 · `PendingIntent` requiere bandera de mutabilidad.** El manual pasa `0`. Desde API 31 el
compilador lo rechaza. Se usa `FLAG_IMMUTABLE`.

```kotlin
val pendingIntent = PendingIntent.getActivity(
    this, 0, intent, PendingIntent.FLAG_IMMUTABLE
)
```

**D2.5 · Permiso de notificaciones en Android 13+.** Con `targetSdk 37`, en API 33 o superior la
notificación no se muestra sin permiso en tiempo de ejecución.

```xml
<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
```

Si el permiso se niega, la reserva **sí se registra**; sólo no se manda la notificación. No
bloquear el flujo por esto.

**D2.6 · El canal se crea antes de `notify()`.** Si se invierte el orden, la primera notificación
no llega. Como `minSdk` es 27 la condición `SDK_INT >= O` siempre se cumple y Android Studio la
marca en gris; se conserva de todos modos porque el reporte la documenta.

**D2.7 · `AlertDialog` de AppCompat.** Usar `androidx.appcompat.app.AlertDialog`, no
`android.app.AlertDialog`, para que respete `Theme.MiLugar`.

**D2.8 · Identificadores de notificación constantes.** Nada de `notify(1, ...)`.

```kotlin
object Notificaciones {
    const val CANAL_RESERVAS = "canal_reservas"
    const val ID_RESERVA_CONFIRMADA = 1001
}
```

### 3.2 Fase 3 · Lección 8

**D3.1 · No tocar vistas desde un hilo secundario.** El ejemplo del `ProgressBar` del manual
escribe `progressBar.progress` dentro del `Runnable`. Funciona de milagro porque sólo toca la
barra: en cuanto se agrega un `TextView` la aplicación truena con *«Only the original thread that
created a view hierarchy can touch its views»*. Envolver siempre en `runOnUiThread { }`.

**D3.2 · `INVISIBLE` frente a `GONE`.** `INVISIBLE` conserva el espacio, `GONE` lo libera y el
resto del layout se recorre. Para ocultar la barra al terminar una búsqueda se usa `INVISIBLE`,
para que la lista de resultados no brinque.

**D3.3 · `Calendar.MONTH` cuenta desde 0.** Enero es 0 y diciembre es 11. Siempre escribir
`${mes + 1}` al mostrarlo. Al importar, elegir `java.util.Calendar`, no
`android.icu.util.Calendar`.

**D3.4 · Formatear las horas con dos dígitos.** Concatenar directamente produce «7 : 5» en lugar
de «07 : 05». Usar `String.format("%02d : %02d", hora, minuto)`.

**D3.5 · `CalendarView`: dos formatos distintos.** En el XML las fechas se escriben como texto
`MM/dd/yyyy`; desde Kotlin se asignan en milisegundos (`calendario.minDate = c.timeInMillis`).
Mezclarlos hace que los límites no se respeten.

**D3.6 · `RatingBar` con `wrap_content`.** El atributo `numStars` sólo se respeta si
`layout_width` es `wrap_content`. Con un ancho fijo las estrellas se recortan o se repiten.

**D3.7 · `WebView`: tres cosas obligatorias.** Asignar `webViewClient = WebViewClient()` para que
los enlaces no salgan al navegador del sistema; declarar el permiso `INTERNET`; y usar `https`,
porque desde API 28 el tráfico sin cifrar está bloqueado y la página simplemente no carga sin
mensaje de error.

**D3.8 · `VideoView`: nombre del recurso.** El archivo en `res/raw/` debe ir en minúsculas, sin
espacios ni acentos, porque se convierte en un identificador de recurso. Llamar
`setAnchorView()` para que los controles se dibujen sobre el video y no pegados al borde.

**D3.9 · `TextureView`: dos limitaciones.** Sólo funciona en teléfono físico, porque necesita
aceleración por hardware; en el emulador la vista se queda en negro sin dar error. Y desde API 23
la cámara es un permiso peligroso: no basta declararlo en el manifiesto, hay que pedirlo con
`ActivityCompat.requestPermissions()`.

### 3.3 Fase 4 · Lección 9

**D4.1 · Errata del manual en el Bottom AppBar.** El paso 7 de esa sección indica reemplazar
`androidx.constraintlayout.widget.ConstraintLayout` por
`androidx.constraintlayout.widget.ConstraintLayout`: los dos renglones dicen lo mismo. Lo que
debe quedar es `androidx.coordinatorlayout.widget.CoordinatorLayout`. Sin ese contenedor el FAB
no se ancla.

**D4.2 · El FAB se ancla con `app:layout_anchor`.** Y lleva `android:contentDescription`, que no
es un adorno: es lo que anuncian los lectores de pantalla.

**D4.3 · `SearchView` tiene que ser el de AppCompat.** Existen dos clases con el mismo nombre.
Usar `androidx.appcompat.widget.SearchView` tanto en `app:actionViewClass` como en el `import`.
Si no coinciden, la aplicación compila pero se cierra con `ClassCastException` al abrir la
pantalla. Android Studio ofrece primero la de `android.widget`.

**D4.4 · Normalizar acentos al filtrar.** El ejemplo del manual usa nombres en inglés y sólo pasa
a minúsculas. En español, escribir «cajon» sin acento no encuentra «Cajón».

```kotlin
private fun normalizar(texto: String): String =
    Normalizer.normalize(texto.lowercase(Locale.getDefault()), Normalizer.Form.NFD)
        .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
```

**D4.5 · La tarjeta va con `wrap_content`.** Si `card_layout.xml` queda con
`android:layout_height="match_parent"`, que es como lo crea Android Studio, cada tarjeta ocupa la
pantalla completa y sólo se ve una.

**D4.6 · `TabLayoutMediator` necesita `.attach()`.** Va pegado a la llave de cierre y es fácil
pasarlo por alto. Sin él las pestañas aparecen vacías y sin título, y tocarlas no cambia nada,
pero la aplicación compila y corre.

**D4.7 · Los fragments reciben datos por `Bundle`.** Nunca por el constructor, porque el sistema
vuelve a crear el fragment por su cuenta al girar la pantalla. Usar un `companion object` con una
función `nuevo(...)` que llene `arguments`.

**D4.8 · `Spinner`: dos detalles.** `onItemSelected()` se dispara una vez al crear la pantalla con
la posición 0, aunque el usuario no toque nada, así que el primer elemento queda seleccionado de
forma predeterminada. Y `onNothingSelected()` no debe quedarse con el `TODO()` que genera Android
Studio, porque lanza una excepción si llega a ejecutarse.

**D4.9 · El drawer se cierra solo.** Llamar `closeDrawer(GravityCompat.START)` después de navegar,
y sobrescribir el botón de atrás para que primero cierre el panel en lugar de salir de la
aplicación.

**D4.10 · `notifyDataSetChanged()` se acepta.** Vuelve a dibujar la lista completa y Android
Studio lo marca con un aviso. Lo correcto para listas grandes es avisar sólo de los elementos
que cambiaron, pero esos métodos no se vieron en clase. Se deja como lo plantea la lección.

**D4.11 · El botón de atrás con `targetSdk` 36 o mayor.** Desde Android 16, una app con
`targetSdk` 36 o mayor tiene activado el regreso predictivo y el sistema **ya no llama a
`onBackPressed()`**: sobrescribirlo, como hace el manual para cerrar el drawer, compila pero no hace
nada. Se usa el `OnBackPressedDispatcher` con un `OnBackPressedCallback` que sólo está activo
mientras el drawer está abierto:

```kotlin
private val cerrarDrawerAlRegresar = object : OnBackPressedCallback(false) {
    override fun handleOnBackPressed() {
        binding.dlMenu.closeDrawer(GravityCompat.START)
    }
}
// En onCreate():
onBackPressedDispatcher.addCallback(this, cerrarDrawerAlRegresar)
// En onDrawerOpened() / onDrawerClosed(): cerrarDrawerAlRegresar.isEnabled = true / false
```

### 3.4 Fase 5 · Lección 10

**D5.1 · El `applicationId` debe coincidir exacto.** El nombre de paquete que se registra en la
consola de Firebase distingue mayúsculas y minúsculas. Si no coincide, la aplicación compila y
falla al ejecutarse con *«No matching client found for package name»*.

**D5.2 · `google-services.json` va dentro de `app/`.** No en la raíz del proyecto, y con ese
nombre exacto, sin sufijos como `(1)`.

**D5.3 · Usar el BoM de Firebase.** Se declara `platform('com.google.firebase:firebase-bom:…')`
y las bibliotecas que siguen van **sin número de versión**. Ponerle versión a cada una produce
combinaciones incompatibles difíciles de diagnosticar.

Además, **sin el sufijo `-ktx`**. El manual usa `firebase-auth-ktx`, `firebase-database-ktx` y
`firebase-firestore-ktx`. Firebase retiró esos módulos del BoM a mediados de 2025, y las
extensiones de Kotlin ahora vienen dentro de los módulos principales: `firebase-auth`,
`firebase-database` y `firebase-firestore`. Con una versión reciente del BoM, los nombres con
`-ktx` no se resuelven. Confirmado el 29/11/2026 en Google Maven: el BoM 35.x ya no incluye
ningún módulo `-ktx`. El proyecto usa el BoM 35.2.0 y el plugin `google-services` 4.6.0, declarados
en el catálogo de versiones (`D0.7`).

**D5.4 · El emulador necesita Google Play.** Firebase requiere los Servicios de Google Play. Una
imagen de emulador sin Play Store deja las llamadas esperando sin devolver nada. El propio manual
reporta que su ejemplo falló en un Pixel 3 XL con API 30.

**D5.5 · Las clases modelo llevan valores predeterminados.** Firebase necesita un constructor sin
argumentos para reconstruir el objeto al leer. Sin ellos la escritura funciona pero la lectura
falla con *«Class does not define a no-argument constructor»*, y el error aparece donde uno no lo
busca.

```kotlin
data class Usuario(
    var nombre: String = "",
    var boleta: String = "",
    var correo: String = "",
    var carrera: String = ""
)
```

**Con `var`, no con `val`** (corrección del cierre de la Fase 5). El lector de Firebase arma el
objeto con el constructor vacío y luego asigna cada campo con su setter. Una `val` no tiene setter:
la lectura no falla, pero los datos se quedan en el valor vacío. Aplica igual a `Reserva`.

**D5.6 · El UID como clave, no `push().key`.** El manual genera la clave del nodo con
`push().key`, que devuelve un identificador aleatorio. Para un perfil eso no sirve, porque después
no hay manera de saber qué nodo corresponde a qué cuenta. Usar
`referencia.child(uid).setValue(perfil)`.

**D5.7 · Las llamadas son asíncronas.** `get()` no devuelve los documentos, devuelve una tarea. El
código que sigue se ejecuta antes de que lleguen los datos. No escribir funciones que devuelvan
la lista con `return`: pasar una función que se ejecute al recibir la respuesta.

**D5.8 · Nunca dejar las reglas en modo de prueba.** El manual indica poner `".read": true` y
`".write": true`. Eso abre la base completa durante treinta días a cualquiera que conozca la
dirección, y la dirección viaja dentro de `google-services.json`. Las reglas del proyecto están
en el Lote 5.6.

**D5.9 · `document(folio).set()` en lugar de `add()`.** Con `add()` el identificador lo genera
Firestore; con `document()` lo define la aplicación. Como el folio ya existe y aparece en el
comprobante y en la notificación, conviene que el documento se llame igual.


**D5.10 · Firebase 35.x necesita Kotlin 2.4.** AGP 9.4.1 trae su Kotlin integrado en la versión
2.2.10, y las bibliotecas del BoM 35.x se compilaron con Kotlin 2.4. Sin corregirlo, la compilación
falla con *«Module was compiled with an incompatible version of Kotlin. The binary version of its
metadata is 2.4.0, expected version is 2.2.0»*. La corrección es poner un Kotlin más nuevo en el
classpath del proyecto, en el `build.gradle.kts` de la raíz, **sin aplicarlo** en `app/` (AGP ya
compila Kotlin por su cuenta y aplicar el plugin ahí da otro error):

```kotlin
// gradle/libs.versions.toml
kotlin = "2.4.21"
kotlin-android = { id = "org.jetbrains.kotlin.android", version.ref = "kotlin" }

// build.gradle.kts de la raíz
alias(libs.plugins.kotlin.android) apply false
```

Verificado el 2 de diciembre de 2026: con esto `assembleDebug` y `lintDebug` terminan sin errores.

---

## 4. Fase 2 · Interacción

> Lección 7: *Snackbar, Activities, Android Intent, Alert Dialog and Android Notifications*
> Práctica 9

### 4.1 Punto de partida

Al cierre de la Fase 1 el proyecto tiene las nueve pantallas maquetadas con layouts XML,
recursos externalizados, menús y navegación básica con `startActivity()`. Lo que no hace:

- Los botones no dan retroalimentación de ningún tipo.
- Las pantallas no se pasan información: cada una muestra datos quemados en el XML.
- No hay confirmación antes de acciones que afectan a otros usuarios.
- La aplicación no puede avisar nada cuando el usuario ya no la está viendo.

### 4.2 Alcance

| Tema | Qué se implementa en MiLugar |
|---|---|
| `Snackbar` | Retroalimentación en login, selección de lugar, confirmación, vehículos y perfil. |
| Ciclo de vida | `MapaActivity` instrumentada con los seis callbacks más `onRestart`. |
| `Intent` explícito | Se formaliza y se centralizan las claves. |
| `putExtra` / `getStringExtra` | De `SeleccionLugarActivity` a `ConfirmacionActivity`. |
| `AlertDialog` | Confirmar apartado, eliminar vehículo y cerrar sesión. |
| Notificaciones y canal | Aviso de reserva confirmada que abre el comprobante. |

No entra: fecha y hora reales (Fase 3), elegir vehículo (Fase 4), persistencia (Fase 5).

### 4.3 Archivos nuevos

```
com.escom.milugar/
└── util/
    ├── Extras.kt          ← claves de los intents (D2.3)
    └── Notificaciones.kt  ← canal, permiso y construcción del aviso (D2.8)
```

### 4.4 Lotes

#### Lote 2.0 · Preparación

> Lee `CLAUDE.md` y `FASES.md`. Prepara el proyecto para la Fase 2 sin tocar todavía ninguna
> pantalla: 1) verifica que `com.google.android.material:material` esté en las dependencias y que
> `Theme.MiLugar` herede de un tema de Material; 2) crea `util/Extras.kt` con el objeto `Extras`
> tal como está en `D2.3`; 3) crea `util/Notificaciones.kt` con el objeto `Notificaciones` y sus
> constantes de `D2.8`, por ahora sin lógica; 4) declara el permiso `POST_NOTIFICATIONS` en el
> `AndroidManifest.xml` (el permiso `INTERNET` **no** va todavía: entra en el Lote 3.0); 5) agrega
> a `strings.xml` los textos de mensajes y diálogos que se van a necesitar, con los prefijos de
> `D0.4`. No modifiques ninguna Activity.

**Verificar:** compila y la aplicación corre igual que al cierre de la Fase 1.

#### Lote 2.1 · Snackbars

> Agrega la retroalimentación con `Snackbar` respetando `D2.2` y `D0.3`. Los `Toast` de la
> Fase 1 en esas pantallas se **sustituyen**, no conviven con el Snackbar.
>
> - `LoginActivity`: campos vacíos, «Ingresa tu usuario y tu contraseña». Ya que se toca esta
>   pantalla, migra el `android:onClick` de Crear cuenta a `setOnClickListener` (`D0.2`). El
>   mensaje «Usuario o contraseña incorrectos» todavía no aplica, porque la Fase 1 acepta
>   cualquier credencial que no esté vacía; se agrega con el login real del Lote 5.2.
> - `SeleccionLugarActivity` (el `RadioGroup` de la Fase 1): si se pulsa Apartar sin elegir lugar,
>   «Selecciona un lugar disponible». El mensaje «Ese lugar ya está apartado» se agrega en la
>   Fase 4: en el `RadioGroup` el lugar ocupado está deshabilitado y no se puede elegir.
> - `ConfirmacionActivity`: al entrar, «Tu lugar quedó apartado» con acción «OK» y
>   `setActionTextColor` usando `R.color.blue_action`.
> - `VehiculosActivity`: al eliminar, «Vehículo eliminado» con acción «DESHACER» que lo restaura.
> - `PerfilActivity`: al guardar, «Cambios guardados».
>
> **Aviso sobre las dos últimas.** Hoy `VehiculosActivity` muestra un único vehículo fijo en el
> XML y no tiene botón de eliminar, y `PerfilActivity` no tiene nada que guardar porque Editar
> perfil es un «Próximamente». Para el Snackbar de vehículos basta con agregar un botón de
> eliminar a la tarjeta existente que la oculte con `GONE`, y que DESHACER la vuelva a
> `VISIBLE`. El de perfil se queda pendiente hasta que exista Editar perfil (sección 10).
>
> No cambies layouts salvo que falte un `id` o el botón de eliminar.

**Verificar:** los mensajes aparecen y «DESHACER» realmente restaura el vehículo.

#### Lote 2.2 · Ciclo de vida

> Instrumenta `MapaActivity` con `onCreate`, `onStart`, `onResume`, `onPause`, `onStop`,
> `onRestart` y `onDestroy`. En cada uno escribe una línea con `Log.d` usando la constante
> `TAG = "CicloVida"`. Respeta `D2.1`.
>
> Además del registro, dales un uso real a dos callbacks:
>
> - En `MapaActivity.onRestart()`, vuelve a pintar los estados de los lugares. Para eso, mueve
>   los colores de los puntos a un arreglo estático de estados y crea una función
>   `pintarLugares()` que asigne `dot_disponible`, `dot_ocupado` o `dot_seleccionado` a cada
>   `View`. Llámala desde `onCreate()` y desde `onRestart()`. Los datos siguen siendo estáticos;
>   lo que se demuestra es el momento en que se repinta.
> - En `SeleccionLugarActivity.onRestart()`, limpia la selección con `rgLugares.clearCheck()`.
>   Así, al volver con atrás desde la confirmación, no queda marcado un lugar que ya se apartó.
>
> `MapaActivity.onPause()` sólo registra el log. El mapa es informativo y no guarda ninguna
> selección (pendiente #4 de `CLAUDE.md`).
>
> **No toques el cierre de sesión.** `cerrarSesion()` en `NavegacionInferior.kt` ya abre
> `LoginActivity` con `FLAG_ACTIVITY_NEW_TASK or FLAG_ACTIVITY_CLEAR_TASK`, que vacía la pila.
> No lo cambies por `FLAG_ACTIVITY_CLEAR_TOP`: como `LoginActivity` ya se cerró con `finish()`, esa
> bandera dejaría el menú en la pila y atrás regresaría a la sesión cerrada.

**Verificar:** en Logcat, filtrando por `CicloVida`, al abrir el mapa salen
`onCreate → onStart → onResume`; al entrar a reservar, `onPause → onStop`; al volver con atrás,
`onRestart → onStart → onResume`.

#### Lote 2.3 · Paso de datos

> Conecta `SeleccionLugarActivity` con `ConfirmacionActivity` mandando los datos por el `Intent`.
> En la Fase 2 la lista de cajones es el `RadioGroup` de la propia `SeleccionLugarActivity`. Usa
> **exclusivamente** las claves de `Extras` (`D2.3`).
>
> Antes, ajusta los textos de los `RadioButton` al formato de clave acordado en el Lote 0:
> «Lugar A-01» a «Lugar A-05», con A-03 ocupado. Los IDs `rbLugarA1` a `rbLugarA5` se quedan.
>
> Se mandan: lugar, placa del vehículo principal, fecha y hora. Fecha y hora son constantes por
> ahora: déjalas marcadas con `// TODO Fase 3: viene del DatePicker/TimePicker`. **Nivel y zona no
> se mandan todavía**, porque el `RadioGroup` no tiene esos datos. Llegan en la Fase 4 con el
> modelo `Cajon`, y ahí se usan `Extras.NIVEL` y `Extras.ZONA`.
>
> En el destino recupera los valores en `onCreate()` y píntalos. Si alguno llega nulo, muestra un
> guion y registra un `Log.w`, para que el dato faltante se note.
>
> Genera un folio con formato `MLG-AAAA-NNNN` y mándalo en `Extras.FOLIO`.

**Verificar:** el cajón elegido es el que aparece en la confirmación, y cambia si se elige otro.

#### Lote 2.4 · AlertDialog

> Agrega los diálogos con `androidx.appcompat.app.AlertDialog` (`D2.7`). Los tres usan
> `setTitle`, `setMessage` y botones desde `strings.xml`.
>
> - Al pulsar Apartar: «Confirmar apartado», con el lugar en el mensaje. Positivo «Sí» navega a
>   `ConfirmacionActivity` y lanza la notificación del Lote 2.5. Negativo «No» muestra Snackbar
>   «No se apartó el lugar». Neutral «Recordar después» recibe `null`.
> - `VehiculosActivity`, al eliminar: «¿Eliminar este vehículo?» con Sí y No. Sólo elimina en el
>   positivo, y ahí dispara el Snackbar con DESHACER.
> - `PerfilActivity`, al cerrar sesión: «¿Cerrar sesión?» con Sí y No.
>
> Sólo puede haber un botón de cada tipo por diálogo.

**Verificar:** el flujo de apartado ya no avanza sin pasar por el diálogo.

#### Lote 2.5 · Notificaciones

> Implementa la notificación en `util/Notificaciones.kt` respetando `D2.4`, `D2.5`, `D2.6` y
> `D2.8`.
>
> `crearCanal(context)` registra el canal `CANAL_RESERVAS` con `IMPORTANCE_DEFAULT`, descripción,
> luces y vibración. `notificarReserva(activity, lugar, horario, folio)`:
> 1. verifica el permiso `POST_NOTIFICATIONS` en API 33+ y lo pide si falta;
> 2. crea el canal **antes** de notificar;
> 3. construye un `Intent` a `ConfirmacionActivity` con
>    `FLAG_ACTIVITY_NEW_TASK or FLAG_ACTIVITY_CLEAR_TASK` y los extras;
> 4. lo envuelve en un `PendingIntent` con `FLAG_IMMUTABLE`;
> 5. arma la notificación con `setSmallIcon(R.drawable.ic_bell)`, `setContentTitle`, `setContentText`,
>    `setContentIntent` y `setAutoCancel(true)`;
> 6. la manda con `notify(ID_RESERVA_CONFIRMADA, notificacion)`.
>
> Llámala desde el botón positivo del diálogo de apartado. Si el permiso está denegado, la
> reserva continúa y sólo se registra un `Log.w`.

**Verificar:** aparece el icono en la barra de estado y al tocar la notificación se abre la
confirmación con el folio correcto.

#### Lote 2.6 · Cierre

> Revisa el código de la Fase 2: ningún texto fuera de `strings.xml`, ningún color fuera de
> `colors.xml`, ninguna clave de extra fuera de `Extras`, ningún `android:onClick` en los layouts
> y ningún `Log.d` fuera de la etiqueta `CicloVida`. Los `Log.w` de los Lotes 2.3 y 2.5, el del
> dato nulo y el del permiso negado, se quedan: avisan de fallas reales, no son depuración. Corre
> `Analyze → Inspect Code` y corrige los avisos de constraints y de recursos sin usar.

### 4.5 Checklist de pruebas

Probar en una imagen con **API 30** y otra con **API 33 o superior**, porque el permiso de
notificaciones se comporta distinto.

| # | Caso | Resultado esperado |
|---|---|---|
| 1 | Login con campos vacíos | Snackbar pidiendo usuario y contraseña |
| 2 | Apartar sin elegir lugar | Snackbar «Selecciona un lugar disponible» |
| 3 | Abrir el mapa | Logcat: `onCreate → onStart → onResume` |
| 4 | Entrar a reservar y volver con atrás | Logcat: `onPause → onStop → onRestart → onStart → onResume` |
| 5 | Elegir A-02 y apartar | El diálogo nombra A-02 (A-03 está ocupado y no se puede elegir) |
| 6 | Diálogo, «Sí» | Confirmación correcta más notificación |
| 7 | Diálogo, «No» | Snackbar «No se apartó el lugar», sin notificación |
| 8 | Diálogo, «Recordar después» | Sólo cierra el diálogo |
| 9 | Tocar la notificación | Abre la confirmación con el folio correcto |
| 10 | Eliminar vehículo y DESHACER | El vehículo vuelve a la lista |
| 11 | Cerrar sesión | Vuelve al login y atrás no regresa al perfil |
| 12 | API 33+ con permiso denegado | La reserva se registra, sin notificación ni cierre |

---

## 5. Fase 3 · Widgets

> Lección 8: *Android Widgets* · Práctica 10

### 5.1 Punto de partida

La aplicación ya responde y navega, pero la pantalla de confirmación muestra una fecha y un
horario que el usuario nunca eligió: son constantes marcadas con el `TODO` del Lote 2.3. Esta
fase cierra esa deuda.

### 5.2 Alcance

| Widget | Dónde se aplica | Para qué |
|---|---|---|
| `ProgressBar` horizontal | Lista de cajones | Avance de la búsqueda |
| `ProgressBar` circular | Lista de cajones | Carga de Firestore (`pbCargando`); la fila de sincronización se quitó en el C.0 de `FASES2.md` |
| `SeekBar` | `FechaHoraActivity` | Duración de la reserva, 1 a 8 horas |
| `DatePickerDialog` | `FechaHoraActivity` | Día de la reserva |
| `TimePickerDialog` | `FechaHoraActivity` | Hora de entrada |
| `CalendarView` | `FechaHoraActivity` | Mes completo, limitado al semestre |
| `RatingBar` | `CalificacionActivity` | Calificar el servicio |
| `WebView` | `ReglamentoActivity` | Reglamento de estacionamiento |
| `VideoView` | `TutorialActivity` | Tutorial de uso |
| `TextureView` | `PlacaActivity` | Vista previa de la cámara |

### 5.3 Archivos nuevos

```
com.escom.milugar/
├── FechaHoraActivity.kt
├── CalificacionActivity.kt
├── ReglamentoActivity.kt
├── TutorialActivity.kt
└── PlacaActivity.kt

res/
├── layout/activity_fecha_hora.xml
├── layout/activity_calificacion.xml
├── layout/activity_reglamento.xml
├── layout/activity_tutorial.xml
├── layout/activity_placa.xml
└── raw/tutorial_milugar.mp4      ← nombre en minúsculas (D3.8)
```

### 5.4 Lotes

#### Lote 3.0 · Preparación

> Lee `CLAUDE.md` y `FASES.md`. Crea las cinco Activities nuevas de la sección 5.3 con sus
> layouts, declaradas en el `AndroidManifest.xml`, cada una con su barra superior y botón de
> regreso, pero **vacías de lógica**. La barra superior es una `androidx.appcompat.widget.Toolbar`
> con el estilo `MiLugar.BarraSuperior`, registrada con `setSupportActionBar()` (`D0.5`), igual que
> en las pantallas existentes. Declara el permiso `INTERNET` en el manifiesto; lo necesita el
> `WebView` del Lote 3.6 (ver la excepción de la sección 2.1). Crea el directorio `res/raw` y deja ahí un archivo de video
> de prueba llamado `tutorial_milugar.mp4`. Agrega a `strings.xml` los textos que van a necesitar.
> No toques todavía las pantallas existentes.

**Verificar:** las cinco pantallas abren desde un acceso temporal y no truenan.

> **Acceso temporal elegido por el equipo:** como el lote no permite tocar las pantallas existentes,
> las cinco Activities se declararon con `android:exported="true"` y un comentario `TEMPORAL` en el
> manifiesto. Se abren con `adb shell am start -n com.escom.milugar/.FechaHoraActivity` (y así cada
> una), o desde Android Studio con *Run → Edit Configurations → Launch: Specified Activity*. El
> Lote 3.9 las regresa a `"false"`.

#### Lote 3.1 · ProgressBar

> Implementa los dos modos del `ProgressBar` en `SeleccionLugarActivity`, que es donde vive la
> lista de cajones (en la Fase 3 sigue siendo el `RadioGroup`), respetando
> `D3.1` y `D3.2`.
>
> Horizontal con `max="100"`: al pulsar «Buscar cajones» arranca un `Thread` con un `Runnable`
> que avanza de 10 en 10 con `Thread.sleep(500)`. Todas las actualizaciones de interfaz van
> dentro de `runOnUiThread { }`, incluido el `TextView` que muestra el porcentaje. Al llegar a
> 100 la barra pasa a `INVISIBLE` y se muestra la lista.
>
> Circular con `android:indeterminate="true"` para la sincronización, con un botón CANCELAR que
> lo pone en `GONE`.
>
> Fija la orientación de esa pantalla a `portrait` en el manifiesto: al girar, la Activity se
> recrea y el hilo sigue corriendo contra vistas que ya no existen. El manejo de estado no se ha
> visto en clase.

**Verificar:** la barra avanza sin congelar la pantalla, y al terminar la lista no brinca.

#### Lote 3.2 · SeekBar

> En `FechaHoraActivity` agrega un `SeekBar` con `max="7"` para elegir de 1 a 8 horas: al valor
> leído súmale 1.
>
> Implementa los tres métodos de `OnSeekBarChangeListener`. En `onProgressChanged` actualiza el
> texto de la duración y recalcula el horario de salida. En `onStartTrackingTouch` muestra un
> texto de ayuda y en `onStopTrackingTouch` confirma la duración elegida. Usa
> `resources.getQuantityString` para que diga «1 hora» y «4 horas» correctamente.

**Verificar:** el horario estimado cambia al arrastrar y se confirma al soltar.

#### Lote 3.3 · DatePicker y TimePicker

> En `FechaHoraActivity` agrega los dos diálogos, respetando `D3.3` y `D3.4`.
>
> `DatePickerDialog` obtiene los valores iniciales de `Calendar.getInstance()`. Asigna
> `selectorFecha.datePicker.minDate = c.timeInMillis` para que no se pueda apartar en el pasado.
> `TimePickerDialog` con el último parámetro en `true`, para formato de 24 horas.
>
> Guarda los valores elegidos y mándalos por `Intent` usando `Extras.FECHA`, `Extras.HORA` y
> `Extras.HORAS`. **Elimina el `TODO Fase 3` del Lote 2.3**: la fecha y la hora ya dejan de ser
> constantes.

**Verificar:** la confirmación muestra la fecha y la hora que el usuario eligió, con el mes
correcto y las horas a dos dígitos.

#### Lote 3.4 · CalendarView

> Agrega un `CalendarView` en `FechaHoraActivity` que muestre el mes completo, con `minDate` y
> `maxDate` acotados al periodo del semestre. Respeta `D3.5`: decide si lo configuras en el XML o
> en Kotlin, pero no mezcles los dos formatos. Lee la fecha con `setOnDateChangeListener`.

**Verificar:** los días fuera del rango aparecen deshabilitados y no cambian la selección.

#### Lote 3.5 · RatingBar

> En `CalificacionActivity` agrega un `RatingBar` con `numStars="5"` y `stepSize="0.5"`,
> respetando `D3.6`. Al enviar, lee el valor con `.rating`. Si es `0f`, muestra un Snackbar
> pidiendo una calificación en lugar de registrar un cero.

**Verificar:** enviar sin tocar las estrellas no registra nada y avisa.

#### Lote 3.6 · WebView

> En `ReglamentoActivity` carga el reglamento con un `WebView`, respetando `D3.7`. Asigna
> `webViewClient = WebViewClient()`, habilita JavaScript y carga la dirección con `https`. El
> permiso `INTERNET` ya quedó declarado en el Lote 3.0.
>
> **La URL la define el equipo.** Pon la dirección real del reglamento de la ESCOM o del IPN,
> declarada en `strings.xml` como `url_reglamento`, y compruébala en el navegador antes: si no
> responde por `https`, la pantalla queda en blanco sin dar error.

**Verificar:** la página carga dentro de la aplicación y los enlaces no salen al navegador.

#### Lote 3.7 · VideoView

> En `TutorialActivity` reproduce `res/raw/tutorial_milugar.mp4` con un `VideoView` y su
> `MediaController`, respetando `D3.8`. Construye el `Uri` con
> `"android.resource://$packageName/${R.raw.tutorial_milugar}"` y llama `setAnchorView()` antes de
> `start()`.

**Verificar:** el video corre con sus controles dibujados sobre él.

#### Lote 3.8 · TextureView

> En `PlacaActivity` muestra la vista previa de la cámara con un `TextureView`, respetando `D3.9`.
> Declara el permiso `CAMERA` en el manifiesto **y** pídelo en tiempo de ejecución antes de abrir
> la cámara. Implementa los cuatro métodos de `SurfaceTextureListener`, abriendo la cámara en
> `onSurfaceTextureAvailable` y cerrándola en `onSurfaceTextureDestroyed`.
>
> Si el permiso se niega, muestra un mensaje y deja que el usuario escriba la placa a mano. No
> cierres la aplicación.

**Verificar:** en teléfono físico se pide el permiso y se ve la cámara. En el emulador la vista
queda en negro, que es el comportamiento esperado.

#### Lote 3.9 · Cierre

> Revisa toda la Fase 3: que no quede texto ni color quemado, que las cinco pantallas nuevas estén
> enlazadas desde donde corresponde y que ninguna actualización de interfaz ocurra fuera del hilo
> principal. Una vez enlazadas, regresa a `android:exported="false"` las cinco Activities que el
> Lote 3.0 dejó exportadas como acceso temporal, y borra su comentario `TEMPORAL`. Corre
> `Analyze → Inspect Code`.

### 5.5 Checklist de pruebas

| # | Caso | Resultado esperado |
|---|---|---|
| 1 | Pulsar Buscar cajones | La barra avanza de 0 a 100 en pasos de 10 |
| 2 | Esperar a que termine | La barra se oculta y aparece la lista, sin brinco |
| 3 | ~~Pulsar CANCELAR en la sincronización~~ | Se quitó en el C.0 de `FASES2.md`: la fila no estaba ligada a ninguna carga |
| 4 | Arrastrar el SeekBar al extremo | Muestra «8 horas» y recalcula el horario |
| 5 | Elegir una fecha | Se muestra con el mes correcto |
| 6 | Intentar elegir una fecha pasada | Los días anteriores están deshabilitados |
| 7 | Elegir 07:05 | Se muestra «07 : 05», no «7 : 5» |
| 8 | Tocar un día fuera del rango del CalendarView | No cambia la selección |
| 9 | Enviar sin elegir estrellas | Snackbar pidiendo una calificación |
| 10 | Abrir el reglamento | La página carga dentro de la aplicación |
| 11 | Reproducir el tutorial | El video corre con sus controles |
| 12 | Abrir registro de placa en teléfono físico | Se pide el permiso y se ve la cámara |
| 13 | Abrir registro de placa en el emulador | Pantalla en negro, sin cierre de la aplicación |
| 14 | Confirmar una reserva | La fecha y la hora son las que eligió el usuario |

---

## 6. Fase 4 · Navegación

> Lección 9: *Android Navigation Components* · Práctica 11

### 6.1 Punto de partida

La lista de cajones sigue escrita a mano: el `RadioGroup` de la Fase 1 con cinco `RadioButton`,
de A-01 a A-05, dentro de un `ScrollView`. Funciona con cinco cajones y no se sostiene con los
cerca de cien lugares reales del estacionamiento.

**En esta fase se levantan dos restricciones de alcance:** `RecyclerView` con `CardView` y
`Fragment` dejan de estar prohibidos, porque ya forman parte del temario.

### 6.2 Alcance

| Componente | Dónde se aplica | Para qué |
|---|---|---|
| Menú de opciones | `SeleccionLugarActivity` | `menu_seleccion.xml`: acciones sobre la pantalla |
| `BottomAppBar` y FAB | Layout reutilizable, pantallas post-login | Sustituye al `BottomNavigationView` |
| `RecyclerView` y `CardView` | `NivelFragment` | Lista de cajones, sustituye al `RadioGroup` |
| `SearchView` | `SeleccionLugarActivity` | Filtrar por clave o por zona |
| `TabLayout` y `ViewPager2` | `SeleccionLugarActivity` | Nivel 1, Nivel 2 y Mis reservas |
| `Spinner` | `SeleccionLugarActivity` | Elegir con qué vehículo se aparta |
| `Navigation Drawer` | `MenuPrincipalActivity` | Menú lateral con todas las secciones |

> **Las tres pantallas que se tocan son `MenuPrincipalActivity` (drawer),
> `SeleccionLugarActivity` (pestañas, lista, búsqueda y Spinner) y todos los layouts post-login
> (barra inferior). `MapaActivity` no cambia:** sigue siendo la cuadrícula `TableLayout`
> informativa que define `CLAUDE.md`.

### 6.3 Archivos nuevos

```
com.escom.milugar/
├── model/Cajon.kt
├── data/
│   ├── CajonAdapter.kt
│   └── NivelPagerAdapter.kt
└── ui/
    ├── NivelFragment.kt
    └── MisReservasFragment.kt

res/
├── layout/card_layout.xml
├── layout/fragment_nivel.xml
├── layout/fragment_mis_reservas.xml
├── layout/barra_inferior.xml      ← BottomAppBar + FAB, con <merge> (Lote 4.2)
├── layout/nav_header.xml
├── menu/menu_seleccion.xml        ← acciones de la selección de lugar (Lote 4.1)
├── menu/menu_buscar.xml           ← el SearchView
├── menu/menu_bottom_app_bar.xml   ← sustituye a bottom_nav.xml
└── menu/menu_drawer.xml
```

Dependencias nuevas, declaradas en `gradle/libs.versions.toml` (`D0.7`) y consumidas desde el
`build.gradle.kts` del módulo:

```toml
[versions]
cardview = "1.0.0"
recyclerview = "1.3.2"

[libraries]
androidx-cardview = { group = "androidx.cardview", name = "cardview", version.ref = "cardview" }
androidx-recyclerview = { group = "androidx.recyclerview", name = "recyclerview", version.ref = "recyclerview" }
```

```kotlin
implementation(libs.androidx.cardview)
implementation(libs.androidx.recyclerview)
```

### 6.4 Jerarquía de navegación

La aplicación queda con cuatro mecanismos de navegación al mismo tiempo. Desde la Fase 1 venía
señalado que el menú principal y la barra inferior se traslapaban en casi todas sus opciones.
Para no repetir ese error, el reparto es el siguiente y **no debe mezclarse**:

| Mecanismo | Qué contiene |
|---|---|
| Navigation Drawer | Todas las secciones, incluidas las que se usan poco: reglamento, tutorial, contáctanos y cerrar sesión. |
| BottomAppBar y FAB | Sólo los cuatro accesos más frecuentes, más la acción principal de apartar. |
| TabLayout | Nada de navegación global. Sólo subdivide el contenido del mapa. |
| Menú de opciones | Acciones sobre la pantalla actual, no destinos. |

Ningún destino aparece en dos lugares con el mismo peso: el drawer es la lista completa y la
barra inferior es un atajo a lo más usado.

### 6.5 Lotes

#### Lote 4.0 · Preparación

> Lee `CLAUDE.md` y `FASES.md`. Agrega las dependencias de `recyclerview` y `cardview` al
> catálogo de versiones y al `build.gradle.kts` del módulo, como indica la sección 6.3 (`D0.7`), y
> sincroniza. Crea los paquetes `model`, `data` y `ui`. Crea `model/Cajon.kt` como `data class`
> con `clave: String`, `nivel: Int`, `zona: String` y `disponible: Boolean`, todas `val`.
>
> Crea en `data/` un objeto `CajonesDemo` que genere cien cajones para poder probar el
> desplazamiento:
>
> - Nivel 1: serie A, de `A-01` a `A-50`. Nivel 2: serie B, de `B-01` a `B-50`. La clave usa el
>   formato acordado en el Lote 0: letra, guion y dos dígitos.
> - Zonas repartidas entre «Área de alumnos», «Área de docentes» y «Área de visitas». Llevan
>   acento a propósito, para probar `D4.4`.
> - Algunos cajones ocupados. A-03 debe quedar ocupado, para que coincida con el `RadioGroup` de
>   las fases anteriores.
>
> No toques todavía ninguna pantalla.

**Verificar:** compila y la aplicación corre igual que al cierre de la Fase 3.

#### Lote 4.1 · Menú de opciones

> Primero, respeta `D0.5`: si `SeleccionLugarActivity` no tiene una
> `androidx.appcompat.widget.Toolbar` en su layout, agrégala y regístrala con
> `setSupportActionBar()`. Sin eso el menú no aparece y no da error.
>
> Crea `res/menu/menu_seleccion.xml` con tres **acciones sobre la pantalla**, no destinos
> (tabla 6.4): «Actualizar lista», que vuelve a correr la búsqueda del Lote 3.1; «Elegir fecha y
> hora», que abre `FechaHoraActivity` igual que su botón; y «Limpiar selección», que quita el
> lugar elegido. En `SeleccionLugarActivity` sobrescribe `onCreateOptionsMenu()` para inflarlo y
> `onOptionsItemSelected()` para atenderlo con un `when` sobre `item.itemId`. Cada rama devuelve
> `true`; sólo la rama `else` devuelve `super.onOptionsItemSelected(item)`.
>
> `menu_principal.xml` **no se amplía**: es el menú de opciones de `MenuPrincipalActivity` y sigue
> con Notificaciones y Cerrar sesión.

> **Por qué cambió este lote (decisión del 29 de noviembre de 2026).** La versión original
> ampliaba el menú con Reglamento, Tutorial y Acerca de. Eso contradecía la tabla 6.4: el menú de
> opciones lleva acciones, no destinos. Además, Reglamento y Tutorial ya están en el menú
> principal desde el Lote 3.9 e irían otra vez en el drawer del Lote 4.7, y «Acerca de» no tiene
> pantalla. Si el reporte de la Práctica 11 describe la versión original, se ajusta el reporte, no
> el código (sección 11).

**Verificar:** el icono de tres puntos despliega las tres opciones y cada una funciona.

#### Lote 4.2 · Bottom AppBar y FAB

> **Esto sustituye al `BottomNavigationView` de la Fase 1, no convive con él.** Hoy los layouts
> post-login insertan la barra con `<include layout="@layout/bottom_nav" />`; hay que quitar ese
> include de todos y poner la barra nueva en su lugar.
>
> Crea `res/menu/menu_bottom_app_bar.xml` con los mismos cuatro destinos que tenía
> `bottom_nav.xml` (Inicio, Mapa, Vehículos, Perfil) y **los mismos iconos que ya existen**:
> `ic_inicio`, `ic_mapa`, `ic_vehiculo` (en singular) e `ic_perfil`. No crees vectores nuevos
> (`D0.6`). Crea un layout reutilizable con la barra, para no repetirla pantalla por pantalla.
>
> Adapta `configurarNavegacionInferior()` de `NavegacionInferior.kt` para que reciba la
> `BottomAppBar` en lugar del `BottomNavigationView`, en vez de duplicar la lógica en cada
> pantalla. La `BottomAppBar` no resalta el elemento actual: quita el parámetro `itemActual` si
> deja de tener sentido.
>
> En cada pantalla post-login, el contenedor raíz pasa a ser un
> `androidx.coordinatorlayout.widget.CoordinatorLayout` (`D4.1`). Dentro va la `BottomAppBar` con
> `app:menu="@menu/menu_bottom_app_bar"` y un `FloatingActionButton` anclado con
> `app:layout_anchor` (`D4.2`), con su `contentDescription` desde `strings.xml`. El FAB abre
> `SeleccionLugarActivity`.
>
> Cuando termines, borra `res/layout/bottom_nav.xml` y `res/menu/bottom_nav.xml` si ya no los usa
> nadie.

**Verificar:** el FAB queda anclado a la barra y sigue ahí al girar el teléfono.

> **El FAB va al extremo derecho, no al centro** (`fabAlignmentMode="end"`, decisión del cierre de
> la Fase 4). Con cuatro destinos y el FAB al centro, los iconos del menú se enciman con él en
> pantallas angostas; con el FAB al extremo, la `BottomAppBar` coloca el menú a la izquierda.

#### Lote 4.3 · RecyclerView y CardView

> Sustituye la lista estática de cajones por un `RecyclerView`, respetando `D4.5` y `D4.10`.
>
> 1. `res/layout/card_layout.xml`: un `CardView` con `cardCornerRadius`, `cardElevation`,
>    `cardPreventCornerOverlap` y `layout_marginBottom`, y dentro un `ConstraintLayout` con
>    `ivCajon`, `tvClave`, `tvUbicacion` y `tvEstado`. Altura en `wrap_content`.
> 2. `data/CajonAdapter.kt`: hereda de `RecyclerView.Adapter`, con una clase interna
>    `CajonViewHolder` que guarda las referencias a las cuatro vistas. Implementa
>    `getItemCount()`, `onCreateViewHolder()` y `onBindViewHolder()`. El estado libre u ocupado
>    cambia el texto y el fondo desde recursos.
> 3. El adaptador recibe por constructor una función `alTocar: (Cajon) -> Unit`, de modo que no
>    conozca ninguna Activity. Quien lo crea decide qué pasa al tocar una tarjeta.
> 4. En el fragment, asigna `LinearLayoutManager` y el adaptador. El fragment vive **dentro** de
>    `SeleccionLugarActivity` (Lote 4.5), así que tocar una tarjeta no abre ninguna Activity:
>    marca ese cajón como el elegido. El fragment se lo entrega a la Activity llamando a un
>    método público, `(requireActivity() as SeleccionLugarActivity).elegirCajon(cajon)`. La
>    Activity guarda el cajón, muestra cuál está elegido, y su botón Apartar usa esa selección
>    para el diálogo y para los extras (`Extras.LUGAR`, `Extras.NIVEL`, `Extras.ZONA`). Si el
>    cajón está ocupado, muestra el Snackbar «Ese lugar ya está apartado» del Lote 2.1.
>
> Borra el `RadioGroup` con los lugares A-01 a A-05 del layout de `SeleccionLugarActivity`: no debe
> quedar conviviendo con el `RecyclerView`. Quita también el `clearCheck()` del Lote 2.2: ahora
> `onRestart()` limpia el cajón elegido. «Limpiar selección» del menú (Lote 4.1) y «Actualizar
> lista» también pasan a operar sobre el cajón elegido y la lista nueva.

**Verificar:** la lista de cien cajones se desplaza sin saltos, y tocar una tarjeta la marca como
elegida. Al apartar, el diálogo y la confirmación muestran esa clave.

#### Lote 4.4 · SearchView

> Crea `res/menu/menu_buscar.xml` con un `SearchView` como elemento de menú, usando
> `app:actionViewClass="androidx.appcompat.widget.SearchView"` y
> `app:showAsAction="always|collapseActionView"`. Respeta `D4.3` al importar.
>
> Mantén dos listas: una completa y otra visible, que es la que ve el adaptador. En
> `onQueryTextChange()` vacía la visible, recorre la completa y agrega los que coincidan por clave
> o por zona. Implementa la función `normalizar()` de `D4.4` y úsala en los dos lados de la
> comparación. Muestra cuántos resultados quedaron.

**Verificar:** buscar «B-0» deja sólo B-01 a B-09, «area» sin acento encuentra los cajones de
«Área de…», y borrar el texto restaura la lista completa.

#### Lote 4.5 · TabLayout y ViewPager2

> Agrega `TabLayout` y `ViewPager2` a `SeleccionLugarActivity`, debajo de la Toolbar, con tres
> pestañas: Nivel 1, Nivel 2 y Mis reservas.
>
> `ui/NivelFragment.kt` recibe el nivel por `Bundle` mediante un `companion object` con una
> función `nuevo(nivel: Int)` (`D4.7`); no uses el constructor. Las dos pestañas de niveles usan
> el **mismo** fragment con argumento distinto. `ui/MisReservasFragment.kt` por ahora muestra una
> lista vacía con un mensaje.
>
> `data/NivelPagerAdapter.kt` hereda de `FragmentStateAdapter` e implementa `getItemCount()` y
> `createFragment()`. Enlaza todo con `TabLayoutMediator`, asignando el título de cada pestaña, y
> **no olvides `.attach()`** (`D4.6`).

**Verificar:** las pestañas tienen título, cambian el contenido al tocarlas y también al deslizar.

#### Lote 4.6 · Spinner de vehículos

> En `SeleccionLugarActivity` agrega un `Spinner` con los vehículos registrados, respetando `D4.8`.
> Hoy `VehiculosActivity` sólo muestra un vehículo fijo en el XML. Para que el Spinner tenga qué
> elegir, declara en `strings.xml` un `string-array` llamado `vehiculos_demo` con al menos dos
> placas; la primera es la de `vehiculo_placas`. Hasta la Fase 5 los datos siguen siendo
> estáticos. Cárgalo con un `ArrayAdapter` usando `android.R.layout.simple_spinner_item` y
> `setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)`.
>
> Implementa `OnItemSelectedListener`: en `onItemSelected` guarda el vehículo con
> `parent?.getItemAtPosition(position).toString()`, y deja `onNothingSelected` vacío, nunca con
> `TODO()`.
>
> Manda el vehículo elegido en `Extras.PLACA`. **Esto cierra la deuda de la Fase 2**: la reserva
> deja de usar siempre la placa del vehículo principal.

**Verificar:** confirmar sin tocar el Spinner toma el primer vehículo, y elegir otro cambia el
dato en la confirmación.

#### Lote 4.7 · Navigation Drawer

> Convierte el layout de `MenuPrincipalActivity` para que su raíz sea un `DrawerLayout` con dos
> hijos: el contenido actual y un `NavigationView` con `android:layout_gravity="start"`,
> `app:headerLayout="@layout/nav_header"` y `app:menu="@menu/menu_drawer"`.
>
> Enlaza el icono con `ActionBarDrawerToggle` y llama `syncState()`. En
> `setNavigationItemSelectedListener` navega con `Intent` y cierra el panel con
> `closeDrawer(GravityCompat.START)`. Sobrescribe el botón de atrás para que primero cierre el
> drawer (`D4.9`).
>
> Reparte los destinos según la tabla de la sección 6.4. No dupliques destinos entre el drawer y
> la barra inferior. Contáctanos no tiene pantalla (sección 10): en el drawer sigue llamando a
> `mostrarProximamente()`. Cerrar sesión llama a la `cerrarSesion()` que ya existe, envuelta en el
> diálogo del Lote 2.4.
>
> `MenuPrincipalActivity` ya tiene `Toolbar` (`tbMenu`) registrada con `setSupportActionBar()`, y
> el `ActionBarDrawerToggle` se engancha a ella (`D0.5`).

**Verificar:** el drawer abre deslizando desde el borde, al elegir una sección se cierra solo, y
el botón de atrás con el panel abierto lo cierra en lugar de salir.

#### Lote 4.8 · Cierre

> Revisa toda la Fase 4: ningún texto quemado, ninguna clave de extra fuera de `Extras`, ningún
> `android:onClick`, y que no quede rastro de la lista estática de cajones. Verifica que el
> adaptador no importe ninguna Activity. Corre `Analyze → Inspect Code`.

### 6.6 Checklist de pruebas

| # | Caso | Resultado esperado |
|---|---|---|
| 1 | Abrir el menú de tres puntos | Se muestran «Actualizar lista», «Elegir fecha y hora» y «Limpiar selección» |
| 2 | Pulsar el FAB | Abre la pantalla de nueva reserva |
| 3 | Girar el teléfono | El FAB sigue anclado a la barra |
| 4 | Desplazar la lista de 100 cajones | Scroll fluido, sin saltos |
| 5 | Tocar una tarjeta y apartar | El diálogo y la confirmación muestran esa clave |
| 6 | Buscar «B-0» | Quedan sólo B-01 a B-09 |
| 7 | Buscar «area» sin acento | Aparecen los cajones de «Área de…» |
| 8 | Buscar «docentes» | Filtra también por zona |
| 9 | Borrar el texto de búsqueda | Se restaura la lista completa |
| 10 | Tocar la pestaña Nivel 2 | Cambia el contenido y la pestaña activa |
| 11 | Deslizar sobre el contenido | La pestaña activa cambia sola |
| 12 | Abrir el Spinner | Se despliegan los vehículos registrados |
| 13 | Confirmar sin tocar el Spinner | Toma el primer vehículo |
| 14 | Abrir el drawer y elegir una sección | Navega y el panel se cierra |
| 15 | Atrás con el drawer abierto | Cierra el panel, no sale |

---

## 7. Fase 5 · Firebase

> Lección 10: *Firebase Authentication and Database* · Práctica 12

### 7.1 Punto de partida

La aplicación se ve y se mueve bien, pero nada se guarda: reservas, vehículos y hasta la cuenta
viven en memoria. El inicio de sesión acepta cualquier usuario y contraseña que no estén vacíos.

**En esta fase se levanta la última restricción de alcance:** la aplicación puede acceder a la red
y dejar de usar datos estáticos.

### 7.2 Alcance

| Servicio | Dónde se aplica | Qué resuelve |
|---|---|---|
| Firebase Authentication | `CrearCuentaActivity`, `LoginActivity` | Cuentas reales de alumno |
| `signOut()` | Drawer de `MenuPrincipalActivity` y `PerfilActivity` | Cerrar sesión de verdad |
| Realtime Database | `AuthRepository` | Perfil: nombre, boleta, correo y carrera |
| Cloud Firestore | `ReservaRepository` | Reservas que sobreviven al cierre |
| Reglas de seguridad | Consola de Firebase | Que cada alumno vea sólo lo suyo |

### 7.3 Archivos nuevos

```
app/google-services.json          ← dentro de app/, no en la raíz (D5.2)

com.escom.milugar/
├── CrearCuentaActivity.kt
├── BienvenidaActivity.kt
├── data/
│   ├── AuthRepository.kt
│   ├── ReservaRepository.kt
│   └── ReservaAdapter.kt           ← tarjetas de Mis reservas (Lote 5.5)
├── util/
│   └── ErroresFirebase.kt          ← mensaje para el permiso denegado (Lote 5.6)
└── model/
    ├── Usuario.kt
    └── Reserva.kt

res/layout/
├── activity_crear_cuenta.xml
├── activity_bienvenida.xml
└── card_reserva.xml
```

### 7.4 Lotes

#### Lote 5.0 · Configuración

> **Este lote tiene una parte manual que Claude Code no puede hacer.** El alumno debe:
> 1. crear el proyecto `milugar-escom` en console.firebase.google.com, sin Google Analytics;
> 2. registrar la app de Android con el paquete `com.escom.milugar`, exactamente así (`D5.1`);
> 3. descargar `google-services.json` y colocarlo en la carpeta `app/` (`D5.2`);
> 4. habilitar el proveedor Correo electrónico y contraseña en Authentication;
> 5. crear la Realtime Database y la base de Cloud Firestore;
> 6. crear un emulador con una imagen que incluya Google Play (`D5.4`).
>
> Una vez hecho eso, el prompt para Claude Code es:
>
> > Agrega el plugin `com.google.gms:google-services` al `build.gradle` del proyecto y el id
> > `com.google.gms.google-services` al del módulo, los dos a través del catálogo de versiones
> > (`D0.7`). En las dependencias del módulo declara el BoM de Firebase y, sin número de versión y
> > **sin sufijo `-ktx`**, `firebase-auth`, `firebase-database` y `firebase-firestore` (`D5.3`).
> > Verifica que el permiso `INTERNET` esté en el manifiesto; debería estar desde el Lote 3.0.
> > Crea `model/Usuario.kt` y `model/Reserva.kt` como `data class` con **valores predeterminados
> > en todas sus propiedades** (`D5.5`). Crea `data/AuthRepository.kt` y
> > `data/ReservaRepository.kt` vacíos, con la instancia de Firebase ya obtenida. No toques
> > todavía ninguna pantalla.

**Verificar:** compila, sincroniza y la aplicación arranca sin errores de Firebase en Logcat.

#### Lote 5.1 · Registro de cuenta

> Crea `CrearCuentaActivity` con su layout: nombre completo, boleta, correo institucional y
> contraseña, más el botón de crear cuenta. Enlázala desde el botón Crear cuenta de
> `LoginActivity`, que hoy muestra «Próximamente». Si ese botón todavía usa `android:onClick`,
> mígralo a `setOnClickListener` (`D0.2`).
>
> Valida **antes** de llamar a Firebase: campos vacíos y que el correo termine en
> `@alumno.ipn.mx` o en `@ipn.mx`, porque la app también es para docentes y personal. Son dos
> comprobaciones con `endsWith`: `@ipn.mx` no cubre a `@alumno.ipn.mx`, porque antes de `ipn.mx`
> va un punto y no una arroba. Usa `trim()` en todos los campos, porque un espacio hace que
> Firebase lo tome como una cuenta distinta. Actualiza el hint de `etUsuario` en Login, que dice
> `usuario@escom.ipn.mx`, a un dominio válido.
>
> Llama `auth.createUserWithEmailAndPassword(correo, password)` con
> `addOnCompleteListener`. Si `isSuccessful`, guarda el perfil (Lote 5.3) y abre
> `BienvenidaActivity` con `finish()`. Si no, muestra un mensaje concreto según el tipo de
> excepción: `FirebaseAuthWeakPasswordException`, `FirebaseAuthInvalidCredentialsException` y
> `FirebaseAuthUserCollisionException`, con un mensaje genérico en el `else`. Todos los textos
> desde `strings.xml`.
>
> Crea también `BienvenidaActivity`, que confirma el registro y lleva a `MenuPrincipalActivity`.

**Verificar:** la cuenta aparece en la pestaña Users de la consola, y una contraseña de tres
caracteres produce el mensaje del mínimo de seis.

#### Lote 5.2 · Inicio y cierre de sesión

> Sustituye el login simulado de `LoginActivity` por
> `auth.signInWithEmailAndPassword(correo, password)` con `addOnCompleteListener`. Si funciona,
> abre `MenuPrincipalActivity` y llama `finish()`. Si falla, muestra **un mensaje genérico**,
> «Usuario o contraseña incorrectos», sin decir si falló el correo o la contraseña.
>
> En `onStart()` de `LoginActivity`, si `auth.currentUser != null`, salta directo a
> `MenuPrincipalActivity` y cierra la pantalla. Así la sesión persiste entre ejecuciones.
>
> Agrega `auth.signOut()` a la función `cerrarSesion()` de `NavegacionInferior.kt`. Esa función ya
> abre `LoginActivity` con `FLAG_ACTIVITY_NEW_TASK or FLAG_ACTIVITY_CLEAR_TASK`, y la usan el
> drawer y `PerfilActivity`; así basta con cambiarla en un solo lugar.

**Verificar:** cerrar y volver a abrir la aplicación entra directo al menú principal; después de
cerrar sesión, el botón de atrás sale de la aplicación.

#### Lote 5.3 · Realtime Database

> En `AuthRepository` obtén `FirebaseDatabase.getInstance()` y una referencia al nodo
> `usuarios`. Implementa `guardarPerfil(uid: String, perfil: Usuario)` usando
> `referencia.child(uid).setValue(perfil)`, **con el UID como clave del nodo** (`D5.6`), no con
> `push().key`.
>
> Implementa también `leerPerfil(uid, alRecibir, alFallar)` para `PerfilActivity`. Llama
> `guardarPerfil()` desde el registro del Lote 5.1.

**Verificar:** en la consola, el nodo `usuarios` tiene un hijo por cuenta, con el UID como clave y
los cuatro campos dentro.

#### Lote 5.4 · Firestore, escritura

> En `ReservaRepository` obtén `FirebaseFirestore.getInstance()`. Implementa
> `guardar(reserva: Reserva, alTerminar: (Boolean) -> Unit)` con
> `db.collection("reservas").document(reserva.folio).set(reserva)`, encadenando
> `addOnSuccessListener` y `addOnFailureListener` (`D5.9`).
>
> El modelo `Reserva` lleva `folio`, `uid`, `cajon`, `nivel`, `fecha`, `horaInicio`, `horas`,
> `placa` y `estado`, todos con valor predeterminado. El `uid` se toma de
> `auth.currentUser?.uid`.
>
> Llama `guardar()` desde el botón positivo del diálogo de apartado, antes de abrir la
> confirmación.

**Verificar:** apartar un cajón crea un documento en la colección `reservas` con el folio como
identificador.

#### Lote 5.5 · Firestore, lectura

> Implementa en `ReservaRepository` la función
> `misReservas(uid, alRecibir: (List<Reserva>) -> Unit, alFallar: (Exception) -> Unit)` con
> `whereEqualTo("uid", uid)` y `get()`, y ordena la lista por fecha, de la más reciente a la más
> antigua, en Kotlin. Convierte cada documento
> con `toObject(Reserva::class.java)`. Respeta `D5.7`: no intentes devolver la lista con
> `return`.
>
> En `MisReservasFragment` arma todo junto: muestra el `ProgressBar` de la Fase 3 mientras llega
> la respuesta, llena el `RecyclerView` de la Fase 4 al recibir los documentos y ocúltalo en los
> dos caminos, el de éxito y el de error. Si falla, muestra un Snackbar y no cierres la
> aplicación.

> **Por qué no `orderBy("fecha")` (cierre de la Fase 5).** Combinar `whereEqualTo` sobre `uid` con
> `orderBy` sobre `fecha` obliga a crear un índice compuesto en la consola; sin él, la consulta
> falla con `FAILED_PRECONDITION`. Además, la fecha se guarda como texto `dd/MM/yyyy`, y ordenada
> como texto queda mal porque el día va primero. Por eso el orden se hace en Kotlin, convirtiendo
> la fecha a `yyyyMMdd`.

**Verificar:** la pestaña Mis reservas muestra el progreso y luego la lista, y con otra cuenta
muestra sólo las reservas de esa cuenta.

#### Lote 5.6 · Reglas de seguridad

> **Parte manual en la consola.** Sustituye las reglas de modo de prueba (`D5.8`).
>
> Realtime Database:
>
> ```json
> {
>   "rules": {
>     "usuarios": {
>       "$uid": {
>         ".read":  "auth != null && auth.uid == $uid",
>         ".write": "auth != null && auth.uid == $uid"
>       }
>     }
>   }
> }
> ```
>
> Cloud Firestore:
>
> ```
> rules_version = '2';
> service cloud.firestore {
>   match /databases/{database}/documents {
>     match /reservas/{folio} {
>       allow read, update, delete: if request.auth != null
>                                   && request.auth.uid == resource.data.uid;
>       allow create: if request.auth != null
>                     && request.auth.uid == request.resource.data.uid;
>     }
>     match /cajones/{cajon} {
>       allow read: if request.auth != null;
>       allow write: if false;
>     }
>   }
> }
> ```
>
> Después, el prompt para Claude Code es:
>
> > Las reglas de seguridad ya están aplicadas en la consola. Revisa que la aplicación siga
> > funcionando con ellas: toda lectura y escritura debe ocurrir con sesión iniciada y usando el
> > `uid` del usuario actual. Si alguna llamada se hace antes de que haya sesión, muévela a donde
> > corresponda. Agrega el manejo del error de permiso denegado con un mensaje al usuario, sin
> > que la aplicación se cierre.

> **Corrección de las reglas de Firestore (cierre de la Fase 5).** La versión original usaba
> `resource.data.uid` también para escribir. Al crear un documento nuevo, `resource` todavía no
> existe, así que **toda reserva nueva se rechazaba** con permiso denegado. Para `create` se compara
> contra `request.resource.data.uid`, que es el documento que se intenta escribir.

**Verificar:** intentar leer el perfil de otro UID devuelve permiso denegado, y la aplicación lo
maneja sin cerrarse.

#### Lote 5.7 · Cierre del proyecto

> Revisión final de todo el proyecto, no sólo de la Fase 5:
> 1. ningún texto, color ni medida quemada en el código;
> 2. ninguna clave de extra fuera de `Extras`;
> 3. ningún `android:onClick` en los layouts;
> 4. ningún `kotlinx.android.synthetic` en ningún archivo;
> 5. ningún `Log.d` salvo la etiqueta `CicloVida` (los `Log.w` de fallas reales se quedan);
> 6. ninguna credencial escrita en el código;
> 7. cero avisos de *Missing Constraints*.
>
> Corre `Analyze → Inspect Code` sobre todo el módulo y corrige lo que salga. Verifica que la
> aplicación compile en limpio con `Build → Clean Project` y `Rebuild Project`.

### 7.5 Checklist de pruebas

| # | Caso | Resultado esperado |
|---|---|---|
| 1 | Crear cuenta con datos válidos | Aparece en la pestaña Users de la consola |
| 2 | Contraseña de 3 caracteres | Mensaje sobre el mínimo de seis |
| 3 | Correo ya registrado | Mensaje de correo en uso |
| 4 | Correo que no es institucional | Se detiene antes de llamar a Firebase |
| 5 | Registrar y revisar el perfil | El nodo aparece con el UID como clave |
| 4b | Correo `@ipn.mx` o `@alumno.ipn.mx` | Pasa la validación |
| 6 | Login correcto | Se abre el menú principal |
| 7 | Contraseña incorrecta | Mensaje genérico |
| 8 | Cerrar y reabrir la aplicación | Entra directo, sin pedir contraseña |
| 9 | Cerrar sesión | Regresa al login |
| 10 | Atrás después de cerrar sesión | Sale de la aplicación |
| 11 | Apartar un cajón | Aparece el documento en `reservas` |
| 12 | Abrir Mis reservas | Progreso y luego la lista |
| 13 | Entrar con la otra cuenta | Sólo se ven sus reservas |
| 14 | Modo avión sin caché previo | Mensaje de error, sin cierre |
| 15 | Leer el perfil de otro UID | Permiso denegado |
| 16 | Escribir en `cajones` desde la app | Permiso denegado |

---

## 8. Estructura final del proyecto

```
app/
├── google-services.json
└── src/main/
    ├── AndroidManifest.xml
    ├── java/com/escom/milugar/
    │   ├── SplashActivity.kt
    │   ├── LoginActivity.kt
    │   ├── CrearCuentaActivity.kt
    │   ├── RecuperarPasswordActivity.kt
    │   ├── BienvenidaActivity.kt
    │   ├── MenuPrincipalActivity.kt
    │   ├── MapaActivity.kt
    │   ├── SeleccionLugarActivity.kt
    │   ├── ConfirmacionActivity.kt
    │   ├── FechaHoraActivity.kt
    │   ├── VehiculosActivity.kt
    │   ├── PlacaActivity.kt
    │   ├── PerfilActivity.kt
    │   ├── CalificacionActivity.kt
    │   ├── ReglamentoActivity.kt
    │   ├── TutorialActivity.kt
    │   ├── model/
    │   │   ├── Cajon.kt
    │   │   ├── Usuario.kt
    │   │   └── Reserva.kt
    │   ├── data/
    │   │   ├── CajonesDemo.kt
    │   │   ├── CajonAdapter.kt
    │   │   ├── NivelPagerAdapter.kt
    │   │   ├── AuthRepository.kt
    │   │   └── ReservaRepository.kt
    │   ├── ui/
    │   │   ├── NivelFragment.kt
    │   │   └── MisReservasFragment.kt
    │   └── util/
    │       ├── Busqueda.kt        ← normalizar() de D4.4
    │       ├── Extras.kt
    │       └── Notificaciones.kt
    └── res/
        ├── drawable/     iconos vectoriales y shapes
        ├── layout/       activity_*.xml, fragment_nivel.xml, fragment_mis_reservas.xml,
        │                 card_layout.xml, barra_inferior.xml, nav_header.xml
        ├── menu/         menu_principal.xml, menu_seleccion.xml, menu_buscar.xml,
        │                 menu_bottom_app_bar.xml, menu_drawer.xml
        ├── raw/          tutorial_milugar.mp4
        └── values/       colors.xml, strings.xml, dimens.xml, styles.xml, themes.xml
```

---

## 9. Fase 6 · Prevista

El manual de la Lección 10 anuncia que la siguiente lección es **GPS y Google Maps**. Todavía no
tenemos el material, así que esta sección sólo reserva el lugar y anota lo que esa fase
resolvería:

- El mapa de cajones sigue siendo un dibujo estático. Con Google Maps podría mostrar la ubicación
  real de los estacionamientos de la ESCOM.
- La aplicación no sabe si el alumno está cerca del cajón que apartó. Con GPS podría avisarle
  cuando llegue, o liberar la reserva si no se presenta.
- La clave de API de Google Maps tendría que manejarse con cuidado, por las mismas razones que las
  reglas de seguridad de `D5.8`.

No empieces esta fase hasta tener el PDF de la lección.

---

## 10. Deuda viva

Pendientes que **no** quedan resueltos al terminar la Fase 5. Anotados para que no se pierdan:

1. **Pantallas que no existen.** *(Actualización: Agregar vehículo, Editar perfil y Cambiar
   contraseña ya existen, Lotes C.2, C.3 y C.5 de `FASES2.md`, junto con el Snackbar «Cambios
   guardados»; Contáctanos y Notificaciones llegan en los C.11 y C.12.)* Agregar vehículo, Editar
   perfil, Cambiar contraseña, Contáctanos y Notificaciones nunca se maquetaron en Figma y
   **tampoco están construidas**: sus
   accesos llaman a `mostrarProximamente()`. Ningún lote de este plan las construye. Por eso el
   Snackbar «Cambios guardados» del Lote 2.1 se queda pendiente. Mis reservaciones, que desde el
   menú y el perfil también es un «Próximamente», queda cubierta por `MisReservasFragment` en las
   Fases 4 y 5.
2. **`RecuperarPasswordActivity` no hace nada.** Firebase ofrece
   `sendPasswordResetEmail()`, que son unas pocas líneas, pero no se vio en clase.
3. ~~**Los cajones siguen siendo datos generados.**~~ Resuelta en el Lote C.7 de `FASES2.md`: la
   aplicación lee la colección `cajones` de Firestore y `CajonesDemo` se borró.
4. ~~**No hay validación de traslapes.**~~ Resuelta en el Lote C.9 de `FASES2.md`: se aparta con
   una transacción que revisa la ocupación del cajón antes de escribir.
5. ~~**El estado de la reserva no cambia solo.**~~ Resuelta en el Lote C.10 de `FASES2.md`: Activa,
   En curso y Concluida se calculan al mostrarla, y una reserva activa se puede cancelar.
6. **El icono de la aplicación sigue siendo el predeterminado** de Android Studio en todas las
   densidades, incluido el adaptativo. Hay que generarlo con Image Asset Studio, que es un paso
   manual.
7. **No hay pruebas automatizadas.** Todo se ha verificado a mano con los checklists de cada fase.

---

## 11. Correspondencia entre los reportes y el código

Los reportes de las prácticas usan nombres simplificados para que se lean igual que el manual del
curso. El código usa los nombres del proyecto.

| En los reportes | En el proyecto |
|---|---|
| `MainActivity` | `MenuPrincipalActivity` o `MapaActivity`, según el contexto |
| `DetalleCajonActivity` | `SeleccionLugarActivity` |
| `ComprobanteActivity` | `ConfirmacionActivity` |
| La lista de lugares | `NivelFragment` dentro de `SeleccionLugarActivity`, desde la Fase 4 |
| «cajón A-07» | Cajones `A-01` a `A-50` y `B-01` a `B-50`, generados por `CajonesDemo` (en las Fases 1 a 3, `A-01` a `A-05` en el `RadioGroup`) |

**Decisión del equipo:** el código conserva los nombres del proyecto, que son los correctos. Si la
profesora va a revisar el reporte y el código juntos, lo que se ajusta es el reporte, no el
código. No renombres Activities para que coincidan con un reporte.
