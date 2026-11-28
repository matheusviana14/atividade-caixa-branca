# Introdução

- **Aluno:** Gabriel Matheus Ferreira Viana (RA 252088)
- **Curso:** Análise e Desenvolvimento de Sistemas, Unifacens
- **Disciplina:** UX/UI e Testes de Software
- **Atividade:** Teste de caixa branca, cenário 3 (processamento de pedidos)
- **Data:** 28/11/2026

Este repositório documenta a análise e os testes do código Java legado da classe `ProcessadorPedidos`, com os dois métodos principais `calcularAcrescimo(...)` e `processar(...)`. Em um teste de **caixa branca**, o testador conhece o código interno e usa sua estrutura (decisões, laços, desvios) para planejar os testes. O trabalho segue as quatro etapas do enunciado: análise estática, modelagem do fluxo de controle, refatoração com testes e relatório.

# Objetivo da Atividade

Analisar o código legado, inspecionar problemas de qualidade e segurança, modelar o fluxo de controle, calcular a complexidade ciclomática, identificar os caminhos básicos independentes, executar testes e comparar o código original com uma versão revisada.

**Regras de negócio inferidas do código original:**

- PIX não tem acréscimo; crédito tem 3% à vista (1 parcela) e 8% parcelado (mais de 1 parcela).
- Cliente VIP com subtotal acima de 100 recebe 10% de desconto (fator 0.90).
- O total é o subtotal (já com desconto) mais o acréscimo.

**Convenção de numeração de linhas:** as referências "l.N" seguem o código-base fornecido pelo professor (que começa na linha 2), a mesma usada na planilha. Por isso o arquivo em `original/` aparece com uma linha a menos.

### Estrutura do repositório

```
atividade-caixa-branca/
├── original/                   # código-base sem alterações
├── revisado/                   # código revisado
├── testes/                     # testes JUnit 5
├── diagramas/                  # imagens (.png) e fontes (.mmd) dos grafos
├── evidencias/                 # saídas do Maven (original e revisado)
├── PLANO_DE_TESTE.xlsx         # aba CAIXA BRANCA (ESTÁTICO) preenchida
├── pom.xml                     # configuração do Maven
└── README.md                   # este relatório
```

# Instruções de Execução

**Requisitos:** JDK 17 ou superior e Maven. Executei os testes com OpenJDK 27.

```bash
# testes contra a versão revisada (padrão)
mvn clean test

# testes contra o código original (as falhas são esperadas e provam os bugs)
mvn clean test -Dcodigo=original -Dmaven.test.failure.ignore=true
```

O `pom.xml` usa a propriedade `codigo` para escolher a pasta de código-fonte (`revisado` ou `original`). A mesma classe de testes (`testes/ProcessadorPedidosTest.java`) roda contra as duas versões, o que permite comparar os resultados lado a lado.

### Evidências

| Evidência | Arquivo |
|---|---|
| Saída do Maven contra o original (`Tests run: 15, Failures: 8`) | [`evidencias/saida_original.txt`](evidencias/saida_original.txt) |
| Saída do Maven contra o revisado (`Tests run: 15, Failures: 0`) | [`evidencias/saida_revisado.txt`](evidencias/saida_revisado.txt) |

# Análise Estática

A análise completa está na planilha [`PLANO_DE_TESTE.xlsx`](PLANO_DE_TESTE.xlsx), na aba `CAIXA BRANCA (ESTÁTICO)`, com 16 itens: os 8 do checklist do modelo e 8 achados adicionais. Cada item tem artefato, correção, categoria, severidade com justificativa e risco. Resumo dos principais achados:

