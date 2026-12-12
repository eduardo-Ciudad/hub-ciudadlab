package br.com.ciudadlab.hub.modules.refeicao.application.port.in;

public interface CriarRefeicaoUseCase {

    RefeicaoDetalhe executar(CriarRefeicaoComando comando);
}
