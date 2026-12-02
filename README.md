# CantinaQA — AS de Qualidade e Testes de Software

## Entrega da AS

**Integrante:** Matheus Schuh

Todos os cenários pedidos no enunciado foram implementados e estão passando.

| Camada | Arquivo | Cenários | Ferramentas |
| --- | --- | --- | --- |
| Regra de preço | `src/test/java/br/ulbra/cantina/CalculadoraPrecoTest.java` | U01 | JUnit `@ParameterizedTest` + `@CsvSource` |
| Service (unitário) | `src/test/java/br/ulbra/cantina/PedidoServiceTest.java` | U02, U03, U04 | JUnit + Mockito |
| Integração | `src/test/java/br/ulbra/cantina/PedidoIntegracaoTest.java` | I01, I02 | JUnit + `RepositorioEmMemoria` real |
| API | `postman/AS-CantinaQA.postman_collection.json` | A01, A02, A03, A04 | Postman (scripts `pm.test`) |
| Tela | `src/test/java/br/ulbra/cantina/PedidoSeleniumTest.java` | S01, S02 | Selenium + `WebDriverWait` |

**Como executar os testes da entrega**

1. Testes Java sem navegador: `.\mvnw.cmd test`
2. Ligar o servidor (deixar o terminal aberto): `.\mvnw.cmd compile exec:java`
3. Com o servidor ligado, testes Java + Selenium: `.\mvnw.cmd -Pui test`
4. Com o servidor ligado (e sem rodar o Selenium ao mesmo tempo), importar a coleção e o ambiente `CantinaQA local` no Postman e executar **Run collection** com 1 iteração.

---

Projeto-base **pronto para executar**: regras de pedido em Java, API HTTP e tela web. O trabalho dos alunos é escrever testes. O código é público; a aplicação roda localmente em cada computador.

- [Enunciado: cenários e entrega](ENUNCIADO.md)
- [Regras, endpoints, exemplos de JSON e identificadores da tela](docs/API.md)

## 1. Pré-requisitos

- **JDK 21 ou 25**. O projeto usa recursos do Java 21 e também pode ser executado no JDK 25 das aulas.
- **Google Chrome** e **Postman Desktop**.
- IntelliJ é recomendado. Maven **não precisa ser instalado**: os arquivos `mvnw` e `mvnw.cmd` vêm no projeto.
- Internet na primeira execução para baixar Maven, dependências e o driver do Chrome.

Confira no terminal:

```text
java -version
```

Se `java` não for encontrado, instale um JDK e configure `JAVA_HOME` para a pasta do JDK. No IntelliJ, configure o mesmo JDK em **Project SDK** e no **Maven Runner**.

## 2. Baixar e abrir

