# MATA76 - Trabalho 1: API REST para Gerenciamento de Chamados

**Disciplina:** Linguagens para Aplicação Comercial (MATA76)  
**Professor:** Joselito Júnior  
**Tecnologias:** Java 21, Spring Boot 3, Maven  

## Integrantes
- Nome: [Nome do Aluno 1]
- Nome: [Nome do Aluno 2]
- Nome: [Nome do Aluno 3]

---

## 1. Descrição do Projeto

Desenvolvimento de uma API REST para gerenciamento de chamados de suporte técnico de uma empresa de tecnologia. O sistema permite registrar novos atendimentos, consultar os chamados existentes, aplicar filtros e identificar situações prioritárias.

Conforme a especificação do trabalho:
- Não utilizamos banco de dados, JPA ou repositórios; os dados são mantidos em memória em uma lista Java (`ArrayList<Chamado>`).
- Ao iniciar, a aplicação carrega automaticamente 10 chamados fictícios distribuídos entre vários setores, prioridades (`BAIXA`, `MEDIA`, `ALTA`) e status (`ABERTO`, `EM_ANDAMENTO`, `RESOLVIDO`).
- As buscas textuais e filtros não diferenciam maiúsculas de minúsculas.

---

## 2. Como Executar

### Pré-requisitos
- JDK 17 ou superior instalado (utilizamos o OpenJDK 21).

### Executando a aplicação
Na pasta raiz do projeto, execute no terminal:

```bash
# No Windows (PowerShell / CMD):
.\mvnw.cmd spring-boot:run

# No Linux / macOS:
./mvnw spring-boot:run
```

A aplicação subirá na porta `8080`: `http://localhost:8080`

Para testar no navegador de forma visual, adicionamos a interface do **Swagger UI**:
- Documentação interativa: **`http://localhost:8080/swagger-ui.html`**

Para rodar os testes automatizados via terminal:
```bash
.\mvnw.cmd test
```

Também deixamos o arquivo `requisicoes.http` na raiz do projeto com todas as requisições configuradas (compatível com a extensão REST Client do VS Code ou HTTP Client do IntelliJ).

---

## 3. Endpoints da API

| Método | Endpoint | Descrição |
| :--- | :--- | :--- |
| `GET` | `/chamados` | Lista todos os chamados |
| `GET` | `/chamados/{id}` | Busca um chamado pelo ID |
| `GET` | `/chamados/setor?nome=financeiro` | Filtra chamados por setor (case-insensitive) |
| `GET` | `/chamados/prioridade?nivel=alta` | Filtra chamados por prioridade (case-insensitive) |
| `GET` | `/chamados/busca?texto=impressora` | Busca termos no título do chamado (case-insensitive) |
| `GET` | `/chamados/criticos` | Chamados de alta prioridade não resolvidos |
| `GET` | `/chamados/resumo` | Contagem por status (abertos, em andamento, resolvidos e total) |
| `POST` | `/chamados` | Cadastro de novo chamado (retorna HTTP 201) |

---

## 4. Evidências dos Testes Realizados

Abaixo estão registradas 10 requisições realizadas na API, cobrindo consultas, filtros, casos sem resultado, cadastro e verificação em memória.