| ID | Local | Ocorrência | Severidade |
|---|---|---|---|
| 9 | `processar`, atributo `aprovado` (l.4, 39, 44) | Nunca volta a `false`; uma falha posterior ainda devolve `true` de um pedido anterior | Crítica |
| 8 | `processar`, l.41-43 | `catch (RuntimeException)` vazio engole erros e mascara o resultado | Alta |
| 5 | `processar` l.28 e `calcularAcrescimo` l.8 | `precos` ou `pagamento` nulos causam NullPointerException, que o catch esconde | Alta |
| 11 | `processar`, l.28-31 | Pedido vazio é aprovado com total 0; preço negativo é descartado em silêncio | Alta |
| 12 | `calcularAcrescimo`, l.19-20 | "credito" em minúsculo ou "BOLETO" cai no `default` e recebe acréscimo 0 | Alta |
| 10 | `processar`, l.37 | `total >= 0` é sempre verdadeira (código morto) | Média |
| 13 | `calcularAcrescimo`, l.13 | `parcelas <= 0` é tratado como à vista | Média |
| 14 | classe inteira | `double` para valores monetários | Média |
| 1, 3, 7, 15, 16 | vários | Falta de documentação, números mágicos, responsabilidades misturadas, atribuição redundante, fronteira do VIP sem documentação | Baixa a média |

**Recursos externos:** o cenário 3 não usa arquivo, banco, rede nem relógio, então não há fechamento de recursos a verificar. O ponto de atenção em exceções é o `catch` vazio.

### Evidências

| Evidência | Arquivo |
|---|---|
| Análise estática completa (16 itens) | [`PLANO_DE_TESTE.xlsx`](PLANO_DE_TESTE.xlsx), aba `CAIXA BRANCA (ESTÁTICO)` |
| Código analisado (sem alterações) | [`original/ProcessadorPedidos.java`](original/ProcessadorPedidos.java) |

# Grafos de Fluxo de Controle

**Convenções adotadas:**

- Um nó para cada comando sequencial ou grupo de comandos; um nó por decisão (`if`, `for`, `switch`).
- Condições compostas (`vip && subtotal > 100`) são tratadas como **um único nó de decisão**.
- No `switch`, cada `case` com `break` forma um ramo que segue para a saída; o `default` é um ramo próprio.
- `break` e `return` entram na topologia como nós.
- **Arestas excepcionais modeladas em `processar`:** `3 -> 12` (NullPointerException em `precos.length` quando `precos` é nulo) e `9 -> 12` (NullPointerException vindo de `calcularAcrescimo` quando `pagamento` é nulo), mais `12 -> 13`. O `catch` é vazio e segue para o `return`. Não modelei outras exceções por não serem relevantes ao fluxo (por exemplo, `precos[i]` não estoura o índice dentro do laço).
- Em `calcularAcrescimo` não há `try/catch`; o NullPointerException de `switch(null)` se propaga ao chamador e por isso não foi desenhado nesse grafo.

### Grafo 1: `calcularAcrescimo`

![Grafo de calcularAcrescimo](diagramas/grafo_calcularAcrescimo.png)

- **Nós:** 1 `acrescimo = 0` (entrada), 2 `switch`, 3 `case PIX` (atribuição e break), 4 `if (parcelas > 1)`, 5 `acrescimo = subtotal * 0.08`, 6 `acrescimo = subtotal * 0.03`, 7 `break` do CREDITO, 8 `default`, 9 `return` (saída).
- **Arestas:** 1-2, 2-3, 2-4, 2-8, 3-9, 4-5, 4-6, 5-7, 6-7, 7-9, 8-9.

### Grafo 2: `processar`

![Grafo de processar](diagramas/grafo_processar.png)

- **Nós:** 1 `subtotal = 0`, 2 `i = 0`, 3 `i < precos.length`, 4 `if (precos[i] >= 0)`, 5 `subtotal += precos[i]`, 6 `i++`, 7 `if (vip && subtotal > 100)`, 8 `subtotal = subtotal * 0.90`, 9 `total = subtotal + calcularAcrescimo(...)`, 10 `if (total >= 0)`, 11 `ultimoTotal = total; aprovado = true`, 12 `catch` vazio, 13 `return aprovado`.
- **Arestas normais (15):** 1-2, 2-3, 3-4, 3-7, 4-5, 4-6, 5-6, 6-3, 7-8, 7-9, 8-9, 9-10, 10-11, 10-13, 11-13.
- **Arestas excepcionais (3):** 3-12, 9-12, 12-13.

