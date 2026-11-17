package cl.duoc.msproductos.services;

import io.minio.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.PostConstruct;
import java.io.InputStream;
import java.util.UUID;

@Slf4j
@Service
public class MinioService {

    private final MinioClient minioClient;

    @Value("${minio.bucket-name}")
    private String bucketName;

    @Value("${minio.public-url}")
    private String publicUrl;

    public MinioService(MinioClient minioClient) {
        this.minioClient = minioClient;
    }

    // Se ejecuta al iniciar la aplicación para asegurar que el bucket exista y sea público
    @PostConstruct
    public void initBucket() {
        log.info("Iniciando validación de bucket de MinIO: [{}]", bucketName);
        try {
            boolean found = minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucketName).build());
            if (!found) {
                log.info("El bucket [{}] no existe. Procediendo a crearlo...", bucketName);
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build());

                // Configurar política de acceso público de solo lectura (Read-Only)
                String policy = """
                    {
                      "Version": "2012-10-17",
                      "Statement": [
                        {
                          "Action": ["s3:GetObject"],
                          "Effect": "Allow",
                          "Principal": "*",
                          "Resource": ["arn:aws:s3:::%s/*"]
                        }
                      ]
                    }
                    """.formatted(bucketName);

                minioClient.setBucketPolicy(
                        SetBucketPolicyArgs.builder().bucket(bucketName).config(policy).build()
                );
                log.info("Bucket [{}] creado y política de lectura pública configurada exitosamente.", bucketName);
            } else {
                log.info("El bucket [{}] ya existe. Validación omitida.", bucketName);
            }
        } catch (Exception e) {
            log.error("Error crítico inicializando el bucket de MinIO [{}]. Causa: {}", bucketName, e.getMessage());
            throw new RuntimeException("Error inicializando el bucket de MinIO", e);
        }
    }

    // Lista blanca de formatos de imagen permitidos para el méto.do uploadFile:
    private static final java.util.List<String> ALLOWED_CONTENT_TYPES = java.util.List.of(
            "image/jpeg",
            "image/png",
            "image/webp"
    );
    public String uploadFile(MultipartFile file) {
        // Validación estricta de tipo MIME. Se sirve del static final declarado anteriormente.
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType.toLowerCase())) {
            log.warn("Subida rechazada: Tipo de archivo no permitido [{}]", contentType);
            throw new IllegalArgumentException("Formato de archivo no válido. Solo se permiten imágenes JPG, PNG o WEBP.");
        }

        String originalFilename = file.getOriginalFilename() != null ? file.getOriginalFilename().replace(" ", "_") : "archivo_sin_nombre";
        log.info("Iniciando subida de archivo a MinIO. Nombre original: [{}], Tamaño: {} bytes", originalFilename, file.getSize());

        try {
            // Generar un nombre único para evitar sobreescribir archivos
            String fileName = UUID.randomUUID().toString() + "_" + originalFilename;
            InputStream inputStream = file.getInputStream();

            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(bucketName)
                            .object(fileName)
                            .stream(inputStream, file.getSize(), -1)
                            .contentType(file.getContentType())
                            .build()
            );

            String finalUrl = publicUrl + "/" + bucketName + "/" + fileName;
            log.info("Archivo subido exitosamente a MinIO. Identificador asignado: [{}]", fileName);

            return finalUrl;

        } catch (Exception e) {
            log.error("Error al intentar subir el archivo [{}] a MinIO. Causa: {}", originalFilename, e.getMessage());
            throw new RuntimeException("Error al subir el archivo a MinIO", e);
        }
    }

    public void deleteFile(String fileUrl) {
        if (fileUrl == null || fileUrl.isBlank()) {
            return;
        }

        // Prefijo esperado: http://localhost:9000/productos/
        String bucketPrefix = publicUrl + "/" + bucketName + "/";

        // Si la imagen es externa (ej. datos semilla de Flyway) y no de nuestro MinIO, omitimos
        if (!fileUrl.startsWith(bucketPrefix)) {
            log.debug("La URI [{}] no pertenece al bucket local de MinIO. Se omite eliminación física.", fileUrl);
            return;
        }

        String objectName = fileUrl.substring(bucketPrefix.length());
        log.info("Iniciando eliminación de archivo en MinIO. Objeto: [{}]", objectName);

        try {
            minioClient.removeObject(
                    RemoveObjectArgs.builder()
                            .bucket(bucketName)
                            .object(objectName)
                            .build()
            );
            log.info("Archivo [{}] eliminado exitosamente de MinIO.", objectName);
        } catch (Exception e) {
            // Solo registramos advertencia para no bloquear la actualización/eliminación del producto en BD
            log.warn("No se pudo eliminar el archivo [{}] de MinIO. Causa: {}", objectName, e.getMessage());
        }
    }
}