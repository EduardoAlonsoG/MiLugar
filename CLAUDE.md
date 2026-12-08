# CLAUDE.md · MiLugar

Contexto permanente del proyecto. Léelo completo antes de generar o modificar código.

**Este archivo describe lo que no cambia:** identidad, configuración, recursos, pantallas y
convenciones. Lo que cambia fase por fase está en **`FASES.md`** (Fases 1 a 6), que vive junto a
este archivo, y su continuación, **`FASES2.md`** (lotes C.0 a C.16, cierre funcional).

> **Precedencia.** En cuestiones de alcance (qué se puede usar y desde cuándo) y en decisiones
> técnicas correctivas, manda **`FASES.md`**. En identidad, paleta, estilos, nombres de recursos
> y convenciones, manda este archivo. La sección 2 de aquí sólo dice qué estaba permitido en la
> Fase 1; la tabla vigente es la 2.1 de `FASES.md`.

---

## 1. Identidad del proyecto

| Campo | Valor |
|---|---|
| Nombre de la app | **MiLugar** |
| Eslogan | "Tu lugar, más cerca" |
| Materia | 7CV1 · Desarrollo de Aplicaciones Móviles Nativas |
| Escuela | ESCOM · IPN |
| Equipo | Edgar Iván Pérez Hernández, Eduardo García Alonso |
| Profesora | Morales Guitrón Sandra Luz |
| Entrega previa | Reporte de Maquetado (Figma), septiembre 2026 |
| Fase actual | Ver la tabla de estado en la sección 2 de `FASES.md` |

**Qué hace la app:** gestión de espacios de estacionamiento dentro de la ESCOM. Permite a
estudiantes, docentes y personal iniciar sesión, ver un mapa del estacionamiento, consultar
disponibilidad, apartar un lugar, registrar vehículos, administrar su perfil y recuperar
contraseña.

---

## 2. Regla de oro

> **Solo se usa lo que ya se vio en clase.** El avance se califica por demostrar los temas de las
> lecciones cursadas, no por usar la tecnología más moderna.

La regla no cambia; lo que cambia es la lista de lo que ya se vio. **La tabla vigente de qué está
permitido y desde qué fase está en la sección 2.1 de `FASES.md`.** Lo que sigue es el estado al
cierre de la Fase 1, conservado como referencia histórica.

Lecciones de la Fase 1:

- **Lesson 5 · Creating User Interface:** estructura del proyecto, `View`/`ViewGroup`, vistas desde
  XML, IDs, `TextView`, `ImageView` con `drawable`, `CheckBox`, `RadioButton` con `RadioGroup`,
  `android:onClick`, Resource Manager.
- **Lesson 6 · Android Layouts, Styles, Theme and Menus:** `ConstraintLayout`, `LinearLayout`,
  `RelativeLayout`, `TableLayout`/`TableRow`, `FrameLayout`, `colors.xml`, `themes.xml`, estilos,
  herencia de tema padre, `AndroidManifest.xml`, `strings.xml`, Image Asset Studio.

### Permitido desde la Fase 1 (sigue vigente)

Kotlin con layouts XML, `AppCompatActivity`, los cinco layouts de Lesson 6, los widgets de
Lesson 5, `ScrollView`, los archivos de `res/values/`, `res/menu/` con
`onCreateOptionsMenu`/`onOptionsItemSelected`, `Intent` explícito y Material Components.

### Prohibiciones y cuándo se levantan

| No usar | Se levanta en |
|---|---|
| Jetpack Compose | Nunca |
| Room / SQLite | Nunca (la persistencia es Firebase, Fase 5) |
| Retrofit / OkHttp | Nunca (el acceso a red es Firebase, Fase 5) |
| ViewModel / LiveData / StateFlow | Nunca |
| Navigation Component / `NavHost` | Nunca (se navega con `Intent`) |
| Hilt / inyección de dependencias | Nunca |
| Corrutinas / `WorkManager` | Nunca |
| Google Maps SDK | Fase 6, si se da esa lección |
| **Fragments** | **Fase 4** |
| **RecyclerView + Adapter** | **Fase 4** |
| **CardView** | **Fase 4** |
| **Red y persistencia (Firebase)** | **Fase 5** |

