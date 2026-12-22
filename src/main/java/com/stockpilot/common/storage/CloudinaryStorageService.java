package com.stockpilot.common.storage;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.stockpilot.common.exception.AppException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CloudinaryStorageService {

    private final Cloudinary cloudinary;

    @SuppressWarnings("unchecked")
    public String upload(String folder, MultipartFile file, UUID entityId) {
        try {
            Map<String, Object> result = cloudinary.uploader().upload(
                file.getBytes(),
                ObjectUtils.asMap(
                    "folder", folder + "/" + entityId,
                    "resource_type", "raw",
                    "type", "private",
                    "public_id", UUID.randomUUID().toString(),
                    "overwrite", false
                )
            );
            return (String) result.get("public_id");
        } catch (IOException e) {
            throw AppException.badRequest("Failed to upload file: " + e.getMessage());
        }
    }

    public String generateDownloadUrl(String publicId) {
        try {
            String apiSecret = cloudinary.config.apiSecret;
            String cloudName = cloudinary.config.cloudName;

            // Timestamp (current time + 1 hour)
            long timestamp = System.currentTimeMillis() / 1000 + 3600;

            // Signature: public_id + timestamp + api_secret (SHA-1)
            String toSign = publicId + timestamp + apiSecret;
            MessageDigest md = MessageDigest.getInstance("SHA-1");
            byte[] digest = md.digest(toSign.getBytes());
            String signature = Base64.getEncoder().encodeToString(digest).substring(0, 8);

            // URL format for raw/private asset
            return String.format(
                "https://res.cloudinary.com/%s/raw/private/%s?timestamp=%d&signature=%s",
                cloudName, publicId, timestamp, signature
            );
        } catch (Exception e) {
            throw AppException.badRequest("Failed to generate download URL");
        }
    }

    public void delete(String publicId) {
        try {
            cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());
        } catch (Exception e) {
            // log — don't throw on delete failure
        }
    }
}