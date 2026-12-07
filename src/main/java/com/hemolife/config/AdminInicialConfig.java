package com.hemolife.config;

import com.hemolife.model.PerfilUsuario;
import com.hemolife.model.Usuario;
import com.hemolife.repository.UsuarioRepository;
import com.hemolife.service.UsuarioService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration(proxyBeanMethods = false)
public class AdminInicialConfig {
    private static final Logger log = LoggerFactory.getLogger(AdminInicialConfig.class);

    @Bean
    public ApplicationRunner criarAdminInicial(UsuarioRepository usuarioRepository, UsuarioService usuarioService,
                                               PasswordEncoder passwordEncoder,
                                               @Value("${hemolife.admin.nome:Administrador}") String nome,
                                               @Value("${hemolife.admin.email:}") String email,
                                               @Value("${hemolife.admin.senha:}") String senha) {
        return argumentos -> {
            if (email.isBlank() || senha.isBlank()) {
                return;
            }
            String emailNormalizado = email.trim();
            usuarioRepository.findByEmailIgnoreCase(emailNormalizado).ifPresentOrElse(
                    existente -> sincronizar(usuarioRepository, passwordEncoder, existente, nome, senha),
                    () -> {
                        usuarioService.criar(nome, emailNormalizado, senha, null, PerfilUsuario.ADMIN.getValor());
                        log.info("Administrador inicial {} criado.", emailNormalizado);
                    });
        };
    }

    private static void sincronizar(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder,
                                    Usuario existente, String nome, String senha) {
        String nomeDesejado = nome.isBlank() ? existente.getNome() : nome.trim();
        boolean senhaConfere = existente.getSenha() != null && passwordEncoder.matches(senha, existente.getSenha());
        boolean jaAdmin = existente.getPerfil() == PerfilUsuario.ADMIN;
        if (senhaConfere && jaAdmin && nomeDesejado.equals(existente.getNome())) {
            log.info("Administrador inicial {} ja existe.", existente.getEmail());
            return;
        }
        String senhaFinal = senhaConfere ? existente.getSenha() : passwordEncoder.encode(senha);
        existente.tornarAdministrador(nomeDesejado, senhaFinal);
        usuarioRepository.save(existente);
        log.info("Administrador inicial {} atualizado com a senha e o perfil configurados.", existente.getEmail());
    }
}
