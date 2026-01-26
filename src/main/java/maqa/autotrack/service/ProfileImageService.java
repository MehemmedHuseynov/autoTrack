package maqa.autotrack.service;

import io.minio.*;
import io.minio.http.Method;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.Set;
import java.util.UUID;

@Service
public class ProfileImageService {

    private static final Set<String> ALLOWED = Set.of("image/jpeg", "image/png", "image/webp");

    private final MinioClient minioClient;

    @Value("${minio.bucket}")
    private String bucket;

    public ProfileImageService(MinioClient minioClient) {
        this.minioClient = minioClient;
    }

    public String uploadAvatar(Long userId, MultipartFile file) throws Exception {
        if (file == null || file.isEmpty()) throw new IllegalArgumentException("File boşdur");
        if (!ALLOWED.contains(file.getContentType())) throw new IllegalArgumentException("Yalnız jpg/png/webp olar");
        if (file.getSize() > 2 * 1024 * 1024) throw new IllegalArgumentException("Max 2MB");

        boolean exists = minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucket).build());
        if (!exists) minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());

        String ext = switch (file.getContentType()) {
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            default -> ".jpg";
        };

        String objectKey = "users/" + userId + "/avatar-" + UUID.randomUUID() + ext;

        minioClient.putObject(
                PutObjectArgs.builder()
                        .bucket(bucket)
                        .object(objectKey)
                        .contentType(file.getContentType())
                        .stream(file.getInputStream(), file.getSize(), -1)
                        .build()
        );

        return minioClient.getPresignedObjectUrl(
                GetPresignedObjectUrlArgs.builder()
                        .bucket(bucket)
                        .object(objectKey)
                        .method(Method.GET)
                        .expiry(60 * 60 * 24)
                        .build()
        );
    }
}
