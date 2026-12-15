# Actividad 6 - Programación Orientada a Objetos

Actividad 6 de POO (2026-2S) con el profesor Walter Arboleda. El tema es interfaz gráfica y archivos de texto: un formulario con los botones Create, Read, Update y Delete que guarda todo en un `.txt`. Me guié por el artículo de GeeksforGeeks [File Handling in Java with CRUD operations](https://www.geeksforgeeks.org/file-handling-in-java-with-crud-operations/).

- **Estudiante:** Santiago Velásquez Buitrago
- **Programa:** Ingeniería de Sistemas e Informática
- Universidad Nacional de Colombia, Sede Medellín

## Qué hace

Es una agenda de contactos. Cada contacto tiene ID, nombre, teléfono y correo, y se guarda en `contactos.txt`, una línea por contacto con los campos separados por `!`, igual que en el artículo:

```
1!Ana María Torres!3001234567!ana.torres@correo.com
2!Juan Pablo Ríos!3109876543!juan.rios@correo.com
```

- **Create:** agrega el contacto al archivo. Si ya hay uno con ese ID, no lo deja.
- **Read:** si se escribe un ID, busca ese contacto y llena el formulario. Si el ID está vacío, vuelve a leer todo el archivo y lo muestra en la tabla.
- **Update:** cambia los datos del contacto que tenga ese ID.
- **Delete:** pregunta si de verdad lo quiere borrar y lo quita del archivo.
- **Limpiar:** borra lo que haya en el formulario.

También se puede hacer clic en una fila de la tabla para pasar ese contacto al formulario. Antes de guardar se revisa que el ID sea un número positivo, que no falten campos, que el teléfono tenga entre 7 y 15 dígitos y que el correo tenga un formato válido.

Para no dañar el archivo si algo falla a mitad de camino, primero se escribe en un archivo temporal y después ese reemplaza a `contactos.txt`.

## Cómo correrlo

Necesita Java 11 o más nuevo (yo usé el JDK 17):

```bash
javac -encoding UTF-8 -d out src/crud/*.java
java -cp out crud.Principal
```

El archivo `contactos.txt` se crea en la carpeta desde donde se corre el programa. Si se quiere usar otro archivo, se pasa la ruta como argumento: `java -cp out crud.Principal agenda.txt`.

## Clases

- `Principal`: arranca el programa.
- `VentanaContactos`: la ventana con el formulario, los botones y la tabla.
- `ArchivoContactos`: todo lo que tiene que ver con leer y escribir el `.txt`.
- `Contacto`: los datos de un contacto y cómo pasarlo a una línea de texto y al revés.

![Diagrama de clases](docs/diagramas/a6_crud_clases.png)

![Diagrama de casos de uso](docs/diagramas/a6_crud_casos_uso.png)

## Capturas

![Create](docs/capturas/a6_03_create_resultado.png)
![Read](docs/capturas/a6_04_read.png)
![Update](docs/capturas/a6_05_update.png)
![Delete](docs/capturas/a6_06_delete_confirmar.png)
