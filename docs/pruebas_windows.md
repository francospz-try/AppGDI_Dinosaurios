# Pruebas manuales en un Windows limpio

Para quien prueba el instalador **Embebido** (y, al final, el Headless) en una
computadora que nunca tuvo AppGDI. Marque cada casilla y anote lo que no
coincida, con una captura y el archivo `arranque.log`.

Datos del equipo (anótelos): versión de Windows (`winver`), idioma, nombre de
usuario (¿tiene tildes o ñ?), espacio libre en C:, antivirus, si hay un
PostgreSQL instalado.

Lo ideal es un usuario estándar (sin administrador) cuyo nombre tenga tilde,
por ejemplo `José`. Si no puede crearlo, pruebe con el suyo y anótelo.

## 1. Descarga y SmartScreen

- [ ] Descargue `AppGDI-Dinosaurios-Embebido-Windows-x64.exe` y `SHA256SUMS.txt` de
      la página de Releases.
- [ ] En PowerShell: `Get-FileHash .\AppGDI-Dinosaurios-Embebido-Windows-x64.exe`. El
      valor coincide con el de `SHA256SUMS.txt`.
- [ ] Con Edge: avisa que el archivo «no se descarga habitualmente». «…» → **Conservar**;
      en «Asegúrese de que confía en…» («Editor: Desconocido»), flecha de **Eliminar** →
      **Mantener de todos modos**. Después, Windows puede no mostrar la ventana azul.
- [ ] Con otro navegador: al abrirlo aparece «Windows protegió su PC», sin editor. Captura.
- [ ] **Más información** muestra «Editor: Editor desconocido»; **Ejecutar de todas formas**
      abre el asistente.
- [ ] No aparece el aviso de Control de cuentas de usuario (UAC): no pide
      administrador.

## 2. Instalación

- [ ] La carpeta propuesta es `C:\Users\<usuario>\AppData\Local\Programs\AppGDI-Dinosaurios-Embebido`
      (no `Program Files`).
- [ ] El asistente está en español y termina sin errores.
- [ ] En el menú Inicio, carpeta «AppGDI Dinosaurios (Embebido)», hay cinco accesos:
      abrir, detener PostgreSQL, respaldar, restaurar y desinstalar.
- [ ] No se instaló Docker, WSL ni Hyper-V, ni se pidió activar la virtualización.

## 3. Primera ejecución

- [ ] Al responder la pregunta siguiente aparece «Preparando la base de datos de AppGDI por
      primera vez», encima de las demás ventanas. Anote cuántos segundos tarda hasta la
      ventana principal.
- [ ] Al abrir, pregunta si quiere cambiar la contraseña de `gdi_app`. Pruebe «Sí» con una clave
      corta (debe rechazarla) y luego una válida de 16 o más caracteres.
