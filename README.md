 PlatanoTech

## Descripción del Proyecto

**PlatanoTech** es una aplicación móvil desarrollada para dispositivos Android que busca apoyar a los productores de plátano en la administración y seguimiento de las actividades agrícolas de sus cultivos.

La aplicación permite registrar fincas, gestionar labores agrícolas, consultar información técnica del cultivo, generar reportes y recibir alertas sobre actividades importantes como la cosecha, contribuyendo a mejorar la productividad, organización y toma de decisiones en el manejo del cultivo.


# Objetivo General

Desarrollar una aplicación móvil Android que facilite el registro, seguimiento y administración de las actividades del cultivo de plátano, permitiendo a los productores llevar un control organizado de sus procesos productivos mediante herramientas tecnológicas accesibles.



# Objetivos Específicos

- Registrar usuarios y sus fincas.
- Gestionar las diferentes actividades agrícolas del cultivo.
- Registrar costos y cantidades de cada labor realizada.
- Generar reportes de producción y costos.
- Emitir alertas para actividades programadas, especialmente la cosecha.
- Proporcionar información técnica y educativa sobre el manejo del cultivo.
- Almacenar la información localmente mediante SQLite para permitir el funcionamiento sin conexión a Internet.



# Características Principales

- Registro e inicio de sesión de usuarios.
- Administración de fincas.
- Registro de actividades agrícolas.
- Gestión de siembra.
- Gestión de fertilización.
- Gestión de embolse.
- Gestión de deshoje.
- Gestión de desguasque.
- Gestión de plateo.
- Registro de cosechas.
- Alertas de cosecha.
- Reportes por rango de fechas.
- Consulta de costos de producción.
- Material educativo sobre el cultivo.
- Ubicación de fincas mediante GPS.
- Funcionamiento Offline mediante SQLite.



# Tecnologías Utilizadas

- Android Studio
- Kotlin
- SQLite
- Material Design
- XML
- Android SDK
- OpenStreetMap (OSMDroid)
- Git
- GitHub



# Arquitectura del Proyecto

La aplicación está desarrollada bajo una arquitectura modular, donde cada módulo representa una funcionalidad específica del proceso productivo del cultivo.

Entre los módulos principales se encuentran:

- Usuarios
- Perfil
- Fincas
- Actividades
- Reportes
- Alertas
- Material Educativo
- Ubicación GPS



# Integrante del Proyecto

## Autor

**Jorge Mario Madrid Velásquez**

- Ingeniería de Sistemas
- Universidad Nacional Abierta y a Distancia (UNAD)


# Instalación

## Requisitos

- Android Studio (versión reciente)
- JDK 11 o superior
- Android SDK 24 o superior
- Dispositivo Android con versión 7.0 o superior




# Manual de Uso

## 1. Registro de Usuario
<img width="350" height="762" alt="registro" src="https://github.com/user-attachments/assets/2d57ea4d-ca51-41f2-ac99-f7ab84f24308" />


- Abrir la aplicación.
- Seleccionar **Registrarse**.
- Ingresar la información solicitada.
- Crear la cuenta.



## 2. Inicio de Sesión
<img width="330" height="733" alt="image" src="https://github.com/user-attachments/assets/2f112b9c-4ff2-4cf8-9232-37d349c91040" />


- Ingresar el correo electrónico.
- Escribir la contraseña.
- Presionar **Iniciar Sesión**.


## 3. Registro de Finca
<img width="255" height="567" alt="image" src="https://github.com/user-attachments/assets/46ae09a3-9809-42a9-a283-bd0ae4fc3160" />


- Seleccionar **Mis Fincas**.
- Presionar **Agregar Finca**.
- Registrar:
  - Nombre
  - Dirección
  - Área
  - Número de plantas
  - Ubicación GPS
- Guardar la información.



## 4. Registro de Actividades

Seleccionar la finca y registrar cualquiera de las siguientes actividades:
<img width="339" height="754" alt="image" src="https://github.com/user-attachments/assets/888364c5-1886-44e3-9e80-f872d1a1c936" />


- Siembra
- Fertilización
- Embolse
- Plateo
- Deshoje
- Desguasque
- Cosecha

Para cada actividad se registra:

- Fecha
- Cantidad de plantas
- Valor
- Observaciones



## 5. Consulta de Reportes

Desde el menú **Reportes** es posible:
<img width="259" height="576" alt="image" src="https://github.com/user-attachments/assets/9231a918-555f-4233-9a9f-dbedb242bafe" />


- Consultar costos.
- Consultar producción.
- Filtrar por fechas.
- Obtener el total invertido por actividad.



## 6. Alertas
<img width="305" height="679" alt="image" src="https://github.com/user-attachments/assets/c69ab961-9cd3-4dfa-8527-48ff8256ba52" />


El sistema informa automáticamente sobre las fechas próximas de cosecha mediante alertas con diferentes niveles de prioridad.



## 7. Material Educativo
<img width="299" height="665" alt="image" src="https://github.com/user-attachments/assets/63fc2e8b-cea1-4243-bd2a-a6bb09c4c1c5" />


La aplicación incluye información relacionada con:

- Siembra
- Fertilización
- Riego
- Plagas
- Enfermedades
- Manejo del cultivo
- Cosecha



# Base de Datos

La aplicación utiliza una base de datos local SQLite para almacenar la información del usuario y de las actividades realizadas.

Esto permite trabajar sin conexión a Internet.



# Futuras Mejoras

- Sincronización con la nube.
- Copias de seguridad automáticas.
- Estadísticas avanzadas.
- Integración con sensores agrícolas.
- Notificaciones Push.
- Panel Web Administrativo.
- Exportación de reportes en PDF y Excel.



# Licencia

Este proyecto fue desarrollado con fines académicos para optar al título de Ingeniero de Sistemas de la Universidad Nacional Abierta y a Distancia (UNAD).

Su uso es exclusivamente educativo y de investigación.



# Agradecimientos

A la Universidad Nacional Abierta y a Distancia (UNAD), al director del proyecto de grado y a todos los productores de plátano que participaron en el proceso de validación y retroalimentación de la aplicación PlatanoTech.



## Contacto

**Jorge Mario Madrid Velásquez**

Ingeniería de Sistemas

Universidad Nacional Abierta y a Distancia (UNAD)

Proyecto: **PlatanoTech**
