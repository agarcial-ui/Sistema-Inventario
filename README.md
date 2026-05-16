 Sistema de Inventario y Ventas Plazzzzz Vea

Este es un sistema web súper ligero que armé para gestionar el inventario, las ventas y el personal de un negocio. Está hecho con Java en la parte del servidor y tiene una interfaz gráfica bastante moderna. Lo mejor de todo es que no necesitas instalar programas pesados ni configurar bases de datos complicadas para que funcione.

## Lo que puede hacer

* **Control de Acceso:** Puedes iniciar sesión en el sistema escaneando un código QR o de barras directamente con la cámara, simulando el fotocheck de un trabajador.
* **Sistema de Roles:** Hay dos tipos de usuarios. El Administrador tiene permiso para ver y modificar todo. El Empleado solo puede entrar a la pantalla para registrar ventas.
* **Módulo de Almacén:** Aquí puedes agregar productos nuevos, actualizar la cantidad disponible en stock, ponerles precio y borrar los que ya no necesites.
* **Punto de Venta:** Tiene un escáner integrado con la cámara web para pasar los productos rápido. Al vender, el sistema resta el stock al instante, calcula el total a pagar y guarda un historial de cada boleta.
* **Base de Datos Local:** Toda la información se guarda de forma automática en archivos de texto plano como datos.txt o tarjetas.txt. Esto hace que te puedas llevar el sistema completo a cualquier computadora y va a funcionar sin problemas.

## Con qué está hecho

* **Backend:** Java puro.
* **Frontend:** HTML5, CSS3 con Bootstrap 5 y JavaScript.
* **Lector de cámara:** Utiliza la librería html5-qrcode para activar la cámara web del equipo.

## Pasos para ejecutarlo

1. Descarga todo este código en tu computadora.
2. Revisa que el código Java, las páginas web y los archivos de texto estén todos juntos sueltos en la misma carpeta principal.
3. Ejecuta el archivo Servidor.java desde tu editor de código favorito o desde la consola.
4. Abre tu navegador de internet y entra a la dirección http://localhost:8080

### Credenciales listas para probar

Para entrar directo al sistema sin tener que registrar a nadie nuevo, puedes usar los códigos de prueba que ya dejé guardados en el archivo de tarjetas:

* **Para entrar como Administrador:** Usa el código 6197
* **Para entrar como Empleado:** Usa el código 6098
