package br.com.ciudadlab.hub.modules.financeiro.adapter.out.persistence;

import br.com.ciudadlab.hub.modules.financeiro.application.port.out.TotaisFinanceiros;
import br.com.ciudadlab.hub.modules.financeiro.application.port.out.TransacaoRepositoryPort;
import br.com.ciudadlab.hub.modules.financeiro.domain.model.TipoTransacao;
import br.com.ciudadlab.hub.modules.financeiro.domain.model.Transacao;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class TransacaoPersistenceAdapter implements TransacaoRepositoryPort {

    private final TransacaoJpaRepository repository;

    public TransacaoPersistenceAdapter(TransacaoJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Transacao salvar(Transacao transacao) {
        return repository.save(transacao);
    }

    @Override
    public Optional<Transacao> buscarPorId(UUID id) {
        return repository.findById(id);
    }

    @Override
    public void excluir(Transacao transacao) {
        repository.delete(transacao);
    }

    @Override
    public List<Transacao> listarPorPeriodo(UUID usuarioId, LocalDate inicio, LocalDate fim) {
        return repository.findByUsuarioIdAndDataBetweenOrderByDataDescCriadoEmDesc(usuarioId, inicio, fim);
    }

    @Override
    public TotaisFinanceiros somarPorPeriodo(UUID usuarioId, LocalDate inicio, LocalDate fim) {
        return montarTotais(repository.totaisPorTipoNoPeriodo(usuarioId, inicio, fim));
    }

    @Override
    public TotaisFinanceiros somarTudo(UUID usuarioId) {
        return montarTotais(repository.totaisPorTipo(usuarioId));
    }

    private TotaisFinanceiros montarTotais(List<Object[]> linhas) {
        BigDecimal entradas = BigDecimal.ZERO;
        BigDecimal saidas = BigDecimal.ZERO;
        long quantidade = 0;

        for (Object[] linha : linhas) {
            TipoTransacao tipo = (TipoTransacao) linha[0];
            BigDecimal soma = (BigDecimal) linha[1];
            quantidade += ((Number) linha[2]).longValue();

            if (tipo == TipoTransacao.ENTRADA) {
                entradas = soma;
            } else {
                saidas = soma;
            }
        }

        return new TotaisFinanceiros(entradas, saidas, quantidade);
    }
}