- [ ] Se abre la ventana principal **sin** una ventana negra de consola detrás.
- [ ] Existe `%LOCALAPPDATA%\AppGDI-Dinosaurios\embebido` con `postgresql\`,
      `config.ini`, `base-lista`, `arranque.log` y `postgresql.log`. Anote el tamaño
      de `postgresql\` (unos 70 MB).
- [ ] En el Administrador de tareas (Detalles) hay varios `postgres.exe` del usuario.
- [ ] Busque un cliente con «clinica» (sin tilde): aparecen los que dicen «CLÍNICA».
- [ ] Registre un cliente de prueba y anote su nombre.

## 4. Cierre y siguientes ejecuciones

- [ ] Cierre AppGDI con la X. En unos segundos no queda ningún `postgres.exe` ni
      `javaw.exe`, y no existe `postgresql\postmaster.pid`.
- [ ] Ábrala otra vez: no muestra el aviso de primera vez, abre en pocos segundos y el
      cliente de prueba sigue ahí.
- [ ] Con AppGDI abierta, ábrala de nuevo desde el menú: aparece «AppGDI ya está
      abierta» y no se abre una segunda ventana.

## 5. Cierre brusco

- [ ] Con AppGDI abierta, finalice `javaw.exe` en el Administrador de tareas.
      Los `postgres.exe` siguen activos (es lo esperado).
- [ ] Abra AppGDI: arranca normalmente, sin errores de bloqueo, y el cliente de prueba
      sigue. Al cerrarla, no queda ningún `postgres.exe`.
- [ ] Repita finalizando también los `postgres.exe` («Finalizar árbol de procesos»)
      antes de volver a abrir. Arranca y los datos siguen.
- [ ] Opcional: con AppGDI abierta, reinicie Windows. Después del reinicio abre
      normalmente.

## 6. Otro PostgreSQL en el puerto 5432

Si el equipo ya tiene PostgreSQL (o instale el de EDB para esta prueba):

- [ ] Con ese servidor activo en 5432 (`netstat -ano | findstr :5432`), AppGDI abre y
      funciona. `db.puerto` en `config.ini` **no** es 5432.
- [ ] El otro PostgreSQL sigue funcionando y sus bases no cambiaron.
- [ ] Defina la variable de usuario `PGPORT=5432` (y, si quiere, `PGDATA`), cierre
      sesión y vuelva a entrar: AppGDI sigue abriendo.

## 7. Espacio en disco

- [ ] Anote el espacio libre antes y después de instalar y de la primera ejecución.
- [ ] Opcional, en una máquina virtual o una unidad USB: con menos de 300 MB libres y
      sin datos previos (borre `%LOCALAPPDATA%\AppGDI-Dinosaurios\embebido`), AppGDI
      muestra «No hay espacio suficiente…» con los MB libres y los necesarios, en vez
      de un error de PostgreSQL.

## 8. Permisos del rol del aplicativo

- [ ] Abra `config.ini`: `db.usuario` es `gdi_app`.
- [ ] En la pestaña de conexión del aplicativo, la conexión es con `gdi_app`.
- [ ] Opcional, con `psql` de otra instalación: conectado como `gdi_app` al puerto de
      `config.ini`, `DELETE FROM comprobante;` da «permission denied».

## 9. Respaldo y restauración

- [ ] Con AppGDI cerrada, «Respaldar la base de AppGDI» propone
      `AppGDI-respaldo-<fecha>.zip` en su carpeta de usuario; guárdelo en Documentos.
      Aparece «Respaldo guardado…» y el `.zip` pesa unos 9 MB.
- [ ] Con AppGDI abierta, el respaldo se niega con «AppGDI ya está abierta».
- [ ] Abra AppGDI, dé de baja el cliente de prueba y ciérrela.
- [ ] «Restaurar un respaldo de AppGDI», elija el `.zip` y confirme. Aparece la carpeta
      `antes-de-restaurar-<fecha>`. Al abrir AppGDI, el cliente de prueba está activo
      otra vez.
- [ ] Copie el `.zip` a otra computadora con AppGDI y restáurelo allí: abre con los
      mismos datos.
- [ ] Clic derecho en «Restaurar un respaldo de AppGDI» → «Ejecutar como administrador»,
      restaure el mismo `.zip` y abra AppGDI de forma normal: abre sin error de
      «PostgreSQL no arrancó».

## 10. Rutas con espacios y tildes

- [ ] Si el usuario no tiene tildes: reinstale eligiendo la carpeta
      `C:\Users\<usuario>\Documents\Programas José\AppGDI` y repita 3 y 4.

## 11. Actualizar y desinstalar

- [ ] Con AppGDI cerrada, ejecute otra vez el instalador (o uno más nuevo): termina sin
      «archivo en uso» y los datos siguen.
- [ ] Desinstale desde el menú Inicio o Configuración → Aplicaciones: no quedan
      `postgres.exe` activos ni la carpeta del programa. La carpeta
      `%LOCALAPPDATA%\AppGDI-Dinosaurios\embebido` **sí** queda (los datos no se borran).

## 12. Variante Headless (resumen)

- [ ] Instale `AppGDI-Dinosaurios-Headless-Windows-x64.exe`. Usa
      `%LOCALAPPDATA%\AppGDI-Dinosaurios\headless`, aparte de la Embebida.
- [ ] Al cerrar AppGDI, `postgres.exe` **sigue** activo; al abrirla de nuevo, arranca
      enseguida.
- [ ] «Detener PostgreSQL de AppGDI» lo detiene.

## Qué enviar

Las casillas marcadas, los tiempos y tamaños anotados, capturas de SmartScreen y de
cualquier error, y `arranque.log` y `postgresql.log` de la carpeta de datos.

## Resultados: 29/11/2026, máquina virtual con Windows 11

Equipo: Windows 11 Pro 26H2, compilación 26300.9457, en español (región Perú, página de códigos
1252), recién instalado. Máquina virtual QEMU 11.1.3 / libvirt 12.9.0 con KVM, UEFI, TPM 2.0,
4 GB de memoria, 4 núcleos, disco de 64 GB. Usuario «José», administrador con UAC por defecto;
Microsoft Defender activo, Smart App Control en evaluación, sin otro PostgreSQL y sin el
redistribuible de Visual C++. Espacio libre inicial: unos 41 GB.

Se empezó con **v1.1.8**, que no pasa de la primera ejecución (fallo 1). Desde ahí se usó el
instalador que construyó la CI de la PR #4 (ejecución 46305663722; se rotula 1.1.9;
SHA-256 del `.exe` `19f205e04ed4…`). «Pasa» es con ese instalador, salvo que se indique.

| Caso | Resultado | Detalle |
|---|---|---|
| 1 Hash (v1.1.8) | Pasa | Igual a `SHA256SUMS.txt`. |
| 1 Aviso de Edge (v1.1.8) | Pasa | «No se descarga habitualmente»; «Editor: Desconocido»; «Mantener de todos modos». Después Windows no mostró la ventana azul: el archivo quedó sin la marca de internet y con la de Edge. |
| 1 «Windows protegió su PC» (v1.1.8 y PR #4) | Pasa | Con una copia a la que se puso la marca de internet, como la de otro navegador (simulado). Primera vista sin editor; tras «Más información», «Editor: Editor desconocido». |
| 1 Sin UAC | Pasa | |
| 2 Carpeta propuesta, asistente en español, cinco accesos | Pasa | |
| 2 Sin Docker, WSL ni Hyper-V | Pasa | No se instalaron. |
| 3 Primera ejecución con **v1.1.8** | **Falla** | **Fallo 1:** «initdb terminó con código -1073741515». |
| 3 Primera ejecución | Pasa | Unos 30 s hasta la ventana principal. |
| 3 Aviso «Preparando…» visible | **Falla** | **Fallo 2:** tapado por la pregunta y después por el Explorador. Con la corrección de la PR #5 pasa en la misma máquina (`PruebaPrimeraVez`). |
| 3 Contraseña corta rechazada y válida aceptada | Pasa | El campo no recibía el foco; corregido en la PR #5. |
| 3 Sin consola | Pasa | |
| 3 Carpeta de datos | Pasa | `postgresql\`: 67,8 MB. |
| 3 Procesos `postgres.exe` | Pasa | Seis, del usuario. |
| 3 Búsqueda sin tilde | Pasa | «clinica», «CLINICA», «clínica» y «CLÍNICA»: 111 clientes en los cuatro casos. |
| 3 Cliente de prueba | Pasa | RUC ficticio 20999999991, «Clínica de Prueba Ñandú». |
| 4 Cierre sin procesos ni `postmaster.pid` | Pasa | |
| 4 Segunda apertura | Pasa | Unos 2 s; el cliente sigue. |
| 4 Segunda instancia | Pasa | «AppGDI ya está abierta». |
| 5 Finalizar `javaw.exe` y reabrir | Pasa | Quedaban seis `postgres.exe`; al cerrar, ninguno. Se finalizó por comandos. |
| 5 Finalizar también `postgres.exe` | Pasa | |
| 5 Reiniciar Windows con AppGDI abierta | Pasa | PostgreSQL se recuperó solo; los datos siguen. |
| 6 Otro PostgreSQL en 5432 | Pasa | Copia de los mismos binarios (no el de EDB); AppGDI usó 59742 y el otro siguió activo. |
| 6 Variables `PG*` | Pasa | `PGPORT`, `PGDATA`, `PGHOST`, `PGUSER`, `PGDATABASE` y `PGOPTIONS` del usuario, tras reiniciar. |
| 7 Espacio | Pasa | Libre: 41 215 MB antes, 40 731 tras instalar y 38 901 tras la primera ejecución (incluye la actividad propia de Windows). |
| 7 Menos de 300 MB | Pasa | Con 219 MB, el mensaje da los MB libres y los necesarios. |
| 8 `gdi_app` | Pasa | `db.usuario` y barra de estado; `DELETE`, `UPDATE`, `INSERT`, `TRUNCATE` y `CREATE TABLE` directos dan 42501. Por JDBC, no con `psql`. |
| 9 Respaldo | Pasa | 9,7 MB. |
| 9 Respaldo con AppGDI abierta | Pasa | Se niega. |
| 9 Dar de baja, restaurar y reabrir | Pasa | El cliente vuelve a estar activo; `antes-de-restaurar-…` creada. |
| 9 Restaurar en otra computadora | No probado | Se restauró en el mismo equipo, sobre una instalación portátil con datos nuevos: pasa. |
| 9 Restaurar como administrador y abrir sin elevar | Pasa | Lo restaurado queda a nombre de Administradores; el usuario conserva control total. |
| Primera ejecución como administrador y luego sin elevar | Pasa | Caso añadido. |
| 10 Rutas con espacios y tildes | Pasa | Usuario «José», y el portátil en `Documents\Programas José\AppGDI`. |
| 11 Instalar encima | Pasa | La misma versión; los datos siguen. |
| 11 Desinstalar | Pasa | Sin procesos ni programa; los datos quedan. |
| 12 Headless | Pasa | Datos aparte; PostgreSQL sigue al cerrar; «Detener» lo para. |
| Portátil (`.zip`) | Pasa | `Abrir AppGDI.cmd` y `restaurar.cmd` (este muestra una consola). v1.1.8 tampoco trae las DLL. |

**Fallo 1 (PR #4).** Faltan `vcruntime140.dll`, `vcruntime140_1.dll` y `msvcp140.dll` junto a
PostgreSQL. **Fallo 2 (PR #5).** Orden y visibilidad del aviso, y foco de la contraseña.

Sin probar: otra computadora física, Windows 10, cuenta sin permisos de administrador, otro
antivirus y PostgreSQL de EDB. La versión que reúne las PR #4 y #5 se probó después (siguiente
sección).

## Resultados: 29/11/2026, v1.1.14 (PR #4 y #5 juntas)

Misma máquina virtual, restaurada a su estado recién instalado antes de cada bloque. Archivos de
la versión publicada v1.1.14 (`b7743ca`), descargados con `curl` dentro de la máquina. SHA-256
iguales a `SHA256SUMS.txt`: instalador `836885ed52d8…`, portátil `7721732fe6fe…`. Sin
`vcruntime140.dll` en `System32`. Diálogos manejados con teclado y ratón virtuales.

| Caso | Resultado | Detalle |
|---|---|---|
| **Instalador Embebido** | | |
| 2 Asistente, carpeta, cinco accesos | Pasa | «versión 1.1.14»; sin UAC. |
| 3 Orden de los diálogos | Pasa | Primero la pregunta; el aviso aparece al responderla. |
| 3 Foco en la contraseña | Pasa | Se escribió sin hacer clic en el campo, también tras el rechazo de la clave corta. |
| 3 Aviso «Preparando…» | Pasa | Visible tras aceptar la contraseña. |
| 3 Ventana principal | Pasa | Entre 12 y 16 s tras aceptar la contraseña; sin consola. `postgresql\`: 67,8 MB; seis `postgres.exe`. |
| 3 Búsqueda con tildes | Pasa | «clinica», «clínica» y «CLÍNICA»: 111 clientes en los tres casos. |
| 3 Cliente de prueba | Pasa | RUC ficticio 20999999991, «Clínica de Prueba Ñandú»; 112 clientes. |
| 4 Cierre | Pasa | Sin `postgres.exe`, `javaw.exe` ni `postmaster.pid`. |
| 9 Respaldo | Pasa | 9,6 MB. |
| 9 Dar de baja, restaurar y reabrir | Pasa | El cliente vuelve; `antes-de-restaurar-…` creada. |
| **Portátil, en `Documents\Programas José\AppGDI`** | | |
| Primera ejecución con `Abrir AppGDI.cmd` | Pasa | Foco en la contraseña; aviso encima del Explorador desde la primera captura (menos de 1 s) hasta unos 12 s; ventana principal a los 13 s aproximadamente. |
| Búsqueda con tilde y cierre | Pasa | «clínica»: 111 clientes; sin procesos al cerrar. |
| `respaldar.cmd` y `restaurar.cmd` | Pasa | Respaldo de 9,6 MB; `antes-de-restaurar-…` creada (con los mismos datos, sin cambios intermedios). Ambos muestran una consola. |
| Apagar y encender Windows (AppGDI cerrada, tras restaurar) y reabrir | Pasa | 111 clientes con «clínica»; cierre sin procesos. |

Los tiempos se cuentan desde que se envió Intro en el diálogo de la contraseña, con capturas cada 4 s
(instalador) y cada 0,9 s (portátil).

Observación: entre que se oculta el aviso y aparece la ventana principal pasan menos de 2 s sin
nada de AppGDI en pantalla (medido en el portátil; en el instalador se ve el mismo hueco, pero
las capturas cada 4 s no permiten medirlo).

No se repitieron con v1.1.14 los demás casos, entre otros: SmartScreen (`curl` no pone la marca de
internet), ausencia de Docker y WSL, segunda instancia, cierre brusco, reinicio con AppGDI abierta,
otro PostgreSQL en 5432 y variables `PG*`, espacio, permisos de `gdi_app`, respaldo con AppGDI
abierta, restauración en otra instalación y como administrador, primera ejecución como
administrador, actualizar, desinstalar y Headless.

## Resultados: 01/12/2026, `.zip` de la entrega (v1.1.14)

Misma máquina virtual, restaurada a su estado recién instalado. Se probó
`AppGDI sin instalar y servidor propio.zip`, de la carpeta preparada para SharePoint (69,4 MB; SHA-256
`b5e11b591eae…`, comprobado dentro de la máquina). Se copió por la red local y se le puso la
marca de internet (`ZoneId=3`), como la de una descarga (simulado: no se descargó de SharePoint).
Diálogos manejados con teclado y ratón virtuales.

| Caso | Resultado | Detalle |
|---|---|---|
| Clic derecho → «Extraer todo» en `C:\AppGDI` | Pasa | 1676 archivos y 191,5 MB, igual que en el `.zip` (196,2 MB calculados en bloques de 4 KB). Todos heredan la marca de internet. |
| `Abrir AppGDI (sin instalar).cmd`, desde el Explorador | Pasa | «Advertencia de seguridad de Abrir archivo», «Editor desconocido» → **Ejecutar**. No salió la ventana azul de SmartScreen. |
| «Preguntar siempre antes de abrir este archivo» desmarcada | Pasa | Quita la marca de ese archivo; la vez siguiente no preguntó. |
| Primera ejecución, respondiendo «No» a cambiar la contraseña | Pasa | «Preparando…» visible encima del Explorador; la base quedó lista a los 29 s (`arranque.log` a `base-lista`). `postgresql\`: 67,8 MB; seis `postgres.exe` al terminar; sin consola. |
| Búsqueda | Pasa | «clinica» y «clínica»: 111 clientes. Con el cliente ficticio (RUC 20999999991, «Clínica de Prueba Ñandú»), «CLINICA»: 112. |
| Cierre, cuatro veces | Pasa | Sin `postgres.exe`, `javaw.exe` ni `postmaster.pid`. |
| `respaldar.cmd` | Pasa | 9,6 MB; muestra la misma advertencia y una consola. |
| Dar de baja al cliente, `restaurar.cmd` y reabrir | Pasa | Antes de restaurar, 0 resultados; después, el cliente vuelve. `antes-de-restaurar-…` creada. |

Observaciones: la carpeta propuesta al respaldar es la del usuario, y la ventana de restaurar se abre en
Documentos. Sin probar: la descarga real desde SharePoint y `con-servidor-propio` (solo se extrajo).
