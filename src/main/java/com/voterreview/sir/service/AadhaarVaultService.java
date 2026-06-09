package com.voterreview.sir.service;

import com.voterreview.sir.config.SirProperties;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Service;

@Service
public class AadhaarVaultService {

    private static final ScopedValue<String> SECURITY_SALT = ScopedValue.newInstance();

    private final SirProperties properties;

    public AadhaarVaultService(SirProperties properties) {
        this.properties = properties;
    }

    public @NonNull String secureToken(@NonNull String identityMaterial) {
        return ScopedValue.where(SECURITY_SALT, properties.identity().salt()).call(() -> digest(identityMaterial));
    }

    private @NonNull String digest(@NonNull String identityMaterial) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            digest.update(SECURITY_SALT.get().getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest.digest(identityMaterial.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 provider is unavailable", ex);
        }
    }
}
