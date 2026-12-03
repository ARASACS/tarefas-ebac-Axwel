# Módulo 41 – Microsserviços com Spring Cloud

Loja dividida em quatro aplicações Spring Boot:

| Serviço | Porta | O que faz |
|---|---|---|
| `config-server` | 8888 | Entrega a configuração dos outros serviços (pasta `src/main/resources/config`) |
| `cliente-service` | 8081 | Cadastro de clientes (MongoDB, banco `cliente`) |
| `produto-service` | 8082 | Cadastro de produtos (MongoDB, banco `produto`) |
| `venda-service` | 8083 | Vendas; consulta os outros dois serviços via **OpenFeign** |

```
                 ┌──────────────┐
                 │ config-server│ :8888
                 └──────┬───────┘
        configuração    │
   ┌────────────────────┼────────────────────┐
   ▼                    ▼                    ▼
cliente-service    produto-service      venda-service
    :8081               :8082               :8083
      ▲                   ▲                   │
      │  isCadastrado     │  buscarPorCodigo  │
      └───────────────────┴──── Feign ────────┘
```

## Como rodar

Pré-requisitos: Java 11+, Maven e um MongoDB em `localhost:27017` (usuário/senha `admin`/`admin`).
Para subir o Mongo com Docker:

```bash
docker run -d --name mongo-ebac -p 27017:27017 -e MONGO_INITDB_ROOT_USERNAME=admin -e MONGO_INITDB_ROOT_PASSWORD=admin mongo:6
```

Suba o `config-server` primeiro e depois os outros três, cada um no seu terminal:

```bash
cd config-server   && mvn spring-boot:run
cd cliente-service && mvn spring-boot:run
cd produto-service && mvn spring-boot:run
cd venda-service   && mvn spring-boot:run
```

A documentação de cada API fica em `http://localhost:<porta>/swagger-ui.html`.

Endereços diferentes podem ser passados por variável de ambiente:
`MONGO_URI`, `CONFIG_SERVER_URL`, `CLIENTE_SERVICE_URL` e `PRODUTO_SERVICE_URL`.

## Fluxo de uma venda

1. `POST /cliente` e `POST /produto` para cadastrar os dados.
2. `POST /venda` com `{"codigo": "V001", "clienteId": "<id do cliente>"}` para iniciar a venda.
   O serviço de vendas confere no `cliente-service` se o cliente existe.
3. `POST /venda/{id}/{codigoProduto}/{quantidade}/adicionarProduto` (e `removerProduto`).
   O produto é buscado no `produto-service`; produtos inativos são recusados.
4. `PUT /venda/{id}/finalizar` ou `PUT /venda/{id}/cancelar`.
   Uma venda finalizada ou cancelada não pode mais ser alterada.

## Testes

```bash
mvn test
```

Os testes não precisam do Mongo nem do config-server: usam Mockito e `@WebMvcTest`.
