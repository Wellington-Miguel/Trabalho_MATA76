# MATA76 - API REST para Gerenciamento de Chamados (Trabalho 01 e Trabalho 02)

**Disciplina:** Linguagens para Aplicação Comercial (MATA76)  
**Professor:** Joselito Júnior  
**Versão atual do repositório (`main`):** **Trabalho 02** (Persistência com PostgreSQL, Spring Data JPA, CRUD completo e DTOs)  
**Tecnologias:** Java 21, Spring Boot 3, Spring Data JPA, PostgreSQL 16, Maven, Docker e JSON  

## Integrantes
- Wellington Miguel de Jesus Silva - 222116288

---

## Como identificar as versões (Trabalho 01 vs Trabalho 02) e consultar as alterações

Este repositório reúne a evolução do projeto nas duas etapas da disciplina, mantendo o histórico completo de commits e marcações por **tags Git** para facilitar a correção:

| Etapa | Escopo realizado | Identificação no repositório | Status |
| :--- | :--- | :--- | :--- |
| **Trabalho 01** (Parte 1) | API REST inicial com 8 endpoints, filtros/buscas case-insensitive, 10 chamados fictícios e armazenamento em memória (`ArrayList`) | Tag [`trabalho-01`](https://github.com/Wellington-Miguel/Trabalho_01_MATA76/tree/trabalho-01) | Concluído |
| **Trabalho 02** (Parte 2 - Versão atual) | Evolução com persistência em banco PostgreSQL, entidade JPA, Spring Data JPA (`Repository`), operações `PUT` e `DELETE`, DTOs de entrada/saída e comprovação de persistência após reinicialização | Branch `main` / Tag [`trabalho-02`](https://github.com/Wellington-Miguel/Trabalho_01_MATA76/tree/trabalho-02) | Concluído |

### Como visualizar diretamente pelo GitHub (sem precisar clonar)
1. **Ver a versão atual (Trabalho 02):** ao abrir o repositório na branch `main` (ou selecionar a tag `trabalho-02` no seletor de branches/tags no topo esquerdo), já está exibido o código completo do Trabalho 02.
2. **Consultar todas as alterações feitas do Trabalho 01 para o Trabalho 02 (diff arquivo por arquivo):** acesse a página de comparação direta no GitHub:  
   https://github.com/Wellington-Miguel/Trabalho_01_MATA76/compare/trabalho-01...trabalho-02
3. **Acessar cada versão separadamente pelas Tags/Releases:**  
   https://github.com/Wellington-Miguel/Trabalho_01_MATA76/tags
4. **Acompanhar a linha do tempo de commits:**  
   https://github.com/Wellington-Miguel/Trabalho_01_MATA76/commits/main

### Como consultar localmente via Git (opcional)
```bash
# Visualizar o código exatamente como entregue no Trabalho 01
git checkout trabalho-01

# Voltar para a versão do Trabalho 02
git checkout trabalho-02

# Ver todas as diferenças de código entre o Trabalho 01 e o Trabalho 02
git diff trabalho-01..trabalho-02
```

---

## 1. Descrição do Projeto e Evolução

No **Trabalho 01**, desenvolvemos uma API REST para gerenciamento de chamados de suporte técnico armazenando os dados em memória (`ArrayList<Chamado>`). Como a memória RAM é volátil, todos os chamados cadastrados eram perdidos sempre que a aplicação era encerrada ou reiniciada.

No **Trabalho 02**, evoluímos o mesmo projeto mantendo todas as funcionalidades e contratos JSON da primeira etapa e resolvendo o problema da persistência:
- **Persistência com PostgreSQL e Spring Data JPA:** a classe `Chamado` passou a ser uma entidade JPA mapeada para a tabela `chamados`, e o acesso aos dados foi migrado da lista em memória para a interface `ChamadoRepository` (que estende `JpaRepository<Chamado, Long>`).
- **Carga inicial dos 10 chamados:** ao iniciar com a tabela vazia, a classe `DataLoader` cadastra os mesmos 10 chamados fictícios do Trabalho 01 no PostgreSQL. Ao reiniciar a aplicação, os registros já gravados são mantidos sem duplicação.
- **CRUD completo:** além dos 8 endpoints do Trabalho 01, adicionamos a atualização (`PUT /chamados/{id}`) e a exclusão (`DELETE /chamados/{id}`), retornando `404 Not Found` para IDs inexistentes.
- **DTOs:** criamos `ChamadoRequestDTO`, `ChamadoResponseDTO` e `ResumoChamadosDTO` para separar o modelo usado nas requisições e respostas JSON da entidade salva no banco.
- **Camada de serviço:** criamos `ChamadoService` para organizar as chamadas ao `ChamadoRepository`, o controle transacional e a conversão entre entidade e DTOs.

---

## 2. Como Configurar e Executar

### Pré-requisitos
- JDK 17 ou superior instalado (utilizamos o OpenJDK 21).
- Docker (para subir o PostgreSQL com `docker-compose.yml`) ou uma instalação local do PostgreSQL 16.

### Passo 1: Configurar e iniciar o banco PostgreSQL

#### Opção A: Usando Docker Compose (mais rápido)
Na pasta raiz do projeto, execute:
```bash
docker compose up -d
```
O arquivo `docker-compose.yml` sobe o PostgreSQL 16 na porta `5432` com um volume persistente (`postgres_data`), configurado com:
- **Banco de dados:** `chamados_db`
- **Usuário:** `postgres`
- **Senha:** `postgres`

#### Opção B: Usando PostgreSQL instalado localmente
1. Crie o banco de dados no PostgreSQL:
   ```sql
   CREATE DATABASE chamados_db;
   ```
2. Se o usuário, senha ou porta do seu PostgreSQL local forem diferentes do padrão (`postgres` / `postgres` na porta `5432`), edite `src/main/resources/application.properties` ou defina as variáveis de ambiente `DB_URL`, `DB_USERNAME` e `DB_PASSWORD` antes de rodar o projeto:
   ```powershell
   $env:DB_URL="jdbc:postgresql://localhost:5432/chamados_db"
   $env:DB_USERNAME="seu_usuario"
   $env:DB_PASSWORD="sua_senha"
   ```

### Passo 2: Executar a aplicação
Na pasta raiz do projeto, execute no terminal:
```bash
# No Windows (PowerShell / CMD):
.\mvnw.cmd spring-boot:run

# No Linux / macOS:
./mvnw spring-boot:run
```

A aplicação subirá na porta `8080`: `http://localhost:8080`

Para testar no navegador de forma visual, mantivemos a interface do **Swagger UI**:
- Documentação interativa: `http://localhost:8080/swagger-ui.html`

Também atualizamos o arquivo `requisicoes.http` na raiz do projeto com todas as requisições do Trabalho 01 e do Trabalho 02 (compatível com a extensão REST Client do VS Code ou HTTP Client do IntelliJ).

### Executando os testes automatizados
Os testes automatizados (`GerenciamentoChamadosApplicationTests`) usam um banco H2 em memória configurado em modo de compatibilidade PostgreSQL (`src/test/resources/application.properties`), permitindo rodar toda a suíte de 14 testes sem alterar os dados do banco principal:
```bash
.\mvnw.cmd test
```

---

## 3. Endpoints da API

| Método | Endpoint | Origem | Descrição | Códigos HTTP |
| :--- | :--- | :--- | :--- | :--- |
| `GET` | `/chamados` | Trabalho 01 | Lista todos os chamados ordenados por ID | `200 OK` |
| `GET` | `/chamados/{id}` | Trabalho 01 | Consulta um chamado pelo ID | `200 OK`, `404 Not Found` |
| `GET` | `/chamados/setor?nome=financeiro` | Trabalho 01 | Filtra chamados por setor (case-insensitive) | `200 OK` |
| `GET` | `/chamados/prioridade?nivel=alta` | Trabalho 01 | Filtra chamados por prioridade (case-insensitive) | `200 OK` |
| `GET` | `/chamados/busca?texto=impressora` | Trabalho 01 | Busca termos no título do chamado (case-insensitive) | `200 OK` |
| `GET` | `/chamados/criticos` | Trabalho 01 | Lista chamados de alta prioridade não resolvidos | `200 OK` |
| `GET` | `/chamados/resumo` | Trabalho 01 | Retorna a contagem por status e o total | `200 OK` |
| `POST` | `/chamados` | Trabalho 01 | Cadastra um novo chamado | `201 Created` |
| `PUT` | `/chamados/{id}` | **Trabalho 02** | Atualiza os dados de um chamado existente | `200 OK`, `404 Not Found` |
| `DELETE` | `/chamados/{id}` | **Trabalho 02** | Exclui um chamado do banco de dados | `204 No Content`, `404 Not Found` |

---

## 4. Evidências dos Testes Realizados

Abaixo estão registradas as evidências de testes executados contra a API conectada ao **PostgreSQL 16**, cobrindo todas as 10 operações solicitadas, os cenários de erro (`404 Not Found` e busca vazia) e a comprovação de que os dados continuam disponíveis após reiniciar a aplicação.

### Teste 1: Listar todos os chamados (`GET /chamados`)
**Requisição:**
```http
GET http://localhost:8080/chamados
Accept: application/json
```
**Código HTTP:** `200 OK`  
**Resposta JSON:**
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
**Explicação:** Retornou os 10 chamados iniciais cadastrados no PostgreSQL pelo `DataLoader`, buscados pelo `ChamadoRepository` e devolvidos como `ChamadoResponseDTO`.

---

### Teste 2: Consultar chamado por ID (`GET /chamados/1` e `GET /chamados/999`)

**2.1. ID existente (`GET /chamados/1`):**
```http
GET http://localhost:8080/chamados/1
Accept: application/json
```
**Código HTTP:** `200 OK`  
**Resposta JSON:**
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

**2.2. ID inexistente (`GET /chamados/999`):**
```http
GET http://localhost:8080/chamados/999
Accept: application/json
```
**Código HTTP:** `404 Not Found` (sem corpo)  
**Explicação:** O chamado de ID 1 foi recuperado do PostgreSQL via `findById(1)` com status `200 OK`. Já para o ID 999, que não existe na tabela, a API respondeu corretamente com `404 Not Found`.

---

### Teste 3: Filtrar chamados por setor (`GET /chamados/setor?nome=financeiro`)
**Requisição:**
```http
GET http://localhost:8080/chamados/setor?nome=financeiro
Accept: application/json
```
**Código HTTP:** `200 OK`  
**Resposta JSON:**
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
**Explicação:** Retornou os 3 chamados do setor Financeiro consultando o banco pelo método `findBySetorIgnoreCaseOrderByIdAsc`, validando o filtro sem diferenciar maiúsculas e minúsculas.

---

### Teste 4: Filtrar chamados por prioridade (`GET /chamados/prioridade?nivel=alta`)
**Requisição:**
```http
GET http://localhost:8080/chamados/prioridade?nivel=alta
Accept: application/json
```
**Código HTTP:** `200 OK`  
**Resposta JSON:**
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
**Explicação:** Converteu o parâmetro `"alta"` para `Prioridade.ALTA` e consultou o PostgreSQL via `findByPrioridadeOrderByIdAsc`, retornando os 4 chamados com prioridade alta.

---

### Teste 5: Buscar por título (`GET /chamados/busca?texto=impressora` e `texto=projetor`)

**5.1. Busca com correspondência (`GET /chamados/busca?texto=impressora`):**
```http
GET http://localhost:8080/chamados/busca?texto=impressora
Accept: application/json
```
**Código HTTP:** `200 OK`  
**Resposta JSON:**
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

**5.2. Busca sem correspondência (`GET /chamados/busca?texto=projetor`):**
```http
GET http://localhost:8080/chamados/busca?texto=projetor
Accept: application/json
```
**Código HTTP:** `200 OK`  
**Resposta JSON:**
```json
[]
```
**Explicação:** O método `findByTituloContainingIgnoreCaseOrderByIdAsc` buscou o termo no título direto no banco sem diferenciar maiúsculas/minúsculas, devolvendo os 2 registros para `"impressora"` e uma lista vazia `[]` para `"projetor"`.

---

### Teste 6: Listar chamados críticos (`GET /chamados/criticos`)
**Requisição:**
```http
GET http://localhost:8080/chamados/criticos
Accept: application/json
```
**Código HTTP:** `200 OK`  
**Resposta JSON:**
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
**Explicação:** Retornou apenas os 3 chamados de prioridade `ALTA` com status diferente de `RESOLVIDO` (IDs 1, 2 e 5). O chamado ID 8 não entrou na lista porque já está com status `RESOLVIDO`.

---

### Teste 7: Resumo das quantidades por status (`GET /chamados/resumo`)
**Requisição:**
```http
GET http://localhost:8080/chamados/resumo
Accept: application/json
```
**Código HTTP:** `200 OK`  
**Resposta JSON:**
```json
{
  "abertos": 4,
  "emAndamento": 3,
  "resolvidos": 3,
  "total": 10
}
```
**Explicação:** As quantidades foram obtidas com `countByStatus(...)` e `count()` no `ChamadoRepository`, retornando o `ResumoChamadosDTO` com o mesmo formato JSON usado no Trabalho 01.

---

### Teste 8: Cadastrar novos chamados (`POST /chamados`)

**8.1. Cadastro do chamado ID 11:**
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
**Código HTTP:** `201 Created`  
**Resposta JSON:**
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

**8.2. Cadastro do chamado ID 12 (criado para validar a exclusão no Teste 10):**
```http
POST http://localhost:8080/chamados
Content-Type: application/json

{
  "titulo": "Teclado com teclas travando",
  "solicitante": "Camila Nunes",
  "setor": "RH",
  "prioridade": "BAIXA",
  "status": "ABERTO"
}
```
**Código HTTP:** `201 Created`  
**Resposta JSON:**
```json
{
  "id": 12,
  "titulo": "Teclado com teclas travando",
  "solicitante": "Camila Nunes",
  "setor": "RH",
  "prioridade": "BAIXA",
  "status": "ABERTO"
}
```
**Explicação:** Os dados foram recebidos em `ChamadoRequestDTO`, convertidos para a entidade `Chamado`, inseridos no PostgreSQL com geração automática de chave primária (`11` e `12`) e devolvidos como `ChamadoResponseDTO` com HTTP `201 Created`.

---

### Teste 9: Atualizar um chamado existente (`PUT /chamados/11` e `PUT /chamados/999`)

**9.1. Atualização do chamado ID 11:**
```http
PUT http://localhost:8080/chamados/11
Content-Type: application/json

{
  "titulo": "Monitor secundário não dá vídeo via HDMI (cabo substituído)",
  "solicitante": "Bruno Ferreira",
  "setor": "TI",
  "prioridade": "ALTA",
  "status": "EM_ANDAMENTO"
}
```
**Código HTTP:** `200 OK`  
**Resposta JSON:**
```json
{
  "id": 11,
  "titulo": "Monitor secundário não dá vídeo via HDMI (cabo substituído)",
  "solicitante": "Bruno Ferreira",
  "setor": "TI",
  "prioridade": "ALTA",
  "status": "EM_ANDAMENTO"
}
```

**9.2. Tentativa de atualização em ID inexistente (`PUT /chamados/999`):**
```http
PUT http://localhost:8080/chamados/999
Content-Type: application/json

{
  "titulo": "Monitor secundário não dá vídeo via HDMI (cabo substituído)",
  "solicitante": "Bruno Ferreira",
  "setor": "TI",
  "prioridade": "ALTA",
  "status": "EM_ANDAMENTO"
}
```
**Código HTTP:** `404 Not Found` (sem corpo)  
**Explicação:** O chamado ID 11 foi encontrado no banco e alterado no próprio registro (mesmo ID `11`, sem criar novo chamado), retornando `200 OK`. Ao tentar atualizar o ID `999`, a API retornou `404 Not Found`.

---

### Teste 10: Excluir um chamado (`DELETE /chamados/12` e `DELETE /chamados/999`)

**10.1. Exclusão do chamado ID 12:**
```http
DELETE http://localhost:8080/chamados/12
```
**Código HTTP:** `204 No Content` (sem corpo)

**10.2. Tentativa de exclusão em ID inexistente (`DELETE /chamados/999`):**
```http
DELETE http://localhost:8080/chamados/999
```
**Código HTTP:** `404 Not Found` (sem corpo)

**10.3. Consulta após a exclusão (`GET /chamados/12`):**
```http
GET http://localhost:8080/chamados/12
Accept: application/json
```
**Código HTTP:** `404 Not Found` (sem corpo)  
**Explicação:** O chamado ID 12 foi removido do banco de dados retornando `204 No Content`. A consulta seguinte pelo ID 12 confirmou a remoção com `404 Not Found`, mesmo status retornado ao tentar excluir o ID inexistente `999`.

---

### Teste 11: Comprovação de persistência após reiniciar a aplicação

Depois de realizar os testes anteriores (cadastro dos IDs 11 e 12, atualização do ID 11 e exclusão do ID 12), o processo da aplicação Spring Boot foi **encerrado completamente** (PID `21876`) e **iniciado novamente** em um novo processo Java (PID `24412`), conectado ao mesmo banco PostgreSQL.

Após a reinicialização, fizemos as consultas abaixo:

**11.1. Consulta ao chamado cadastrado e atualizado antes do reinício (`GET /chamados/11`):**
```http
GET http://localhost:8080/chamados/11
Accept: application/json
```
**Código HTTP:** `200 OK`  
**Resposta JSON:**
```json
{
  "id": 11,
  "titulo": "Monitor secundário não dá vídeo via HDMI (cabo substituído)",
  "solicitante": "Bruno Ferreira",
  "setor": "TI",
  "prioridade": "ALTA",
  "status": "EM_ANDAMENTO"
}
```

**11.2. Confirmação de que o chamado excluído não retornou (`GET /chamados/12`):**
```http
GET http://localhost:8080/chamados/12
Accept: application/json
```
**Código HTTP:** `404 Not Found`

**11.3. Resumo atualizado após o reinício (`GET /chamados/resumo`):**
```http
GET http://localhost:8080/chamados/resumo
Accept: application/json
```
**Código HTTP:** `200 OK`  
**Resposta JSON:**
```json
{
  "abertos": 4,
  "emAndamento": 4,
  "resolvidos": 3,
  "total": 11
}
```

**11.4. Chamados críticos após o reinício (`GET /chamados/criticos`):**
```http
GET http://localhost:8080/chamados/criticos
Accept: application/json
```
**Código HTTP:** `200 OK`  
**Resposta JSON:**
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
    "id": 11,
    "titulo": "Monitor secundário não dá vídeo via HDMI (cabo substituído)",
    "solicitante": "Bruno Ferreira",
    "setor": "TI",
    "prioridade": "ALTA",
    "status": "EM_ANDAMENTO"
  }
]
```

**11.5. Conferência direta na tabela do PostgreSQL via `psql`:**
```sql
SELECT id, titulo, solicitante, setor, prioridade, status FROM chamados ORDER BY id;
```
```text
 id |                           titulo                            |     solicitante     |   setor    | prioridade |    status    
