package br.com.ciudadlab.hub.modules.compromisso.application.port.in;

public interface CriarCompromissoUseCase {

    CompromissoDetalhe executar(CriarCompromissoComando comando);
}
