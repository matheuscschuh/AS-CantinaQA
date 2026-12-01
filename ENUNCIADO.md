# AS — CantinaQA: testando regras, API e tela

**Desenvolvimento:** 26/11 · **Entrega:** 03/12 · **Duplas ou trios**

Vocês recebem um sistema de pedidos **pronto**. A tarefa é testar as regras em Java, a API e a tela. O conteúdo cobrado vai até a aula 15.

## Parte 1 — Executar a base

Baixem o projeto em **Code → Download ZIP**, extraiam os arquivos e sigam o [README](README.md). Antes de começar, confirmem que `/api/health` responde e que os dois exemplos passam com o servidor ligado: `sh mvnw -Pui test` ou `.\mvnw.cmd -Pui test`.

Não alterem `src/main`, `pom.xml`, os exemplos nem `apoio/BaseUiTest.java`. Todas as dependências estão configuradas. Escrevam os testes em arquivos novos e montem a coleção no Postman.

## Parte 2 — Regras que serão testadas

| ID | Regra |
| --- | --- |
| R01 | O catálogo começa com quatro produtos. Consulte preços e estoques em [API.md](docs/API.md). |
| R02 | A quantidade deve ser um inteiro de **1 a 10**. Quantidade inválida retorna `400`; produto inexistente retorna `404`. |
| R03 | Subtotal = preço × quantidade. A partir de **R$ 50,00, inclusive**, o total tem **10% de desconto**. Arredondar para duas casas decimais. Sem taxas adicionais. |
| R04 | Pedido válido é salvo e reduz o estoque. Estoque insuficiente retorna `409`, sem salvar pedido nem alterar estoque. |
| R05 | A API devolve JSON com os campos e tipos definidos em [API.md](docs/API.md). Criar pedido retorna `201`. |
| R06 | A tela mostra o mesmo subtotal, desconto e total da API. Em uma recusa, mostra a mensagem e não apresenta um pedido como criado. |

## Parte 3 — Testes Java: 4 unitários + 2 de integração

| ID | Cenário obrigatório | Como verificar |
| --- | --- | --- |
| U01 | Fronteira do desconto | Um `@ParameterizedTest` com `@CsvSource`: subtotal **49,99 → 49,99; 50,00 → 45,00; 50,01 → 45,01; 100,00 → 90,00**. Testar `CalculadoraPreco`. |
| U02 | Quantidade zero | `PedidoService.criar(1, 0)` lança `RegraException` com status `400`. Verificar que o repositório não é chamado. |
| U03 | Produto inexistente | Mock devolve `null` para o produto `999`. Esperado: exceção `404`; não salvar pedido nem atualizar estoque. |
| U04 | Compra válida com mock | Mock fornece produto `2`, preço `20`, estoque `5`. Comprar `3`: subtotal `60`, desconto `6`, total `54`; verificar gravação e atualização do estoque para `2`, uma vez cada. |
| I01 | Compra persiste e baixa estoque | Service + repositório real: produto `1`, quantidade `2`. Total `20`, estoque final `8`, um pedido salvo e recuperável pelo ID. |
| I02 | Recusa não deixa alterações | Repositório real: produto `3`, quantidade `3`. Exceção `409`, estoque continua `2` e nenhum pedido é salvo. |

Criem **`CalculadoraPrecoTest.java`**, **`PedidoServiceTest.java`** (Mockito), **`PedidoIntegracaoTest.java`** e **`PedidoSeleniumTest.java`**. Use um repositório novo por teste de integração. O service recebe o repositório pelo construtor.

Cada teste deve ter `@DisplayName`, asserções e esperado literal retirado da regra. Nos decimais, use tolerância `0.001`. Os quatro conjuntos de U01 são quatro execuções do mesmo método; não substituem U02–U04. Os exemplos fornecidos não contam.

## Parte 4 — API: 4 cenários no Postman

Executem `POST /api/reset` antes de **cada** cenário e salvem as asserções de status e JSON na coleção.