**Datos:** estáticos y simulados hasta la Fase 4 inclusive. A partir de la Fase 5 el login es real
y las reservas se guardan en Firebase.

---

## 3. Advertencia crítica sobre el material de clase

El PDF de Lesson 5, y los de las lecciones siguientes, usan:

```kotlin
import kotlinx.android.synthetic.main.activity_main.*
// y en build.gradle:
id 'kotlin-android-extensions'
```

**Eso ya no funciona.** El plugin fue deprecado y eliminado; con Kotlin y AGP actuales el proyecto
no compila. Reemplazo obligatorio:

```kotlin
// build.gradle.kts (módulo app)
android {
    buildFeatures { viewBinding = true }
}
```

```kotlin
class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnIngresar.setOnClickListener { /* ... */ }
    }
}
```

**Nunca** generes código con `kotlinx.android.synthetic`.

Sobre `android:onClick`: sí fue enseñado en Lesson 5 y sí funciona, pero **la convención del
proyecto es `setOnClickListener` desde Kotlin**, porque con ViewBinding un nombre mal escrito
falla al compilar en vez de al tocar el botón. Ver `D0.2` en `FASES.md`. El código que quedó de la
Fase 1 con `android:onClick` se migra conforme se toque esa pantalla, no todo de golpe.

El resto de las erratas y trampas del material, lección por lección, están en la sección 3 de
`FASES.md`.

---

## 4. Configuración del proyecto

| Parámetro | Valor |
|---|---|
| Nombre | `MiLugar` |
| Package / applicationId | `com.escom.milugar` |
| Lenguaje | Kotlin |
| minSdk | **27** (Android 8.1 Oreo, coincide con el manual) |
| targetSdk / compileSdk | **37** |
| Android Gradle Plugin | 9.4.1, con Kotlin integrado: no se declara el plugin `kotlin-android` |
| Activity inicial | `Empty Views Activity` (NO "Empty Activity", esa genera Compose) |
| ViewBinding | habilitado |
| Tema padre | `Theme.MaterialComponents.DayNight.NoActionBar` |

Las dependencias se declaran en el catálogo `gradle/libs.versions.toml` y se consumen como
`libs.<nombre>` (ver `D0.7` en `FASES.md`). Las vigentes:

| Biblioteca | Versión |
|---|---|
| `com.google.android.material:material` | 1.12.0 |
| `androidx.appcompat:appcompat` | 1.7.0 |
| `androidx.constraintlayout:constraintlayout` | 2.1.4 |
| `androidx.core:core-ktx` | 1.19.1 |
| `androidx.cardview:cardview` | 1.0.0 (Fase 4) |
| `androidx.recyclerview:recyclerview` | 1.3.2 (Fase 4) |
| `com.google.firebase:firebase-bom` | 35.2.0 (Fase 5): `firebase-auth`, `firebase-database` y `firebase-firestore` sin versión |
| Plugin `com.google.gms.google-services` | 4.6.0 (Fase 5): exige `app/google-services.json` |
| Kotlin (`org.jetbrains.kotlin.android`) | 2.4.21 (Fase 5): sólo en el classpath de la raíz con `apply false`, ver `D5.10` |

> **Consecuencia del tema `NoActionBar`:** la aplicación **no tiene ActionBar**. Toda pantalla que
> necesite menú de opciones, `SearchView` o `ActionBarDrawerToggle` debe declarar una
> `androidx.appcompat.widget.Toolbar` en su layout y registrarla con `setSupportActionBar(toolbar)`
> en `onCreate()`. Sin eso, `onCreateOptionsMenu()` no se llama y el icono del drawer no aparece.

Dependencias que se agregan en fases posteriores: ver la sección correspondiente de `FASES.md`.

---

## 5. Pantallas

Las nueve de la Fase 1 vienen del maquetado en Figma y son las únicas que existen hoy. El resto se
construye conforme las lecciones dan las herramientas. El estado real está en la sección 2.3 de
`FASES.md`.

