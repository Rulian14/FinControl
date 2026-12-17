package com.fincontrol.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import com.fincontrol.domain.exception.DominioException;

class MetaTest {

    private static final Long ID = 10L;
    private static final Long ID_USUARIO = 20L;
    private static final LocalDate HOJE = LocalDate.of(2026, 12, 17);
    private static final LocalDate PRAZO_VALIDO = HOJE.plusDays(30);
    private static final Clock CLOCK = Clock.fixed(
            HOJE.atStartOfDay(ZoneOffset.UTC).toInstant(),
            ZoneOffset.UTC);

    // -------------------------------------------------------------------------
    // criar
    // -------------------------------------------------------------------------

    @Test
    void criar_deveConstruirMetaComTodosOsDadosValidos() {
        Meta meta = Meta.criar(
                ID_USUARIO,
                bd("1200.00"),
                bd("250.50"),
                "Viagem",
                PRAZO_VALIDO,
                CLOCK);

        assertNull(meta.getId());
        assertEquals(ID_USUARIO, meta.getIdUsuario());
        assertEquals("Viagem", meta.getNome().nome());
        assertBigDecimalEquals("1200.00", meta.getValorObjetivo().valor());
        assertBigDecimalEquals("250.50", meta.getValorContribuido().valor());
        assertEquals(PRAZO_VALIDO, meta.getDataLimite());
    }

    @Test
    void criar_deveUsarZeroQuandoValorContribuidoForNulo() {
        Meta meta = Meta.criar(
                ID_USUARIO, bd("500.00"), null, "Reserva", PRAZO_VALIDO, CLOCK);

        assertBigDecimalEquals("0.00", meta.getValorContribuido().valor());
    }

    @Test
    void criar_deveRejeitarIdUsuarioNuloZeroOuNegativo() {
        for (Long idUsuarioInvalido : new Long[] { null, 0L, -1L }) {
            assertThrows(DominioException.class, () -> Meta.criar(
                    idUsuarioInvalido,
                    bd("100.00"),
                    bd("0.00"),
                    "Reserva",
                    PRAZO_VALIDO,
                    CLOCK));
        }
    }

    @Test
    void criar_deveRejeitarValoresMonetariosOuNomeInvalidos() {
        assertThrows(DominioException.class,
                () -> Meta.criar(ID_USUARIO, null, bd("0.00"), "Reserva", PRAZO_VALIDO, CLOCK));
        assertThrows(DominioException.class,
                () -> Meta.criar(ID_USUARIO, bd("0.00"), bd("0.00"), "Reserva", PRAZO_VALIDO, CLOCK));
        assertThrows(DominioException.class,
                () -> Meta.criar(ID_USUARIO, bd("-1.00"), bd("0.00"), "Reserva", PRAZO_VALIDO, CLOCK));
        assertThrows(DominioException.class,
                () -> Meta.criar(ID_USUARIO, bd("100.00"), bd("-0.01"), "Reserva", PRAZO_VALIDO, CLOCK));
        assertThrows(DominioException.class,
                () -> Meta.criar(ID_USUARIO, bd("100.00"), bd("0.00"), "", PRAZO_VALIDO, CLOCK));
    }

    @Test
    void criar_deveRejeitarPrazoInvalidoOuClockNulo() {
        LocalDate[] prazosInvalidos = {
                null,
                HOJE,
                HOJE.minusDays(1),
                HOJE.plusYears(50).plusDays(1)
        };

        for (LocalDate prazoInvalido : prazosInvalidos) {
            assertThrows(DominioException.class, () -> Meta.criar(
                    ID_USUARIO,
                    bd("100.00"),
                    bd("0.00"),
                    "Reserva",
                    prazoInvalido,
                    CLOCK));
        }

        assertThrows(IllegalArgumentException.class, () -> Meta.criar(
                ID_USUARIO,
                bd("100.00"),
                bd("0.00"),
                "Reserva",
                PRAZO_VALIDO,
                null));
    }

    // -------------------------------------------------------------------------
    // reconstituir
    // -------------------------------------------------------------------------

