# HomeFix

HomeFix é uma API REST em Spring Boot para uma plataforma de serviços residenciais. O sistema conecta clientes, empresas prestadoras e técnicos de campo, permitindo cadastro, consulta e gestão de serviços, chamados, planos e aprovações.

O projeto foi desenvolvido igualmente por Hiago Aires, Kauan Brito, Marina Morais, Lorena Luna e Ana Fernandes.

O projeto foi desenvolvido a partir do enunciado disponível em [HomeFix.pdf](HomeFix.pdf) e organiza as regras de negócio em camadas bem definidas.

## Stack e ferramentas usadas

- Java 17
- Spring Boot 3.0.5
- Spring Web
- Spring Data JPA
- Spring Validation
- Flyway
- H2 Database
- Lombok
- ModelMapper
- Jackson `jsr310`
- springdoc-openapi / Swagger UI
- Gradle

## Funcionalidades principais

- Cadastro e gerenciamento de clientes, empresas prestadoras e técnicos.
- Cadastro, atualização, remoção e consulta de serviços.
- Catálogo de serviços por plano do cliente, com filtros por tipo, empresa, urgência e faixa de preço.
- Criação e gestão de chamados, incluindo confirmação de pagamento e transições de status.
- Alteração de plano de cliente com histórico de mudanças.
- Aprovação ou rejeição de técnicos por empresas prestadoras.
- Notificações por console para eventos de disponibilidade e início de atendimento.

## User Stories do enunciado

O arquivo [HomeFix.pdf](HomeFix.pdf) descreve as user stories do sistema. Elas estão organizadas abaixo para facilitar consulta:

- US1: cadastro de empresas prestadoras.
- US2: cadastro de clientes e planos.
- US3: cadastro de técnicos de campo.
- US4: aprovação de técnicos pelas empresas.
- US5: alteração de plano de assinatura com histórico.
- US6: gestão de catálogo de serviços.
- US7: catálogo de serviços por plano.
- US8: criação e gestão de chamados.
- US9: meios de pagamento e descontos.
- US10: disponibilidade de serviços no catálogo.
- US11: interesse em serviços indisponíveis.
- US12: gerenciamento de status dos chamados.
- US13: notificação de início de atendimento.
- US14: confirmação da conclusão do serviço.
- US15: notificação de conclusão para a empresa.
- US16: cancelamento de chamados.
- US17: disponibilidade de técnicos.
- US18: atribuição automática de chamados a técnicos.
- US19: notificação por falta de técnicos.
- US20: histórico de chamados do cliente.

## Estrutura do projeto

```text
src/main/java/com/ufcg/psoft/commerce/
├── CommerceApplication.java
├── config/
├── controller/
├── dto/
├── exception/
├── model/
├── repository/
└── service/
```

### Camadas

- `controller`: expõe os endpoints REST da API.
- `service`: concentra as regras de negócio.
- `repository`: acessa os dados persistidos com Spring Data JPA.
- `model`: contém entidades JPA, enums e comportamentos de domínio.
- `dto`: define os contratos de entrada e saída da API.
- `exception`: centraliza exceções de negócio e tratamento de erros.
- `config`: reúne configurações como `ModelMapper` e desserialização de enums.

### Domínio principal

- `Cliente`
- `EmpresaPrestadora`
- `Tecnico`
- `Servico`
- `Chamado`
- `AprovacaoTecnico`
- `Pagamento`
- `HistoricoAlteracaoPlano`

## Organização técnica

- O projeto usa padrão em camadas com REST controllers, services e repositories.
- Há uso de `State Pattern` para o ciclo de vida de chamados e disponibilidade de serviços.
- Há uso de `Observer Pattern` para notificações ligadas a disponibilidade de serviços e início de atendimento.
- As respostas da API usam DTOs para evitar expor diretamente as entidades.
- O tratamento de exceções é centralizado em `ErrorHandlingControllerAdvice`.

## Configuração local

- Banco de dados em memória H2.
- `spring.jpa.hibernate.ddl-auto=create-drop` para facilitar execução local e testes.
- Console H2 disponível em `http://localhost:8080/h2-console`.
- Swagger UI disponível em `http://localhost:8080/swagger-ui/index.html`.

## Execução

```bash
./gradlew bootRun
```

Para testes:

```bash
./gradlew test
```

## Pré-requisitos

- Java 17 instalado e disponível no `PATH` ou configurado em `JAVA_HOME`.
- Gradle Wrapper (`gradlew`) disponível no repositório.
- Navegador para acessar Swagger UI e o console H2, quando necessário.

## Endpoints principais

- `POST /empresas`, `GET /empresas`, `GET /empresas/{id}`, `PUT /empresas/{id}`, `DELETE /empresas/{id}`
- `POST /clientes`, `GET /clientes`, `GET /clientes/{id}`, `PUT /clientes/{id}`, `PUT /clientes/{id}/plano`, `GET /clientes/{id}/historico-alteracoes`, `DELETE /clientes/{id}`
- `POST /tecnicos`, `GET /tecnicos`, `GET /tecnicos/{id}`, `PUT /tecnicos/{id}`, `DELETE /tecnicos/{id}`
- `POST /servicos`, `GET /servicos`, `GET /servicos/{id}`, `PUT /servicos/{id}`, `PATCH /servicos/{id}/disponibilidade`, `POST /servicos/{id}/interesse`, `DELETE /servicos/{id}`
- `POST /catalogo/servicos/{clienteId}`
- `POST /chamados`, `GET /chamados`, `POST /chamados/{chamadoId}/pagamento`, `POST /chamados/{chamadoId}/iniciar-analise/empresa/{empresaId}`, `POST /chamados/{chamadoId}/aguardar-tecnico/empresa/{empresaId}`, `POST /chamados/{chamadoId}/iniciar-atendimento/tecnico/{tecnicoId}`, `POST /chamados/{chamadoId}/concluir/tecnico/{tecnicoId}`, `POST /chamados/{chamadoId}/cancelar/cliente/{clienteId}`, `POST /chamados/{chamadoId}/cancelar/empresa/{empresaId}`
- `POST /aprovacoes-tecnicos`

