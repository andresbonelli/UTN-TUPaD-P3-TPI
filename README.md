# Trabajo Final - Food Store

## Sistema de Gestión de Pedidos de Comida

## Información del Proyecto

- **Tecnologías Back**: Spring Boot 3.x, Java 17+, Lombok, Base de datos H2
- **Tecnologías Front**: HTML, CSS, JavaScript, TypeScript, VITE
- **Autenticación**: Gestión de permisos con Spring Security y tokens JWT 

## Objetivos del Proyecto

Desarrollar una aplicación web full stack completa para la gestión de un negocio de comidas, que
permita:

1. A los administradores: Gestionar categorías, productos y pedidos
2. A los clientes: Navegar productos, realizar compras y seguir sus pedidos
3. Sistema de carrito: Funcional con persistencia en localStorage
4. Integración completa: Conexión Frontend-Backend mediante REST API


## 🚀 Requisitos, Instalación y Uso

> Todos los comandos a continuación parten desde la raíz del proyecto descomprimido.

## Back End

### Requisitos previos

- Java 21 o superior instalado (`java -version`)
- Gradle Wrapper incluido en el repositorio (no requiere instalación adicional)

### 1. Ingresar a la carpeta del backend

```bash
cd backend
```

### 2. Compilar el proyecto

```bash
./gradlew build
```

> En Windows usar `gradlew.bat build`

### 3. Ejecutar la aplicación

```bash
./gradlew bootRun
```

O alternativamente, ejecutar el `.jar` generado en el paso anterior:

```bash
java -jar build/libs/foodstore-0.0.1-SNAPSHOT.jar
```

La API estará disponible en `http://localhost:8080`

### Documentación interactiva (Open API)

http://localhost:8080/swagger-ui/index.html


## Front End

> Abrir una nueva terminal y volver a la raíz del repositorio antes de continuar.

Se recomienda usar `pnpm` como gestor de paquetes y contar con versión de `node.js` 22 o superior.

### 1. Ingresar a la carpeta del frontend

```bash
cd frontend
```

### 2. Instalar pnpm (si no lo tenés instalado)

```bash
npm install -g pnpm
```

### 3. Instalar las dependencias del proyecto

```bash
pnpm install
```

Si pnpm detecta scripts de build bloqueados por seguridad durante la instalación, habilitar su ejecución con:

```bash
pnpm approve-builds
```

y volver a correr `pnpm install`.

### 4. Ejecutar el proyecto (servidor de desarrollo de Vite)

```bash
pnpm dev
```

La aplicación estará disponible en la URL que aparezca en la terminal (generalmente `http://localhost:5173`).


## 📄 Documentación Técnica

[Informe en PDF](BONELLI_ANDRES_TPI.pdf)


## Video demostración

### [Link al video](https://youtu.be/FnGQ7gVeFy4)
