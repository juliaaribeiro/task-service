package br.ufla.taskservice.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Endpoint simples usado no vídeo para mostrar qual versão (commit) está no ar
 * e em qual plataforma (Kubernetes ou Nomad) a aplicação foi implantada.
 */
@RestController
public class InfoController {

    @Value("${app.version:dev}")
    private String version;

    @Value("${app.platform:local}")
    private String platform;

    @GetMapping("/api/info")
    public Map<String, String> info() {
        return Map.of(
                "service", "task-service",
                "version", version,
                "platform", platform
        );
    }
}