### Evidências

| Evidência | Arquivo |
|---|---|
| Imagem do grafo de `calcularAcrescimo` | [`diagramas/grafo_calcularAcrescimo.png`](diagramas/grafo_calcularAcrescimo.png) |
| Fonte do grafo de `calcularAcrescimo` | [`diagramas/grafo_calcularAcrescimo.mmd`](diagramas/grafo_calcularAcrescimo.mmd) |
| Imagem do grafo de `processar` | [`diagramas/grafo_processar.png`](diagramas/grafo_processar.png) |
| Fonte do grafo de `processar` | [`diagramas/grafo_processar.mmd`](diagramas/grafo_processar.mmd) |

# Cálculo de V(G)

Fórmula: V(G) = E - N + 2P, com P = 1 (um componente conectado por método).

| Método | N | E | P | V(G) = E - N + 2P | Verificação |
|---|---|---|---|---|---|
| `calcularAcrescimo` | 9 | 11 | 1 | 11 - 9 + 2 = **4** | Decisões: o `switch` com 3 saídas conta 2, mais o `if` conta 1, então 2 + 1 + 1 = 4. Regiões: 4. |
| `processar` | 13 | 18 | 1 | 18 - 13 + 2 = **7** | Predicados: nó 3 com 3 saídas conta 2, os nós 4, 7 e 10 contam 1 cada, e o nó 9 (saída excepcional) conta 1: 2 + 1 + 1 + 1 + 1 = 6, mais 1 = 7. |

Sem as arestas excepcionais, V(G) de `processar` seria 5 (laço mais três `if`, 4 decisões + 1). O valor 7 considera os dois desvios para o `catch` que modelei.

# Caminhos Básicos Independentes

### `calcularAcrescimo` (V(G) = 4)

| Caminho | Nós | Condição de execução |
|---|---|---|
| C1 | 1-2-3-9 | `pagamento = "PIX"` |
| C2 | 1-2-4-5-7-9 | `pagamento = "CREDITO"` e `parcelas > 1` |
| C3 | 1-2-4-6-7-9 | `pagamento = "CREDITO"` e `parcelas <= 1` |
| C4 | 1-2-8-9 | qualquer outro valor de `pagamento` (default) |

### `processar` (V(G) = 7)

| Caminho | Nós | Condição de execução |
|---|---|---|
| P1 | 1-2-3-7-9-10-11-13 | array vazio, sem VIP (laço não executa) |
| P2 | 1-2-3-4-5-6-3-7-9-10-11-13 | um preço válido (laço executa e soma) |
| P3 | 1-2-3-4-6-3-7-9-10-11-13 | preço negativo (ignorado pelo legado) |
| P4 | 1-2-3-4-5-6-3-7-8-9-10-11-13 | VIP com subtotal maior que 100 (desconto) |
| P5 | 1-2-3-7-9-10-13 | `total < 0`: **infeasível**, pois `total` nunca é negativo (subtotal e acréscimo são sempre maiores ou iguais a zero). Comprova o código morto da l.37. |
| P6 | 1-2-3-12-13 | `precos == null` (NullPointerException engolido) |
| P7 | 1-2-3-7-9-12-13 | array vazio e `pagamento == null` (NullPointerException vindo de `calcularAcrescimo`) |

**Independência:** cada caminho introduz ao menos uma aresta nova em relação aos anteriores (por exemplo, P4 traz 7-8 e 8-9; P6 traz 3-12 e 12-13; P7 traz 9-12). Juntos, os 7 caminhos cobrem as 18 arestas.

# Matriz de Casos de Teste e Resultados

