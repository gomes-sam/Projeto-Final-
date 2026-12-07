package com.hemolife.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.http.InvalidMediaTypeException;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Set;

@Configuration(proxyBeanMethods = false)
public class SecurityConfig {
    private static final Set<String> METODOS_SEGUROS = Set.of("GET", "HEAD", "OPTIONS", "TRACE");

    @Bean
    public SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource(
            @Value("${hemolife.cors.origens:http://localhost:5173,http://127.0.0.1:5173}") String[] origens) {
        CorsConfiguration configuracao = new CorsConfiguration();
        configuracao.setAllowedOrigins(List.of(origens));
        configuracao.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuracao.setAllowedHeaders(List.of("Content-Type", "Authorization"));
        configuracao.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource fonte = new UrlBasedCorsConfigurationSource();
        fonte.registerCorsConfiguration("/**", configuracao);
        return fonte;
    }

    @Bean
    @Order(1)
    public SecurityFilterChain apiFilterChain(HttpSecurity http, UserDetailsService contas,
                                              PasswordEncoder passwordEncoder,
                                              @Qualifier("corsConfigurationSource") CorsConfigurationSource cors)
            throws Exception {
        DaoAuthenticationProvider provedor = new DaoAuthenticationProvider(contas);
        provedor.setPasswordEncoder(passwordEncoder);
        AuthenticationEntryPoint naoAutenticado = (request, response, exception) -> escrever(response,
                HttpServletResponse.SC_UNAUTHORIZED,
                "{\"mensagem\":\"E-mail ou senha invalidos. Use uma conta de administrador.\"}");
        return http
                .securityMatcher("/api/**")
                .cors(configuracao -> configuracao.configurationSource(cors))
                .csrf(AbstractHttpConfigurer::disable)
                .authenticationManager(new ProviderManager(provedor))
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers(HttpMethod.GET, "/api/teste", "/api/teste-postgres", "/api/teste-mongo",
                                "/api/ongs", "/api/unidades").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/auth/me").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/usuarios", "/api/inscricoes", "/api/exames")
                        .hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/usuarios", "/api/ongs", "/api/unidades",
                                "/api/inscricoes", "/api/exames").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/exames/*").hasRole("ADMIN")
                        .anyRequest().denyAll())
                .httpBasic(basic -> basic.authenticationEntryPoint(naoAutenticado))
                .sessionManagement(sessao -> sessao.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(erros -> erros
                        .authenticationEntryPoint(naoAutenticado)
                        .accessDeniedHandler((request, response, exception) -> escrever(response,
                                HttpServletResponse.SC_FORBIDDEN,
                                "{\"mensagem\":\"Acesso restrito a administradores.\"}")))
                .requestCache(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .build();
    }

    @Bean
    @Order(2)
    public SecurityFilterChain plataformaFilterChain(HttpSecurity http,
                                                     SecurityContextRepository securityContextRepository,
                                                     @Qualifier("corsConfigurationSource")
                                                     CorsConfigurationSource cors) throws Exception {
        return http
                .cors(configuracao -> configuracao.configurationSource(cors))
                .csrf(csrf -> csrf.requireCsrfProtectionMatcher(SecurityConfig::exigeTokenCsrf))
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers(HttpMethod.GET, "/usuarios/session").permitAll()
                        .requestMatchers(HttpMethod.POST,
                                "/usuarios/cadastrar", "/usuarios/login", "/ong/cadastrar", "/ong/login").permitAll()
                        .requestMatchers("/usuarios/admin/**").hasRole("ADMIN")
                        .requestMatchers("/usuarios/ongs/**", "/usuarios/minhas-ongs", "/usuarios/exames/**")
                        .hasRole("DOADOR")
                        .requestMatchers(HttpMethod.GET, "/ong/membros").hasRole("ONG")
                        .anyRequest().denyAll())
                .securityContext(context -> context.securityContextRepository(securityContextRepository))
                .sessionManagement(sessao -> sessao.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
                .exceptionHandling(erros -> erros
                        .authenticationEntryPoint((request, response, exception) -> escrever(response,
                                HttpServletResponse.SC_UNAUTHORIZED,
                                "{\"success\":false,\"message\":\"Acesso nao autorizado. Faca login.\"}"))
                        .accessDeniedHandler((request, response, exception) -> escrever(response,
                                HttpServletResponse.SC_FORBIDDEN,
                                "{\"success\":false,\"message\":\"Acesso negado para este perfil.\"}")))
                .logout(logout -> logout
                        .logoutUrl("/usuarios/logout")
                        .deleteCookies("JSESSIONID")
                        .logoutSuccessHandler((request, response, authentication) -> escrever(response,
                                HttpServletResponse.SC_OK, "{\"success\":true,\"message\":\"Sessao encerrada.\"}")))
                .requestCache(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .build();
    }

    static boolean exigeTokenCsrf(HttpServletRequest request) {
        if (METODOS_SEGUROS.contains(request.getMethod())) {
            return false;
        }
        String tipo = request.getContentType();
        if (tipo == null) {
            return true;
        }
        try {
            MediaType mediaType = MediaType.parseMediaType(tipo);
            return !("application".equalsIgnoreCase(mediaType.getType())
                    && "json".equalsIgnoreCase(mediaType.getSubtype()));
        } catch (InvalidMediaTypeException exception) {
            return true;
        }
    }

    private static void escrever(HttpServletResponse response, int status, String json) throws IOException {
        response.setStatus(status);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write(json);
    }
}
