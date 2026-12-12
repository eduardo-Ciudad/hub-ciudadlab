package br.com.ciudadlab.hub.modules.sessao.adapter.in.web;

import br.com.ciudadlab.hub.modules.sessao.application.port.in.ResumoPorTipo;
import br.com.ciudadlab.hub.modules.sessao.application.port.in.ResumoSessoes;
import br.com.ciudadlab.hub.modules.sessao.domain.model.Modulo;

import java.util.List;

public record ResumoSessoesResponse(String mes, Modulo modulo, long quantidade, long segundos, List<ResumoPorTipo> porTipo) {

    static ResumoSessoesResponse de(ResumoSessoes resumo) {
        return new ResumoSessoesResponse(resumo.mes().toString(), resumo.modulo(), resumo.quantidade(),
                resumo.segundos(), resumo.porTipo());
    }
}
