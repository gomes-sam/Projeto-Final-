package com.hemolife.model;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Check;

@Entity
@Table(name = "usuarios", uniqueConstraints = @UniqueConstraint(name = "uk_usuarios_email", columnNames = "email"))
@Check(name = "ck_usuarios_perfil", constraints = "perfil in ('admin', 'doador')")
@Check(name = "ck_usuarios_doador_tipo", constraints = "perfil <> 'doador' or (tipo_sanguineo is not null and length(trim(tipo_sanguineo)) > 0)")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 255)
    @Column(nullable = false)
    private String nome;

    @NotBlank
    @Email
    @Size(max = 255)
    @Column(nullable = false)
    private String email;

    @NotBlank
    @Size(max = 255)
    @Column(nullable = false)
    private String senha;

    @Size(max = 10)
    @Column(name = "tipo_sanguineo", length = 10)
    private String tipoSanguineo;

    @NotNull
    @Convert(converter = PerfilUsuario.Conversor.class)
    @Column(nullable = false, length = 10)
    private PerfilUsuario perfil;

    @Size(max = 30)
    @Column(length = 30)
    private String telefone;

    @Size(max = 100)
    @Column(length = 100)
    private String cidade;

    public Usuario(String nome, String email, String senha, String tipoSanguineo, PerfilUsuario perfil) {
        this.nome = nome;
        this.email = email;
        this.senha = senha;
        this.tipoSanguineo = tipoSanguineo;
        this.perfil = perfil;
    }
    private Usuario(Builder builder) {
        this.id = builder.id;
        this.nome = builder.nome;
        this.email = builder.email;
        this.senha = builder.senha;
        this.tipoSanguineo = builder.tipoSanguineo;
        this.perfil = builder.perfil;
        this.telefone = builder.telefone;
        this.cidade = builder.cidade;
    }

    public static Builder builder() {
        return new Builder();
    }

    public void tornarAdministrador(String nome, String senhaCriptografada) {
        this.nome = nome;
        this.senha = senhaCriptografada;
        this.perfil = PerfilUsuario.ADMIN;
    }

    @AssertTrue(message = "Usuario doador deve possuir tipo sanguineo.")
    public boolean isTipoSanguineoValidoParaPerfil() {
        return perfil != PerfilUsuario.DOADOR || (tipoSanguineo != null && !tipoSanguineo.isBlank());
    }

    public static class Builder {
        private Long id;
        private String nome;
        private String email;
        private String senha;
        private String tipoSanguineo;
        private PerfilUsuario perfil;
        private String telefone;
        private String cidade;

        public Builder id(Long id) {
            this.id = id;
            return this;
        }

        public Builder nome(String nome) {
            this.nome = nome;
            return this;
        }

        public Builder email(String email) {
            this.email = email;
            return this;
        }

        public Builder senha(String senha) {
            this.senha = senha;
            return this;
        }

        public Builder tipoSanguineo(String tipoSanguineo) {
            this.tipoSanguineo = tipoSanguineo;
            return this;
        }

        public Builder perfil(PerfilUsuario perfil) {
            this.perfil = perfil;
            return this;
        }

        public Builder telefone(String telefone) {
            this.telefone = telefone;
            return this;
        }

        public Builder cidade(String cidade) {
            this.cidade = cidade;
            return this;
        }

        public Usuario build() {
            return new Usuario(this);
        }
    }

}
