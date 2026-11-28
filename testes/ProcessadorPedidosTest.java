import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;

class ProcessadorPedidosTest {
    private static final double D = 0.001;
    private ProcessadorPedidos p;

    @BeforeEach
    void setUp() { p = new ProcessadorPedidos(); }

    @Test @DisplayName("CT01 PIX sem acrescimo (C1)")
    void ct01() { assertEquals(0.0, p.calcularAcrescimo("PIX", 100, 1), D); }

    @Test @DisplayName("CT02 CREDITO parcelado 8% (C2)")
    void ct02() { assertEquals(8.0, p.calcularAcrescimo("CREDITO", 100, 3), D); }

    @Test @DisplayName("CT03 CREDITO a vista 3% (C3)")
    void ct03() { assertEquals(3.0, p.calcularAcrescimo("CREDITO", 100, 1), D); }

    @Test @DisplayName("CT04 pagamento desconhecido deve ser rejeitado (C4)")
    void ct04() { assertThrows(IllegalArgumentException.class, () -> p.calcularAcrescimo("BOLETO", 100, 1)); }

    @Test @DisplayName("CT05 credito em minusculo deve cobrar 8%")
    void ct05() { assertEquals(8.0, p.calcularAcrescimo("credito", 100, 3), D); }

    @Test @DisplayName("CT06 parcelas 0 deve ser rejeitado")
    void ct06() { assertThrows(IllegalArgumentException.class, () -> p.calcularAcrescimo("CREDITO", 100, 0)); }

    @Test @DisplayName("CT07 pedido vazio deve ser rejeitado (P1)")
    void ct07() { assertThrows(IllegalArgumentException.class, () -> p.processar(new double[]{}, "PIX", false, 1)); }

    @Test @DisplayName("CT08 pedido normal sem VIP (P2)")
    void ct08() {
        assertTrue(p.processar(new double[]{50, 50}, "PIX", false, 1));
        assertEquals(100.0, p.getUltimoTotal(), D);
    }

    @Test @DisplayName("CT09 preco negativo deve ser rejeitado (P3)")
    void ct09() { assertThrows(IllegalArgumentException.class, () -> p.processar(new double[]{-10, 40}, "PIX", false, 1)); }

    @Test @DisplayName("CT10 VIP acima de 100 recebe 10% (P4)")
    void ct10() {
        assertTrue(p.processar(new double[]{60, 60}, "PIX", true, 1));
        assertEquals(108.0, p.getUltimoTotal(), D);
    }

    @Test @DisplayName("CT11 VIP exatamente 100 nao recebe desconto (borda)")
    void ct11() {
        assertTrue(p.processar(new double[]{50, 50}, "PIX", true, 1));
        assertEquals(100.0, p.getUltimoTotal(), D);
    }

    @Test @DisplayName("CT12 VIP + CREDITO parcelado")
    void ct12() {
        assertTrue(p.processar(new double[]{60, 60}, "CREDITO", true, 3));
        assertEquals(116.64, p.getUltimoTotal(), D);
    }

    @Test @DisplayName("CT13 precos nulo deve ser rejeitado (P6)")
    void ct13() { assertThrows(IllegalArgumentException.class, () -> p.processar(null, "PIX", false, 1)); }

    @Test @DisplayName("CT14 pagamento nulo deve ser rejeitado (P7)")
    void ct14() { assertThrows(IllegalArgumentException.class, () -> p.processar(new double[]{10}, null, false, 1)); }

    @Test @DisplayName("CT15 falha apos aprovacao nao pode manter estado aprovado")
    void ct15() {
        assertTrue(p.processar(new double[]{50, 50}, "PIX", false, 1));
        assertThrows(IllegalArgumentException.class, () -> p.processar(null, "PIX", false, 1));
        assertEquals(100.0, p.getUltimoTotal(), D);
    }
}
