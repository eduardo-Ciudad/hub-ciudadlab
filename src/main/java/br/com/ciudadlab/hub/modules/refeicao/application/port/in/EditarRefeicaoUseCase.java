package br.com.ciudadlab.hub.modules.refeicao.application.port.in;

public interface EditarRefeicaoUseCase {

    RefeicaoDetalhe executar(EditarRefeicaoComando comando);
}
