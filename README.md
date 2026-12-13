# Lago Campo de Sueño - Sistema de reservas (DSY1102 EFT)

Aplicación de escritorio JavaFX + MySQL para gestionar reservas de sitios de carpa, cabañas y casas rodantes.

## Ejecutar
1. Ejecutar `sql/schema.sql` en MySQL.
2. Definir las variables de entorno `DB_USER` y `DB_PASS` (y `DB_URL` si no usan la conexión local por defecto). No se suben al repositorio.
3. Abrir el proyecto en el IDE con Java 21 y ejecutar `mvn javafx:run`.
4. Para ingresar datos: menú Reservas > Nueva reserva (Ctrl+N). Al guardar, los datos se envían a MySQL.

## Vista previa del formulario
Abrir `vista_previa/formulario_reserva.html` en el navegador. Muestra cómo se ve y valida el formulario, pero no se conecta a la base de datos.

## Integrantes
- John Venegas
- Jefferson Burgos
