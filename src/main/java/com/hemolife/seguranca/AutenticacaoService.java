package com.hemolife.seguranca;

import com.hemolife.exception.CadastroAdminNegadoException;
import com.hemolife.exception.CredenciaisInvalidasException;
import com.hemolife.model.Ong;
import com.hemolife.model.Usuario;
import com.hemolife.repository.OngRepository;
import com.hemolife.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Function;

@Service
@Transactional(readOnly = true)
public class AutenticacaoService {
    private final UsuarioRepository usuarioRepository;
    private final OngRepository ongRepository;
    private final PasswordEncoder passwordEncoder;
    private final String codigoAdmin;
    private final String hashFicticio;

    public AutenticacaoService(UsuarioRepository usuarioRepository, OngRepository ongRepository,
                               PasswordEncoder passwordEncoder,
                               @Value("${hemolife.admin.codigo-cadastro:}") String codigoAdmin) {
        this.usuarioRepository = usuarioRepository;
        this.ongRepository = ongRepository;
        this.passwordEncoder = passwordEncoder;
        this.codigoAdmin = codigoAdmin == null ? "" : codigoAdmin.trim();
        this.hashFicticio = passwordEncoder.encode("senha-ficticia-para-tempo-constante");
    }

    public UsuarioLogado autenticarUsuario(String email, String senha, String perfil) {
        Optional<Usuario> encontrado = Optional.ofNullable(normalizar(email))
                .flatMap(usuarioRepository::findByEmailIgnoreCase);
        Usuario usuario = validarSenha(encontrado, senha, Usuario::getSenha);
        if (perfil != null && !perfil.isBlank()
                && !usuario.getPerfil().getValor().equalsIgnoreCase(perfil.trim())) {
            throw new CredenciaisInvalidasException("Esta conta nao tem o perfil selecionado.");
        }
        return UsuarioLogado.de(usuario);
    }

    public UsuarioLogado autenticarOng(String email, String senha) {
        Optional<Ong> encontrada = Optional.ofNullable(normalizar(email))
                .flatMap(ongRepository::findByEmailIgnoreCase);
        return UsuarioLogado.de(validarSenha(encontrada, senha, Ong::getSenha));
    }

    public void validarCodigoAdmin(String codigoInformado) {
        if (codigoAdmin.isEmpty()) {
            throw new CadastroAdminNegadoException("Cadastro de admin desativado neste servidor.");
        }
        byte[] esperado = codigoAdmin.getBytes(StandardCharsets.UTF_8);
        byte[] informado = codigoInformado == null ? new byte[0] : codigoInformado.trim().getBytes(StandardCharsets.UTF_8);
        if (!MessageDigest.isEqual(esperado, informado)) {
            throw new CadastroAdminNegadoException("Codigo de cadastro admin invalido.");
        }
    }

    private <T> T validarSenha(Optional<T> conta, String senha, Function<T, String> hash) {
        if (senha == null || senha.isEmpty()) {
            throw new CredenciaisInvalidasException();
        }
        if (conta.isEmpty()) {
            passwordEncoder.matches(senha, hashFicticio);
            throw new CredenciaisInvalidasException();
        }
        if (!passwordEncoder.matches(senha, hash.apply(conta.get()))) {
            throw new CredenciaisInvalidasException();
        }
        return conta.get();
    }

    private static String normalizar(String email) {
        if (email == null || email.isBlank()) {
            return null;
        }
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
