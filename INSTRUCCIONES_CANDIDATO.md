## Objetivo
Recibirás una aplicación móvil Android con su servicio backend. Parte del proyecto ya se encuentra implementada y una funcionalidad está pendiente de desarrollo.

El objetivo es conocer cómo abordas un requerimiento, cómo estructuras tu solución, cómo validas su funcionamiento y cómo explicas las decisiones que tomas.

## Funcionalidad solicitada: Transferencias programadas
Desarrolla en **Kotlin con Jetpack Compose** el módulo de **Transferencias Programadas** integrado con el servicio backend incluido en el repositorio.

La funcionalidad debe permitir:

1. Consultar y visualizar transferencias programadas.
2. Crear una transferencia, ingresando destinatario, monto, fecha de programación y descripción opcional.
3. Consultar el detalle de una transferencia.
4. Cancelar una transferencia pendiente.
5. Mostrar información comprensible durante la carga y ante resultados vacíos o errores.
6. Validar los datos ingresados y reflejar el resultado de las operaciones.

El backend ya cuenta con las operaciones necesarias. Puedes consultar el código existente y utilizar las herramientas que consideres apropiadas para integrarte.

La organización de componentes, la gestión de estado y la estructura de la solución quedan a tu criterio.

## Herramientas
Se permite usar documentación oficial, Internet y herramientas de IA (por ejemplo, Codex, Claude o ChatGPT) para investigar y desarrollar. Sin embargo, no está permitido compartir el código completo del repositorio con la IA; úsala solo para consultas o desarrollos puntuales.

Debes **comprender, comprobar y poder explicar** el código que entregues.

El archivo de análisis que se solicita a continuación debe estar **redactado por ti**, con tus propias palabras y sin generación automática del texto. No evaluamos redacción formal, sino tu razonamiento.

## Entregables

### 1. Código fuente
Comparte el enlace al repositorio con la funcionalidad implementada y los cambios que hayas realizado. El proyecto debe poder ejecutarse siguiendo el README inicial; si necesitas cambiar comandos de arranque, documenta únicamente esos cambios.

### 2. Archivo `ANALISIS.txt`
Inclúyelo en la raíz del repositorio. Escribe de manera breve y natural:

- Qué desarrollaste y cómo funciona.
- Cuáles fueron las dificultades principales y cómo las abordaste.
- Qué decisiones técnicas tomaste y por qué.
- Cómo verificaste los resultados.
- Qué herramientas utilizaste y en qué te ayudaron.
- Qué harías diferente con más tiempo.

No existe una extensión mínima ni se requiere formato Markdown.

### 3. Video explicativo (5–8 minutos)
Comparte un video de pantalla con tu voz, sin necesidad de edición profesional, donde:

- Demuestres el funcionamiento de la nueva funcionalidad.
- Muestres una validación o escenario alternativo al flujo exitoso.
- Expliques cómo organizaste el código y una decisión técnica importante.
- Describas una dificultad que encontraste y cómo la resolviste.

Puedes mostrar el código, el emulador y el backend cuando lo consideres necesario.

## Criterios de evaluación
- **Cumplimiento funcional:** que las operaciones solicitadas funcionen.
- **Calidad técnica:** claridad, organización y mantenibilidad.
- **Manejo de datos y estados:** comportamiento razonable durante interacciones y llamadas al backend.
- **Resolución de problemas:** investigación, pruebas y verificación.
- **Criterio e iniciativa:** se valorarán observaciones o propuestas de mejora bien fundamentadas sobre la solución existente, aunque no hayan sido solicitadas expresamente.
- **Comunicación técnica:** capacidad de explicar decisiones, funcionamiento y limitaciones.

**Las mejoras adicionales son opcionales.** Si identificas o implementas alguna, puedes describirla en `ANALISIS.txt` y dedicarle una parte de tu video para explicar qué observaste, por qué importa y cómo la comprobarías o corregiste. Las propuestas relevantes se valorarán, aunque no hayas tenido tiempo de implementarlas.

## Forma de entrega
1. Enlace al repositorio.
2. Archivo `ANALISIS.txt` incluido en el repositorio.
3. Enlace accesible al video (5–8 minutos).

No buscamos únicamente una solución que compile. Queremos comprender cómo abordas el desarrollo y las razones que sustentan lo que entregas.