**Pré-condição geral:** nova instância de `ProcessadorPedidos` em cada teste (`@BeforeEach`). Os caminhos referem-se aos grafos do código original. O resultado esperado vem da regra de negócio, e não do comportamento do legado.

### Planejamento

| ID | Método | Caminho | Entrada | Pré-condição | Resultado esperado |
|---|---|---|---|---|---|
| CT01 | calcularAcrescimo | C1 | "PIX", 100, 1 | nova instância | 0.0 |
| CT02 | calcularAcrescimo | C2 | "CREDITO", 100, 3 | nova instância | 8.0 |
| CT03 | calcularAcrescimo | C3 | "CREDITO", 100, 1 | nova instância | 3.0 |
| CT04 | calcularAcrescimo | C4 | "BOLETO", 100, 1 | nova instância | IllegalArgumentException |
| CT05 | calcularAcrescimo | C4 no legado | "credito", 100, 3 | nova instância | 8.0 |
| CT06 | calcularAcrescimo | C3 (borda) | "CREDITO", 100, 0 | nova instância | IllegalArgumentException |
| CT07 | processar | P1 | {}, "PIX", false, 1 | nova instância | IllegalArgumentException |
| CT08 | processar | P2 | {50, 50}, "PIX", false, 1 | nova instância | true, total 100.0 |
| CT09 | processar | P3 | {-10, 40}, "PIX", false, 1 | nova instância | IllegalArgumentException |
| CT10 | processar | P4 | {60, 60}, "PIX", true, 1 | nova instância | true, total 108.0 |
| CT11 | processar | P2 (borda do nó 7) | {50, 50}, "PIX", true, 1 | nova instância | total 100.0 (sem desconto) |
| CT12 | processar + C2 | P4 | {60, 60}, "CREDITO", true, 3 | nova instância | total 116.64 |
| CT13 | processar | P6 | null, "PIX", false, 1 | nova instância | IllegalArgumentException |
| CT14 | processar | P7 (variante) | {10}, null, false, 1 | nova instância | IllegalArgumentException |
| CT15 | processar | P6 após aprovação | `processar(null, "PIX", false, 1)` | CT08 já executado na mesma instância | IllegalArgumentException e total anterior (100.0) preservado |

No CT14 uso `{10}` em vez de array vazio: o laço executa uma vez antes do desvio, mas a aresta excepcional 9-12 é a mesma de P7. No revisado, o array vazio seria rejeitado antes de chegar ao pagamento.

### Resultados

| ID | Original (observado) | Situação (original) | Revisado (observado) | Situação (revisado) | Evidência |
|---|---|---|---|---|---|
| CT01 | 0.0 | passou | 0.0 | passou | `Tests run` nas duas saídas |
| CT02 | 8.0 | passou | 8.0 | passou | `Tests run` nas duas saídas |
| CT03 | 3.0 | passou | 3.0 | passou | `Tests run` nas duas saídas |
| CT04 | nenhuma exceção lançada | **falhou** | IllegalArgumentException | passou | `saida_original.txt`, `ct04:21` |
| CT05 | 0.0 | **falhou** | 8.0 | passou | `saida_original.txt`, `ct05:24 expected: <8.0> but was: <0.0>` |
| CT06 | nenhuma exceção lançada | **falhou** | IllegalArgumentException | passou | `saida_original.txt`, `ct06:27` |
| CT07 | nenhuma exceção lançada (pedido vazio aceito) | **falhou** | IllegalArgumentException | passou | `saida_original.txt`, `ct07:30` |
| CT08 | true, 100.0 | passou | true, 100.0 | passou | `Tests run` nas duas saídas |
| CT09 | nenhuma exceção lançada (negativo ignorado) | **falhou** | IllegalArgumentException | passou | `saida_original.txt`, `ct09:39` |
| CT10 | true, 108.0 | passou | true, 108.0 | passou | `Tests run` nas duas saídas |
| CT11 | 100.0 | passou | 100.0 | passou | `Tests run` nas duas saídas |
| CT12 | 116.64 | passou | 116.64 | passou | `Tests run` nas duas saídas |
| CT13 | nenhuma exceção lançada (NullPointerException engolido) | **falhou** | IllegalArgumentException | passou | `saida_original.txt`, `ct13:60` |
| CT14 | nenhuma exceção lançada (NullPointerException engolido) | **falhou** | IllegalArgumentException | passou | `saida_original.txt`, `ct14:63` |
| CT15 | nenhuma exceção lançada | **falhou** | IllegalArgumentException, total 100.0 preservado | passou | `saida_original.txt`, `ct15:68` |