----+-------------------------------------------------------------+---------------------+------------+------------+--------------
  1 | Impressora laser do setor não imprime                       | Ana Paula Souza     | Financeiro | ALTA       | ABERTO
  2 | Computador apresentando tela azul ao iniciar                | Carlos Eduardo Lima | Financeiro | ALTA       | EM_ANDAMENTO
  3 | Solicitação de acesso ao sistema de folha de pagamento      | Mariana Costa       | RH         | MEDIA      | ABERTO
  4 | Troca de toner da impressora multifuncional                 | Roberto Alves       | RH         | BAIXA      | RESOLVIDO
  5 | Queda intermitente na conexão Wi-Fi da sala de reuniões     | Fernanda Rocha      | Comercial  | ALTA       | ABERTO
  6 | Instalação do pacote Office no novo notebook                | Lucas Mendes        | Comercial  | BAIXA      | EM_ANDAMENTO
  7 | Redefinição de senha de conta de e-mail corporativo         | Patrícia Gomes      | Jurídico   | MEDIA      | RESOLVIDO
  8 | Servidor de arquivos indisponível na rede interna           | Ricardo Oliveira    | TI         | ALTA       | RESOLVIDO
  9 | Leitor de código de barras sem comunicação USB              | Marcos Vinícius     | Logística  | MEDIA      | EM_ANDAMENTO
 10 | Configuração de VPN para trabalho remoto                    | Juliana Martins     | Financeiro | BAIXA      | ABERTO
 11 | Monitor secundário não dá vídeo via HDMI (cabo substituído) | Bruno Ferreira      | TI         | ALTA       | EM_ANDAMENTO