    @Test
    void reconstituir_deveRestaurarMetaComTodosOsDadosValidos() {
        Meta meta = Meta.reconstituir(
                ID, ID_USUARIO, bd("1000.00"), bd("400.00"), "Notebook", PRAZO_VALIDO);

        assertEquals(ID, meta.getId());
        assertEquals(ID_USUARIO, meta.getIdUsuario());
        assertEquals("Notebook", meta.getNome().nome());
        assertBigDecimalEquals("1000.00", meta.getValorObjetivo().valor());
        assertBigDecimalEquals("400.00", meta.getValorContribuido().valor());
        assertEquals(PRAZO_VALIDO, meta.getDataLimite());
    }

    @Test
    void reconstituir_deveEnvolverIdMetaInvalidoComCausaOriginal() {
        for (Long idInvalido : new Long[] { null, 0L, -1L }) {
            assertDadosInconsistentes(() -> Meta.reconstituir(
                    idInvalido, ID_USUARIO, bd("100.00"), bd("0.00"), "Reserva", PRAZO_VALIDO));
        }
    }

    @Test
    void reconstituir_deveEnvolverIdUsuarioInvalidoComCausaOriginal() {
        for (Long idUsuarioInvalido : new Long[] { null, 0L, -1L }) {
            assertDadosInconsistentes(() -> Meta.reconstituir(
                    ID, idUsuarioInvalido, bd("100.00"), bd("0.00"), "Reserva", PRAZO_VALIDO));
        }
    }

    @Test
    void reconstituir_deveEnvolverValoresMonetariosInvalidosComCausaOriginal() {
        assertDadosInconsistentes(() -> Meta.reconstituir(
                ID, ID_USUARIO, null, bd("0.00"), "Reserva", PRAZO_VALIDO));
        assertDadosInconsistentes(() -> Meta.reconstituir(
                ID, ID_USUARIO, bd("0.00"), bd("0.00"), "Reserva", PRAZO_VALIDO));
        assertDadosInconsistentes(() -> Meta.reconstituir(
                ID, ID_USUARIO, bd("-1.00"), bd("0.00"), "Reserva", PRAZO_VALIDO));
        assertDadosInconsistentes(() -> Meta.reconstituir(
                ID, ID_USUARIO, bd("100.00"), bd("-0.01"), "Reserva", PRAZO_VALIDO));
    }

    @Test
    void reconstituir_deveEnvolverNomeOuDataLimiteInvalidosComCausaOriginal() {
        assertDadosInconsistentes(() -> Meta.reconstituir(
                ID, ID_USUARIO, bd("100.00"), bd("0.00"), "", PRAZO_VALIDO));
        assertDadosInconsistentes(() -> Meta.reconstituir(
                ID, ID_USUARIO, bd("100.00"), bd("0.00"), "Reserva", null));
    }

    // -------------------------------------------------------------------------
    // renomear
    // -------------------------------------------------------------------------

    @Test
    void renomear_deveAtualizarNome() {
        Meta meta = novaMeta();

        meta.renomear("Viagem internacional");

        assertEquals("Viagem internacional", meta.getNome().nome());
    }

    @Test
    void renomear_deveAceitarManterMesmoNome() {
        Meta meta = novaMeta();

        meta.renomear("Reserva");

        assertEquals("Reserva", meta.getNome().nome());
    }

    @Test
    void renomear_deveRejeitarNomeNulo() {
        Meta meta = novaMeta();

        assertThrows(DominioException.class, () -> meta.renomear(null));
        assertEquals("Reserva", meta.getNome().nome());
    }

    @Test
    void renomear_deveRejeitarNomeVazioOuEmBranco() {
        Meta meta = novaMeta();

        assertThrows(DominioException.class, () -> meta.renomear(""));
        assertThrows(DominioException.class, () -> meta.renomear("   "));
        assertEquals("Reserva", meta.getNome().nome());
    }

    @Test
    void renomear_deveRejeitarCaracteresNaoPermitidosSemAlterarNome() {
        Meta meta = novaMeta();

        assertThrows(DominioException.class, () -> meta.renomear("Viagem @@@"));
        assertEquals("Reserva", meta.getNome().nome());
    }

    // -------------------------------------------------------------------------
    // atualizarData
    // -------------------------------------------------------------------------

    @Test
    void atualizarData_deveAtualizarParaDataFuturaValida() {
        Meta meta = novaMeta();
        LocalDate novaData = HOJE.plusMonths(6);

        meta.atualizarData(novaData, CLOCK);

        assertEquals(novaData, meta.getDataLimite());
    }