| # | Activity | Layout raíz | Técnica original | Evoluciona en |
|---|---|---|---|---|
| 1 | `SplashActivity` | `ConstraintLayout` | ImageView, bias | No cambia |
| 2 | `LoginActivity` | `ConstraintLayout` + `LinearLayout` | EditText, Button | Fase 5 (auth real) |
| 3 | `RecuperarPasswordActivity` | `LinearLayout` | Formulario simple | No cambia |
| 4 | `MenuPrincipalActivity` | `LinearLayout` + `RelativeLayout` | RelativeLayout | Fase 4 (drawer) |
| 5 | `MapaActivity` | `ConstraintLayout` + **`TableLayout`** | **TableLayout = cuadrícula** | Lote C.17: vista previa del campus |
| 6 | `SeleccionLugarActivity` | `LinearLayout` + `RadioGroup` | **RadioGroup (Lesson 5)** | Fases 3, 4 y 5 |
| 7 | `ConfirmacionActivity` | `ConstraintLayout` + `TableLayout` | TableLayout | Fase 2 |
| 8 | `VehiculosActivity` | `LinearLayout` + `RelativeLayout` | RelativeLayout | Fase 2 |
| 9 | `PerfilActivity` | `FrameLayout` + `LinearLayout` | **FrameLayout** | Fase 2 |
| 10 | `FechaHoraActivity` | `ConstraintLayout` | Pickers | Fase 3 |
| 11 | `CalificacionActivity` | `ConstraintLayout` | RatingBar | Fase 3 |
| 12 | `ReglamentoActivity` | `ConstraintLayout` | WebView | Fase 3 |
| 13 | `TutorialActivity` | `ConstraintLayout` | VideoView | Fase 3 |
| 14 | `PlacaActivity` | `ConstraintLayout` | TextureView | Fase 3 |
| 15 | `CrearCuentaActivity` | `ConstraintLayout` | Formulario | Fase 5 |
| 16 | `BienvenidaActivity` | `ConstraintLayout` | Confirmación | Fase 5 |
| 17 | `AgregarVehiculoActivity` | `ConstraintLayout` | Formulario, CheckBox | Lote C.5 de `FASES2.md` |
| 18 | `EditarPerfilActivity` | `ConstraintLayout` | Formulario, Spinner | Lote C.2 de `FASES2.md` |
| 19 | `CambiarPasswordActivity` | `ConstraintLayout` | Formulario | Lote C.3 de `FASES2.md` |
| 20 | `NotificacionesActivity` | `ConstraintLayout` | RecyclerView | Lote C.11 de `FASES2.md` |
| 21 | `ContactanosActivity` | `ConstraintLayout` | Intent implícito, formulario | Lote C.12 de `FASES2.md` |
| 22 | `MapaCampusActivity` | `ConstraintLayout` + `FrameLayout` | VectorDrawable con áreas táctiles encima | Lote C.17 de `FASES2.md` |
| 23 | `DetalleLoteActivity` | `ConstraintLayout` | Cajones dibujados con vistas en código | Lote C.17 de `FASES2.md` |

> La asignación de layouts de las nueve primeras no es arbitraria: está hecha para que **cada uno
> de los cinco layouts de Lesson 6 aparezca al menos una vez** y quede evidenciado en el reporte.
> No los cambies sin una razón mejor.

**`SeleccionLugarActivity` es la pantalla que más cambia.** Nace con un `RadioGroup` de cinco
lugares con A-03 ocupado. Las claves usan el formato `A-01`: letra de serie, guion y dos dígitos.
El código de la Fase 1 todavía dice «A1» a «A5» y se ajusta en el Lote 2.3.
en la Fase 3 gana el acceso a fecha y hora, en la Fase 4 su lista pasa a `RecyclerView` dentro de
fragments con pestañas y gana el `Spinner` de vehículo, y en la Fase 5 escribe en Firestore.
**No la renombres.**

### Nota sobre el mapa

