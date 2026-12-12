package br.com.ciudadlab.hub.modules.feed.domain.model;

import java.time.LocalTime;

public enum Saudacao {
    BOM_DIA("Bom dia"),
    BOA_TARDE("Boa tarde"),
    BOA_NOITE("Boa noite");

    private static final LocalTime INICIO_DA_MANHA = LocalTime.of(5, 0);
    private static final LocalTime MEIO_DIA = LocalTime.NOON;
    private static final LocalTime INICIO_DA_NOITE = LocalTime.of(18, 0);

    private final String texto;

    Saudacao(String texto) {
        this.texto = texto;
    }

    public static Saudacao para(LocalTime horario) {
        if (!horario.isBefore(INICIO_DA_MANHA) && horario.isBefore(MEIO_DIA)) {
            return BOM_DIA;
        }
        if (!horario.isBefore(MEIO_DIA) && horario.isBefore(INICIO_DA_NOITE)) {
            return BOA_TARDE;
        }
        return BOA_NOITE;
    }

    public String texto() {
        return texto;
    }
}
