package br.com.ciudadlab.hub.modules.compromisso.application.port.in;

public interface EditarCompromissoUseCase {

    CompromissoDetalhe executar(EditarCompromissoComando comando);
}