**Totais:** original com 15 testes, 7 passaram e 8 falharam; revisado com 15 testes, 15 passaram e 0 falharam. As saídas completas estão em `evidencias/saida_original.txt` (`Tests run: 15, Failures: 8`) e `evidencias/saida_revisado.txt` (`Tests run: 15, Failures: 0`).

**Observações:**

- O caminho P5 não tem teste porque é infeasível (nenhuma entrada o executa).
- No CT15, a falha do legado aparece na verificação da exceção, porque o `catch` vazio engole o NullPointerException. Pela leitura do código (l.4, 39 e 44), o método devolve `true` de um pedido anterior, que é o defeito do atributo `aprovado`.
- Todos os caminhos viáveis dos dois grafos são exercitados (C1 a C4; P1 a P4, P6 e P7).

### Condições externas e test doubles

O cenário 3 não usa recursos externos (arquivo, banco, rede, relógio), então nenhum caminho depende de condições difíceis de induzir. O único caminho não executável (P5) é infeasível por construção, e não por limitação de ambiente. Por isso não foram necessários test doubles. Se o cálculo passasse a depender de um serviço externo (por exemplo, uma tabela de taxas em banco), a estratégia adequada seria um stub ou mock dessa dependência.

### Evidências

| Evidência | Arquivo |
|---|---|
| Código dos testes (JUnit 5, 15 casos) | [`testes/ProcessadorPedidosTest.java`](testes/ProcessadorPedidosTest.java) |
| Execução contra o original | [`evidencias/saida_original.txt`](evidencias/saida_original.txt) |
| Execução contra o revisado | [`evidencias/saida_revisado.txt`](evidencias/saida_revisado.txt) |

# Correções Implementadas e Comparação Antes/Depois

### Correções (`revisado/ProcessadorPedidos.java`)

| Problema (planilha) | Correção | Teste que comprova |
|---|---|---|
| Estado `aprovado` vazava entre chamadas (ID 9) | Atributo `aprovado` removido; `processar` devolve `true` apenas quando conclui e lança exceção caso contrário; `ultimoTotal` só muda em caso de sucesso | CT15 |
| `catch` vazio (ID 8) | Removido; erros tratados com validação explícita e `IllegalArgumentException` | CT13, CT14 |
| NullPointerException em `precos` e `pagamento` (ID 5) | Validação de nulos no início de cada método | CT13, CT14 |
| Pedido vazio e preço inválido (ID 11) | Rejeita array vazio, preço negativo, NaN e infinito | CT07, CT09 |
| Pagamento desconhecido ou em minúsculo (ID 12) | `trim().toUpperCase()` e `IllegalArgumentException` no `default` | CT04, CT05 |
| `parcelas <= 0` (ID 13) | Exige `parcelas >= 1` | CT06 |
| Condição `total >= 0` morta (ID 10) | Removida | análise do caminho P5 (infeasível) |
| Números mágicos e falta de documentação (IDs 1 e 3) | Constantes nomeadas (`LIMITE_VIP`, `FATOR_VIP`, `TAXA_AVISTA`, `TAXA_PARCELADO`) e Javadoc nos métodos | revisão do código |
| Atribuições redundantes (ID 15) | Retorno direto em cada `case` | revisão do código |

### Comparação

