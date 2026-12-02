# Cambios realizados al proyecto Tiendaing

## 1. Errores que impedían compilar o abrir la app
- **Tema (`themes.xml`)**: era AppCompat; `BottomNavigationView` y `FloatingActionButton` cierran la app con ese tema. Ahora es `Theme.MaterialComponents.Light.NoActionBar.Bridge` (los botones conservan su color).
- **Manifest**: se quitó `.SeleccionarAcesso` (no existía) y `.MainActivity2` (estaba rota y sin uso). El nombre de la app ahora sale de `strings.xml`.
- **`ClientesFragment.kt`**: buscaba `R.id.recyclerView` (no existe; el layout usa `rvClientes`) y llamaba `obtenerPersonal()` en una pantalla de clientes. Se reescribió como `ClientesFragment` real.
- **`DatabaseHelper`**: solo creaba la tabla `usuarios`, pero las consultas leían `Personal`, `Clientes`, `Productos`, `Ventas` y `Lotes` (no existían -> "no such table"). `obtenerPersonal` ordenaba por una columna `apellidos` inexistente.
- **Dependencias**: se agregaron `recyclerview` y `cardview` de forma explícita.

## 2. Conexiones que faltaban
- **Login**: ya valida usuario y contraseña contra la base (antes entraba con cualquier cosa). Mantiene sesión y salta el login si ya la hay.
- **Crear cuenta**: valida correo, teléfono (10 dígitos), contraseña (mín. 6) y avisa qué dato está repetido. "Volver a iniciar sesión" ahora funciona.
- **Recuperar contraseña**: antes solo mostraba un mensaje falso. Ahora comprueba el correo y cambia la contraseña (se agregaron 2 campos al layout).
- **Contraseñas**: ya no se guardan en texto plano (SHA-256 con sal). La base pasó a versión 2 y migra los usuarios existentes.
- **Inicio, Productos, Lotes, Ventas**: eran maquetas con datos fijos; ahora leen de la base con sus adapters (`RecyclerView`).
- **Más**: Categorías, Proveedores, Resurtir, Reportes y Cerrar sesión ya hacen algo; se agregaron Clientes y Personal.
- **Insets / barras del sistema**: el menú y el login respetan la barra de estado y de navegación.

## 3. CRUD pedido
- **Categorías** (Más -> Categorías): listar, agregar, editar, eliminar (los productos quedan sin categoría).
- **Productos** (pestaña Productos): listar con búsqueda y filtro por categoría, nuevo, editar, eliminar (borra sus lotes).
- **Ventas** (pestaña Ventas): nueva venta (descuenta stock por PEPS, sin vender lotes vencidos), ver detalle, cambiar método de pago, eliminar (devuelve el stock a sus lotes).

## 4. Correcciones de diseño menores
- Íconos del menú inferior: el seleccionado era blanco sobre fondo claro (invisible); ahora naranja.
- `item_personal`: altura `match_parent` hacía que cada fila ocupara toda la pantalla.
- `item_lote`: TextViews de 0dp sin restricción final (medían 0 y no se veían).
- Se eliminó el código de ejemplo (`newInstance`, TODOs) de los fragments.

## 5. Archivos nuevos
`SessionManager.kt`, `Formato.kt`, `Ui.kt`, `Dialogos.kt`, `PersonalFragment.kt`, `fragment_personal.xml`.

## 6. Datos de ejemplo
La primera vez se cargan 3 categorías, 3 productos y 4 lotes (los de tu diseño). Para quitarlos, vacía `sembrarDatosDemo()` en `DatabaseHelper.kt`. NO se crean ventas ni usuarios de ejemplo.

## 7. Lo que NO se tocó
`MainActivity.kt` y `ui/theme/*` (plantilla de Compose sin uso), archivos Gradle (salvo las 2 dependencias) y tests.
