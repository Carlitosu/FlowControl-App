# FlowControl App

Aplicación Android para una floristería. Permite gestionar el catálogo de arreglos, el inventario y los pedidos personalizados, y consultar reportes de ventas. La app consume una API en PHP que guarda los datos en MySQL o MariaDB.

## Funcionalidades

- **Catálogo e inventario.** Productos con foto, categoría, precio y existencias. Incluye filtro por categoría, alertas de stock mínimo e historial de entradas.
- **Pedidos.** Creación, consulta, filtros por cliente, fecha y estado, edición de pedidos pendientes, cambios de estado y ajuste de existencias.
- **Personalización.** Dedicatoria, envoltura especial y chocolates por arreglo. El servidor calcula el precio de los extras.
- **Reportes.** Total vendido, cantidad de pedidos entregados y arreglos más vendidos por día, semana o mes.
- **Cuentas y permisos.** El administrador gestiona productos y usuarios. El vendedor registra clientes y productos, gestiona pedidos y consulta reportes. El cliente puede crear una cuenta, consultar el catálogo y ver su propio historial de pedidos.

## Capturas de la versión actual

<table>
  <tr>
    <td align="center"><img src="docs/screenshots/login.png" alt="Inicio de sesión" width="220"><br><strong>Inicio de sesión</strong></td>
    <td align="center"><img src="docs/screenshots/crear-cuenta.png" alt="Registro de cliente desde el inicio" width="220"><br><strong>Registro de cliente desde el inicio</strong></td>
    <td align="center"><img src="docs/screenshots/menu.png" alt="Menú principal" width="220"><br><strong>Menú principal</strong></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/screenshots/catalogo.png" alt="Catálogo e inventario" width="220"><br><strong>Catálogo e inventario</strong></td>
    <td align="center"><img src="docs/screenshots/pedidos.png" alt="Gestión de pedidos" width="220"><br><strong>Gestión de pedidos</strong></td>
    <td align="center"><img src="docs/screenshots/filtros-pedidos.png" alt="Filtros de pedidos" width="220"><br><strong>Filtros de pedidos</strong></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/screenshots/registrar-producto.png" alt="Registro de producto" width="220"><br><strong>Registro de producto</strong></td>
    <td align="center"><img src="docs/screenshots/registrar-cliente.png" alt="Registro de cliente por el personal" width="220"><br><strong>Registro de cliente por el personal</strong></td>
    <td align="center"><img src="docs/screenshots/registrar-usuario.png" alt="Registro de usuario" width="220"><br><strong>Registro de usuario</strong></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/screenshots/reportes.png" alt="Reportes de ventas" width="220"><br><strong>Reportes de ventas</strong></td>
    <td align="center"><img src="docs/screenshots/perfil.png" alt="Perfil" width="220"><br><strong>Perfil</strong></td>
    <td align="center"><img src="docs/screenshots/acerca-de.png" alt="Acerca de y Grupo #4" width="220"><br><strong>Acerca de y Grupo #4</strong></td>
  </tr>
</table>

## Tecnologías

| Componente | Tecnología |
| --- | --- |
| Aplicación Android | Java, Android Studio, Gradle y Material Design 3 |
| Comunicación y carga de imágenes | Retrofit, Gson y Glide |
| API | PHP en Apache, con PDO para consultar la base de datos |
| Base de datos | MySQL o MariaDB en XAMPP |

## Instalación local

1. Inicia **Apache** y **MySQL** en XAMPP. La configuración de desarrollo usa el puerto MySQL `3307`, el usuario `root` y contraseña vacía. Si tu instalación es distinta, ajusta [JConexion.php](backend/Config/JConexion.php).
2. Para una instalación nueva, ejecuta [FlowControl.sql](backend/FlowControl.sql) desde SQLyog o phpMyAdmin. Este script recrea la base `FlowControl`. Si ya tienes datos que quieres conservar, aplica solamente las [migraciones pendientes](backend/migrations) en orden. Si estás migrando cuentas antiguas, ejecuta también `php backend/migrations/005_hash_claves.php` con el PHP de XAMPP.
3. Ejecuta [catalogo_inicial.sql](backend/catalogo_inicial.sql) para cargar cinco arreglos con fotos generadas por IA. El script agrega los productos que faltan.
4. Copia el contenido de [backend](backend), incluida la carpeta [media](backend/media/catalogo) y el archivo [`.htaccess`](backend/.htaccess), a una carpeta `FlowControlAPI` dentro de `htdocs`. En la instalación de este proyecto, la ruta es `C:\xampp\xampp\htdocs\FlowControlAPI`.
5. Abre el repositorio en Android Studio y configura `URL_BASE` en [ApiConfig.java](app/src/main/java/com/example/flowertl/Config/ApiConfig.java).

| Dispositivo | URL de la API |
| --- | --- |
| Emulador Android | `http://10.0.2.2/FlowControlAPI/` |
| Teléfono por USB | `http://localhost:8080/FlowControlAPI/` con `adb reverse tcp:8080 tcp:80` |

La configuración del repositorio usa USB. Si también tienes un emulador conectado, usa `adb -s <id_del_telefono> reverse tcp:8080 tcp:80` y consulta el identificador con `adb devices`. Ejecuta el módulo `app` en Android Studio. El administrador inicial de la base local usa `admin` y `admin123`.

## Pruebas en Postman

Usa `http://localhost/FlowControlAPI/` como URL base desde la PC. Envía las operaciones de la API como **POST**, con **Body > x-www-form-urlencoded**.

1. En `User/login`, envía `username=FlowControlApp`, `password=flowcontrol123`, `nombreUsuario=admin` y `contrasena=admin123`.
2. Copia el valor de `data.tokenSesion` de la respuesta. En las peticiones autenticadas, envía las credenciales de la aplicación (`username` y `password`) junto a `tokenSesion`.
3. Prueba las operaciones de consulta de la tabla. El endpoint responde con `success`, `message` y `data`.

| Consulta | Ruta | Campos adicionales |
| --- | --- | --- |
| Productos activos | `Product/getProducts` | Ninguno |
| Clientes registrados | `Customer/getCustomers` | Ninguno. Requiere un rol de personal |
| Pedidos | `Pedido/getPedidos` | `cliente`, `fecha` y `estado` son opcionales |
| Detalle de un pedido | `Pedido/getPedidoById` | `id` |
| Ventas | `Reporte/getVentas` | `periodo` con valor `dia`, `semana` o `mes`. `fecha` es opcional. Requiere un rol de personal |

Las fechas se envían en formato `AAAA-MM-DD`. Los clientes pueden consultar únicamente sus pedidos. Las fotos locales se consultan por **GET**. Para comprobar una, abre `http://localhost/FlowControlAPI/media/catalogo/amor-en-rosas.png`.

Las credenciales y el uso de HTTP de esta guía corresponden al entorno de desarrollo local.

## Equipo

**Grupo #4**
Programación Móvil II, Universidad Tecnológica de Honduras
Campus Santa Bárbara, Facultad de Ingeniería

- Angie Pineda
- Carlos Chávez
- Gustavo Reyes
- Lurvin Ramos