`MapaActivity` NO usa Google Maps. Hasta el Lote C.14 fue una cuadrícula de 3 filas por 2
columnas hecha con `TableLayout` y `TableRow` (Edificio A, Edificio C y nueve puntos, A-01 a A-09,
pintados con la ocupación real desde el C.14). **Desde el Lote C.17 es una vista previa del
campus**: el mismo dibujo de `MapaCampusActivity` (el `<include>` `vista_mapa_campus` manejado por
`ui/DibujoCampus.kt`), en modo informativo. Cada estacionamiento muestra cuántos cajones tiene
libres hoy a la hora actual y no responde al toque. La cuadrícula, sus estilos `MiLugar.CeldaMapa`
y los drawables `dot_disponible` y `dot_ocupado` se borraron. `TableLayout` sigue evidenciado en
`ConfirmacionActivity` y `FechaHoraActivity`, así que los cinco layouts de Lesson 6 siguen
apareciendo.

Debajo, el botón `Seleccionar lugar`. El mapa es informativo: la interacción real ocurre en
`SeleccionLugarActivity`.

**Mapa del campus (Lote C.17).** Es la versión interactiva del mismo dibujo. «Buscar en el mapa»
de la selección abre `MapaCampusActivity`: el campus dibujado con el `VectorDrawable`
`mapa_campus`, con un área táctil por estacionamiento que muestra cuántos cajones tiene libres.
Desde ahí, `DetalleLoteActivity` dibuja los cajones de ese estacionamiento con vistas creadas en
código y devuelve el elegido. Tampoco usa Google Maps. Su geometría está en
`model/GeometriaCampus.kt`.

---

## 6. Recursos

### `res/values/colors.xml`

```xml
<color name="navy_primary">#1B2A5B</color>   <!-- headers, fondo del logo -->
<color name="blue_action">#2563B6</color>    <!-- botones primarios, links, acciones -->
<color name="disponible">#34A853</color>
<color name="ocupado">#E8453C</color>
<color name="seleccionado">#1A73E8</color>
<color name="surface_light">#F5F7FA</color>  <!-- inputs, cuadrantes, tarjetas -->
<color name="text_muted">#8A94A6</color>
<color name="destructive">#E53935</color>
<color name="borde_claro">#E0E4EA</color>    <!-- bordes de inputs y tarjetas -->
<color name="logo_crema">#F6F1E8</color>   <!-- sólo el logo y el icono -->
<color name="logo_ambar">#E8A33D</color>   <!-- sólo el logo y el icono -->
<color name="white">#FFFFFF</color>
<color name="black">#000000</color>
```

`borde_claro` se agregó en la Fase 1 para los bordes de `bg_input` y `bg_card`, y se documentó en
el Lote 0. El selector `res/color/texto_opcion.xml` de la Fase 1 se borró en la Fase 4, junto con
el `RadioGroup` que lo usaba.

`logo_crema` y `logo_ambar` salen del logo que trajo el equipo y sólo se usan en sus dibujos
(`ic_logo_milugar` e `ic_launcher_foreground`), nunca en pantallas. **No inventes colores nuevos.** El color de acción de los Snackbar es `blue_action`. El de cerrar
sesión y acciones destructivas es `destructive`.

### `res/values/themes.xml`

```xml
<style name="Theme.MiLugar" parent="Theme.MaterialComponents.DayNight.NoActionBar">
    <item name="colorPrimary">@color/navy_primary</item>
    <item name="colorPrimaryVariant">@color/navy_primary</item>
    <item name="colorOnPrimary">@color/white</item>
    <item name="colorSecondary">@color/blue_action</item>
    <item name="android:windowBackground">@color/white</item>
    <item name="android:statusBarColor">@color/navy_primary</item>
</style>
```

Aplicar en `AndroidManifest.xml`: `android:theme="@style/Theme.MiLugar"`. El tema real se llama
`Base.Theme.MiLugar` y además define `colorPrimaryDark` en `navy_primary`: `CoordinatorLayout` y
`DrawerLayout` pintan con él la barra de estado, y sin él sale el morado de Material Components.

**Barra de estado en Android 15+.** Ahí `statusBarColor` se ignora y se ve el fondo de la
ventana. `values-v35/themes.xml` usa `bg_ventana` (blanco con una franja navy de
`alto_franja_barra_estado` arriba, que la barra superior tapa) e iconos claros. Login, Recuperar
contraseña y Bienvenida no tienen barra superior y usan `Theme.MiLugar.PantallaClara`: barra de
estado blanca con iconos oscuros.

