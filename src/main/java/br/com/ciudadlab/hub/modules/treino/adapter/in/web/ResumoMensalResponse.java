package br.com.ciudadlab.hub.modules.treino.adapter.in.web;

import br.com.ciudadlab.hub.modules.treino.application.port.in.ResumoMensalDetalhe;
import br.com.ciudadlab.hub.modules.treino.domain.model.GrupoMuscular;
import br.com.ciudadlab.hub.modules.treino.domain.resumo.ResumoMensal.Comparacao;
import br.com.ciudadlab.hub.modules.treino.domain.resumo.ResumoMensal.VolumePorGrupo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record ResumoMensalResponse(String mes, int treinos, long duracaoTotalSegundos, int series, BigDecimal volumeKg,
                                   Comparacao comparacao, List<LocalDate> diasComTreino,
                                   List<VolumePorGrupo> porGrupo, List<Exercicio> exercicios,
                                   List<Recorde> recordes) {

    public record Exercicio(UUID id, String nome, GrupoMuscular grupoMuscular, String imagem, int vezes,
                            BigDecimal cargaMaximaKg, BigDecimal forcaEstimadaKg, BigDecimal variacaoForcaKg,
                            boolean recorde) {
    }

    public record Recorde(UUID id, String nome, BigDecimal forcaEstimadaKg, BigDecimal anteriorKg) {
    }

    static ResumoMensalResponse de(ResumoMensalDetalhe resumo, UrlsDeImagem urls) {
        return new ResumoMensalResponse(resumo.mes().toString(), resumo.treinos(), resumo.duracaoTotalSegundos(),
                resumo.series(), resumo.volumeKg(), resumo.comparacao(), resumo.diasComTreino(), resumo.porGrupo(),
                resumo.exercicios().stream()
                        .map(item -> new Exercicio(item.exercicioId(), item.nome(), item.grupoMuscular(),
                                urls.completar(item.imagem()), item.vezes(), item.cargaMaximaKg(),
                                item.forcaEstimadaKg(), item.variacaoForcaKg(), item.recorde()))
                        .toList(),
                resumo.recordes().stream()
                        .map(recorde -> new Recorde(recorde.exercicioId(), recorde.nome(), recorde.forcaEstimadaKg(),
                                recorde.anteriorKg()))
                        .toList());
    }
}
