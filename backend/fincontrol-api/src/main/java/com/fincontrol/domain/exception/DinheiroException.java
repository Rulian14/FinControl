package com.fincontrol.domain.exception;

public class DinheiroException extends DominioException{
    public DinheiroException(String message){
        super(message);
    }
    public DinheiroException(String message, Throwable cause){
        super(message, cause);
    }
    public static DinheiroException valorNulo() {
        return new DinheiroException("O valor monetário não pode ser nulo.");
    }

    public static DinheiroException escalaInvalida() {
        return new DinheiroException("O valor monetário deve ter no máximo 2 casas decimais.");
    }

    public static DinheiroException limiteExcedido(int maxDigitosInteiros) {
        return new DinheiroException(
            "O valor monetário excede o limite de " + maxDigitosInteiros + " dígitos inteiros."
        );
    }

    public static DinheiroException deveSerPositivo() {
        return new DinheiroException("O valor monetário deve ser maior que zero.");
    }

    public static DinheiroException naoPodeSerNegativo() {
        return new DinheiroException("O valor monetário não pode ser negativo.");
    }

}