### `res/values/styles.xml`

Estilos reutilizables. Cada pantalla debe consumirlos, no repetir atributos.

```xml
<style name="MiLugar.Titulo">        <!-- 24sp, bold, navy_primary -->
<style name="MiLugar.Subtitulo">     <!-- 14sp, text_muted -->
<style name="MiLugar.BotonPrimario"> <!-- bg_boton_primario, blanco, bold, 14dp -->
<style name="MiLugar.BotonSecundario"><!-- bg_boton_outline, blue_action, bold, 14dp -->
<style name="MiLugar.CampoTexto">    <!-- bg_input, 12dp, 14sp -->
```

Todos heredan de un estilo base vacío, `MiLugar`. Además de los cinco anteriores, la Fase 1 dejó
estos, que también se reutilizan en lugar de repetir atributos:

| Estilo | Para qué |
|---|---|
| `MiLugar.Etiqueta` | Etiqueta en negritas encima de un campo |
| `MiLugar.Link` | Texto clicable tipo enlace, en `blue_action` |
| `MiLugar.TituloHeader`, `MiLugar.SubtituloHeader` | Texto blanco sobre el header navy |
| `MiLugar.ItemLista` | Texto de un renglón de lista |
| `MiLugar.ItemMenu` | Renglón clicable (`RelativeLayout`) del menú y del perfil |
| `MiLugar.BarraSuperior` | `Toolbar` navy con título y menú en blanco: la usan todas las barras superiores |
| `MiLugar.Lugar` | Muestra de 16dp de la leyenda del detalle del estacionamiento |

`MiLugar.OpcionLugar` se borró en la Fase 4 junto con el `RadioGroup` de los lugares.

### `res/values/strings.xml`

**Ningún texto va quemado en el layout ni en el código.** Prefijos para las cadenas que se agregan
en fases posteriores: `msg_` mensajes, `dlg_` diálogos, `notif_` notificaciones, `menu_` elementos
de menú, `tab_` pestañas, `accion_` botones de acción.

### `res/values/dimens.xml`

`espaciado_lateral` = 16dp, `radio_esquina` = 8dp. Todo margen repetido va aquí. El archivo ya
tiene otras 18 medidas de la Fase 1, como `espaciado_chico`, `espaciado_medio`, `espaciado_grande`,
`radio_tarjeta` o `tamano_lugar`, y las de la Fase 4: `margen_barra_inferior` (espacio libre
para la `BottomAppBar` y el FAB), `elevacion_tarjeta` y `padding_chip`. Revísalo antes de crear
una nueva.

### `res/drawable/`

De la Fase 1, shapes en XML:

`bg_boton_primario`, `bg_boton_outline`, `bg_input`, `bg_header_navy`, `bg_card`,
`bg_avatar` (fondo del avatar del perfil) y `bg_circulo` (fondo circular del icono del vehículo
en `VehiculosActivity`). `dot_seleccionado` se borró en el Lote C.14, y `dot_disponible` y
`dot_ocupado` en el C.17, con la cuadrícula del mapa.

Vectores que ya existen desde la Fase 1. **Reutilízalos, no crees otros con otro nombre:**

| Recurso | Dónde se usa |
|---|---|
| `ic_inicio`, `ic_mapa`, `ic_vehiculo`, `ic_perfil` | Barra inferior y menú principal. **`ic_vehiculo` va en singular.** En la Fase 4 los usan también la `BottomAppBar` y el drawer |
| `ic_bell` | Notificaciones en el menú de opciones y en el menú principal. Es de un solo trazo, y fue el `setSmallIcon` de la Fase 2. Desde que llegó el logo, el aviso usa `ic_logo_notificacion` |
| `ic_logo_milugar` | Logo en Splash, Login y el encabezado del drawer: cajón abierto con palomita sobre fondo navy |
| `ic_logo_notificacion` | El logo en blanco y sin fondo: icono chico (`setSmallIcon`) de los avisos |
| `ic_reservaciones`, `ic_contacto`, `ic_salir`, `ic_editar`, `ic_candado`, `ic_chevron_derecha` | Renglones del menú principal y del perfil |
| `ic_confirmado` | Palomita de `ConfirmacionActivity` |
| `ic_reglamento`, `ic_tutorial` | Renglones Reglamento y Tutorial del menú principal (Fase 3) |
| `ic_calificar` | Renglón Calificar el servicio del perfil (Fase 3) |

