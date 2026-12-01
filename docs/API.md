# Contrato da CantinaQA

Esta é a referência do comportamento esperado para os testes da AS.

Base local: `http://127.0.0.1:8080`. Todos os endpoints `/api` respondem JSON. Os números são números JSON, não strings. Os dados ficam apenas na memória do processo. Não há login.

## Catálogo inicial — R01

| id | nome | preco | estoque |
| --- | --- | --- | --- |
| 1 | Suco | 10.00 | 10 |
| 2 | Sanduiche | 20.00 | 5 |
| 3 | Combo | 25.00 | 2 |
| 4 | Agua | 5.00 | 20 |

`GET /api/produtos` → `200` e array desses objetos. `id` e `estoque` são inteiros; `preco` é número; `nome` é string. GET não altera dados.

```json
[{"id":1,"nome":"Suco","preco":10.0,"estoque":10},{"id":2,"nome":"Sanduiche","preco":20.0,"estoque":5},{"id":3,"nome":"Combo","preco":25.0,"estoque":2},{"id":4,"nome":"Agua","preco":5.0,"estoque":20}]
```

## Criar pedido — R02 a R05

`POST /api/pedidos`, cabeçalho `Content-Type: application/json`:

```json
{"produtoId":2,"quantidade":3}
```

Resposta `201`, com cabeçalho `Location: /api/pedidos/1` após reset:

```json
{"id":1,"produtoId":2,"quantidade":3,"subtotal":60.0,"desconto":6.0,"total":54.0}
```

Campos obrigatórios de resposta: `id`, `produtoId`, `quantidade`, `subtotal`, `desconto`, `total`. Todos numéricos; os três primeiros são inteiros.

- `produtoId`: número inteiro positivo de produto existente.
- `quantidade`: inteiro entre **1 e 10**, inclusive, e não maior que o estoque.
- Subtotal = preço unitário × quantidade.
- Subtotal **maior ou igual a 50** recebe desconto de 10%; abaixo disso, desconto zero.
- Total arredondado para duas casas usando arredondamento comercial: por exemplo, `45.009` vira `45.01`.
- Desconto = subtotal − total. Não há frete, taxas ou outros descontos.
- Sucesso: salvar pedido e reduzir estoque uma vez. Recusa: não salvar nem reduzir estoque.
- O ID é gerado pelo repositório. Um reset limpa pedidos e reinicia a sequência em `1`.

### Respostas de erro

| Entrada/situação | HTTP | Corpo |
| --- | --- | --- |
| Quantidade numérica fora de 1–10 | 400 | `{"mensagem":"Quantidade deve estar entre 1 e 10."}` |
| Produto positivo que não existe, como 999 | 404 | `{"mensagem":"Produto nao encontrado."}` |
| Quantidade válida acima do estoque | 409 | `{"mensagem":"Estoque insuficiente."}` |
| Campo ausente, null, string ou número fracionário | 400 | `mensagem` explica que o campo deve ser um número inteiro |
| `produtoId` não positivo | 400 | `{"mensagem":"Produto deve ser um inteiro positivo."}` |
| JSON malformado | 400 | `{"mensagem":"JSON invalido."}` |

A ordem da validação é formato dos campos → quantidade → existência do produto → estoque. Nos testes obrigatórios de erro, enviem **somente a condição indicada**, com os demais campos válidos.

## Consultar pedido

`GET /api/pedidos/{id}` → `200` e o mesmo objeto salvo. ID inexistente → `404`, `{"mensagem":"Pedido nao encontrado."}`.

## Reiniciar massa de dados

`POST /api/reset`, sem corpo → `200`:

```json
{"mensagem":"Dados reiniciados."}
```

Restaura o catálogo inicial e apaga todos os pedidos **desta instância local**. Façam reset antes de cada cenário Postman; `BaseUiTest` já faz isso para Selenium. Não executem os dois ao mesmo tempo.

## Saúde da aplicação

`GET /api/health` → `200`, `{"status":"UP"}`.

## Tela e identificadores — R06

Endereço: <http://127.0.0.1:8080/>. Os valores monetários em `getText()` usam vírgula e duas casas: `54,00`, sem prefixo `R$` no elemento de resultado.

| ID HTML | Elemento/comportamento |
| --- | --- |
| `titulo` | Título `CantinaQA` |
| `produto` | `<select>`; valores `1`, `2`, `3`, `4`; use `Select.selectByValue` |
| `estoque` | Estoque do produto selecionado; é atualizado após uma compra |
| `quantidade` | Campo numérico; use `clear()` antes de `sendKeys()` |
| `btn-pedir` | Confirma o pedido; desabilitado enquanto o catálogo carrega ou o POST está em andamento |
| `resultado` | Contêiner inicialmente oculto; aparece após sucesso e fica oculto em erro |
| `mensagem-sucesso` | `Pedido criado com sucesso.`; visível somente quando o resultado está visível |
| `subtotal` | Subtotal retornado pela API |
| `desconto` | Desconto retornado pela API |
| `total` | Total retornado pela API |
| `pedido-id` | ID do pedido criado |
| `erro` | Mensagem de recusa; inicialmente oculta |

A tela carrega o catálogo e confirma pedidos **assincronamente**. Esperem o select/botão ficar disponível antes de interagir. Em S01, aguardem também o texto do estoque mudar para `2`; a mensagem de sucesso pode aparecer um pouco antes da atualização do catálogo.

Em S02, aguardem `erro` ficar visível antes de conferir que `resultado` está oculto. O formulário deixa a API validar a quantidade; a validação nativa do navegador não impede os cenários de erro.