### Teste 1: Listar todos os chamados (`GET /chamados`)
**Requisição:**
```http
GET http://localhost:8080/chamados
Accept: application/json
```
**Resposta (HTTP 200 OK):**
```json
[
  {
    "id": 1,
    "titulo": "Impressora laser do setor não imprime",
    "solicitante": "Ana Paula Souza",
    "setor": "Financeiro",
    "prioridade": "ALTA",
    "status": "ABERTO"
  },
  {
    "id": 2,
    "titulo": "Computador apresentando tela azul ao iniciar",
    "solicitante": "Carlos Eduardo Lima",
    "setor": "Financeiro",
    "prioridade": "ALTA",
    "status": "EM_ANDAMENTO"
  },
  {
    "id": 3,
    "titulo": "Solicitação de acesso ao sistema de folha de pagamento",
    "solicitante": "Mariana Costa",
    "setor": "RH",
    "prioridade": "MEDIA",
    "status": "ABERTO"
  },
  {
    "id": 4,
    "titulo": "Troca de toner da impressora multifuncional",
    "solicitante": "Roberto Alves",
    "setor": "RH",
    "prioridade": "BAIXA",
    "status": "RESOLVIDO"
  },
  {
    "id": 5,
    "titulo": "Queda intermitente na conexão Wi-Fi da sala de reuniões",
    "solicitante": "Fernanda Rocha",
    "setor": "Comercial",
    "prioridade": "ALTA",
    "status": "ABERTO"
  },
  {
    "id": 6,
    "titulo": "Instalação do pacote Office no novo notebook",
    "solicitante": "Lucas Mendes",
    "setor": "Comercial",
    "prioridade": "BAIXA",
    "status": "EM_ANDAMENTO"
  },
  {
    "id": 7,
    "titulo": "Redefinição de senha de conta de e-mail corporativo",
    "solicitante": "Patrícia Gomes",
    "setor": "Jurídico",
    "prioridade": "MEDIA",
    "status": "RESOLVIDO"
  },
  {
    "id": 8,
    "titulo": "Servidor de arquivos indisponível na rede interna",
    "solicitante": "Ricardo Oliveira",
    "setor": "TI",
    "prioridade": "ALTA",
    "status": "RESOLVIDO"
  },
  {
    "id": 9,
    "titulo": "Leitor de código de barras sem comunicação USB",
    "solicitante": "Marcos Vinícius",
    "setor": "Logística",
    "prioridade": "MEDIA",
    "status": "EM_ANDAMENTO"
  },
  {
    "id": 10,
    "titulo": "Configuração de VPN para trabalho remoto",
    "solicitante": "Juliana Martins",
    "setor": "Financeiro",
    "prioridade": "BAIXA",
    "status": "ABERTO"
  }
]
```
**Resultado:** Retornou a lista completa contendo os 10 chamados pré-carregados na inicialização da aplicação com status 200.

---

### Teste 2: Consultar chamado por ID existente (`GET /chamados/1`)
**Requisição:**
```http
GET http://localhost:8080/chamados/1
Accept: application/json
```
**Resposta (HTTP 200 OK):**
```json
{
  "id": 1,
  "titulo": "Impressora laser do setor não imprime",
  "solicitante": "Ana Paula Souza",
  "setor": "Financeiro",
  "prioridade": "ALTA",
  "status": "ABERTO"
}
```
**Resultado:** O chamado com ID 1 foi encontrado na lista e retornado com status 200.

---

### Teste 3: Filtrar chamados por setor (`GET /chamados/setor?nome=financeiro`)
**Requisição:**
```http
GET http://localhost:8080/chamados/setor?nome=financeiro
Accept: application/json
```
**Resposta (HTTP 200 OK):**
```json
[
  {
    "id": 1,
    "titulo": "Impressora laser do setor não imprime",
    "solicitante": "Ana Paula Souza",
    "setor": "Financeiro",
    "prioridade": "ALTA",
    "status": "ABERTO"
  },
  {
    "id": 2,
    "titulo": "Computador apresentando tela azul ao iniciar",
    "solicitante": "Carlos Eduardo Lima",
    "setor": "Financeiro",
    "prioridade": "ALTA",
    "status": "EM_ANDAMENTO"
  },
  {
    "id": 10,
    "titulo": "Configuração de VPN para trabalho remoto",
    "solicitante": "Juliana Martins",
    "setor": "Financeiro",
    "prioridade": "BAIXA",
    "status": "ABERTO"
  }
]
```
**Resultado:** Filtrou os 3 chamados do setor Financeiro. O teste foi feito passando "financeiro" em minúsculas para validar a regra de ignorar maiúsculas/minúsculas.

---

### Teste 4: Filtrar por prioridade (`GET /chamados/prioridade?nivel=alta`)
**Requisição:**
```http
GET http://localhost:8080/chamados/prioridade?nivel=alta
Accept: application/json
```
**Resposta (HTTP 200 OK):**
```json
[
  {
    "id": 1,
    "titulo": "Impressora laser do setor não imprime",
    "solicitante": "Ana Paula Souza",
    "setor": "Financeiro",
    "prioridade": "ALTA",
    "status": "ABERTO"
  },
  {
    "id": 2,
    "titulo": "Computador apresentando tela azul ao iniciar",
    "solicitante": "Carlos Eduardo Lima",
    "setor": "Financeiro",
    "prioridade": "ALTA",
    "status": "EM_ANDAMENTO"
  },
  {
    "id": 5,
    "titulo": "Queda intermitente na conexão Wi-Fi da sala de reuniões",
    "solicitante": "Fernanda Rocha",
    "setor": "Comercial",
    "prioridade": "ALTA",
    "status": "ABERTO"
  },
  {
    "id": 8,
    "titulo": "Servidor de arquivos indisponível na rede interna",
    "solicitante": "Ricardo Oliveira",
    "setor": "TI",
    "prioridade": "ALTA",
    "status": "RESOLVIDO"
  }
]
```
**Resultado:** Retornou os 4 chamados com prioridade ALTA cadastrados no sistema.

