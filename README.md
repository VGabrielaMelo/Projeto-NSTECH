# 🚚 ShipFast - Desafio Técnico Backend

Seja bem-vindo(a) ao meu desafio técnico para a vaga de Desenvolvedor Backend na ShipFast. Este documento descreve minha abordagem, as implementações realizadas e as melhorias extras que adicionei para demonstrar meu compromisso com qualidade de código, boas práticas e engenharia de software.

---

## 📌 Sobre o Projeto

O desafio consistiu em implementar as camadas de negócio e controle para um sistema de despacho e logística de frotas utilizando **Spring Boot**. O projeto já possuía a configuração inicial, as entidades JPA (`Vehicle` e `DeliveryTrip`) e uma suíte completa de testes de integração. Minha missão era fazer todos os testes passarem.

### O Cenário de Negócio

O sistema gerencia viagens de entrega (`DeliveryTrip`) que dependem de veículos (`Vehicle`). Duas regras de negócio cruciais precisavam ser implementadas:

1. **Validação na Criação da Viagem:**
    - O destino (`destination`) não pode ser nulo ou vazio.
    - A distância (`distanceKm`) e o peso da carga (`cargoWeightKg`) devem ser maiores que zero.
    - O peso da carga não pode exceder a capacidade máxima do veículo (`maxCapacityKg`). Caso exceda, retornar HTTP Status `400 Bad Request`.

2. **Cálculo de Consumo na Finalização:**
    - Ao alterar o status para `COMPLETED`, o sistema calcula automaticamente o consumo de combustível com a fórmula:  
      `ConsumoEmLitros = DistanciaKM / EficienciaDoVeiculo`.
    - O valor é salvo em `fuelConsumptionLiters` e o status é atualizado no banco.

---

## 🏗️ Estrutura do Projeto & O que Implementar

O projeto segue uma arquitetura em camadas padrão do Spring Boot. Os seguintes componentes já estão prontos:

- **pom.xml**: Configurado com Spring Web, JPA, Validation, MySQL e H2 para testes.
- **Domínio e Persistência**: `Vehicle`, `DeliveryTrip` e seus respectivos Repositories.
- **DeliveryTripIntegrationTest**: Testes automatizados que validam o comportamento esperado da API.

### Minha Missão:
Completei o código nos arquivos que continham marcações `// TODO`:

1. **DeliveryTripService.java**: Implementei a lógica das regras de negócio nos métodos `createTrip` e `completeTrip`.
2. **DeliveryTripController.java**: Implementei os endpoints REST sob o path `/api/trips` para expor essas operações, garantindo os códigos HTTP corretos (`201 Created` e `200 OK`).

---

## ✅ O que Foi Implementado

### Requisitos Obrigatórios:

| Funcionalidade | Implementação |
|----------------|---------------|
| **Validação de destino** | `destination` não pode ser nulo ou vazio (`if` + `ResponseStatusException`) |
| **Validação de distância** | `distanceKm` deve ser > 0 (`if` + `ResponseStatusException`) |
| **Validação de peso** | `cargoWeightKg` deve ser > 0 (`if` + `ResponseStatusException`) |
| **Validação de capacidade** | Peso não pode exceder `maxCapacityKg` (`InsufficientCapacityException`) |
| **Cálculo de consumo** | `fuelConsumptionLiters = distanceKm / fuelEfficiency` no `completeTrip`, com **arredondamento para duas casas decimais** utilizando `BigDecimal` |
| **Atualização de status** | Muda de `PENDING` para `COMPLETED` |
| **Endpoints REST** | `POST /api/trips`, `POST /api/trips/{id}/complete`, `GET /api/trips` |
| **Testes de integração** | Todos os testes fornecidos passam com `BUILD SUCCESS` |

### Onde os códigos foram implementados:

- **DeliveryTripService.java:**
    - Implementei o método `createTrip` com validações de destino, distância, peso e capacidade do veículo, lançando `ResponseStatusException` ou `InsufficientCapacityException` conforme apropriado.
    - Implementei o método `completeTrip` calculando o consumo e atualizando o status para `COMPLETED`.
    - Extraí as validações para um método privado `validateTripRequest` para melhor organização.
    - Implementei um método privado `roundToTwoDecimals` utilizando `BigDecimal` para arredondar o consumo de combustível para duas casas decimais.

- **DeliveryTripController.java:**
    - Implementei o endpoint `POST /api/trips` retornando `201 Created`.
    - Implementei o endpoint `POST /api/trips/{id}/complete` retornando `200 OK`.
    - Mantive o endpoint `GET /api/trips` já existente.
    - Adicionei o endpoint `POST /api/trips/vehicle` para criação de veículos.

---

## 🌟 Melhorias Extras Implementadas

Além do exigido, adicionei melhorias para demonstrar visão de engenharia, boas práticas e preocupação com qualidade. **Todas as melhorias listadas abaixo foram adicionadas por mim**, pois o projeto base não as possuía.

| # | Melhoria | O que foi feito? | Por quê?                                                                                                                                |
|---|----------|------------------|-----------------------------------------------------------------------------------------------------------------------------------------|
| 1 | **Swagger/OpenAPI** | Adicionei a dependência `springdoc-openapi-starter-webmvc-ui` ao `pom.xml` e habilitei a documentação interativa. | Facilita testes manuais, integração com frontend. Podemos testar a API diretamente pelo navegador sem precisar de ferramentas externas. |
| 2 | **Logs com Lombok (`@Slf4j`)** | Adicionei a dependência do Lombok e anotei as classes `DeliveryTripController`, `DeliveryTripService` e `VehicleService` com `@Slf4j`. | Padroniza os logs e facilita a depuração com níveis INFO, WARN e DEBUG.                                                                 |
| 3 | **Endpoint para criação de veículos** | Adicionei `POST /api/trips/vehicle` no `DeliveryTripController`, com validação de placa duplicada (lança `409 Conflict` se a placa já existir). | Podemos criar veículos via API em vez de usar SQL diretamente.                                                                          |
| 4 | **Validação extraída para método privado** | Extraí as validações do `createTrip` para um método privado `validateTripRequest`. | Melhora a organização do código, separando responsabilidades e facilitando a leitura e manutenção.                                      |
| 5 | **Arredondamento do consumo para duas casas decimais** | Implementei um método privado `roundToTwoDecimals` utilizando `BigDecimal`. | Melhora a precisão numérica e formatação adequada dos dados retornados pela API e cadastrados no banco de dados.                        |
| 6 | **Testes para o endpoint de veículos** | Adicionei testes na classe `DeliveryTripIntegrationTest` para validar criação de veículos. | Garante que as regras de negócio do novo endpoint estejam cobertas por testes, mantendo a qualidade do sistema.                         |

---

## 🚀 Como Executar o Projeto

### Pré-requisitos
- Java 17 instalado
- Maven instalado (ou utilize o wrapper `./mvnw`)

### Executando os Testes (Critério de Aceite)
```bash
mvn clean test