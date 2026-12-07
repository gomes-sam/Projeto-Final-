package com.hemolife.dto;

public record RespostaOperacao<T>(boolean sucesso, String mensagem, T dados) {
}