| ID | Requisição | Esperado |
| --- | --- | --- |
| A01 | `GET /api/produtos` | `200`; lista com os quatro produtos; conferir os campos, tipos e dados iniciais do produto `1`. |
| A02 | `POST /api/pedidos` com `produtoId: 2, quantidade: 3` | `201`; ID numérico positivo, produto `2`, quantidade `3`, subtotal `60`, desconto `6`, total `54`. |
| A03 | Mesmo POST com `produtoId: 1, quantidade: 0` | `400`; mensagem `Quantidade deve estar entre 1 e 10.`; sem resposta de sucesso. |
| A04 | Mesmo POST com `produtoId: 3, quantidade: 3` | `409`; mensagem `Estoque insuficiente.`; sem resposta de sucesso. |

Passo a passo para criar a coleção, adicionar scripts, executar e exportar: [README, seção 6](README.md#6-criar-a-collection-no-postman--passo-a-passo).

Health e Reset são apoio, não contam como cenários. Não basta salvar as requisições: as **verificações precisam estar na coleção exportada**.

## Parte 5 — Tela: 2 testes Selenium

| ID | Ações | Verificações |
| --- | --- | --- |
| S01 | Selecionar produto `2`, informar `3` e confirmar | Mensagem de sucesso visível; subtotal `60,00`, desconto `6,00`, total `54,00` e estoque final `2`. |
| S02 | Selecionar produto `3`, informar `3` e confirmar | Mensagem `Estoque insuficiente.` visível; resultado de sucesso oculto; estoque continua `2`. |

Estendam `BaseUiTest`. Usem localizadores estáveis e esperas explícitas. O apoio reinicia os dados e fecha o Chrome em cada teste. Sem `Thread.sleep`, dependência de ordem, testes desabilitados ou resultados esperados calculados com a fórmula do sistema.

## Parte 6 — Entrega e avaliação

Enviem **um arquivo ZIP do projeto completo na atividade da plataforma AULA**, contendo:

1. Os quatro arquivos Java com U01–U04, I01–I02 e S01–S02 implementados.
2. `postman/AS-CantinaQA.postman_collection.json`, com A01–A04 e suas asserções.
3. README com os nomes dos integrantes.

O ZIP deve conter `src/`, `pom.xml`, `mvnw`, `mvnw.cmd`, `.mvn/` e `postman/`, preservando a estrutura do projeto. Nome do arquivo: **AS-CantinaQA-Nome1-Nome2.zip** (acrescentem o terceiro nome, se houver). Não incluam `target/`, `.git/` ou `.idea/`.

Todos os cenários devem passar no código original. A avaliação considera execução, asserções corretas, isolamento dos testes, uso de Mockito e estabilidade do Selenium. **Sem relatórios, apresentação ou perguntas.** Sem exigência de Page Object, cobertura mínima, desempenho ou pipeline.

Depois da implementação, são **10 execuções Java sem navegador** (incluindo o exemplo) e **13 com `-Pui`** (incluindo os dois exemplos). A coleção Postman é executada separadamente. Não acrescentem testes extras para alcançar a contagem: entreguem os cenários especificados.

## Resumo do que entregar

| Item | O que deve estar no ZIP |
| --- | --- |
| Testes unitários | `CalculadoraPrecoTest.java` e `PedidoServiceTest.java`: U01–U04. |
| Testes de integração | `PedidoIntegracaoTest.java`: I01–I02. |
| Testes de tela | `PedidoSeleniumTest.java`: S01–S02. |
| Collection Postman | `postman/AS-CantinaQA.postman_collection.json`: A01–A04 com asserções. |
| Identificação | README com os nomes dos integrantes. |
| Projeto completo | Preservar `src/`, `pom.xml`, `mvnw`, `mvnw.cmd`, `.mvn/` e `postman/`. Excluir `target/`, `.git/` e `.idea/`. |
| Envio | Um ZIP: **AS-CantinaQA-Nome1-Nome2.zip** (incluir o terceiro nome, se houver), na atividade da plataforma **AULA**, até **03/12**. |