    @Test
    void atualizarData_deveAceitarLimiteExatoDeCinquentaAnos() {
        Meta meta = novaMeta();
        LocalDate limite = HOJE.plusYears(50);

        meta.atualizarData(limite, CLOCK);

        assertEquals(limite, meta.getDataLimite());
    }

    @Test
    void atualizarData_deveRejeitarDataDeHoje() {
        Meta meta = novaMeta();
        LocalDate dataAnterior = meta.getDataLimite();

        assertThrows(DominioException.class, () -> meta.atualizarData(HOJE, CLOCK));
        assertEquals(dataAnterior, meta.getDataLimite());
    }

    @Test
    void atualizarData_deveRejeitarDataPassadaOuNula() {
        Meta meta = novaMeta();
        LocalDate dataAnterior = meta.getDataLimite();

        assertThrows(DominioException.class, () -> meta.atualizarData(HOJE.minusDays(1), CLOCK));
        assertThrows(DominioException.class, () -> meta.atualizarData(null, CLOCK));
        assertEquals(dataAnterior, meta.getDataLimite());
    }

    @Test
    void atualizarData_deveRejeitarPrazoAcimaDeCinquentaAnosOuClockNulo() {
        Meta meta = novaMeta();
        LocalDate dataAnterior = meta.getDataLimite();

        assertThrows(DominioException.class,
                () -> meta.atualizarData(HOJE.plusYears(50).plusDays(1), CLOCK));
        assertThrows(IllegalArgumentException.class,
                () -> meta.atualizarData(HOJE.plusDays(1), null));
        assertEquals(dataAnterior, meta.getDataLimite());
    }

    // -------------------------------------------------------------------------
    // atualizarObjetivo
    // -------------------------------------------------------------------------

    @Test
    void atualizarObjetivo_deveAtualizarValorObjetivo() {
        Meta meta = novaMeta();

        meta.atualizarObjetivo(bd("2000.00"));

        assertBigDecimalEquals("2000.00", meta.getValorObjetivo().valor());
    }

    @Test
    void atualizarObjetivo_deveAceitarMenorValorPositivo() {
        Meta meta = novaMeta();

        meta.atualizarObjetivo(bd("0.01"));

        assertBigDecimalEquals("0.01", meta.getValorObjetivo().valor());
    }

    @Test
    void atualizarObjetivo_deveRejeitarZero() {
        Meta meta = novaMeta();
        BigDecimal objetivoAnterior = meta.getValorObjetivo().valor();

        assertThrows(DominioException.class, () -> meta.atualizarObjetivo(bd("0.00")));
        assertBigDecimalEquals(objetivoAnterior.toPlainString(), meta.getValorObjetivo().valor());
    }

    @Test
    void atualizarObjetivo_deveRejeitarValorNegativo() {
        Meta meta = novaMeta();
        BigDecimal objetivoAnterior = meta.getValorObjetivo().valor();

        assertThrows(DominioException.class, () -> meta.atualizarObjetivo(bd("-0.01")));
        assertBigDecimalEquals(objetivoAnterior.toPlainString(), meta.getValorObjetivo().valor());
    }

    @Test
    void atualizarObjetivo_deveRejeitarNuloSemAlterarValorAnterior() {
        Meta meta = novaMeta();
        BigDecimal objetivoAnterior = meta.getValorObjetivo().valor();

        assertThrows(DominioException.class, () -> meta.atualizarObjetivo(null));
        assertBigDecimalEquals(objetivoAnterior.toPlainString(), meta.getValorObjetivo().valor());
    }

    // -------------------------------------------------------------------------
    // sacar
    // -------------------------------------------------------------------------

    @Test
    void sacar_deveSubtrairValorDoSaldoContribuido() {
        Meta meta = novaMeta(); // Saldo inicial: 250,00

        meta.sacar(bd("50.00"));

        assertBigDecimalEquals("200.00", meta.getValorContribuido().valor());
    }

    @Test
    void sacar_devePermitirRetirarTodoOSaldo() {
        Meta meta = novaMeta();

        meta.sacar(bd("250.00"));

        assertBigDecimalEquals("0.00", meta.getValorContribuido().valor());
    }

    @Test
    void sacar_deveRejeitarValorMaiorQueSaldoSemAlterarSaldo() {
        Meta meta = novaMeta();

        assertThrows(DominioException.class, () -> meta.sacar(bd("250.01")));

        assertBigDecimalEquals("250.00", meta.getValorContribuido().valor());
    }

