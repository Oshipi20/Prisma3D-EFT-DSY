# Prisma3D - Sistema de Gestión de Encargos

Proyecto de escritorio desarrollado en Java con JavaFX y MySQL para administrar los encargos de un taller de impresión 3D (FDM y resina) y corte láser, asociados a sus clientes.

**Asignatura:** Desarrollo Orientado a Objetos II (DSY1102) - Evaluación Final Transversal  
**Integrantes:**
* [Jim Muñoz]
* [Santiago Novoa]

## Funcionalidades principales
* **CRUD de encargos:** Registro, visualización en tabla, edición y eliminación con confirmación.
* **Regla de negocio (R3):** Control de capacidad máxima de encargos activos por tipo (15 FDM, 6 resina y 10 láser, excluyendo los retirados).
* **Búsqueda combinada (I3):** Filtro en tiempo real por tipo de fabricación junto con búsqueda por código, RUT o nombre del cliente.
* **Persistencia:** Conexión JDBC a MySQL con creación automática de tablas (`schema.sql`).

## Requisitos y ejecución
1. Tener instalado **JDK 21** (o superior) y **MySQL / MariaDB** (por ejemplo, mediante **XAMPP**).
2. Iniciar el servicio de **MySQL** en XAMPP (puerto `3306`, usuario `root` sin contraseña, configurable en `src/main/resources/db.properties`).
3. Abrir el proyecto como proyecto Maven en IntelliJ IDEA o NetBeans y ejecutar la clase `cl.duoc.prisma3d.Launcher`.