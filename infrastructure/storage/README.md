# Archivos privados
Un único volumen Docker `practia_files`. Compose monta su subdirectorio `expedientes`
solo en Expedientes y `informes` solo en Evaluación. Un contenedor de inicialización
crea ambos directorios y establece propietario UID 10001. La IA no monta el volumen.
Las rutas internas nunca deben convertirse en URLs públicas. La descarga requerirá
autorización por expediente, participante y Escuela en los futuros casos de uso.
El volumen local permite comenzar en una sola VM. Para distribuir réplicas entre
máquinas se deberá implementar otro adaptador de almacenamiento persistente.