    @Test
    void sacar_deveRejeitarValorZero() {
        Meta meta = novaMeta();

        assertThrows(DominioException.class, () -> meta.sacar(bd("0.00")));

        assertBigDecimalEquals("250.00", meta.getValorContribuido().valor());
    }

    @Test
    void sacar_deveRejeitarValorNegativoOuNulo() {
        Meta meta = novaMeta();

        assertThrows(DominioException.class, () -> meta.sacar(bd("-1.00")));
        assertThrows(DominioException.class, () -> meta.sacar(null));

        assertBigDecimalEquals("250.00", meta.getValorContribuido().valor());
    }

    // -------------------------------------------------------------------------
    // depositar
    // -------------------------------------------------------------------------

    @Test
    void depositar_deveSomarValorAoSaldoContribuido() {
        Meta meta = novaMeta();

        meta.depositar(bd("50.00"));

        assertBigDecimalEquals("300.00", meta.getValorContribuido().valor());
    }

    @Test
    void depositar_devePermitirPrimeiroDepositoQuandoSaldoForZero() {
        Meta meta = Meta.criar(
                ID_USUARIO, bd("500.00"), null, "Reserva", PRAZO_VALIDO, CLOCK);

        meta.depositar(bd("25.50"));

        assertBigDecimalEquals("25.50", meta.getValorContribuido().valor());
    }

    @Test
    void depositar_deveAcumularDepositosSucessivos() {
        Meta meta = novaMeta();

        meta.depositar(bd("10.00"));
        meta.depositar(bd("15.50"));
        meta.depositar(bd("24.50"));

        assertBigDecimalEquals("300.00", meta.getValorContribuido().valor());
    }

    @Test
    void depositar_deveRejeitarValorZero() {
        Meta meta = novaMeta();

        assertThrows(DominioException.class, () -> meta.depositar(bd("0.00")));

        assertBigDecimalEquals("250.00", meta.getValorContribuido().valor());
    }

    @Test
    void depositar_deveRejeitarValorNegativoOuNulo() {
        Meta meta = novaMeta();

        assertThrows(DominioException.class, () -> meta.depositar(bd("-1.00")));
        assertThrows(DominioException.class, () -> meta.depositar(null));

        assertBigDecimalEquals("250.00", meta.getValorContribuido().valor());
    }

    // -------------------------------------------------------------------------
    // porcentagem
    // -------------------------------------------------------------------------

    @Test
    void porcentagem_deveRetornarZeroQuandoNaoHouverContribuicao() {
        Meta meta = Meta.criar(
                ID_USUARIO, bd("100.00"), null, "Reserva", PRAZO_VALIDO, CLOCK);

        assertEquals(0.00, meta.porcentagem(), 0.0001);
    }

    @Test
    void porcentagem_deveCalcularMetadeDoObjetivo() {
        Meta meta = Meta.criar(
                ID_USUARIO, bd("200.00"), bd("100.00"), "Reserva", PRAZO_VALIDO, CLOCK);

        assertEquals(50.00, meta.porcentagem(), 0.0001);
    }

    @Test
    void porcentagem_deveRetornarCemQuandoObjetivoForAtingido() {
        Meta meta = Meta.criar(
                ID_USUARIO, bd("100.00"), bd("100.00"), "Reserva", PRAZO_VALIDO, CLOCK);

        assertEquals(100.00, meta.porcentagem(), 0.0001);
    }

    @Test
    void porcentagem_deveLimitarResultadoACemMesmoQuandoUltrapassarObjetivo() {
        Meta meta = Meta.criar(
                ID_USUARIO, bd("100.00"), bd("150.00"), "Reserva", PRAZO_VALIDO, CLOCK);

        assertEquals(100.00, meta.porcentagem(), 0.0001);
    }

    @Test
    void porcentagem_deveAplicarEscalaEArredondamentoDaImplementacaoAtual() {
        Meta umTerco = Meta.criar(
                ID_USUARIO, bd("3.00"), bd("1.00"), "Reserva", PRAZO_VALIDO, CLOCK);
        Meta umSexto = Meta.criar(
                ID_USUARIO, bd("6.00"), bd("1.00"), "Reserva", PRAZO_VALIDO, CLOCK);

        assertEquals(33.33, umTerco.porcentagem(), 0.0001);
        // A divisão intermediária usa RoundingMode.DOWN; por isso o resultado atual é 16,66.
        assertEquals(16.66, umSexto.porcentagem(), 0.0001);
    }

