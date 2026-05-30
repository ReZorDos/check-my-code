package com.technokratos.agona.service;

import com.technokratos.agona.config.properties.MinioProperties;
import com.technokratos.agona.enums.FileType;
import com.technokratos.agona.exception.MinioReadException;
import com.technokratos.agona.model.Submission;
import com.technokratos.agona.model.SubmissionFile;
import io.minio.GetObjectArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.errors.MinioException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

@Service
@RequiredArgsConstructor
public class FileService {

    private final MinioClient minioClient;
    private final MinioProperties minioProperties;

    public String uploadFileToMinio(MultipartFile file) {
        try {
            String minioObjectKey = UUID.randomUUID().toString();

            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(minioProperties.getBucketName())
                    .object(minioObjectKey)
                    .stream(file.getInputStream(), file.getSize(), -1)
                    .contentType(file.getContentType())
                    .build());
            return minioObjectKey;

        } catch (MinioException | IOException | NoSuchAlgorithmException | InvalidKeyException e) {
            throw new MinioReadException("Failed to read file from MinIo: " + e.getMessage());
        }
    }

    public String uploadBytesToMinio(byte[] content, String contentType) {
        try (ByteArrayInputStream bais = new ByteArrayInputStream(content)) {
            String minioObjectKey = UUID.randomUUID().toString();

            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(minioProperties.getBucketName())
                    .object(minioObjectKey)
                    .stream(bais, content.length, -1)
                    .contentType(contentType)
                    .build());

            return minioObjectKey;

        } catch (MinioException | IOException | NoSuchAlgorithmException | InvalidKeyException e) {
            throw new RuntimeException("Failed to read file from MinIo: " + e.getMessage(), e);
        }
    }

    public int countLines(byte[] content) {
        if (content.length == 0) return 0;
        String text = new String(content, StandardCharsets.UTF_8);
        return text.replace("\r\n", "\n").replace("\r", "\n").split("\n", -1).length;
    }

    public String readFileContentFromMinio(String objectKey) {
        try (InputStream inputStream = minioClient.getObject(
                GetObjectArgs.builder()
                        .bucket(minioProperties.getBucketName())
                        .object(objectKey)
                        .build()
        )) {
            byte[] content = inputStream.readAllBytes();
            return new String(content, StandardCharsets.UTF_8);
        } catch (MinioException | IOException | InvalidKeyException | NoSuchAlgorithmException e) {
            throw new MinioReadException("Failed to read file from MinIo: " + e.getMessage());
        }
    }

    public List<SubmissionFile> extractAndUploadZip(MultipartFile zipFile, Submission submission) {
        List<SubmissionFile> submissionFiles = new ArrayList<>();

        try (ZipInputStream zipInputStream = new ZipInputStream(zipFile.getInputStream())) {
            ZipEntry entry;

            while ((entry = zipInputStream.getNextEntry()) != null) {
                if (entry.isDirectory()) {
                    continue;
                }
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                byte[] buffer = new byte[8192];
                int length;
                while ((length = zipInputStream.read(buffer)) != -1) {
                    baos.write(buffer, 0, length);
                }
                byte[] fileContent = baos.toByteArray();

                String filePath = entry.getName();
                String contentType = getContentType(filePath);

                String minioObjectKey = uploadBytesToMinio(fileContent, contentType);
                SubmissionFile submissionFile = SubmissionFile.builder()
                        .minioObjectKey(minioObjectKey)
                        .filePath(filePath)
                        .fileSize((long) fileContent.length)
                        .totalLines(countLines(fileContent))
                        .fileType(detectFileType(filePath))
                        .submission(submission)
                        .build();

                submissionFiles.add(submissionFile);
            }
        } catch (IOException e) {
            throw new MinioReadException("Failed to read file from MinIo: " + e.getMessage());
        }
        return submissionFiles;
    }

    private String getContentType(String filePath) {
        if (filePath == null) return "application/octet-stream";

        String fileName = extractFileNameFromPath(filePath);
        String lowerName = fileName.toLowerCase();

        if (lowerName.endsWith(".txt")) return "text/plain";
        if (lowerName.endsWith(".pdf")) return "application/pdf";
        if (lowerName.endsWith(".jpg") || lowerName.endsWith(".jpeg")) return "image/jpeg";
        if (lowerName.endsWith(".png")) return "image/png";
        if (lowerName.endsWith(".gif")) return "image/gif";
        if (lowerName.endsWith(".html") || lowerName.endsWith(".htm")) return "text/html";
        if (lowerName.endsWith(".css")) return "text/css";
        if (lowerName.endsWith(".js")) return "application/javascript";
        if (lowerName.endsWith(".json")) return "application/json";
        if (lowerName.endsWith(".xml")) return "application/xml";
        if (lowerName.endsWith(".java")) return "text/x-java-source";
        if (lowerName.endsWith(".py")) return "text/x-python";
        if (lowerName.endsWith(".md")) return "text/markdown";
        if (lowerName.endsWith(".csv")) return "text/csv";
        if (lowerName.endsWith(".zip")) return "application/zip";

        return "application/octet-stream";
    }

    public String extractFileNameFromPath(String filePath) {
        if (filePath == null || filePath.isEmpty()) {
            return "unknown";
        }
        int lastSlash = Math.max(filePath.lastIndexOf('/'), filePath.lastIndexOf('\\'));
        if (lastSlash >= 0) {
            return filePath.substring(lastSlash + 1);
        }
        return filePath;
    }

    public FileType detectFileType(String filePath) {
        if (filePath == null) return FileType.UNKNOWN;

        String name = extractFileNameFromPath(filePath).toLowerCase();
        int dotIndex = name.lastIndexOf('.');
        if (dotIndex == -1) return FileType.UNKNOWN;

        String extension = name.substring(dotIndex + 1);
        return switch (extension) {
            case "java"                  -> FileType.JAVA;
            case "kt", "kts"            -> FileType.KOTLIN;
            case "py"                   -> FileType.PYTHON;
            case "js"                   -> FileType.JAVASCRIPT;
            case "ts"                   -> FileType.TYPESCRIPT;
            case "c"                    -> FileType.C;
            case "cpp", "cc", "cxx"     -> FileType.CPP;
            case "cs"                   -> FileType.C_SHARP;
            case "go"                   -> FileType.GO;
            case "rs"                   -> FileType.RUST;
            case "html", "htm"          -> FileType.HTML;
            case "css"                  -> FileType.CSS;
            case "json"                 -> FileType.JSON;
            case "xml"                  -> FileType.XML;
            case "yaml", "yml"          -> FileType.YAML;
            case "md"                   -> FileType.MARKDOWN;
            case "sql"                  -> FileType.SQL;
            case "txt"                  -> FileType.TEXT;
            case "properties"           -> FileType.PROPERTIES;
            default                     -> FileType.UNKNOWN;
        };
    }

}
