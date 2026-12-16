package br.com.ciudadlab.hub.modules.treino.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.exercicios")
public record ExercicioProperties(String imagensBaseUrl) {
}