| Critério | Original | Revisado |
|---|---|---|
| Segurança | Aceita entradas inválidas (nulas, negativas, NaN, infinitas) e pagamento desconhecido sem cobrar a taxa | Valida todas as entradas e rejeita valores inválidos |
| Confiabilidade | Retorna aprovação falsa por estado herdado; 8 de 15 testes falham | Sem estado compartilhado de aprovação; 15 de 15 testes passam |
| Legibilidade | Números mágicos, sem documentação, atribuições redundantes | Constantes nomeadas, Javadoc, retornos diretos |
| Tratamento de erros | `catch` vazio que engole erros | Exceções explícitas com mensagem |
| V(G) `calcularAcrescimo` | 4 | 6 |
| V(G) `processar` | 5 (7 com os desvios para o `catch`) | 5 |

Calculei a V(G) do revisado por contagem de decisões, com a mesma convenção da seção de grafos: condições compostas contam como uma decisão, cada `throw` conta como saída e exceções implícitas não são modeladas. `calcularAcrescimo` tem `if (pagamento == null)`, `if (parcelas < 1)`, `switch` com 3 saídas (conta 2) e a expressão ternária, ou seja, 5 decisões e V(G) = 6. `processar` tem 4 decisões e V(G) = 5. A complexidade aumentou em `calcularAcrescimo` por causa das validações, mas o código ficou mais seguro. Melhorar o código não exige reduzir V(G).

# Limitações

- Os valores monetários continuam em `double` na versão revisada. O ideal seria `BigDecimal` com arredondamento definido; mantive `double` para preservar as assinaturas do código-base e comparar os testes lado a lado (os testes usam tolerância de 0.001).
- Algumas decisões são regras de negócio que assumi, e não do enunciado: rejeitar preço negativo (o legado o ignorava), aceitar pagamento em minúsculo e exigir `parcelas >= 1`. Se o negócio definir outra regra, CT05, CT06 e CT09 precisam ser ajustados.
- A V(G) do código revisado foi calculada por contagem de decisões, sem desenhar um novo grafo.
- A classe continua sem proteção contra concorrência (`ultimoTotal` é um atributo mutável).
- O retorno `boolean` de `processar` na versão revisada é sempre `true` em caso de sucesso, pois as falhas são sinalizadas por exceção.

# Conclusão

**Os testes foram executados corretamente?** Sim. Os 15 casos rodam com JUnit 5 contra as duas versões, e as saídas completas estão em `evidencias/`.

**Os defeitos do legado foram comprovados?** Sim. O original falha em 8 dos 15 testes: o estado `aprovado` nunca é reiniciado, o `catch` vazio esconde erros, a validação `total >= 0` nunca falha e entradas inválidas (nulas, vazias, negativas, pagamento desconhecido) são aceitas sem aviso. O revisado passa em 15 de 15.

**A modelagem ajudou a planejar os testes?** Sim. Os grafos (V(G) = 4 e V(G) = 7) levaram a 4 e 7 caminhos básicos, e os 15 testes cobrem todos os caminhos viáveis. O caminho P5 se revelou infeasível, o que confirma o código morto da l.37.

**Dificuldades encontradas:** decidir como modelar o `catch` vazio e as arestas excepcionais no grafo de `processar`, e definir regras para entradas que o enunciado não especifica (preço negativo, pagamento em minúsculo, parcelas menores que 1).

**Melhorias que poderiam ser implementadas:** usar `BigDecimal` para valores monetários, devolver um objeto de resultado em vez de `boolean` e adicionar testes com valores de borda numéricos (por exemplo, `Double.MAX_VALUE`).

**Importância do teste de caixa branca:** conhecendo o código, foi possível enxergar defeitos que um teste só de entrada e saída dificilmente revelaria, como o estado `aprovado` vazando entre chamadas e a condição que nunca pode ser falsa.

**Referências:** enunciado da atividade e planilha modelo `PLANO DE TESTE.xlsx` fornecidos na disciplina; documentação do JUnit 5 e do Maven.