(11 rows)
```
**Explicação:** Mesmo encerrando e reiniciando a aplicação, o chamado ID 11 continuou salvo com os dados atualizados, o chamado ID 12 permaneceu excluído e o `DataLoader` não duplicou os 10 chamados iniciais porque a tabela já possuía registros (`count() > 0`).

---

## 5. Análise Técnica

### 1. Quais alterações foram realizadas em relação ao Trabalho 01?
Comparando a versão do Trabalho 01 (tag `trabalho-01`) com a versão do Trabalho 02 (branch `main` / tag `trabalho-02`), as principais mudanças foram:
- **Dependências (`pom.xml`):** adicionamos `spring-boot-starter-data-jpa`, o driver JDBC do PostgreSQL (`org.postgresql:postgresql`) e o banco H2 em escopo `test` para os testes automatizados.
- **Banco de dados e configuração:** criamos o `docker-compose.yml` para subir o PostgreSQL 16 com volume persistente e configuramos a conexão e o Hibernate (`ddl-auto=update`) no `src/main/resources/application.properties`.
- **Entidade JPA (`model/Chamado.java`):** adicionamos as anotações `@Entity`, `@Table(name = "chamados")`, `@Id`, `@GeneratedValue(strategy = GenerationType.IDENTITY)`, `@Column(nullable = false)` e `@Enumerated(EnumType.STRING)`.
- **Repository (`repository/ChamadoRepository.java`):** criamos a interface estendendo `JpaRepository<Chamado, Long>`, substituindo o `ArrayList<Chamado>` e o `AtomicLong` que ficavam no controller.
- **DTOs (`dto/`):** criamos `ChamadoRequestDTO`, `ChamadoResponseDTO` e `ResumoChamadosDTO` (removendo a classe antiga `model/ResumoChamados.java`).
- **Camada de serviço (`service/ChamadoService.java`):** centralizamos a lógica de consulta, cadastro, atualização, exclusão e conversão entre entidade e DTOs.
- **Carga inicial (`config/DataLoader.java`):** movemos a carga dos 10 chamados fictícios para um `CommandLineRunner` que só insere os registros se o banco estiver vazio.
- **Controller (`controller/ChamadoController.java`):** passou a usar o `ChamadoService` e os DTOs, mantendo os 8 endpoints do Trabalho 01 e adicionando `PUT /chamados/{id}` e `DELETE /chamados/{id}`.
- **Testes (`GerenciamentoChamadosApplicationTests.java` e `requisicoes.http`):** atualizados com casos de teste para atualização, exclusão e retornos `204` e `404`.

### 2. Como o Spring Data JPA e o Repository substituíram o armazenamento em memória?
No Trabalho 01, o `ChamadoController` guardava todos os chamados em uma lista `List<Chamado> chamados = new ArrayList<>()` e gerava IDs com `AtomicLong`. Cada filtro ou busca percorria essa lista em memória usando Java Streams (`stream().filter(...)`).

No Trabalho 02, toda a manipulação em memória foi removida e substituída pelo `ChamadoRepository`, que estende `JpaRepository<Chamado, Long>`:
- O Spring Data JPA cria automaticamente em tempo de execução a implementação dos métodos básicos de persistência (`findById`, `save`, `deleteById`, `existsById`, `count`, `saveAll`).
- Os filtros e buscas passaram a ser executados diretamente no banco por meio de *Query Methods* derivados do nome do método:
  - `findAllByOrderByIdAsc()`: lista todos os registros ordenados pelo ID.
  - `findBySetorIgnoreCaseOrderByIdAsc(String setor)`: filtra por setor ignorando maiúsculas/minúsculas.
  - `findByPrioridadeOrderByIdAsc(Prioridade prioridade)`: filtra por prioridade.
  - `findByTituloContainingIgnoreCaseOrderByIdAsc(String texto)`: busca trechos no título sem diferenciar maiúsculas/minúsculas.
  - `findByPrioridadeAndStatusNotOrderByIdAsc(Prioridade, Status)`: retorna os chamados críticos.
  - `countByStatus(Status status)`: faz a contagem por status no próprio banco para montar o resumo.

### 3. Como funciona a persistência dos chamados no PostgreSQL?
A persistência acontece pela integração entre Spring Boot, Spring Data JPA, Hibernate e o driver JDBC do PostgreSQL:
1. Ao subir a aplicação, o Spring lê as propriedades `spring.datasource.*` no `application.properties` e abre um pool de conexões (HikariCP) com o banco `chamados_db`.
2. O Hibernate lê as anotações da classe `Chamado` e faz o mapeamento objeto-relacional (ORM) para a tabela `chamados`. Os enums `Prioridade` e `Status` são gravados como texto (`EnumType.STRING`), e o `id` usa `GenerationType.IDENTITY` para que o próprio PostgreSQL controle a geração sequencial da chave primária.
3. Com `spring.jpa.hibernate.ddl-auto=update`, a tabela é criada automaticamente se ainda não existir e os dados gravados não são apagados quando a aplicação reinicia.
4. Como o PostgreSQL grava os dados em disco (e, no Docker, no volume `postgres_data`), encerrar a JVM não apaga os registros: ao iniciar a aplicação novamente, todas as consultas leem o estado salvo no banco.

### 4. Qual é a diferença entre entidade JPA e DTO?
- **Entidade JPA (`Chamado`):** é a classe que representa uma tabela no banco de dados. Ela possui anotações de mapeamento (`@Entity`, `@Table`, `@Id`, `@GeneratedValue`, `@Column`, `@Enumerated`) e é gerenciada pelo Hibernate para fazer `INSERT`, `SELECT`, `UPDATE` e `DELETE`.
- **DTO (`ChamadoRequestDTO`, `ChamadoResponseDTO`, `ResumoChamadosDTO`):** significa *Data Transfer Object*. São classes simples usadas apenas para receber e enviar dados em JSON nos endpoints da API, sem anotações de banco de dados.

Essa separação evita expor diretamente a entidade do banco na API. Por exemplo, o `ChamadoRequestDTO` não possui o atributo `id`, evitando que o cliente envie ou tente alterar a chave primária durante um `POST` ou `PUT`. Além disso, se a tabela no banco precisar mudar no futuro, o formato JSON devolvido pela API continua controlado pelos DTOs.

### 5. Como funcionam as operações de atualização e exclusão?
- **Atualização (`PUT /chamados/{id}`):**
  1. O controller recebe o `id` na URL e o `ChamadoRequestDTO` no corpo da requisição, repassando para o `ChamadoService.atualizar(id, request)`.
  2. O serviço busca o registro no banco usando `chamadoRepository.findById(id)`.
  3. Se o ID não existir, retorna vazio e o controller devolve `404 Not Found`.
  4. Se existir, atualiza os campos (`titulo`, `solicitante`, `setor`, `prioridade` e `status`) no próprio objeto retornado pelo banco e chama `chamadoRepository.save(chamadoExistente)`. Como o objeto mantém o mesmo `id`, o Hibernate executa um `UPDATE` no PostgreSQL sem criar um novo registro, e a API retorna `200 OK` com o `ChamadoResponseDTO` atualizado.
- **Exclusão (`DELETE /chamados/{id}`):**
  1. O controller recebe o `id` na URL e chama `ChamadoService.excluir(id)`.
  2. O serviço verifica com `chamadoRepository.existsById(id)` se o chamado existe no banco.
  3. Se não existir, retorna `false` e o controller devolve `404 Not Found`.
  4. Se existir, chama `chamadoRepository.deleteById(id)`, executando o `DELETE` no PostgreSQL, e o controller retorna `204 No Content` (sem corpo na resposta).

### 6. Como configurar e executar a aplicação e o banco de dados?
O passo a passo completo está na [Seção 2 (Como Configurar e Executar)](#2-como-configurar-e-executar):
1. Subir o PostgreSQL com `docker compose up -d` (ou criar o banco `chamados_db` em um PostgreSQL local e ajustar as credenciais em `application.properties` ou via variáveis de ambiente `DB_URL`, `DB_USERNAME` e `DB_PASSWORD`).
2. Rodar a aplicação com `.\mvnw.cmd spring-boot:run` (Windows) ou `./mvnw spring-boot:run` (Linux/macOS).
3. Testar pela interface do Swagger (`http://localhost:8080/swagger-ui.html`), pelo arquivo `requisicoes.http` ou executar os testes automatizados com `.\mvnw.cmd test`.