---

### Teste 5: Buscar por texto no título (`GET /chamados/busca?texto=impressora`)
**Requisição:**
```http
GET http://localhost:8080/chamados/busca?texto=impressora
Accept: application/json
```
**Resposta (HTTP 200 OK):**
```json
[
  {
    "id": 1,
    "titulo": "Impressora laser do setor não imprime",
    "solicitante": "Ana Paula Souza",
    "setor": "Financeiro",
    "prioridade": "ALTA",
    "status": "ABERTO"
  },
  {
    "id": 4,
    "titulo": "Troca de toner da impressora multifuncional",
    "solicitante": "Roberto Alves",
    "setor": "RH",
    "prioridade": "BAIXA",
    "status": "RESOLVIDO"
  }
]
```
**Resultado:** Retornou os 2 chamados que contêm o termo "impressora" no título, independente da posição ou de maiúsculas/minúsculas.

---

### Teste 6: Cenários sem correspondência
**6.1. Busca por texto inexistente (`GET /chamados/busca?texto=projetor`)**
```http
GET http://localhost:8080/chamados/busca?texto=projetor
```
Resposta (HTTP 200 OK):
```json
[]
```

**6.2. Consulta de ID inexistente (`GET /chamados/999`)**
```http
GET http://localhost:8080/chamados/999
```
Resposta:
```http
HTTP/1.1 404 Not Found
```
**Resultado:** Quando um filtro ou busca não encontra nada, a API retorna uma lista vazia `[]` com 200. Quando buscamos um ID específico que não existe, a API responde corretamente com 404 Not Found.

---

### Teste 7: Listar chamados críticos (`GET /chamados/criticos`)
**Requisição:**
```http
GET http://localhost:8080/chamados/criticos
Accept: application/json
```
**Resposta (HTTP 200 OK):**
```json
[
  {
    "id": 1,
    "titulo": "Impressora laser do setor não imprime",
    "solicitante": "Ana Paula Souza",
    "setor": "Financeiro",
    "prioridade": "ALTA",
    "status": "ABERTO"
  },
  {
    "id": 2,
    "titulo": "Computador apresentando tela azul ao iniciar",
    "solicitante": "Carlos Eduardo Lima",
    "setor": "Financeiro",
    "prioridade": "ALTA",
    "status": "EM_ANDAMENTO"
  },
  {
    "id": 5,
    "titulo": "Queda intermitente na conexão Wi-Fi da sala de reuniões",
    "solicitante": "Fernanda Rocha",
    "setor": "Comercial",
    "prioridade": "ALTA",
    "status": "ABERTO"
  }
]
```
**Resultado:** Retornou apenas chamados com prioridade ALTA cujo status ainda não seja RESOLVIDO (IDs 1, 2 e 5). O chamado de ID 8, que também é ALTA, ficou de fora pois já está com status RESOLVIDO.

---

### Teste 8: Resumo das quantidades por status (`GET /chamados/resumo`)
**Requisição:**
```http
GET http://localhost:8080/chamados/resumo
Accept: application/json
```
**Resposta (HTTP 200 OK):**
```json
{
  "abertos": 4,
  "emAndamento": 3,
  "resolvidos": 3,
  "total": 10
}
```
**Resultado:** Retornou o objeto JSON com os totais de chamados por categoria e a soma total (10).

---

### Teste 9: Cadastrar um novo chamado (`POST /chamados`)
**Requisição:**
```http
POST http://localhost:8080/chamados
Content-Type: application/json

{
  "titulo": "Monitor secundário não dá vídeo via HDMI",
  "solicitante": "Bruno Ferreira",
  "setor": "TI",
  "prioridade": "MEDIA",
  "status": "ABERTO"
}
```
**Resposta (HTTP 201 Created):**
```json
{
  "id": 11,
  "titulo": "Monitor secundário não dá vídeo via HDMI",
  "solicitante": "Bruno Ferreira",
  "setor": "TI",
  "prioridade": "MEDIA",
  "status": "ABERTO"
}
```
**Resultado:** O chamado foi recebido via JSON, inserido na lista em memória com ID 11 gerado sequencialmente e retornou o status HTTP 201 Created.

---

