package com.fincontrol.domain.valueobject;

import java.math.BigDecimal;
import java.math.RoundingMode;

import com.fincontrol.domain.exception.DinheiroException;

public record Dinheiro(BigDecimal valor){
    private static final int MAX_DIGITOS_INTEIROS = 8;
    private static final int ESCALA_MONETARIA = 2;

    public Dinheiro {
        if(valor == null){
            throw DinheiroException.valorNulo();
        }
        if(valor.scale() > ESCALA_MONETARIA){
            throw DinheiroException.escalaInvalida();
        }

        int digitosInteiros = valor.precision() - valor.scale();
        if(digitosInteiros > MAX_DIGITOS_INTEIROS){
            throw DinheiroException.limiteExcedido(MAX_DIGITOS_INTEIROS);
        }
       
        try{
            valor = valor.setScale(ESCALA_MONETARIA, RoundingMode.UNNECESSARY);
        } catch(ArithmeticException e){
        throw new DinheiroException("Não foi possível ajustar a escala monetária.", e);
        }
    }

    public static Dinheiro de(BigDecimal valor) {
        return new Dinheiro(valor);
    }

    public static Dinheiro positivo(BigDecimal valor) {
        Dinheiro d = new Dinheiro(valor);
        if (d.valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw DinheiroException.deveSerPositivo();
        }
        return d;
    }

    public static Dinheiro naoNegativo(BigDecimal valor) {
        Dinheiro d = new Dinheiro(valor);
        if (d.valor.compareTo(BigDecimal.ZERO) < 0) {
           throw DinheiroException.naoPodeSerNegativo();
        }
        return d;
    }    
    
    
}
