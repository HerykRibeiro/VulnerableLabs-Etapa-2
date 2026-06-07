# Relatório de Modificações e Implementação (Etapa 3 & Etapa 4)

Este relatório descreve as alterações feitas no projeto **VulnerableLabs-Etapa-2** para atender aos requisitos de segurança e maturidade do sistema descritos nas Fases 3 e 4.

---

## Fase 3: Blindar a Infraestrutura (Média)

### 7. Suprimir erros detalhados no GlobalExceptionHandler
- **O que foi feito**: Atualizamos a classe `GlobalExceptionHandler.java` para capturar exceções genéricas (`Exception.class`).
- **Motivo**: Anteriormente, a aplicação expunha o nome simples da classe de exceção e a mensagem de erro detalhada diretamente na resposta HTTP. Isso poderia expor stack traces ou detalhes da estrutura interna do banco de dados a atacantes.
- **Resultado**: Agora, a resposta HTTP retorna um erro 500 genérico com a mensagem `"Ocorreu um erro interno no servidor. Por favor, tente novamente mais tarde."`. O erro detalhado e o stack trace continuam sendo logados no console do servidor para fins de depuração.

### 8. Restringir CORS apenas a origens conhecidas
- **O que foi feito**: Modificamos a classe `CorsLabConfig.java` para carregar dinamicamente as origens permitidas a partir da propriedade `app.security.cors.allowed-origins`.
- **Motivo**: Antes a aplicação permitia qualquer origem via `.allowedOrigins("*")`, o que é inseguro para APIs em produção que lidam com credenciais de autenticação.
- **Resultado**: As origens permitidas agora são definidas de forma explícita através de arquivos de propriedade, garantindo que apenas hosts confiáveis possam interagir com a API.

### 9. Separar variáveis e remover H2/SQL Logs de Prod
- **O que foi feito**:
  - Criamos o arquivo `application-prod.properties` para o perfil de produção.
  - Removemos/desativamos os logs de SQL (`spring.jpa.show-sql=false`) e o console H2 (`spring.h2.console.enabled=false`) em ambiente de produção.
  - Substituímos valores estáticos e sensíveis por injeções de variáveis de ambiente com fallbacks seguros (ex: `${JWT_SECRET}`, `${DB_URL}`).
- **Resultado**: Variáveis críticas estão desacopladas do código-fonte e o vazamento de logs de banco de dados em produção foi completamente mitigado.

---

## Fase 4: Maturidade do Sistema (Avançado)

### 10. Exigir paginação em listas
- **O que foi feito**:
  - Atualizamos as assinaturas dos repositórios `UserRepository` e `CommentRepository` para aceitarem parâmetros de paginação (`Pageable`) e retornarem `Page`.
  - Modificamos os controladores `ProductController`, `UserController`, `CommentController` e `AdminController` para exigir paginação em todas as listagens usando a anotação `@PageableDefault(size = 10)`.
  - Paginações manuais utilizando parâmetros de offset e limites foram aplicadas à consulta JPQL personalizada no endpoint `/search-unsafe`.
- **Resultado**: A API agora retorna os dados envelopados em metadados de paginação padrão do Spring Data, mitigando ataques de negação de serviço (DoS) por sobrecarga de memória ao carregar registros massivos.

### 11. Implementar Rate Limiting
- **O que foi feito**: Criamos o filtro servlet `RateLimitingFilter.java` interceptando todas as rotas com prefixo `/api/`.
- **Motivo**: Para evitar sobrecarga no servidor ou ataques de brute-force.
- **Resultado**: Implementamos um algoritmo in-memory de *Token Bucket* associado ao IP do cliente. O filtro permite uma taxa de até 20 requisições por minuto por IP. Requisições excedentes retornam erro HTTP `429 Too Many Requests` com uma resposta estruturada em JSON.

### 12. Acoplar monitoramento de dependências (OWASP/Dependabot)
- **O que foi feito**:
  - Adicionamos o plugin do Maven `dependency-check-maven` no arquivo `pom.xml`.
  - Criamos a configuração do Dependabot em `.github/dependabot.yml` para varredura e atualização semanal de dependências do Maven e GitHub Actions.
- **Resultado**: O projeto agora conta com monitoramento ativo contra vulnerabilidades conhecidas (CVEs) em suas dependências de terceiros.

---

## Estrutura de Arquivos Modificados/Criados

```text
VulnerableLabs-Etapa-2/
├── .github/
│   └── dependabot.yml (NOVO)
├── src/main/java/br/unipar/frameworks/
│   ├── config/
│   │   └── CorsLabConfig.java (MODIFICADO)
│   ├── controller/
│   │   ├── AdminController.java (MODIFICADO)
│   │   ├── CommentController.java (MODIFICADO)
│   │   ├── ProductController.java (MODIFICADO)
│   │   └── UserController.java (MODIFICADO)
│   ├── exception/
│   │   └── GlobalExceptionHandler.java (MODIFICADO)
│   ├── repository/
│   │   ├── CommentRepository.java (MODIFICADO)
│   │   └── UserRepository.java (MODIFICADO)
│   └── security/
│       └── RateLimitingFilter.java (NOVO)
├── src/main/resources/
│   ├── application.properties (MODIFICADO)
│   └── application-prod.properties (NOVO)
└── pom.xml (MODIFICADO)
```