De la Fase 4 (ya existen):

| Recurso | Qué es |
|---|---|
| `bg_chip_libre`, `bg_chip_ocupado` | Fondo redondeado del estado «Libre» u «Ocupado» en la tarjeta del cajón |
| `bg_chip_en_curso`, `bg_chip_concluida` | Fondo del estado «En curso» (`seleccionado`) y «Concluida» (`text_muted`) en la tarjeta de la reserva (Lote C.10). «Activa» usa `bg_chip_libre` y «Cancelada» `bg_chip_ocupado`. El chip «Principal» de la tarjeta del vehículo (Lote C.4) reutiliza `bg_chip_en_curso` |
| `ic_buscar` | Vector blanco, lupa del `SearchView` |

Del Lote C.17 (mapa interactivo):

| Recurso | Qué es |
|---|---|
| `mapa_campus` | `VectorDrawable` del campus, generado con un script desde `campus-escom-3d.svg`; sin textos |
| `bg_lote_mapa`, `bg_chip_lote` | Área táctil y rótulo de un estacionamiento: azul en reposo, gris punteado si no tiene libres |
| `bg_cajon_libre`, `bg_cajon_ocupado` | Celda de un cajón en el detalle: contorno verde (relleno azul si está elegido) o relleno rojo |
| `res/color/texto_cajon.xml` | Texto de la celda libre: blanco si está elegida, navy si no |

La geometría del mapa (áreas de los estacionamientos, textos y filas de cajones) vive en
`model/GeometriaCampus.kt`.
| `ic_agregar` | Vector blanco, el más del FAB |

Los vectores se generan con **Vector Asset** (`res → New → Vector Asset`), que es un paso manual.

### Icono de la app

Cajón abierto (una U color `logo_crema`) con una palomita `logo_ambar`, sobre fondo
`navy_primary`. Es un icono adaptativo en `mipmap-anydpi/ic_launcher.xml` e `ic_launcher_round.xml`:
fondo `ic_launcher_background` y primer plano `ic_launcher_foreground`, que también es la capa
monocromática. Los dos son vectores dibujados a mano a partir del PNG del equipo (no con Image
Asset Studio). No hay versiones PNG/WebP por densidad: con `minSdk` 27 Android siempre usa el
adaptativo, así que se borraron.

---

## 7. Menús

| Archivo | Fase | Contenido |
|---|---|---|
| `res/menu/menu_principal.xml` | 1 | Options menu: Notificaciones, Cerrar sesión |
| `res/menu/menu_seleccion.xml` | 4 | Options menu de la selección: Actualizar lista, Elegir fecha y hora, Limpiar selección |
| `res/menu/menu_buscar.xml` | 4 | El `SearchView` como `actionViewClass` |
| `res/menu/menu_bottom_app_bar.xml` | 4 | Inicio, Mapa, Vehículos, Perfil. Sustituyó a `bottom_nav.xml`, que se borró |
| `res/menu/menu_drawer.xml` | 4 | Todas las secciones, incluidas las poco usadas |

**Hasta la Fase 3** la barra inferior era un `BottomNavigationView` en `bottom_nav.xml`.

**Desde la Fase 4** es una `BottomAppBar` con `FloatingActionButton` anclado, en el layout
reutilizable `barra_inferior.xml`. Ese layout usa `<merge>` y se inserta con
`<include layout="@layout/barra_inferior" />` como hijo directo de un `CoordinatorLayout`, que es
la raíz de las seis pantallas post-login (en el menú principal, dentro del `DrawerLayout`). El FAB
va al extremo derecho (`fabAlignmentMode="end"`) para que no se encime con los cuatro destinos. Su
comportamiento está en `configurarNavegacionInferior(binding.root, …)` de `NavegacionInferior.kt`;
el FAB abre la selección de lugar, y en la selección aparta el cajón elegido. El reparto entre
drawer, barra inferior, pestañas y menú de opciones está en la sección 6.4 de `FASES.md` y no debe
mezclarse.

