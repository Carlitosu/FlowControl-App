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
| API | PHP en Apache, con PDO para consultar la base de datos |
| Base de datos | MySQL en XAMPP |

## Equipo

**Grupo #4**
Programación Móvil II, Universidad Tecnológica de Honduras
Campus Santa Bárbara, Ingeniería En Computación

- Angie Pineda
- Carlos Chávez
- Gustavo Reyes
- Lurvin Ramos