    // -------------------------------------------------------------------------
    // isAtingida
    // -------------------------------------------------------------------------

    @Test
    void isAtingida_deveRetornarFalseQuandoContribuicaoForMenorQueObjetivo() {
        Meta meta = Meta.criar(
                ID_USUARIO, bd("100.00"), bd("99.99"), "Reserva", PRAZO_VALIDO, CLOCK);

        assertFalse(meta.isAtingida());
    }

    @Test
    void isAtingida_deveRetornarTrueQuandoContribuicaoForIgualAoObjetivo() {
        Meta meta = Meta.criar(
                ID_USUARIO, bd("100.00"), bd("100.00"), "Reserva", PRAZO_VALIDO, CLOCK);

        assertTrue(meta.isAtingida());
    }

    @Test
    void isAtingida_deveRetornarTrueQuandoContribuicaoUltrapassarObjetivo() {
        Meta meta = Meta.criar(
                ID_USUARIO, bd("100.00"), bd("100.01"), "Reserva", PRAZO_VALIDO, CLOCK);

        assertTrue(meta.isAtingida());
    }

    @Test
    void isAtingida_deveMudarParaTrueDepoisDeDepositoQueAtingeObjetivo() {
        Meta meta = Meta.criar(
                ID_USUARIO, bd("100.00"), bd("90.00"), "Reserva", PRAZO_VALIDO, CLOCK);

        assertFalse(meta.isAtingida());
        meta.depositar(bd("10.00"));
        assertTrue(meta.isAtingida());
    }

    @Test
    void isAtingida_deveMudarParaFalseDepoisDeSaqueQueDeixaSaldoAbaixoDoObjetivo() {
        Meta meta = Meta.criar(
                ID_USUARIO, bd("100.00"), bd("100.00"), "Reserva", PRAZO_VALIDO, CLOCK);

        assertTrue(meta.isAtingida());
        meta.sacar(bd("0.01"));
        assertFalse(meta.isAtingida());
    }

    // -------------------------------------------------------------------------
    // estaVencida
    // -------------------------------------------------------------------------

    @Test
    void estaVencida_deveRetornarTrueQuandoPrazoForAnteriorAoDiaAtual() {
        Meta meta = reconstituirComPrazo(HOJE.minusDays(1));

        assertTrue(meta.estaVencida(CLOCK));
    }

    @Test
    void estaVencida_deveRetornarFalseQuandoPrazoForHoje() {
        Meta meta = reconstituirComPrazo(HOJE);

        assertFalse(meta.estaVencida(CLOCK));
    }

    @Test
    void estaVencida_deveRetornarFalseQuandoPrazoForFuturo() {
        Meta meta = reconstituirComPrazo(HOJE.plusDays(1));

        assertFalse(meta.estaVencida(CLOCK));
    }

    @Test
    void estaVencida_deveConsiderarADataLocalDoClock() {
        Meta meta = reconstituirComPrazo(HOJE);
        Clock clockNoDiaSeguinte = Clock.fixed(
                HOJE.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant(),
                ZoneOffset.UTC);

        assertTrue(meta.estaVencida(clockNoDiaSeguinte));
    }

    @Test
    void estaVencida_deveRejeitarClockNulo() {
        Meta meta = novaMeta();

        assertThrows(IllegalArgumentException.class, () -> meta.estaVencida(null));
    }

    // -------------------------------------------------------------------------
    // equals
    // -------------------------------------------------------------------------

    @Test
    void equals_deveRetornarTrueParaAPropriaInstancia() {
        Meta meta = novaMeta();

        assertTrue(meta.equals(meta));
    }

    @Test
    void equals_deveRetornarTrueParaInstanciasDiferentesComMesmoId() {
        Meta primeira = metaPersistida(ID);
        Meta segunda = metaPersistida(ID);

        assertTrue(primeira.equals(segunda));
        assertTrue(segunda.equals(primeira));
    }

    @Test
    void equals_deveRetornarFalseParaIdsDiferentes() {
        Meta primeira = metaPersistida(1L);
        Meta segunda = metaPersistida(2L);

        assertFalse(primeira.equals(segunda));
    }