**La barra no aparece en:** Splash, Login, Crear cuenta, Recuperar contraseña, Bienvenida. El
maquetado la dibuja en "Recuperar contraseña": es un error del Figma, no lo repliquen.

---

## 8. Navegación

Siempre con `Intent` explícito. Nunca Navigation Component.

```
Splash ──(3 s)──> Login
Login  ──> MenuPrincipal        (btnIngresar)
       ──> RecuperarPassword
       ──> CrearCuenta ──> Bienvenida ──> MenuPrincipal     (desde Fase 5)
       ──> MenuPrincipal directo si ya hay sesión            (desde Fase 5)

MenuPrincipal ──> Mapa / Vehiculos / Perfil
              ──> Reglamento / Tutorial            (desde Fase 3)
              ──> Mis reservaciones ──> SeleccionLugar en la pestaña «Mis reservas» (desde Fase 4)
              ──> Notificaciones                    (desde el Lote C.11 de FASES2.md)
              ──> Contáctanos                       (desde el Lote C.12 de FASES2.md)
              ──> drawer con todas las secciones (desde Fase 4)
Mapa          ──> SeleccionLugar ──> Confirmacion
SeleccionLugar ──> FechaHora  (ida y vuelta, desde Fase 3)
SeleccionLugar ──> MapaCampus ──> DetalleLote  (ida y vuelta con el cajón elegido, Lote C.17)
Vehiculos     ──> AgregarVehiculo ──> Placa   (Placa desde Fase 3; desde el Lote C.16 sólo por aquí)
Perfil        ──> EditarPerfil / CambiarPassword (desde los Lotes C.2 y C.3)
Perfil        ──> Calificacion (desde Fase 3)
Perfil / menú / drawer ──> cerrar sesión ──> Login
```

Cerrar sesión siempre pasa por `cerrarSesion()` de `NavegacionInferior.kt`, que abre Login con
`FLAG_ACTIVITY_NEW_TASK or FLAG_ACTIVITY_CLEAR_TASK` desde la Fase 1. En la Fase 5 sólo se le
agrega `auth.signOut()`. No la cambies por `FLAG_ACTIVITY_CLEAR_TOP`: ver el Lote 2.2 de
`FASES.md`.

Patrón estándar:

```kotlin
startActivity(Intent(this, MapaActivity::class.java))
```

`SplashActivity` es `LAUNCHER` en el manifest. Las claves de los extras nunca se escriben como
literal: van en `util/Extras.kt`, ver `D2.3` en `FASES.md`.

---

## 9. Convenciones

**IDs de vistas**, prefijo por tipo, camelCase:

```
tvTitulo, tvSubtitulo        TextView
etUsuario, etPassword        EditText
btnIngresar, btnCrearCuenta  Button
ivLogo, ivAvatar             ImageView
rgLugares, rbLugarA1         RadioGroup / RadioButton (Fase 1 a 3)
cbPrincipal                  CheckBox (cbRecordarme se quitó en el Lote C.15)
llContenedor, clRaiz         LinearLayout / ConstraintLayout
tlMapa, trFila1              TableLayout / TableRow
rvCajones                    RecyclerView        (Fase 4)
spVehiculo                   Spinner             (Fase 4)
sbDuracion                   SeekBar             (Fase 3)
rtbCalificacion              RatingBar           (Fase 3; rb ya es de RadioButton)
cvCalendario                 CalendarView        (Fase 3)
wvReglamento, vvTutorial     WebView / VideoView (Fase 3)
txvCamara                    TextureView         (Fase 3)
pbBusqueda                   ProgressBar         (Fase 3)
tabNiveles, vpNiveles        TabLayout / ViewPager2 (Fase 4; tl ya es de TableLayout; desde el
                             C.17 las pestañas son estacionamientos, el nombre se conserva)
cardCajon                    CardView            (Fase 4; cv ya es de CalendarView)
babInferior, fabApartar      BottomAppBar / FloatingActionButton (Fase 4)
dlMenu, nvMenu               DrawerLayout / NavigationView (Fase 4)
coordRaiz                    CoordinatorLayout   (Fase 4)
```

