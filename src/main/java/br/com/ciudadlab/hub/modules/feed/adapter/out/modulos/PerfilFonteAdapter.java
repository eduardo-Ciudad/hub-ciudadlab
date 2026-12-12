package br.com.ciudadlab.hub.modules.feed.adapter.out.modulos;

import br.com.ciudadlab.hub.modules.auth.application.port.in.BuscarPerfilUseCase;
import br.com.ciudadlab.hub.modules.feed.application.port.out.PerfilFonte;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class PerfilFonteAdapter implements PerfilFonte {

    private final BuscarPerfilUseCase buscarPerfil;

    public PerfilFonteAdapter(BuscarPerfilUseCase buscarPerfil) {
        this.buscarPerfil = buscarPerfil;
    }

    @Override
    public String nomeDo(UUID usuarioId) {
        return buscarPerfil.executar(usuarioId).nome();
    }
}