    @Test
    void equals_deveRetornarFalseParaNuloOuObjetoDeOutraClasse() {
        Meta meta = metaPersistida(ID);

        assertFalse(meta.equals(null));
        assertFalse(meta.equals("Meta"));
    }

    @Test
    void equals_deveRetornarFalseEntreMetasAindaNaoPersistidas() {
        Meta primeira = novaMeta();
        Meta segunda = novaMeta();

        assertNull(primeira.getId());
        assertNull(segunda.getId());
        assertFalse(primeira.equals(segunda));
    }

    // -------------------------------------------------------------------------
    // hashCode
    // -------------------------------------------------------------------------

    @Test
    void hashCode_deveUsarHashDoIdQuandoMetaEstiverPersistida() {
        Meta meta = metaPersistida(ID);

        assertEquals(ID.hashCode(), meta.hashCode());
    }

    @Test
    void hashCode_deveSerIgualParaMetasComMesmoId() {
        Meta primeira = metaPersistida(ID);
        Meta segunda = metaPersistida(ID);

        assertEquals(primeira.hashCode(), segunda.hashCode());
    }

    @Test
    void hashCode_deveDiferirParaOsIdsDesteCenario() {
        Meta primeira = metaPersistida(1L);
        Meta segunda = metaPersistida(2L);

        assertNotEquals(primeira.hashCode(), segunda.hashCode());
    }

    @Test
    void hashCode_deveUsarIdentidadeDaInstanciaQuandoIdForNulo() {
        Meta meta = novaMeta();

        assertNull(meta.getId());
        assertEquals(System.identityHashCode(meta), meta.hashCode());
    }

    @Test
    void hashCode_devePermanecerEstavelNaMesmaInstancia() {
        Meta meta = metaPersistida(ID);
        int hashInicial = meta.hashCode();

        assertEquals(hashInicial, meta.hashCode());
        assertEquals(hashInicial, meta.hashCode());
    }

    // -------------------------------------------------------------------------
    // Getters
    // -------------------------------------------------------------------------

    @Test
    void getId_deveRetornarIdDaMetaPersistida() {
        assertEquals(ID, metaPersistida(ID).getId());
    }

    @Test
    void getIdUsuario_deveRetornarIdDoProprietario() {
        assertEquals(ID_USUARIO, novaMeta().getIdUsuario());
    }

    @Test
    void getNome_deveRetornarNomeDaMeta() {
        assertEquals("Reserva", novaMeta().getNome().nome());
    }

    @Test
    void getDataLimite_deveRetornarPrazoDaMeta() {
        assertEquals(PRAZO_VALIDO, novaMeta().getDataLimite());
    }

    @Test
    void getValorObjetivo_deveRetornarValorObjetivoDaMeta() {
        assertBigDecimalEquals("1000.00", novaMeta().getValorObjetivo().valor());
    }

    @Test
    void getValorContribuido_deveRetornarValorContribuidoDaMeta() {
        assertBigDecimalEquals("250.00", novaMeta().getValorContribuido().valor());
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private static Meta novaMeta() {
        return Meta.criar(
                ID_USUARIO,
                bd("1000.00"),
                bd("250.00"),
                "Reserva",
                PRAZO_VALIDO,
                CLOCK);
    }

    private static Meta metaPersistida(Long id) {
        return Meta.reconstituir(
                id,
                ID_USUARIO,
                bd("1000.00"),
                bd("250.00"),
                "Reserva",
                PRAZO_VALIDO);
    }

    private static Meta reconstituirComPrazo(LocalDate prazo) {
        return Meta.reconstituir(
                ID,
                ID_USUARIO,
                bd("1000.00"),
                bd("250.00"),
                "Reserva",
                prazo);
    }

    private static BigDecimal bd(String valor) {
        return new BigDecimal(valor);
    }

    private static void assertBigDecimalEquals(String esperado, BigDecimal atual) {
        assertEquals(0, bd(esperado).compareTo(atual),
                () -> "Esperado: " + esperado + ", atual: " + atual);
    }

    private static void assertDadosInconsistentes(Executable acao) {
        DominioException excecao = assertThrows(DominioException.class, acao);
        assertNotNull(excecao.getCause(),
                "A exceção de dados inconsistentes deve preservar a causa original.");
    }
}