**Archivos de layout:** `activity_<pantalla>.xml` en snake_case.
**Clases:** `<Pantalla>Activity` en PascalCase.
**Fragments:** `<Contenido>Fragment`. **Adaptadores:** `<Modelo>Adapter`.

**Todo layout debe tener constraints completos.** Una vista sin constraints salta a (0,0) en
tiempo de ejecución aunque se vea bien en el editor. Cero errores "Missing Constraints" antes de
entregar.

**Paquetes:**

```
com.escom.milugar/          Activities y NavegacionInferior.kt     (Fase 1)
com.escom.milugar.util/     Extras, Notificaciones                 (Fase 2, Lote 2.0)
com.escom.milugar.model/    clases de datos                        (Fase 4)
com.escom.milugar.data/     adaptadores y repositorios (Fases 4 y 5)
com.escom.milugar.ui/       fragments                              (Fase 4)
```

---

## 10. Pendientes

Los cuatro huecos del maquetado detectados en la Fase 1 ya tienen destino:

| # | Hueco | Se resuelve en |
|---|---|---|
| 1 | Falta el paso de fecha y hora | **Fase 3** (`FechaHoraActivity`) |
| 2 | La reserva no referencia un vehículo | **Fase 4** (`Spinner`) |
| 3 | Menú lista y bottom bar se traslapan | **Fase 4** (sección 6.4 de `FASES.md`) |
| 4 | El punto azul vive en el mapa pero se selecciona en otra pantalla | **Lote C.14**: el punto azul se quitó y el mapa muestra la ocupación real |

**Pantallas que nunca se maquetaron en Figma:** Agregar vehículo, Editar perfil, Cambiar
contraseña, Mis reservaciones, Notificaciones, Contáctanos. Mis reservaciones llega como
`MisReservasFragment` en las Fases 4 y 5, y Crear cuenta se construye en la Fase 5, sin diseño
previo. Las demás se construyen en los lotes C de `FASES2.md`: Agregar vehículo (C.5), Editar
perfil (C.2), Cambiar contraseña (C.3), Notificaciones (C.11) y Contáctanos (C.12) ya existen.

La lista completa y actualizada de deuda está en la sección 10 de `FASES.md`. No inventes en
silencio la pieza faltante: si una tarea toca un pendiente, señálalo antes de codificar.

---

## 11. Plan de construcción

**El plan por lotes de todas las fases está en `FASES.md`.** Este archivo ya no lo contiene.

La Fase 1 se construyó en seis lotes (recursos base, pre-login, navegación y menús, flujo de
reserva, vehículos y perfil, cierre) y está cerrada.

### Lo que Claude Code no puede hacer en este proyecto

- **Image Asset Studio y Vector Asset** son herramientas gráficas de Android Studio. Los iconos se
  generan a mano.
- **Ver el resultado.** Puede escribir XML válido y compilable, pero no puede juzgar si la pantalla
  se ve bien. La revisión visual en el emulador es del equipo, lote por lote.
- **Crear el proyecto de Firebase** en la consola web, descargar `google-services.json` y publicar
  las reglas de seguridad.
- **Conseguir el video** del tutorial para `res/raw/`.

---

## 12. Cómo responder en este proyecto

- Genera código Kotlin y XML. **Nunca Compose.**
- **Nunca** `kotlinx.android.synthetic`. ViewBinding siempre.
- Prefiere `setOnClickListener` sobre `android:onClick`.
- Al crear un layout, entrégalo completo y listo para pegar, con `tools:context` correcto.
- Antes de proponer un widget o una biblioteca, verifica contra la tabla 2.1 de `FASES.md` que ya
  esté permitido en la fase en curso. Si no lo está, dilo y ofrece la alternativa que sí lo esté.
- Nombres de archivos, IDs y recursos según la sección 9. **No inventes nombres de recursos que ya
  existen con otro nombre**: revisa la sección 6 antes de crear un color o un drawable.
- Si una petición choca con un pendiente de la sección 10, señálalo antes de codificar.
- Idioma de la interfaz, comentarios y nombres de recursos: **español**. Nombres de clases y
  variables Kotlin: español también, para consistencia con los reportes.
