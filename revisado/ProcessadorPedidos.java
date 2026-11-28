import java.util.Locale;

/**
 * Processa pedidos aplicando desconto VIP e acrescimo conforme a forma de pagamento.
 * Entradas invalidas geram IllegalArgumentException e nao alteram o estado.
 */
public class ProcessadorPedidos {
    private static final double LIMITE_VIP = 100.0;
    private static final double FATOR_VIP = 0.90;
    private static final double TAXA_AVISTA = 0.03;
    private static final double TAXA_PARCELADO = 0.08;

    private double ultimoTotal = 0;

    /**
     * Calcula o acrescimo: PIX sem acrescimo; CREDITO 3% a vista e 8% parcelado.
     * @param pagamento forma de pagamento (PIX ou CREDITO, sem diferenciar maiusculas)
     * @param subtotal valor base do acrescimo
     * @param parcelas numero de parcelas (minimo 1)
     * @return valor do acrescimo
     * @throws IllegalArgumentException se pagamento for nulo ou invalido, ou parcelas menor que 1
     */
    public double calcularAcrescimo(String pagamento, double subtotal, int parcelas) {
        if (pagamento == null) {
            throw new IllegalArgumentException("Forma de pagamento obrigatoria");
        }
        if (parcelas < 1) {
            throw new IllegalArgumentException("Parcelas deve ser >= 1");
        }
        switch (pagamento.trim().toUpperCase(Locale.ROOT)) {
            case "PIX":
                return 0;
            case "CREDITO":
                return subtotal * (parcelas > 1 ? TAXA_PARCELADO : TAXA_AVISTA);
            default:
                throw new IllegalArgumentException("Forma de pagamento invalida: " + pagamento);
        }
    }

    /**
     * Processa o pedido e guarda o total. Em caso de entrada invalida lanca excecao
     * e o ultimo total anterior e preservado.
     * @return true quando o pedido foi processado
     * @throws IllegalArgumentException se precos for nulo, vazio ou conter valor invalido
     */
    public boolean processar(double[] precos, String pagamento, boolean vip, int parcelas) {
        if (precos == null || precos.length == 0) {
            throw new IllegalArgumentException("Pedido sem itens");
        }
        double subtotal = 0;
        for (double preco : precos) {
            if (Double.isNaN(preco) || Double.isInfinite(preco) || preco < 0) {
                throw new IllegalArgumentException("Preco invalido: " + preco);
            }
            subtotal += preco;
        }
        if (vip && subtotal > LIMITE_VIP) {
            subtotal = subtotal * FATOR_VIP;
        }
        double total = subtotal + calcularAcrescimo(pagamento, subtotal, parcelas);
        ultimoTotal = total;
        return true;
    }

    public double getUltimoTotal() {
        return ultimoTotal;
    }
}
