# Sistema de Inventario Académico

Proyecto Integrador de **Lógica de Programación** — Universidad Bolivariana del Ecuador (UBE).

Aplicación de escritorio en **Java (Swing)** con gestión de **3 roles de usuario**, persistencia en **MySQL** vía **JDBC**, reportes filtrados en `JTable` y un panel de gráficas dibujado con `Graphics2D`. Toda la interacción es 100 % gráfica (sin uso de consola para el usuario).

## Características

- **Login** con validación de credenciales contra la base de datos (contraseñas con hash SHA-256).
- **3 roles** con permisos diferenciados:
  - **Administrador**: CRUD completo + pestaña de auditoría de accesos.
  - **Operador**: alta y edición de artículos (sin eliminar).
  - **Consulta**: solo lectura de reportes y paneles.
- **Reportes filtrados** (`JTable`) por texto, categoría y estado, mediante consultas SQL parametrizadas (`PreparedStatement`).
- **Panel informativo** con gráfica de barras (unidades por categoría) usando `Graphics2D`.
- **Manejo de excepciones** con `try-catch` y mensajes amigables (`JOptionPane`).
- Resaltado visual de artículos en alerta de stock.

## Stack técnico

| Componente | Tecnología |
|---|---|
| Lenguaje | Java SE 11+ |
| Interfaz | Swing (`JFrame`, `JPanel`, `JTable`, `JDialog`, `Graphics2D`) |
| Base de datos | MySQL (localhost, usuario `root`, sin contraseña) |
| Acceso a datos | JDBC (`java.sql.*`, `PreparedStatement`) |
| Build | Maven |
| IDE del grupo | Visual Studio Code |

## Estructura del proyecto

```
InventarioAcademico/
├── pom.xml
├── sql/
│   └── inventario_academico.sql      # script de BD y datos de prueba
└── src/main/java/com/ube/inventario/
    ├── Main.java                     # punto de entrada
    ├── db/ConexionBD.java            # conexión JDBC (singleton)
    ├── model/                        # Rol, Usuario, Articulo
    ├── dao/                          # UsuarioDAO, ArticuloDAO
    ├── ui/                           # LoginFrame, PrincipalFrame, ReportePanel,
    │                                 #   ArticuloDialog, GraficaPanel
    └── util/                         # Hash, Sesion
```

## Despliegue local

### 1. Base de datos
Con MySQL ejecutándose en `localhost`:
```bash
mysql -u root < sql/inventario_academico.sql
```
Esto crea la base `inventario_academico`, las tablas y los datos de prueba.

### 2. Compilar y ejecutar (Maven)
```bash
mvn clean package
java -jar target/inventario-academico-jar-with-dependencies.jar
```

### 3. Ejecutar desde VS Code
Abrir la carpeta, instalar la extensión *Extension Pack for Java*, dejar que Maven descargue las dependencias y ejecutar `Main.java`.

## Usuarios de prueba

| Usuario | Contraseña | Rol |
|---|---|---|
| `admin` | `admin123` | Administrador |
| `operador` | `oper123` | Operador |
| `consulta` | `cons123` | Consulta |

## Flujo de autenticación

`Login → Validación contra BD → Asignación de rol en memoria → Panel principal con módulos según rol → Logout`

## Licencia

Proyecto académico con fines educativos.