1. Abra o [repositório público](https://github.com/Danielrsouza97/qa-as-cantina).
2. Clique em **Code → Download ZIP**.
3. Extraia o ZIP e abra a pasta `qa-as-cantina-main`, que contém o `pom.xml`.

No IntelliJ: **Open** → selecione esta pasta → importe como Maven → espere baixar as dependências. Os testes ficam em `src/test/java/br/ulbra/cantina`.

A entrega será um ZIP do projeto completo na plataforma **AULA**, conforme o [enunciado](ENUNCIADO.md).

## 3. Executar a API e a tela

Abra um terminal **na pasta que contém o `pom.xml`**.

**Windows — PowerShell ou Prompt:**

```powershell
.\mvnw.cmd compile exec:java
```

**macOS / Linux:**

```sh
sh mvnw compile exec:java
```

Espere a mensagem `CantinaQA pronta: http://127.0.0.1:8080`. **Deixe esse terminal aberto.** O processo continua rodando; não é travamento.

Abra no navegador:

| Endereço | O que deve aparecer |
| --- | --- |
| <http://127.0.0.1:8080/> | Tela CantinaQA, catálogo e formulário de pedido |
| <http://127.0.0.1:8080/api/health> | `{"status":"UP"}` |
| <http://127.0.0.1:8080/api/produtos> | Quatro produtos em JSON |

Para parar: **Ctrl+C** no terminal do servidor. Os dados ficam em memória e são reiniciados quando o servidor é iniciado novamente.

### Alternativa: executar um JAR

```sh
# macOS / Linux
sh mvnw package
java -jar target/qa-as-cantina-1.0.0.jar
```

```powershell
# Windows
.\mvnw.cmd package
java -jar target/qa-as-cantina-1.0.0.jar
```

## 4. Conferir os exemplos de teste

Em um **segundo terminal**, na mesma pasta:

```sh
# macOS / Linux: exemplo sem navegador; não precisa de servidor
sh mvnw test
```

```powershell
# Windows
.\mvnw.cmd test
```

Na base inicial: **1 teste, nenhuma falha, `BUILD SUCCESS`**. É o `ExemploAmbienteTest`, que verifica o ambiente e não conta para a entrega.

## 5. Executar Selenium

Mantenha o servidor do passo 3 ligado. O Chrome deve estar instalado. O Selenium Manager encontra e baixa o driver compatível.

```sh
# macOS / Linux: unitários, integração e Selenium
sh mvnw -Pui test

# Para ver a janela do Chrome
sh mvnw -Pui -Dheadless=false test
```

```powershell
# Windows
.\mvnw.cmd -Pui test
.\mvnw.cmd -Pui "-Dheadless=false" test
```

Na base inicial, `-Pui` executa **2 testes**: o exemplo de ambiente e o exemplo Selenium. Depois que vocês criarem a suíte, executará também os testes novos.

Para os dois cenários de tela, criem `PedidoSeleniumTest extends BaseUiTest`. A classe de apoio já disponibiliza `navegador` e `espera`, reinicia a massa **antes de cada teste** e chama `quit()` ao terminar. Usem `By.id`, `Select` e `WebDriverWait`; sem `Thread.sleep`. Não é necessário criar Page Objects.

Não executem Postman e Selenium ao mesmo tempo contra a mesma instância: o reset da tela restauraria os dados do teste de API. Os testes são sequenciais por padrão.

## 6. Criar a collection no Postman — passo a passo

Uma **collection (coleção)** reúne as requisições e os scripts que verificam as respostas. É esse conjunto que vocês exportarão para entregar.

### 6.1. Preparar e criar

1. Inicie o servidor conforme o passo 3 e abra o **Postman Desktop**. Entre na sua conta e abra um workspace.
2. Clique em **Import** e importe `postman/CantinaQA-local.postman_environment.json`.
3. No seletor de ambiente, escolha **CantinaQA local**. Confira `baseUrl = http://127.0.0.1:8080`. Nas URLs abaixo, `{{baseUrl}}` será substituído por esse endereço.
4. Na barra lateral, em **Collections**, clique em **+ → Collection** (em algumas versões, **New → Collection** ou **Blank collection**).
5. Dê o nome **AS-CantinaQA**. A API não exige autenticação; mantenha **No Auth**.

### 6.2. Adicionar uma requisição e uma verificação

1. Nos **três pontos da coleção**, escolha **Add request** e nomeie **Apoio — Health**.
2. Selecione **GET** e informe `{{baseUrl}}/api/health`.
3. Clique em **Send**. A resposta deve ser `200` com `{"status":"UP"}`.
4. Na própria requisição, abra **Scripts → Post-response** (ou **Tests**, em versões antigas) e cole:

```javascript
pm.test("HTTP 200", function () {
    pm.response.to.have.status(200);
});
pm.test("API disponível", function () {
    const corpo = pm.response.json();
    pm.expect(corpo.status).to.eql("UP");
});
```

5. Clique em **Save** (`Ctrl+S` no Windows ou `Cmd+S` no macOS). Se solicitado, selecione **AS-CantinaQA**.
6. Clique em **Send** novamente. Em **Test Results**, as duas verificações devem aparecer como aprovadas. `pm.test` nomeia a verificação; `pm.response` acessa a resposta; `pm.expect` compara o resultado com o esperado.

### 6.3. Criar Reset e os cenários da AS

1. Use **Add request** para criar **Apoio — Reset**: método **POST**, URL `{{baseUrl}}/api/reset`, **Body → none**. Salve e envie. Esperado: `200` e `{"mensagem":"Dados reiniciados."}`.
2. Crie **A01 — Listar produtos**: **GET** `{{baseUrl}}/api/produtos`, sem corpo.
3. Crie **A02 — Pedido válido**: **POST** `{{baseUrl}}/api/pedidos`. Abra **Body → raw → JSON** e informe:

```json
{"produtoId": 2, "quantidade": 3}
```

4. Confira em **Headers** se `Content-Type` está como `application/json` — a opção JSON normalmente o preenche automaticamente.
5. Crie **A03 — Quantidade inválida** com o mesmo POST e corpo `{"produtoId": 1, "quantidade": 0}`.
6. Crie **A04 — Estoque insuficiente** com o mesmo POST e corpo `{"produtoId": 3, "quantidade": 3}`.
7. Em **cada A01–A04**, escreva os scripts em **Scripts → Post-response**, verificando o status e os dados exigidos no [enunciado](ENUNCIADO.md). Adapte o exemplo Health: cada cenário tem seu próprio status e JSON esperado. Salve todas as alterações.

Health e Reset são apoio e **não contam** entre os quatro cenários. A coleção inicial `CantinaQA-apoio.postman_collection.json` pode ser importada para consultar os exemplos; a entrega deve conter a coleção de vocês com A01–A04 e asserções.

### 6.4. Executar sem depender de dados anteriores

- **Manualmente:** envie Reset, depois A01; Reset, depois A02; Reset, depois A03; Reset, depois A04. Confira **Test Results** em cada cenário.
- **Pelo Runner:** duplique a requisição Reset para ter uma antes de cada cenário e organize a coleção na ordem **Reset → A01 → Reset → A02 → Reset → A03 → Reset → A04**. Use **Run collection / Run**, confira essa ordem, selecione **CantinaQA local**, use **1 iteração** e execute. Todos os testes devem passar.

O reset restaura produtos, estoques e numeração dos pedidos. Apenas visualizar um JSON ou receber `200` não substitui as asserções exigidas.

### 6.5. Exportar e incluir na entrega

1. Salve todas as requisições e scripts.
2. Nos **três pontos da coleção AS-CantinaQA**, use **More → Export collection** ou **Export**, conforme a versão.
3. Se aparecer uma pergunta sobre o motivo, escolha **Other** e informe “Entrega da atividade”; continue em **Start Export**.
4. Use **Export Collection / Export JSON**. Se houver seleção de formato, escolha **Collection v2.1**; versões atuais já exportam nesse formato.
5. Salve o arquivo como **`postman/AS-CantinaQA.postman_collection.json`**, dentro da pasta do projeto. Não basta exportar o ambiente: o arquivo precisa conter as requisições e os scripts.
6. Para conferir, importe o JSON exportado no Postman e verifique se A01–A04 e seus scripts aparecem. Mantenha o ambiente local selecionado para executar.
7. Inclua a pasta `postman/` no **ZIP do projeto completo** e envie esse ZIP na atividade da plataforma **AULA**.

## 7. Onde escrever

```text
src/main/java/br/ulbra/cantina/
  modelo/                  # Produto e Pedido
  repositorio/             # Interface e implementação em memória
  servico/                 # CalculadoraPreco e PedidoService
  web/                     # Servidor HTTP pronto
src/main/resources/web/    # Tela pronta
src/test/java/br/ulbra/cantina/
  ExemploAmbienteTest.java  # Exemplo; não conta
  ExemploSeleniumTest.java  # Exemplo; não conta
  apoio/BaseUiTest.java     # Apoio; não alterar
  # Criar aqui os quatro arquivos indicados no enunciado
postman/                   # Ambiente e coleção inicial
```

Os testes unitários usam `RepositorioCantina` **mockado**. Os de integração usam `RepositorioEmMemoria` **real e novo em cada teste**. Não precisa de banco, Docker, hospedagem, API externa ou serviços pagos.

## Problemas comuns

| Problema | Solução |
| --- | --- |
| `release version 21 not supported` | O terminal está usando um Java antigo; confira `java -version` e `JAVA_HOME`. |
| `Address already in use` | Pare o servidor anterior com Ctrl+C ou use a porta alternativa abaixo. |
| Selenium recebe `Connection refused` | Primeiro inicie a aplicação e abra `/api/health`. |
| Primeira execução do Selenium demora | O driver está sendo baixado; confirme acesso à internet e Chrome instalado. |
| Executou `mvnw test` e não abriu Chrome | É esperado. Os testes de tela rodam com `-Pui`. |
| Estoque diferente do esperado | Reinicie os dados antes do cenário. Cada compra reduz o estoque. |

Porta alternativa, por exemplo `8081`:

```sh
sh mvnw -Dport=8081 compile exec:java
# segundo terminal:
sh mvnw -Pui -Dbase.url=http://127.0.0.1:8081 test
```

```powershell
.\mvnw.cmd "-Dport=8081" compile exec:java
# segundo terminal:
.\mvnw.cmd -Pui "-Dbase.url=http://127.0.0.1:8081" test
```

No Postman, alterem `baseUrl` para a mesma porta. Para o JAR: `java -Dport=8081 -jar target/qa-as-cantina-1.0.0.jar`.

## Referências das ferramentas

- [JUnit — guia](https://docs.junit.org/current/user-guide/)
- [Mockito — documentação](https://javadoc.io/doc/org.mockito/mockito-core/latest/org/mockito/Mockito.html)
- [Selenium — primeiro script e Selenium Manager](https://www.selenium.dev/documentation/webdriver/getting_started/first_script/)
- [Selenium — esperas](https://www.selenium.dev/documentation/webdriver/waits/)
- [Postman — criar coleções](https://learning.postman.com/docs/use/use-collections/create-collections/)
- [Postman — exportar coleções](https://learning.postman.com/docs/getting-started/importing-and-exporting/exporting-data/)
- [Postman — scripts de teste](https://learning.postman.com/docs/tests-and-scripts/write-scripts/test-scripts/)
- [Apache Maven Wrapper](https://maven.apache.org/tools/wrapper/)
