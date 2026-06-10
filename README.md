# Hola Mundo: Entornos con Docker y Spring Boot

Demo minima para entender como una **misma aplicacion** se comporta distinto
segun el **entorno** en que se ejecuta, usando Docker.

No hace falta saber Spring Boot. Lo unico que hay que saber de la aplicacion:

> Es un servidor web con una sola pagina (`/`) que devuelve un saludo.
> El texto del saludo **se configura desde fuera**, segun el entorno.

## Estructura del proyecto

```
holamundo-docker/
├── Dockerfile                 # receta para construir la imagen (comentado linea a linea)
├── docker-compose.dev.yml     # entorno de desarrollo (puerto 8080)
├── docker-compose.prod.yml    # entorno de produccion (puerto 9090)
├── pom.xml                    # dependencias (Maven)
└── src/main/
    ├── java/com/ejemplo/holamundo/
    │   └── HolaMundoApplication.java    # TODA la app: una clase
    └── resources/
        ├── application.yml          # configuracion por defecto
        ├── application-dev.yml      # saludo de desarrollo
        └── application-prod.yml     # saludo de produccion
```

## Requisitos

Solo **Docker Desktop** (o Docker + Compose en Linux). No hace falta instalar
Java ni Maven: la compilacion ocurre dentro de Docker.

---

## Guion de la demo (3 pasos)

### Paso 1 — Construir y ejecutar la imagen a mano

```bash
docker build -t holamundo .
docker run --rm -p 8080:8080 holamundo
```

Abrir http://localhost:8080 (o `curl localhost:8080`):

```json
{"mensaje":"Hola Mundo (sin perfil)","entorno":"ninguno"}
```

**Idea clave:** la app esta dentro de una "caja" (imagen). No hemos elegido
entorno, asi que usa la configuracion por defecto.

Parar con Ctrl+C.

### Paso 2 — La misma imagen, configurada desde fuera

```bash
docker run --rm -p 8080:8080 -e SPRING_PROFILES_ACTIVE=dev holamundo
```

```json
{"mensaje":"Hola desde DESARROLLO 🛠️","entorno":"dev"}
```

Y ahora con prod (¡sin reconstruir nada!):

```bash
docker run --rm -p 8080:8080 -e SPRING_PROFILES_ACTIVE=prod holamundo
```

```json
{"mensaje":"Hola desde PRODUCCIÓN 🚀","entorno":"prod"}
```

**Idea clave:** la imagen es la misma. Lo que cambia es una **variable de
entorno** (`-e`) que se inyecta al arrancar. Esto es "build once, deploy
anywhere": se construye una vez y se configura en cada destino.

### Paso 3 — Docker Compose: los dos entornos A LA VEZ

En lugar de escribir comandos largos, cada entorno se describe en un fichero:

```bash
docker compose -f docker-compose.dev.yml up -d --build
docker compose -f docker-compose.prod.yml up -d --build
```

Ahora conviven los dos:

```bash
curl localhost:8080   # → Hola desde DESARROLLO 🛠️   (entorno dev)
curl localhost:9090   # → Hola desde PRODUCCIÓN 🚀   (entorno prod)
```

Comprobar que hay dos contenedores corriendo:

```bash
docker ps
```

**Idea clave:** misma imagen, dos contenedores, dos configuraciones, dos
puertos. Asi se gestionan entornos reales (con bases de datos, redes, etc.):
igual que esto, solo que con mas servicios en cada fichero.

### Limpieza

```bash
docker compose -f docker-compose.dev.yml down
docker compose -f docker-compose.prod.yml down
```

---

## Preguntas para los alumnos

1. ¿Donde esta definido el texto "Hola desde DESARROLLO"? ¿En el codigo Java
   o en la configuracion? ¿Por que importa la diferencia?
2. Si quisieramos un tercer entorno "staging" con su propio saludo en el
   puerto 7070, ¿que dos ficheros habria que crear/copiar? (Pista: ninguno
   es un .java)
3. ¿Por que el Dockerfile copia primero el `pom.xml` solo y despues el
   codigo? (Pista: hacer dos builds seguidos y mirar cuanto tarda el segundo)
4. ¿Que ventaja tiene que la imagen de dev y la de prod sean identicas,
   frente a compilar una version distinta para cada entorno?

## Ejercicio propuesto

Crear el entorno **staging**: copiar `application-dev.yml` a
`application-staging.yml` con otro saludo, copiar un compose con
`SPRING_PROFILES_ACTIVE: staging`, `name: holamundo-staging`,
`container_name: holamundo-staging` y puerto `7070:8080`, y levantar los
TRES entornos a la vez.
