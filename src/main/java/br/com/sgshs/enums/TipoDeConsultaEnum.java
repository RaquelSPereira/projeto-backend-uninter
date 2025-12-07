package br.com.sgshs.enums;

import lombok.Getter;

@Getter
public enum TipoDeConsultaEnum {
    PRESENCIAL(0),
    ONLINE(1);

    private final int valor;

    TipoDeConsultaEnum(int valor) {
        this.valor = valor;
    }
}
