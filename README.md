# Food Store - Sistema de Gestión de Pedidos
### 👥 Integrantes del Grupo

*   **Torrez, Fernando**
*   **Sanchez, Ignacio**
*   Grupo 5


Este proyecto es el **Trabajo Práctico Integrador** desarrollado para la materia **Programación 2** de la Tecnicatura Universitaria en Programación de la Universidad Tecnológica Nacional (UTN). Consiste en una aplicación de consola para la administración integral de un comercio gastronómico, desarrollada en Java pura con persistencia relacional sobre MySQL.

---

## 🚀 Características del Proyecto

La solución implementa un modelo de dominio robusto bajo el paradigma de **Programación Orientada a Objetos (POO)** y una arquitectura desacoplada estructurada en cuatro capas independientes (`entities`, `dao`, `service` e interfaz de usuario en `Main`).

*   **Épica 1 (Categorías):** ABM completo con soporte para baja lógica (*Soft Delete*).
*   **Épica 2 (Productos):** Gestión de catálogo asociada a categorías activas con validación de precios y existencias en stock positivas.
*   **Épica 3 (Usuarios):** Administración de cuentas de clientes y empleados con restricciones de unicidad sobre el correo electrónico.
*   **Épica 4 (Pedidos - Transaccional):** Simulación de carro de compras modelando una relación de composición ($1..M$). La capa de persistencia implementa un riguroso control transaccional manual (`commit` y `rollback`) para garantizar la atomicidad al insertar la cabecera del pedido y sus ítems en lotes (`executeBatch`).

---

## 🛠️ Tecnologías Utilizadas

*   **Lenguaje:** Java 21 (JDK 21).
*   **Motor de Base de Datos:** MySQL Server 8.0 o superior.
*   **IDE:** IntelliJ IDEA.
*   **Conector JDBC:** `mysql-connector-j-9.7.0.jar` (Incluido localmente).

---

## 📦 Instrucciones de Instalación y Despliegue

Siga estos pasos para ejecutar y evaluar el proyecto en su entorno local:

### 1. Configuración de la Base de Datos
1. Abra su cliente de base de datos de preferencia (por ejemplo, **MySQL Workbench**).
2. Ejecute el script SQL provisto en el archivo `schema.sql` (ubicado en la raíz de este proyecto) para generar la base de datos `pedidos_db`, junto con sus respectivas tablas, claves primarias/foráneas y restricciones.

### 2. Parámetros de Persistencia Externa
1. Dentro del proyecto, diríjase al archivo de recursos `persistence.xml`.
2. Reemplace las propiedades de conexión con sus credenciales locales de MySQL:
```xml
   <property name="jakarta.persistence.jdbc.user" value="SU_USUARIO_AQUI" />
   <property name="jakarta.persistence.jdbc.password" value="SU_CONTRASENA_AQUI" />