### Teste 10: Verificação do novo chamado cadastrado
**10.1. Consulta direta pelo ID gerado (`GET /chamados/11`)**
```http
GET http://localhost:8080/chamados/11
```
Resposta (HTTP 200 OK):
```json
{
  "id": 11,
  "titulo": "Monitor secundário não dá vídeo via HDMI",
  "solicitante": "Bruno Ferreira",
  "setor": "TI",
  "prioridade": "MEDIA",
  "status": "ABERTO"
}
```

**10.2. Consulta do resumo atualizado (`GET /chamados/resumo`)**
```http
GET http://localhost:8080/chamados/resumo
```
Resposta (HTTP 200 OK):
```json
{
  "abertos": 5,
  "emAndamento": 3,
  "resolvidos": 3,
  "total": 11
}
```
**Resultado:** Confirma que o novo chamado permaneceu gravado na lista em memória: o ID 11 pode ser consultado normalmente e a contagem geral de chamados abertos subiu de 4 para 5, com total de 11.

---

## 5. Análise Técnica

### 1. Como o Spring Boot recebe e processa requisições HTTP?
Quando a aplicação sobe com a dependência `spring-boot-starter-web`, o Spring Boot inicializa um servidor Tomcat embutido na porta 8080. 
O fluxo funciona assim:
1. Uma requisição HTTP chega ao Tomcat (ex: `GET /chamados`).
2. O Tomcat repassa a requisição para o `DispatcherServlet`, que funciona como o *Front Controller* central do Spring MVC.
3. O `DispatcherServlet` consulta o `HandlerMapping` para identificar qual Controller e método atendem aquela URL e verbo HTTP (`@GetMapping`, `@PostMapping`, etc.).
4. O Spring injeta os parâmetros necessários (como `@PathVariable`, `@RequestParam` ou `@RequestBody`) e chama o método do Controller.
5. O retorno do método (objeto Java encapsulado no `ResponseEntity`) é processado por conversores de mensagem (`HttpMessageConverter`) que geram o corpo em JSON e o status HTTP de resposta enviado ao cliente.

### 2. Qual é a função do Controller na aplicação?
O Controller é a porta de entrada da API. Ele atua intermediando a comunicação entre o cliente externo (navegador, Postman, app frontend) e as regras da aplicação:
- Mapeia as rotas e verbos HTTP usando as anotações `@RestController`, `@RequestMapping`, `@GetMapping` e `@PostMapping`.
- Recebe e extrai dados vindos da requisição (parâmetros de URL, variáveis de caminho ou corpo JSON).
- Executa a operação solicitada sobre os dados (listar, filtrar, buscar ou adicionar um chamado).
- Monta e devolve a resposta HTTP correta (definindo o código de status adequado como 200, 201 ou 404 e os dados em JSON).

### 3. Como ocorre a conversão entre objetos Java e JSON?
Essa conversão é feita automaticamente pela biblioteca **Jackson**, que já vem integrada no Spring Boot.
- **Java para JSON (Serialização):** Quando um método do `@RestController` retorna um objeto (como `Chamado` ou `List<Chamado>`), o Jackson lê os métodos *getters* da classe e converte os atributos para o formato de texto JSON, adicionando o cabeçalho `Content-Type: application/json` na resposta.
- **JSON para Java (Desserialização):** Quando o cliente faz um `POST` enviando um JSON no corpo da requisição com `@RequestBody`, o Jackson lê as chaves do JSON, instancia a classe Java pelo construtor padrão e preenche os campos usando os métodos *setters* (e o `@JsonCreator` nos Enums para permitir valores sem diferenciar maiúsculas/minúsculas).

### 4. Por que os chamados cadastrados não permanecem armazenados após reiniciar a aplicação?
Porque os dados estão sendo guardados exclusivamente em uma estrutura em memória (`List<Chamado> chamados = new ArrayList<>()`), que fica alocada na memória RAM (Heap da JVM).

A memória RAM é volátil. Quando o processo da aplicação é encerrado ou reiniciado, todo o espaço de memória alocado para a JVM é liberado pelo sistema operacional, e o conteúdo da lista é descartado. Quando o Spring Boot inicializa de novo, o construtor do `ChamadoController` roda novamente e recria apenas os 10 chamados iniciais definidos em código.

Para que os dados não fossem perdidos, seria necessário persistir as informações em disco ou em um banco de dados relacional (como PostgreSQL, MySQL ou H2) utilizando uma camada de persistência como o Spring Data JPA.
