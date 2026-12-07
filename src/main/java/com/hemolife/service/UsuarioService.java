package com.hemolife.service;

import com.hemolife.dto.UsuarioDetalheResponse;
import com.hemolife.dto.UsuarioResponse;
import com.hemolife.exception.DadosInvalidosException;
import com.hemolife.exception.EmailJaCadastradoException;
import com.hemolife.exception.PerfilInvalidoException;
import com.hemolife.exception.TipoSanguineoObrigatorioException;
import com.hemolife.exception.UsuarioNaoEncontradoException;
import com.hemolife.model.PerfilUsuario;
import com.hemolife.model.Usuario;
import com.hemolife.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UsuarioService {
    private static final Set<String> TIPOS_SANGUINEOS = Set.of("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-");

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UsuarioResponse criar(String nome, String email, String senha, String tipoSanguineo, String perfil) {
        return UsuarioResponse.de(salvarNovo(nome, email, senha, tipoSanguineo, perfil, null, null));
    }

    @Transactional
    public UsuarioDetalheResponse cadastrar(String nome, String email, String senha, String tipoSanguineo,
                                           String perfil, String telefone, String cidade) {
        return UsuarioDetalheResponse.de(salvarNovo(nome, email, senha, tipoSanguineo, perfil, telefone, cidade));
    }

    public List<UsuarioDetalheResponse> listarTodos() {
        return usuarioRepository.findAllByOrderByNomeAsc().stream().map(UsuarioDetalheResponse::de).toList();
    }

    public UsuarioDetalheResponse buscarDetalhe(Long id) {
        ValidacoesNegocio.obrigatorio(id, "usuarioId");
        return usuarioRepository.findById(id).map(UsuarioDetalheResponse::de)
                .orElseThrow(UsuarioNaoEncontradoException::new);
    }

    private Usuario salvarNovo(String nome, String email, String senha, String tipoSanguineo, String perfil,
                               String telefone, String cidade) {
        String nomeNormalizado = ValidacoesNegocio.texto(nome, "nome");
        String emailNormalizado = ValidacoesNegocio.email(email);
        String senhaValidada = ValidacoesNegocio.senha(senha, false);
        PerfilUsuario perfilUsuario = interpretarPerfil(perfil);
        String tipo = perfilUsuario == PerfilUsuario.ADMIN ? null : interpretarTipoSanguineo(tipoSanguineo);
        String telefoneNormalizado = opcional(telefone, 30, "telefone");
        String cidadeNormalizada = opcional(cidade, 100, "cidade");
        if (usuarioRepository.existsByEmailIgnoreCase(emailNormalizado)) {
            throw new EmailJaCadastradoException();
        }

        Usuario usuario = Usuario.builder()
                .nome(nomeNormalizado)
                .email(emailNormalizado)
                .senha(passwordEncoder.encode(senhaValidada))
                .tipoSanguineo(tipo)
                .perfil(perfilUsuario)
                .telefone(telefoneNormalizado)
                .cidade(cidadeNormalizada)
                .build();
        try {
            return usuarioRepository.saveAndFlush(usuario);
        } catch (DataIntegrityViolationException exception) {
            if (ConflitosPersistencia.violou(exception, "23505", "uk_usuarios_email")) {
                throw new EmailJaCadastradoException();
            }
            throw exception;
        }
    }

    public UsuarioResponse buscarPorId(Long id) {
        ValidacoesNegocio.obrigatorio(id, "usuarioId");
        return usuarioRepository.findById(id).map(UsuarioResponse::de)
                .orElseThrow(UsuarioNaoEncontradoException::new);
    }

    public UsuarioResponse buscarPorEmail(String email) {
        return usuarioRepository.findByEmailIgnoreCase(ValidacoesNegocio.email(email))
                .map(UsuarioResponse::de).orElseThrow(UsuarioNaoEncontradoException::new);
    }

    private static String interpretarTipoSanguineo(String tipoSanguineo) {
        String tipo = tipoSanguineo == null ? "" : tipoSanguineo.trim().toUpperCase(Locale.ROOT);
        if (tipo.isEmpty()) {
            throw new TipoSanguineoObrigatorioException();
        }
        if (!TIPOS_SANGUINEOS.contains(tipo)) {
            throw new DadosInvalidosException("Tipo sanguineo invalido. Use A+, A-, B+, B-, AB+, AB-, O+ ou O-.");
        }
        return tipo;
    }

    private static String opcional(String valor, int tamanhoMaximo, String campo) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        String normalizado = valor.trim();
        if (normalizado.length() > tamanhoMaximo) {
            throw new DadosInvalidosException("O campo " + campo + " deve ter no maximo " + tamanhoMaximo + " caracteres.");
        }
        return normalizado;
    }

    private PerfilUsuario interpretarPerfil(String perfil) {
        if (perfil == null || perfil.isBlank()) {
            throw new PerfilInvalidoException();
        }
        try {
            return PerfilUsuario.valueOf(perfil.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new PerfilInvalidoException();
        }
    }
}
