package com.fincontrol.domain.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;

import com.fincontrol.domain.exception.DominioException;
import com.fincontrol.domain.exception.MetaException;
import com.fincontrol.domain.valueobject.Dinheiro;
import com.fincontrol.domain.valueobject.Nome;


public class Meta {

    private Long id;
    private final Long idUsuario;
    private Nome nome;
    private Dinheiro valorObjetivo;
    private Dinheiro valorContribuido;
    private LocalDate dataLimite;


    //criação e altereções de Metas
    private Meta(  
            Long id,   
            Long idUsuario, 
            Dinheiro valorObjetivo, 
            Dinheiro valorContribuido,
            Nome nome, 
            LocalDate dataLimite){
        this.id = validarId(id);
        this.idUsuario = validarIdUsuario(idUsuario);
        this.valorObjetivo = valorObjetivo;
        this.valorContribuido = valorContribuido;
        this.nome = nome;
        this.dataLimite = validarDataLimiteObrigatoria(dataLimite);
    }

    private Meta(
            Long idUsuario, 
            Dinheiro valorObjetivo, 
            Dinheiro valorContribuido, 
            Nome nome, 
            LocalDate dataLimite){
        this.idUsuario = validarIdUsuario(idUsuario);
        this.valorObjetivo = valorObjetivo;
        this.valorContribuido = valorContribuido;
        this.nome = nome;
        this.dataLimite = validarDataLimiteObrigatoria(dataLimite);
    }

    public static Meta criar(
            Long idUsuario,
            BigDecimal valorObjetivo,
            BigDecimal valorContribuido,
            String nome,
            LocalDate dataLimite,
            Clock clock){
        validarDataLimiteFutura(dataLimite, clock);
        Dinheiro objetivo = Dinheiro.positivo(valorObjetivo);
        Dinheiro contribuidoInicial = Dinheiro.naoNegativo(
            valorContribuido == null ? BigDecimal.ZERO : valorContribuido
            );
        return new Meta(idUsuario, objetivo, contribuidoInicial, Nome.de(nome), dataLimite);
    }

    public static Meta reconstituir(
            Long id,
            Long idUsuario,
            BigDecimal valorObjetivo,
            BigDecimal valorContribuido,
            String nome,
            LocalDate dataLimite){
        
        try {
            Dinheiro objetivo = Dinheiro.positivo(valorObjetivo);
            Dinheiro contribuido = Dinheiro.naoNegativo(valorContribuido);
            return new Meta(id, idUsuario, objetivo, contribuido, Nome.de(nome), dataLimite);
        } catch (DominioException e) {
            throw MetaException.dadosMetaInconsistentes(id, e);
        }
    }

    public void renomear(String nome){
        this.nome = Nome.de(nome);
    }

    public void atualizarData(LocalDate novaData, Clock clock){
            validarDataLimiteFutura(novaData, clock);
            this.dataLimite = novaData;
    }

    public void atualizarObjetivo(BigDecimal valorObjetivo){
        this.valorObjetivo = Dinheiro.positivo(valorObjetivo);
    }

    public void sacar(BigDecimal valor){
        //dps registrar cada operação, para mostra uma linha do tempo talvez
        Dinheiro quantia = Dinheiro.positivo(valor);
        
        if (quantia.valor().compareTo(this.valorContribuido.valor()) > 0) throw  MetaException.saldoInsuficiente();
    
        this.valorContribuido = Dinheiro.naoNegativo(
            this.valorContribuido.valor().subtract(quantia.valor())
        );
    }

    public void depositar(BigDecimal valor){
        //dps registrar cada operação, para mostra uma linha do tempo talvez
        Dinheiro quantia = Dinheiro.positivo(valor);
        BigDecimal novoValor = valorContribuido.valor().add(quantia.valor());

        this.valorContribuido = Dinheiro.positivo(novoValor);
        

    }
    
    //metodos utilitarios
    public double porcentagem(){
        if(isAtingida()) return 100.00;

        return valorContribuido.valor().divide(valorObjetivo.valor(), 4, RoundingMode.DOWN)
                         .multiply(BigDecimal.valueOf(100))
                         .setScale(2, RoundingMode.HALF_UP)
                         .doubleValue();
    } 

    public boolean isAtingida(){
            return valorContribuido.valor().compareTo(valorObjetivo.valor()) >= 0;
    }
    
    //disparar pra renovar a meta em + meses
    public boolean estaVencida(Clock clock) {
        if (clock == null) throw new IllegalArgumentException("Clock não pode ser nulo.");
        return dataLimite.isBefore(LocalDate.now(clock));
    }

    //validações
        //validar ids
    private static Long validarIdUsuario(Long idUsuario){
        if(idUsuario == null || idUsuario <= 0) throw MetaException.idUsuarioInvalido();
        return idUsuario;
    }
    
    private static Long validarId(Long id){
        if(id == null || id <= 0) throw  MetaException.idMetaInvalido();
        return id;
    }
   
        //validarDatas
    private static void validarDataLimiteFutura(LocalDate dataLimite, Clock clock) {
        if (clock == null) throw new IllegalArgumentException("Clock não pode ser nulo.");

        final LocalDate hoje = LocalDate.now(clock);

        if(dataLimite == null ||
            !dataLimite.isAfter(hoje)) throw MetaException.dataLimiteInvalida();

        if (dataLimite.isAfter(hoje.plusYears(50))) throw MetaException.prazoLimiteExcedido();

    }
    
    private static LocalDate validarDataLimiteObrigatoria(LocalDate dataLimite){
        if(dataLimite == null) throw MetaException.dataLimiteInvalida();
        return dataLimite;
    }
   
    //getters e setters
    public Long getId() {return id;}
    public Long getIdUsuario() {return idUsuario;}
    public Nome getNome() {return nome;}
    public LocalDate getDataLimite() {return dataLimite;}
    public Dinheiro getValorObjetivo() {return valorObjetivo;}
    public Dinheiro getValorContribuido() {return valorContribuido;}
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Meta other = (Meta) obj;

        // id nulo só é igual a si mesmo (já tratado no this == obj)
        if (this.id == null || other.id == null) return false;

        return this.id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return (id == null) ? System.identityHashCode(this) : id.hashCode();
    }

    
    
}
