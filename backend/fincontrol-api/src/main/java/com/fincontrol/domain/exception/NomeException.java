package com.fincontrol.domain.exception;

public class NomeException extends DominioException{
    public NomeException(String msg){
        super(msg);
    }
    
    public static NomeException valorNulo() {
        return new NomeException("Nome não pode ser nulo.");
    }

    public static NomeException nomeInvalido() {
        return new NomeException("Nome invalido");
    }

    public static NomeException formatoInvalido() {
        return new NomeException("Nome contém caracteres não permitidos.");
    }

    public static NomeException nomeVazio() {
        return new NomeException("Nome não pode estar vazio.");
    }

    public static NomeException nomeMuitoComprido(int atual, int maximo) {
        return new NomeException("Nome muito comprido: possui " + atual + " caracteres, mas o máximo permitido é " + maximo + ".");
    }
}
