package com.fincontrol.domain.exception;

public class MetaException extends DominioException{
    protected  MetaException(String msg){
        super(msg);
    }
    protected MetaException(String msg, Throwable cause) {
        super(msg, cause);
    }

    public static MetaException idMetaInvalido() {
        return new MetaException("ID da meta inválido.") {};
    }

    public static MetaException idUsuarioInvalido() {
        return new MetaException("ID de usuário inválido.") {};
    }


    public static MetaException saldoInsuficiente() {
        return new MetaException("Saldo insuficiente: o valor informado é maior que o saldo disponível.") {};
    }

    public static MetaException dadosMetaInconsistentes() {
        return new MetaException("Não foi possível reconstruir a meta devido a dados inconsistentes.") {};
    }

    public static MetaException dadosMetaInconsistentes(Long id, Throwable cause) {
        return new MetaException("Não foi possível reconstruir os dados da meta de ID " + id + ".", cause) {};
    }

    public static MetaException dataLimiteInvalida() {
        return new MetaException("A data limite deve ser informada e ser posterior à data atual.") {};
    }

    public static MetaException prazoLimiteExcedido() {
        return new MetaException("A data limite excedeu o prazo máximo permitido.") {};
    }
}
