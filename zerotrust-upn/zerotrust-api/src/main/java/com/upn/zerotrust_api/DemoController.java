package com.upn.zerotrust_api;

import com.azure.identity.DefaultAzureCredentialBuilder;
import com.azure.security.keyvault.secrets.SecretClient;
import com.azure.security.keyvault.secrets.SecretClientBuilder;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class DemoController {

    private final SecretClient secretClient;

    public DemoController(@Value("${azure.keyvault.uri}") String keyVaultUri) {
        this.secretClient = new SecretClientBuilder()
            .vaultUrl(keyVaultUri)
            .credential(new DefaultAzureCredentialBuilder().build())
            .buildClient();
    }

    @GetMapping("/publico")
    public Map<String, String> publico() {
        return Map.of("estado", "API Zero Trust activa");
    }

    @GetMapping("/perfil-seguro")
    public Map<String, Object> perfilSeguro(@AuthenticationPrincipal Jwt jwt) {
        String secreto = secretClient.getSecret("api-externa-key").getValue();
        return Map.of(
            "usuario", String.valueOf(jwt.getClaimAsString("preferred_username")),
            "nombre", String.valueOf(jwt.getClaimAsString("name")),
            "secretoCargadoDesdeKeyVault", true,
            "vistaParcialSecreto", secreto.substring(0, Math.min(8, secreto.length())) + "****"
        );
    }
}