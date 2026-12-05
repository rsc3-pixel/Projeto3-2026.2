# Rota Vital

Plataforma web para distribuição de hemocomponentes: gestão de estoque, alocação de bolsas
compatíveis e roteirização respeitando cadeia fria e janelas de tempo.

## Entrega do desafio de Infraestrutura

Unidade 2 · as seções que o enunciado pede:

| Seção | O que traz |
|---|---|
| [Equipe](#equipe) | os oito integrantes |
| [Como rodar](#como-rodar) | subir do zero com um comando |
| [Testes](#testes) | os três níveis, 498 testes |
| [Pipeline e deploy](#pipeline-e-deploy) | os cinco jobs, o portão e o rollback |
| [Decisões](#decisões) | 16 decisões, com alternativas e porquê |
| [Uso de IA](#uso-de-ia) | ferramenta, uso e verificação |
| [Evidências](#evidências) | execuções, container e apresentação |
| [Entrega 04 · POO](#entrega-04--poo-módulo-ii) | histórias novas, testes, tracker e apresentação final |
| [Arquitetura](#arquitetura) | **U2 Parte 3:** contextos, camadas, agregados, interfaces entre contextos, testes e uso de IA |

**Aplicação no ar:** <https://rsc3-rotavital.duckdns.org>

## Equipe

| Nome completo | E-mail da school |
|---|---|
| Cauã Rego Tavares Leite Duarte | crtld@cesar.school |
| Fernando Andrade Leandro Peixoto | falp2@cesar.school |
| Gabriel Brito Ferreira Dias | gbfd@cesar.school |
| Guilherme Alves de Souza | gas6@cesar.school |
| Lucas Ferreira Torres de Albuquerque | lfta@cesar.school |
| Maria Eduarda Vasconcelos | mevs@cesar.school |
| Renato Santos Chong | rsc3@cesar.school |
| Victor Barros Roma | vbr@cesar.school |


## Membros anteriores / novos

| Nome completo | E-mail da school | Entrada | Saída |
|---|---|---|---|
| _(nenhum até o momento)_ | | | |

## Descrição do projeto

A rede de sangue precisa garantir o componente certo (compatível e dentro da validade), no
lugar certo, no tempo certo e na temperatura certa. Falhas geram desabastecimento, descarte
por vencimento e risco ao paciente. Hoje falta uma plataforma que integre estoque,
compatibilidade e roteirização em um só lugar.

O Rota Vital é uma aplicação web que:

- gerencia o estoque de hemocomponentes;
- recebe requisições hospitalares;
- aloca bolsas compatíveis priorizando validade;
- calcula rotas de distribuição respeitando cadeia fria e janelas de tempo;
- apresenta painéis de indicadores de estoque/demanda e de monitoramento de temperatura.

### Competências trabalhadas

POO e Spring Boot; grafos e caminhos mínimos; matching de compatibilidade; filas de
prioridade e hash; estatística descritiva e probabilidade aplicadas; concorrência; CI/CD e
nuvem; arquitetura de redes e telemetria; trabalho em equipe.

### Limites e cuidados

- Apenas dados sintéticos, sem informações reais de doadores ou pacientes (LGPD).
- A telemetria de temperatura/GPS é simulada.
- A compatibilidade ABO/Rh é didática e não substitui protocolo clínico.

## Tecnologias usadas

| Camada | Tecnologia |
|---|---|
| Linguagem | Java 21 (LTS) |
| Framework web | Spring Boot 4.1.1 |
| Build | Maven, via wrapper (`mvnw`) |
| Persistência | Spring Data JPA / Hibernate |
| Banco de dados | H2 em memória (desenvolvimento) · PostgreSQL 17 em container (`compose.yaml`) |
| Front-end (SPA) | Angular 22.2 · Node.js 24 · TypeScript 6 |
| Front-end (legado) | HTML/CSS/JS estático (`src/main/resources/static/painel.html`) |
| Testes | JUnit 5 · Cucumber (BDD) · JaCoCo · Vitest (front) |
| Integração contínua | GitHub Actions |
| Análise de dados | Python 3 (biblioteca padrão) |
| Prototipação | Figma |
| Diagramas | draw.io |
| Controle de versão | Git / GitHub |

## Arquitetura

Trabalho U2 de Infraestrutura de Software · Parte 2 (planejamento) e Parte 3 (código). O plano completo, com subdomínios, mapa de contextos, ADRs, cenários e orçamento, está em [docs/arquitetura/](docs/arquitetura/).

### Bounded contexts e camadas

O código está organizado **primeiro por bounded context e depois por camada**, seguindo a árvore da Parte 2. Cada contexto tem as três camadas lógicas:

| Camada | Pacote | O que fica nela |
|---|---|---|
| Apresentação | `<contexto>/apresentacao` | controllers REST e telas Thymeleaf |
| Negócio | `<contexto>/negocio/aplicacao` | casos de uso (serviços transacionais), DTOs e as interfaces públicas do contexto |
| | `<contexto>/negocio/dominio` | entidades ricas, objetos de valor e invariantes |
| Dados | `<contexto>/dados` | repositórios Spring Data |

A dependência só desce: apresentação usa negócio, negócio usa dados. O modelo de domínio não importa controller, repositório nem classes do framework web.

| Contexto | Responsabilidade | Agregado / raiz |
|---|---|---|
| [cadastro](src/main/java/com/rotavital/cadastro) | hemocentros e hospitais, com CNPJ, CNES e endereço | `Hemocentro`, `Hospital` (base `Local`) |
| [estoque](src/main/java/com/rotavital/estoque) | cada bolsa, o seu ciclo de vida e a seleção FEFO | [`Bolsa`](src/main/java/com/rotavital/estoque/negocio/dominio/Bolsa.java), com o objeto de valor [`Validade`](src/main/java/com/rotavital/estoque/negocio/dominio/Validade.java) |
| [requisicao](src/main/java/com/rotavital/requisicao) | **core:** o pedido do hospital e a alocação de bolsas compatíveis | [`Requisicao`](src/main/java/com/rotavital/requisicao/negocio/dominio/Requisicao.java) ⊃ `ItemRequisicao` ⊃ `Alocacao`, com o objeto de valor [`Quantidade`](src/main/java/com/rotavital/requisicao/negocio/dominio/Quantidade.java) |
| [expedicao](src/main/java/com/rotavital/expedicao) | **core:** a rota, o embarque, a viagem e a cadeia fria | [`Rota`](src/main/java/com/rotavital/expedicao/negocio/dominio/Rota.java), `LeituraTemperatura` |
| [roteirizacao](src/main/java/com/rotavital/roteirizacao) | caminho e tempo na malha de unidades | (sem estado persistido) |
| [indicadores](src/main/java/com/rotavital/indicadores) | visão gerencial, só leitura | (lê pelos outros contextos) |
| [compartilhado](src/main/java/com/rotavital/compartilhado) | núcleo comum: grupo sanguíneo, hemocomponente, matriz de compatibilidade, exceções e o tratamento de erros HTTP | |

Fora dos contextos ficam bibliotecas e infraestrutura técnica: `estruturas` (estruturas de dados de AED), `paralelo` (benchmark de SO), `observabilidade` (métricas) e `infraestrutura` (carga inicial e OpenAPI).

### Como os contextos conversam

Nenhum contexto lê a tabela de outro. Quando um precisa de algo, usa a **interface pública** do dono do dado:

| Interface pública | Publicada por | Implementada por | Para quê |
|---|---|---|---|
| `VinculoComUnidade` | Cadastro | Estoque, Requisição, Expedição | saber se uma unidade tem bolsas, pedidos ou rotas antes de removê-la |
| `UsoDeBolsa` | Estoque | Requisição | saber se uma bolsa está alocada antes de removê-la |
| `ConsultaEstoque` | Estoque | Estoque | Indicadores lê as bolsas |
| `ConsultaRequisicoes` | Requisição | Requisição | Indicadores lê as requisições |
| `BolsaServico`, `HemocentroServico`, `HospitalServico` | Estoque, Cadastro | | Requisição e Expedição buscam a bolsa; Roteirização lê as unidades |

Há também um **evento de domínio entre contextos**: quando o Estoque descarta uma bolsa, publica `BolsaDescartada` (só o código de rastreio); a Requisição escuta e retira a bolsa do pedido, que volta a ter falta. O ouvinte é síncrono, então descarte e retirada acontecem na mesma transação. Especificação: [specs/requisicao/bolsa-descartada/spec.md](specs/requisicao/bolsa-descartada/spec.md).

As duas primeiras interfaces invertem a dependência: o contexto que pergunta publica a interface e quem tem o dado responde. Assim não há ciclo (o estoque depende do cadastro para achar o hemocentro da bolsa; se o cadastro chamasse o serviço de estoque, cada um dependeria do outro).

### Diferenças em relação ao plano da Parte 2

| Diferença | Por quê |
|---|---|
| Os DTOs ficam em `negocio/aplicacao`, e não na apresentação | os serviços recebem e devolvem esses DTOs; na apresentação, o negócio importaria a camada de cima |
| Roteirização e Indicadores não têm a camada `dados` | não guardam nada: um calcula em memória, o outro lê pelas interfaces públicas |
| As entidades ainda carregam anotações JPA e se referenciam entre contextos (`Bolsa` → `Hemocentro`, `Rota` → `Bolsa`) | decisão registrada no [ADR 0002](docs/arquitetura/adr/0002-jpa-no-dominio.md). A regra "nenhum contexto acessa a tabela de outro" vale para os repositórios, e ela está cumprida |
| `CargaInicial` e `MetricasEstoque` usam repositórios de vários contextos | são infraestrutura (dados de demonstração e métricas), não bounded contexts |

### Testes

```bash
./mvnw test                                                            # tudo: unitários, Cucumber, integração e a trava de cobertura
./mvnw test -Dtest='**/negocio/dominio/*Test' -Djacoco.skip=true       # só o domínio: 135 testes, sem banco e sem Spring
./mvnw test -Dtest=CucumberTest -Djacoco.skip=true                     # só o BDD: os cenários Gherkin
```

| Nível | Onde | O que prova |
|---|---|---|
| Unitário do domínio | `src/test/java/com/rotavital/*/negocio/dominio` | agregados e objetos de valor protegendo as invariantes, sem Spring |
| BDD (Cucumber) | [alocacao-compativel.feature](src/test/resources/features/requisicao/alocacao-compativel.feature) e `requisicao/bdd` | a história âncora da Parte 2 (alocar bolsa compatível) executando pelo agregado |
| Integração e aceitação | `api/`, `aceitacao/`, `concorrencia/` | a API real, o fluxo ponta a ponta e a concorrência |

**SDD:** a funcionalidade da bolsa descartada foi feita guiada por especificação: o commit `spec(requisicao): ...` entra antes do código, e cada tarefa da spec virou um commit (teste vermelho, verde, evento, passos do Cucumber).

O CI roda tudo a cada push; um teste vermelho, inclusive um cenário do Cucumber, reprova o job de testes e impede o deploy. O JaCoCo trava a cobertura total (85% de linhas, 75% de ramos) e a de cada pacote de domínio. Ciclo TDD no histórico, com a esteira barrando o vermelho: commits `test(estoque): Validade ... vermelho`, `feat(estoque): ... verde` e `refactor(estoque): ...` do PR #118.

### Uso de IA nas Partes 2 e 3

Conforme a PO-CESAR-021 (categoria Condicionado).

| Ferramenta | Finalidade | Como foi validado |
|---|---|---|
| Claude Code (Anthropic) | diagnóstico do código (regras duplicadas, entidades anêmicas, acessos entre contextos), proposta e execução da reorganização por contexto, objetos de valor, cenários Cucumber e redação desta seção e de `docs/arquitetura/` | suíte completa a cada passo (596 testes, 0 falhas); prova de que o Cucumber, a trava de cobertura e o teste do evento reprovam quando devem; CI verde até o deploy e teste de fumaça; revisão do squad antes da entrega |

Foram usados apenas os dados sintéticos do Rota Vital. Nenhum preço do orçamento veio de IA: todos foram consultados nas páginas oficiais do provedor.

## Desafio de Infraestrutura de Software — Container, TDD e Deploy

Unidade 2 · entrega em grupo · os **integrantes** estão na seção [Equipe](#equipe).

### Como rodar

**Com Docker, do zero, em qualquer máquina:**

```bash
git clone https://github.com/rsc3-pixel/Projeto3-2026.2.git
cd Projeto3-2026.2
cp .env.example .env          # troque todas as senhas (banco, Grafana admin e Viewer)
docker compose up -d --build
```

Sobe a API e o PostgreSQL com a pilha de observabilidade completa: Prometheus,
Grafana, Loki (logs), Tempo (traces), Node Exporter e cAdvisor, mais uma carga
contínua para os gráficos terem dados. Nada precisa estar instalado antes além
do Docker (com ~3 GB de memória livre): nem Java, nem Maven, nem banco.

| Serviço | Endereço |
|---|---|
| API | `http://localhost:8080` |
| Grafana (dashboards de aplicação e infraestrutura, logs e traces) | `http://localhost:3000` |
| Prometheus (alvos e alertas) | `http://localhost:9090` (só local) |
| Métricas do Actuator | `http://localhost:8081/actuator/prometheus` (só local) |

**Métricas de negócio** (Micrometer, tag `application=rota-vital`):

| Métrica | Tipo | O que mede |
|---|---|---|
| `rotavital_estoque_bolsas` | gauge | Bolsas por tipo de hemocomponente e status |
| `rotavital_estoque_vencendo` | gauge | Bolsas disponíveis que vencem em até 3 dias |
| `rotavital_estoque_vencidas_disponiveis` | gauge | Bolsas vencidas ainda como DISPONÍVEL |
| `rotavital_telemetria_leituras_total` | counter | Leituras de temperatura (simulada), dentro da faixa × excursão |
| `rotavital_telemetria_excursoes_total` | counter | Excursões de temperatura por componente |
| `rotavital_alocacoes_total` | counter | Alocações por modo e resultado |
| `rotavital_alocacoes_repeticoes_total` | counter | Repetições por conflito de concorrência |
| `rotavital_alocacoes_duracao_seconds` | timer | Tempo de uma alocação (média e p95) |

Acesso remoto ao Grafana (só ele, por Cloudflare Tunnel, com usuário Viewer):
`docker compose --profile remoto up -d`. Arquitetura, correlação log → trace,
segurança e o roteiro de evidências estão em
[docs/observabilidade.md](docs/observabilidade.md).

```bash
docker compose ps             # tudo running/healthy (tempo-init e grafana-usuarios saem com 0)
docker compose logs -f api    # acompanhar a subida
docker compose down           # parar, mantendo os dados no volume
docker compose down -v        # parar e apagar os dados
```

**Sem Docker**, com JDK 21:

```bash
./mvnw spring-boot:run
```

Usa H2 em memória, sem banco externo.

### Testes

```bash
./mvnw test                                  # a suíte completa
./mvnw test -Dtest=CenariosAceitacaoTest     # só os de aceitação
```

São **498 testes** em três níveis:

| Nível | O que exercita | Onde |
|---|---|---|
| Unitário | uma regra isolada, sem Spring | `MatrizCompatibilidadeTest`, `SelecaoFefoTest` |
| Integração | um endpoint, com banco | `FluxoRequisicaoTest`, `TemperaturaRemessaTest` |
| Aceitação | um cenário da história, de ponta a ponta | `CenariosAceitacaoTest`, `FluxoRequisicaoBolsaRotaTest` |

Os testes de aceitação traduzem os cenários escritos em Gherkin no
[documento de histórias](docs/historias-de-usuario.md), com a estrutura
`Dado / Quando / Então` visível no nome e nos comentários.

O [story map](docs/story-map.md) mostra o backbone do produto, as oito
histórias da Release 1 quebradas em tarefas, e qual regra ganhou teste
primeiro.

### Pipeline e deploy

[`.github/workflows/ci.yml`](.github/workflows/ci.yml)

```
build → testes → imagem → deploy
```

| Job | O que faz | Quando |
|---|---|---|
| **Build** | compila | todo push e PR |
| **Testes** | roda os 498 testes | depois do build |
| **Imagem** | constrói a imagem Docker e publica no GHCR | depois dos testes |
| **Empacotamento** | gera o jar como artefato | depois dos testes |
| **Deploy** | publica na VM por SSH | só na `main`, nunca em PR |

Os jobs são encadeados por `needs`: **um teste vermelho barra tudo o que vem
depois**, inclusive o deploy. É o portão que o enunciado pede.

**Aplicação no ar:** <https://rsc3-rotavital.duckdns.org>

#### Como fazer rollback

O jar anterior fica guardado na VM a cada deploy:

```bash
gcloud compute ssh flux --zone=us-west1-a
sudo systemctl stop rota-vital
sudo cp /opt/rota-vital/rota-vital.jar.anterior /opt/rota-vital/rota-vital.jar
sudo systemctl start rota-vital
curl -s https://rsc3-rotavital.duckdns.org/actuator/health
```

Pela imagem, quando o deploy por container estiver ativo:

```bash
docker compose pull ghcr.io/rsc3-pixel/rota-vital:<sha-anterior>
docker compose up -d
```

Cada imagem é marcada com o SHA do commit, então voltar é apontar para a tag
anterior.

### Decisões

Uma linha por decisão: o que escolhemos, o que havia como alternativa, e o
porquê.

| Decisão | Alternativas | Por quê |
|---|---|---|
| **Imagem base**: `eclipse-temurin:21-jre-alpine` | `21-jdk`, `21-jre` (Debian) | JRE porque executar não exige compilador; Alpine baixa de ~450 MB para 410 MB e traz menos pacotes a acompanhar em boletim de segurança |
| **Multi-stage** | estágio único | o 2º estágio leva só o jar; sem isso a imagem carregaria Maven, JDK e código-fonte, e tudo isso vira superfície de ataque |
| **Testes dentro do build** | só no CI | a imagem não é gerada se um teste falhar, mesmo compilando na máquina de quem clonou |
| **Banco**: PostgreSQL no Docker, H2 fora | só H2, só PostgreSQL | o desafio pede volume para os dados, e H2 em memória não sobrevive a reinício. H2 continua no perfil padrão porque sobe junto com a aplicação e não exige nada instalado |
| **Volume nomeado** | bind mount | os dados ficam sob gestão do Docker e sobrevivem ao `compose down`; bind mount depende de caminho e permissão, e costuma quebrar entre Windows, macOS e Linux |
| **`depends_on: service_healthy`** | `service_started` | sem isso a API tentaria conectar durante a inicialização do Postgres, falharia e entraria em laço de reinício |
| **Rede própria do Compose** | rede default | os serviços se encontram pelo nome (`banco`, `api`) e ficam isolados de outros containers na máquina |
| **Porta do banco não publicada** | expor 5432 | só a API precisa alcançá-lo, e faz isso pela rede interna |
| **Primeiro teste: compatibilidade ABO/Rh** | FEFO, cadastro | um erro ali põe um paciente em risco. E o defeito era real: a alocação comparava grupos por igualdade e recusava doação válida de O− |
| **Segundo: filtro antes da ordenação no FEFO** | ordenar e filtrar depois | o FEFO põe no topo quem vence primeiro, e bolsa vencida vence antes de todas; filtrando depois, ela ocuparia o topo em toda seleção |
| **Aceitação em JUnit** | Cucumber com `.feature` | o enunciado diz que *pode* ser Gherkin, não que precisa ser; os cenários já estavam escritos, e Cucumber traria duas dependências e uma camada de cola sem acrescentar garantia |
| **CI/CD**: GitHub Actions | GitLab CI, Jenkins | o código já está no GitHub; sem ferramenta a mais para manter |
| **Fluxo de branch**: GitHub Flow | Git Flow, GitLab Flow | grupo pequeno, uma versão no ar, deploy a cada merge. Git Flow traria branches de release e hotfix que esta cadência não usa |
| **Deploy**: VM no Google Cloud por SSH | Render, Railway, Fly.io | a VM já tem domínio próprio e HTTPS com Let's Encrypt, e é a evidência das entregas de SO e RSD. Os planos gratuitos hibernam, o que pioraria o cold start que já enfrentamos |
| **Segredos**: GitHub Secrets | `.env` versionado, hardcode | `VM_HOST`, `VM_USUARIO` e `VM_CHAVE_SSH` ficam no cofre do GitHub; o `.env` está no `.gitignore` e o `.env.example` documenta as variáveis sem conter valor nenhum |
| **Jar por SSH, não imagem** | deploy por container | decisão de hoje, por limite de memória: a VM tem 955 MB e 296 livres, e os containers somariam ~510 MB. O pipeline já publica a imagem; o deploy por container entra quando a infraestrutura comportar |

### Uso de IA

Declarado, conforme o enunciado pede.

**Ferramenta:** Claude (Anthropic), via Claude Code no terminal.

Usamos a ferramenta para acelerar rascunho e redação, sempre a partir de
decisões que já tínhamos tomado. As escolhas de arquitetura, a priorização do
backlog e a definição do que entra em cada release são nossas, e cada saída
passou por execução real antes de entrar no repositório.

**O que pedimos a ela, e como verificamos:**

| Etapa | O que pedimos | Como verificamos |
|---|---|---|
| Dockerfile e compose | um rascunho da estrutura multi-stage que tínhamos definido | subimos do zero, conferimos os healthchecks e provamos a persistência reiniciando os containers |
| Testes | sugestões de casos de borda para os cenários que escrevemos | rodamos a suíte: **um falhou**, e a investigação revelou uma regra do sistema que não estava documentada |
| Story map | organização do backbone a partir das histórias que já existiam | revisamos a classificação de cada tarefa contra o código em produção |
| Documentação | redação das justificativas das decisões | conferimos cada número contra medição real na máquina |

**Como conduzimos o trabalho:**

- "Confere se temos algo sobre isso no nosso repositório": levantamos o que já existia antes de aceitar qualquer código novo
- "Cuidado para não alucinar por falta de contexto": exigimos verificação antes de afirmação
- "Vamos para a E2 e depois tentamos resolver esse problema": a ordem de ataque foi decisão nossa

**O que a verificação pegou:**

Os três casos abaixo são a razão de cada saída passar por execução antes de
entrar no repositório.

- A justificativa escrita afirmava que a colisão no índice de estoque era "rara por construção". Medimos, e não se sustentou: `Objects.hash` sobre enum usa hash de identidade, que varia entre execuções. A chave passou a usar `ordinal()`
- Um teste sugerido supunha que bolsa vencida seria recusada na alocação. Ao rodar, ele falhou, e a investigação mostrou que a recusa acontece antes, **na entrada do estoque**
- Um `COPY infra/` faltando no Dockerfile derrubou o build, porque um teste lê a configuração do Nginx para conferir a porta

Cada um foi pego por um mecanismo diferente: o primeiro por medição
deliberada, depois que a afirmação já estava escrita na documentação
(PI3-132); o segundo pela suíte de testes, ainda no desenvolvimento; o
terceiro pelo build, que não gera imagem com teste falhando. Validamos,
corrigimos e assinamos o resultado.

### Evidências

| | |
|---|---|
| Container funcionando | [docs/evidencias/e1-container.md](docs/evidencias/e1-container.md) |
| Esteira barrando e entregando | [docs/evidencias/e3-pipeline.md](docs/evidencias/e3-pipeline.md) |
| Apresentação do desafio | [docs/apresentacao-desafio-infraestrutura.pdf](docs/apresentacao-desafio-infraestrutura.pdf) |
| Execuções do pipeline | [aba Actions](https://github.com/rsc3-pixel/Projeto3-2026.2/actions) |
| Aplicação no ar | <https://rsc3-rotavital.duckdns.org/actuator/health> |
| Issue tracker | [9 resolvidas, 3 abertas](https://github.com/rsc3-pixel/Projeto3-2026.2/issues) |

## Como rodar sem Docker

Para quem prefere rodar direto com o JDK. Com Docker, veja
[Como rodar](#como-rodar) na seção do desafio.

### Pré-requisitos

- **JDK 21** (LTS). Confira com `java -version`.
- Não é preciso instalar o Maven: o projeto usa o Maven Wrapper (`mvnw`), que
  baixa a versão correta na primeira execução.

### Executando

```bash
# clonar o repositório
git clone https://github.com/rsc3-pixel/Projeto3-2026.2.git
cd Projeto3-2026.2

# Linux / macOS
./mvnw spring-boot:run

# Windows (PowerShell ou cmd)
.\mvnw.cmd spring-boot:run
```

A primeira execução baixa as dependências e demora alguns minutos. As
seguintes sobem em poucos segundos.

A aplicação fica disponível em `http://localhost:8080`.

### Aplicação em produção

A API está no ar, publicada automaticamente a cada push na `main`:

| URL | O que é |
|---|---|
| [`/actuator/health`](https://rsc3-rotavital.duckdns.org/actuator/health) | estado da aplicação |
| [`/painel.html`](https://rsc3-rotavital.duckdns.org/painel.html) | painel de indicadores de estoque e demanda |
| [`/painel/HC01/risco`](https://rsc3-rotavital.duckdns.org/painel/HC01/risco) | estoque crítico do HEMOPE: o que vence em 7, 15 ou 30 dias (HU-04) |
| [`/api/v1/bolsas/em-risco?dias=7`](https://rsc3-rotavital.duckdns.org/api/v1/bolsas/em-risco?dias=7) | o mesmo painel, em JSON |
| [`/api/v1/rotas/calcular?origemId=HC01&destinoId=HC06`](https://rsc3-rotavital.duckdns.org/api/v1/rotas/calcular?origemId=HC01&destinoId=HC06) | caminho mais rápido do HEMOPE ao HC UFPE (HU-05) |
| [`/docs`](https://rsc3-rotavital.duckdns.org/docs) | API Reference interativa (Scalar) |
| [`/api/v1/hemocentros`](https://rsc3-rotavital.duckdns.org/api/v1/hemocentros) | os hemocentros da carga inicial |
| [`/api/v1/bolsas`](https://rsc3-rotavital.duckdns.org/api/v1/bolsas) | o estoque |

Base: `https://rsc3-rotavital.duckdns.org`

O pipeline está em [.github/workflows/ci.yml](.github/workflows/ci.yml) e o
processo em [docs/deploy.md](docs/deploy.md).

### Endpoints disponíveis (execução local)

| URL | O que é |
|---|---|
| `http://localhost:8080/actuator/health` | Estado da aplicação (`{"status":"UP"}`) |
| `http://localhost:8080/painel.html` | Painel de indicadores (EST) |
| `http://localhost:8080/docs` | API Reference interativa (Scalar) |
| `http://localhost:8080/h2-console` | Console do banco H2 |

Os endpoints de negócio seguem o [contrato_api.md](docs/contrato_api.md):

| Recurso | Operações |
|---|---|
| `/api/v1/hemocentros` | GET, POST, PUT, DELETE; sub-recursos `/bolsas` e `/rotas` |
| `/api/v1/hospitais` | GET, POST, PUT, DELETE; sub-recurso `/requisicoes` |
| `/api/v1/bolsas` | GET, POST, PATCH (status), DELETE; `/em-risco?dias=` (HU-04); `/lote` |
| `/api/v1/requisicoes` | GET, POST, PATCH (cancelamento); sub-recursos `/itens` e `/itens/{id}/alocacoes` |
| `/api/v1/rotas` | GET, POST (chegada calculada se omitida), PATCH (status); `/calcular?origemId=&destinoId=` (HU-05); sub-recursos `/bolsas` (embarque) e `/temperaturas` |

Ao subir, a aplicação carrega dados sintéticos (4 hemocentros, 6 hospitais,
100 bolsas e requisições) para que a API já responda com conteúdo. A carga
está em `CargaInicial.java` e não roda no perfil de teste.

**Códigos de resposta:** 200/201/204 no caminho feliz, 400 para corpo
inválido (com os campos apontados), 404 para recurso inexistente e 409 quando
a operação fere uma regra de negócio (bolsa incompatível, transição de status
proibida, remoção de unidade com vínculos).

### Acessando o console do H2

Em `http://localhost:8080/h2-console`, preencha:

| Campo | Valor |
|---|---|
| JDBC URL | `jdbc:h2:mem:rotavital` |
| User Name | `sa` |
| Password | *(deixe em branco)* |

O banco é **em memória**: os dados existem enquanto a aplicação estiver
rodando e são perdidos ao parar. A migração para PostgreSQL está prevista para
a Entrega 02 e exige apenas trocar a URL e o driver em
`src/main/resources/application.properties`.

### Outros comandos

```bash
./mvnw clean compile   # compila
./mvnw test            # roda os testes
./mvnw clean package   # gera o jar em target/
```

### Rodando em modo produção

Para reproduzir localmente o que roda na VM:

```bash
./mvnw clean package -DskipTests
java -jar target/rota-vital-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod
```

O perfil `prod` desliga o console do H2, restringe o Actuator ao `/health`,
tira o SQL do log e faz a aplicação escutar em `127.0.0.1:8081` — na VM ela
fica atrás do Nginx, servida em `/rota-vital/`. Ver
[application-prod.properties](src/main/resources/application-prod.properties)
e [docs/deploy.md](docs/deploy.md).

> Rodando localmente com o perfil `prod`, a aplicação responde em
> `http://localhost:8081`, não na 8080.

## Entrega 04 · POO (Módulo II)

**Status:** código, testes e README entregues em 12/11/2026. Screencasts a
publicar (roteiro pronto). Validação com o monitor a registrar.

**Artefatos**

| Artefato | Link |
|---|---|
| **Aplicação no ar** | [rsc3-rotavital.duckdns.org](https://rsc3-rotavital.duckdns.org/actuator/health) · [estoque crítico](https://rsc3-rotavital.duckdns.org/painel/HC01/risco) · [cálculo de rota](https://rsc3-rotavital.duckdns.org/api/v1/rotas/calcular?origemId=HC01&destinoId=HC06) |
| **API Reference (Scalar)** | [/docs](https://rsc3-rotavital.duckdns.org/docs) |
| Histórias de usuário | [docs/historias-de-usuario.md](docs/historias-de-usuario.md) |
| Contrato da API, com os endpoints novos | [docs/contrato_api.md](docs/contrato_api.md) |
| Testes: 498 em três níveis, 47 novos nesta entrega | [seção Testes](#testes) · `./mvnw test` |
| Issue / Bug tracker | [github.com/…/issues](https://github.com/rsc3-pixel/Projeto3-2026.2/issues?q=is%3Aissue) · print abaixo |
| Screencast do sistema | _a gravar_ · roteiro em [docs/roteiro-screencasts-e04.md](docs/roteiro-screencasts-e04.md) |
| Screencast do código | _a gravar_ · roteiro em [docs/roteiro-screencasts-e04.md](docs/roteiro-screencasts-e04.md) |
| Apresentação final de POO | [slides](apresentacao/apresentacao-final-poo.html) · [roteiro de 8 min](docs/apresentacao-final-poo.md) |
| Premissas da malha de rotas | [docs/premissas-malha-rede.md](docs/premissas-malha-rede.md) |

### Histórias implementadas

Três histórias, cada uma lendo e escrevendo no banco pela API, com cenários
BDD em `CenariosAceitacaoTest` e testes de integração próprios.

**HU-04 — Ver bolsas em risco de vencimento**

| | |
|---|---|
| **Como** | técnico do hemocentro |
| **Quero** | ver quais bolsas vencem nos próximos dias, ordenadas pelas mais críticas |
| **Para que** | eu possa priorizar o despacho antes que virem descarte |

**Critérios de aceite:**
- O prazo do filtro é configurável (7, 15, 30 dias)
- Resultado ordenado da mais crítica para a menos
- Estado vazio tem mensagem própria, não tabela em branco
- Bolsas já vencidas aparecem separadas das que ainda podem ser usadas

"Em estoque" são as bolsas `DISPONIVEL` e `RESERVADA`: as que ainda podem
virar descarte se não saírem a tempo. Bolsa em trânsito já saiu, entregue já
foi usada e descartada já é perda contabilizada. A ordem é por validade e, em
empate, por código de rastreio, o mesmo desempate da seleção FEFO, para que o
painel e a fila de saída nunca discordem.

**Implementação:** `BolsaServico.emRisco` · `GET /api/v1/bolsas/em-risco?dias=7&hemocentroId=` · tela `/painel/{id}/risco` (Thymeleaf, aba EM RISCO) · testes `BolsasEmRiscoTest` (14 casos) e `EstoqueWebControllerTest`

---

**HU-05 — Calcular rota de entrega**

| | |
|---|---|
| **Como** | técnico do hemocentro |
| **Quero** | que o sistema calcule o caminho mais rápido até o hospital de destino |
| **Para que** | a remessa chegue dentro da janela de tempo e da cadeia fria |

**Critérios de aceite:**
- O peso considerado é tempo estimado, não distância
- Caminho calculado confere com verificação manual em rede pequena
- Ausência de rota devolve resposta tratada, não erro
- Bolsas embarcadas mudam de status ao despachar

A malha deixou de ser a lista fixa das 12 unidades e passou a ser montada a
partir dos hemocentros e hospitais **do banco**, com as coordenadas de cada
endereço e as mesmas premissas (25 km/h, sinuosidade 1,4, 4 vizinhos). Ganhou
uma premissa nova, o alcance máximo de 50 km: sem ela, qualquer unidade seria
"alcançável", por mais distante, e o cenário de destino inalcançável não
poderia acontecer. O `POST /api/v1/rotas` passou a aceitar omitir a previsão
de chegada: ela é a saída mais o tempo do caminho, e o caminho fica gravado na
rota.

**Implementação:** `RoteirizacaoServico` (malha do banco + `Dijkstra`) · `GET /api/v1/rotas/calcular?origemId=&destinoId=` · `POST /api/v1/rotas` sem `previsaoChegada` · `Rota.tempoEstimadoMinutos` e `Rota.caminho` · `PremissasMalha.ALCANCE_MAXIMO_KM` · testes `CalculoRotaTest` (10 casos) e `CarregadorMalhaTest`

---

**HU-02 — Solicitar hemocomponentes** (complemento: prazo pela prioridade)

| | |
|---|---|
| **Como** | responsável de agência transfusional |
| **Quero** | abrir uma requisição informando o que preciso e com que urgência |
| **Para que** | o hemocentro saiba o que separar e em quanto tempo |

**Critérios de aceite:**
- Requisição aceita múltiplos itens de componentes e tipos diferentes
- Prioridade define o prazo esperado de atendimento
- Requisição sem item é rejeitada
- Status inicial é PENDENTE

O que faltava era o segundo critério: o prazo era informado pelo cliente ou
ficava nulo. Agora, quando o hospital não informa, ele deriva da prioridade,
EMERGENCIA em 2 horas, URGENTE em 12, ROTINA em 72. A tabela mora no próprio
enum `PrioridadeRequisicao`; antes estava duplicada na carga inicial.

**Implementação:** `PrioridadeRequisicao.getPrazoHoras()` · `RequisicaoServico.criar` · `POST /api/v1/requisicoes` · cenários em `CenariosAceitacaoTest.SolicitarHemocomponentes`

---

### Testes e qualidade (PI3-92)

Execução completa de 12/11/2026, em JDK 21 (`eclipse-temurin:21-jdk-alpine`),
sobre esta branch:

```
Tests run: 498, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

O pipeline roda a mesma suíte a cada push e PR, e um teste vermelho barra o
deploy ([evidência](docs/evidencias/e3-pipeline.md)).

| O que a entrega acrescentou | Onde |
|---|---|
| Caminho completo requisição → bolsa → rota, lendo as três entidades a cada passo | `FluxoRequisicaoBolsaRotaTest` |
| Cenários BDD das histórias HU-01, HU-02, HU-04 e HU-05 que faltavam, com Dado/Quando/Então no `@DisplayName` | `CenariosAceitacaoTest` |
| HU-04 pela API: janela, ordem, estado vazio, vencidas, só o que está em estoque | `BolsasEmRiscoTest` |
| HU-05 pela API: caminho, inalcançável, chegada calculada, piso de um minuto, 409 sem caminho | `CalculoRotaTest` |
| Malha para qualquer conjunto de unidades, com alcance máximo | `CarregadorMalhaTest` |
| As telas Thymeleaf renderizam o que o serviço calculou | `EstoqueWebControllerTest` |

Os testes de alocação, cobrindo ABO/Rh e a ordem FEFO, já existiam e seguem
verdes: `MatrizCompatibilidadeTest`, `SelecaoFefoTest`,
`CompatibilidadeAlocacaoTest`, `CasosBordaCompatibilidadeTest` e
`AlocacaoAutomaticaTest`.

**Revisão de camadas (PI3-204):**

- A ordenação da fila FEFO saiu do `EstoqueWebController` e foi para
  `BolsaServico.filaFefo`: era regra de negócio num controller.
- O prazo por prioridade, duplicado em `CargaInicial`, passou a viver só no
  enum.
- Nenhum controller contém regra: todos leem parâmetros, chamam o serviço e
  escolhem o código HTTP. Os DTOs continuam montados dentro do serviço, com a
  transação aberta.
- O `.env.example` que o "Como rodar" mandava copiar não existia no
  repositório; foi criado.

### Issue / Bug tracker

![Issue tracker na Entrega 04](docs/img/issue-tracker-e04.png)

| Issue | Situação |
|---|---|
| [#57](https://github.com/rsc3-pixel/Projeto3-2026.2/issues/57) · dois caminhos de alocação, e o endpoint real ignora o índice e o FEFO | resolvida pela PI3-131: `POST …/alocacoes/automatica` consulta o índice por hash, filtra por ABO/Rh e escolhe por FEFO (`AlocacaoAutomaticaTest` prova a consulta). O caminho manual continua existindo para quando o técnico escolhe a bolsa. **Proposta: fechar.** |
| [#58](https://github.com/rsc3-pixel/Projeto3-2026.2/issues/58) · `proxy_read_timeout` do Nginx corta o cold start | fechada (commit `bb5b252`) |

### O que ficou em aberto, com justificativa (PI3-203)

| Item | Por quê |
|---|---|
| Screencasts (PI3-210, PI3-211) | exigem gravação com áudio pelo grupo; o roteiro minuto a minuto está pronto em [docs/roteiro-screencasts-e04.md](docs/roteiro-screencasts-e04.md) |
| Validação com o monitor (PI3-209) | depende de agenda; registrar aqui a data quando acontecer |
| Ensaio cronometrado da apresentação (PI3-221) | exige o grupo reunido; roteiro com tempos em [docs/apresentacao-final-poo.md](docs/apresentacao-final-poo.md) |
| Telas Angular para HU-04 e HU-05 | a SPA consome a mesma API e as telas novas foram feitas no Thymeleaf, que é renderizado pelo próprio Spring; a versão Angular fica para o backlog (PI3-38, sem responsável) |
| `Veiculo` | entidade modelada e não integrada; nenhuma história a pede, e removê-la mudaria o diagrama de domínio sem ganho funcional |

## Pendências da Unidade 2, com justificativa (PI3-225, PI3-240)

Registro de 17/11/2026, para a entrega final. Cada item diz por que ficou aberto e o que falta para fechar.

### POO

Os itens da Entrega 04 estão na tabela acima (PI3-203). Depois dela, entraram:

| Item | Por quê |
|---|---|
| Demonstração curta (PI3-219) | o roteiro de 1 minuto está pronto em [docs/roteiro-demonstracao.md](docs/roteiro-demonstracao.md); a versão em vídeo reaproveita um trecho do screencast de uso, que ainda não foi publicado |
| Revisão conjunta AED + POO (PI3-229) | exige reunião dos responsáveis pelas duas disciplinas; a seção 7 de [docs/U2-traducao-c-java.md](docs/U2-traducao-c-java.md) traz o roteiro e os campos a preencher |

### SO

| Item | Por quê |
|---|---|
| Validação da produção na data da apresentação (PI3-237) | só faz sentido no dia; a checagem está na seção 1 de [docs/roteiro-demonstracao.md](docs/roteiro-demonstracao.md) |
| Ensaios da demonstração do deploy e da parte de SO (PI3-239, PI3-241) | exigem o grupo reunido; o passo a passo está em [docs/demonstracao-deploy-continuo.md](docs/demonstracao-deploy-continuo.md) |
| Deploy por jar, não por container | a VM tem 955 MB e é compartilhada com outra aplicação; os containers somariam cerca de 510 MB. A imagem é construída e publicada no GitHub Container Registry a cada push na `main`, pronta para quando houver uma VM dedicada (cenário moderado) |
| Banco H2 em memória, sem persistência | os dados voltam à carga inicial a cada deploy. A migração para PostgreSQL está planejada no cenário moderado de [docs/so-u2-cenarios-dimensionamento.md](docs/so-u2-cenarios-dimensionamento.md) |
| VM única e compartilhada, sem redundância | é o ponto único de falha do ambiente. O plano de implantação da PI3-114 ([docs/plano-implantacao-migracao-pi3-114.md](docs/plano-implantacao-migracao-pi3-114.md)) propõe a migração para uma VM própria, com IP estático, por implantação paralela e troca de DNS, e mantém um registro de riscos com a mitigação de cada um |

## Documentação técnica

Material de apoio, não exigido pelas entregas:

| Documento | O que cobre |
|---|---|
| [docs/entendendo-o-rota-vital.md](docs/entendendo-o-rota-vital.md) | guia comentado do código, do modelo de domínio ao deploy |
| [docs/arquitetura/](docs/arquitetura/) | **Trabalho U2, Parte 2 (SO):** DDD com subdomínios e contextos, três camadas, projeção com microsserviços e saga, ADRs, três cenários com Lei de Little e orçamento com custo por pedido; PDF entregue no Classroom |
| [docs/planejamento-refatoracao-ddd.md](docs/planejamento-refatoracao-ddd.md) | refatoração para modelo rico e Clean Architecture (PI3-247): diagnóstico, o que mudou, cobertura antes e depois, pendências |
| [docs/mapa-dominio-ddd.md](docs/mapa-dominio-ddd.md) | mapa do domínio em linguagem de DDD: contextos, entidades, agregados e raízes, objetos de valor e serviços, nomeados a partir do código em `dominio/` |
| [docs/tdd-no-projeto.md](docs/tdd-no-projeto.md) | como o TDD foi aplicado: o que cada teste protege, a corrida da PI3-109 reproduzida e o que o histórico do git prova |
| [docs/plano-frontends.md](docs/plano-frontends.md) | plano dos dois front-ends: Thymeleaf e Angular |
| [frontend/](frontend/) | onde cada front-end mora e como trabalhar só nele |
| [docs/telemetria-simulada.md](docs/telemetria-simulada.md) | canal de telemetria **simulada** (temperatura + GPS): simulador, hospedagem e contrato (PI3-112) |
| [docs/benchmark-rede.md](docs/benchmark-rede.md) | benchmarking de rede e painel `/painel-rede.html` (PI3-31) |
| [docs/premissas-malha-rede.md](docs/premissas-malha-rede.md) | premissas da malha de rotas, inclusive o alcance máximo e a malha montada a partir do banco (HU-05) |
| [docs/roteiro-screencasts-e04.md](docs/roteiro-screencasts-e04.md) | roteiro dos dois screencasts da Entrega 04, minuto a minuto |
| [docs/apresentacao-final-poo.md](docs/apresentacao-final-poo.md) | roteiro cronometrado da apresentação final de POO (8 min) |
| [docs/roteiro-demonstracao.md](docs/roteiro-demonstracao.md) | demonstração do produto: 1 min para POO e 5 min para a entrega final, com a checagem antes de apresentar |

## Entregas anteriores

<details>
<summary>Entregas 01 a 03 (clique para abrir)</summary>


### Entrega 01

**Status:** entregue em 31/08/2026

**Artefatos**

| Artefato | Link |
|---|---|
| Histórias de usuário com cenários BDD | [docs/historias-de-usuario.md](docs/historias-de-usuario.md) |
| Protótipo Lo-Fi (Figma) | [abrir protótipo](https://www.figma.com/make/FjQBa3isHRI4lxbASP8AEn/Dark-Web-Blood-Bank-Prototype?p=f&t=b0uZNhfKp6MHIZBO-0&fullscreen=1) |
| Screencast do protótipo | [assistir no YouTube](https://youtu.be/33CGLaHzz9A) |
| Modelo de domínio (diagrama de classes) | [dominio.png](docs/diagramas/dominio.png) · [dominio.drawio](docs/diagramas/dominio.drawio) |
| Contrato da API REST | [contrato_api.md](docs/contrato_api.md) |
| Arquitetura de rede | [diagrama_arquitetura_redes.png](docs/diagramas/diagrama_arquitetura_redes.png) |
| Escopo do grafo de distribuição | [docs/W02-escopo-grafo-rede-distribuicao.md](docs/W02-escopo-grafo-rede-distribuicao.md) · [diagrama](docs/img/W02-grafo-rede-distribuicao.png) |
| Estruturas de dados (grafo, FEFO, índice) | [docs/W04-estruturas-base.md](docs/W04-estruturas-base.md) |
| Complexidade das estruturas | [docs/complexidade-estruturas.md](docs/complexidade-estruturas.md) |
| Análise estatística (CRISP-DM) | [dados/crisp-dm-briefing.md](dados/crisp-dm-briefing.md) |
| Sumário executivo e evidências EST U1 | [docs/evidencias-unidade-1-est.md](docs/evidencias-unidade-1-est.md) |
| Apresentação do pitch | [apresentacao/pitch-crisp-dm.html](apresentacao/pitch-crisp-dm.html) |

### Entrega 02

**Status:** entregue em 21/09/2026

**Artefatos**

| Artefato | Link |
|---|---|
| **Aplicação no ar** | [rsc3-rotavital.duckdns.org](https://rsc3-rotavital.duckdns.org/api/v1/hemocentros) |
| **Painel de indicadores** | [/painel.html](https://rsc3-rotavital.duckdns.org/painel.html) |
| **API Reference (Scalar)** | [/docs](https://rsc3-rotavital.duckdns.org/docs) |
| Pipeline e deploy | [docs/deploy.md](docs/deploy.md) |
| Evidências SO (U1) | [docs/evidencias-unidade-1-so.md](docs/evidencias-unidade-1-so.md) · [subtarefas](docs/checkpoint-so-subtarefas.md) |
| Evidências EST (U1) | [docs/evidencias-unidade-1-est.md](docs/evidencias-unidade-1-est.md) |
| Evidências AED (U1) | [docs/evidencias-unidade-1-aed.md](docs/evidencias-unidade-1-aed.md) · [tradução C→Java](docs/U1-traducao-c-java.md) |
| Evidências RSD (U1) | [docs/evidencias-unidade-1-rsd.md](docs/evidencias-unidade-1-rsd.md) |
| Padrões de projeto (POO U1) | [docs/padroes-poo.md](docs/padroes-poo.md) |
| Histórias de usuário | [docs/historias-de-usuario.md](docs/historias-de-usuario.md) |
| Issue / Bug tracker | [github.com/…/issues](https://github.com/rsc3-pixel/Projeto3-2026.2/issues) |
| Screencast do sistema | [assistir no YouTube](https://youtu.be/2tbx00ujZmo) |
| Screencast do código | [assistir](https://luvaplay.com.br/game/screwcast-codigo.mp4) |

#### Histórias implementadas

**HU-03 — Alocar bolsa priorizando validade (FEFO)**

| | |
|---|---|
| **Como** | técnico do hemocentro |
| **Quero** | que o sistema indique qual bolsa separar para cada item da requisição |
| **Para que** | eu use primeiro a que vence antes e reduza o descarte |

**Critérios de aceite:**
- Entre bolsas equivalentes, sempre sai a de validade mais próxima
- Bolsa vencida nunca entra na seleção
- Empate de validade resolvido de forma determinística
- Atendimento parcial é registrado, não tratado como falha

**Implementação:** `SelecaoFefo.java` (fila de prioridade FEFO) · `ServicoAlocacaoRota.java` · endpoint `POST /api/v1/requisicoes/{id}/itens/{itemId}/alocacoes`

---

**HU-06 — Acompanhar indicadores da rede**

| | |
|---|---|
| **Como** | coordenador da rede |
| **Quero** | ver estoque, descarte e cobertura de demanda por tipo sanguíneo |
| **Para que** | eu identifique onde falta sangue antes que vire desabastecimento |

**Critérios de aceite:**
- Indicadores calculados a partir do estoque real, não valores fixos
- Tipos com cobertura abaixo de 100% aparecem destacados
- Painel mostra medidas de dispersão, não só média
- Cada indicador exibe a unidade e o período considerado

**Implementação:** `IndicadorServico.java` · `IndicadorController.java` · endpoints `GET /api/v1/indicadores/*` · painel consolidado em `/painel/{id}` (U2: `/desabastecimento`, `/descarte/por-periodo` e o descarte evitável pela FEFO em `/descarte`; fórmulas em [`docs/interpretacao_indicadores.md`](docs/interpretacao_indicadores.md), evidências em [`docs/evidencias-pi3-103.md`](docs/evidencias-pi3-103.md) e [`docs/evidencias-pi3-32.md`](docs/evidencias-pi3-32.md))

---

#### Issue / Bug tracker

![Bug tracker](docs/img/bug-tracker.png)

### Entrega 03

**Status:** entregue em 19/10/2026

**Artefatos**

| Artefato | Link |
|---|---|
| SO U2 — cenários e dimensionamento de arquitetura | [docs/so-u2-cenarios-dimensionamento.md](docs/so-u2-cenarios-dimensionamento.md) |
| SO U2 — orçamento mensal dos três cenários | [docs/so-u2-orcamento-mensal.md](docs/so-u2-orcamento-mensal.md) |
| SO U2: índice das entregas da disciplina | [docs/so-u2-indice.md](docs/so-u2-indice.md) |
| SO U2: demonstração do deploy contínuo, do commit à produção | [docs/demonstracao-deploy-continuo.md](docs/demonstracao-deploy-continuo.md) |
| AED U2: complexidade dos quatro algoritmos, em Java e em C++ | [docs/complexidade-estruturas.md](docs/complexidade-estruturas.md) |
| EST U2 — W14: achados, interpretação e decisões | [docs/W14-relatorio-achados-est.md](docs/W14-relatorio-achados-est.md) |
| EST W16 — integração, roteiro e pendências (PI3-232 a PI3-236) | [docs/W16-entrega-final-est.md](docs/W16-entrega-final-est.md) |
| **Aplicação no ar** | [rsc3-rotavital.duckdns.org](https://rsc3-rotavital.duckdns.org/api/v1/hemocentros) |
| **API Reference (Scalar)** | [/docs](https://rsc3-rotavital.duckdns.org/docs) |
| Contrato da API | [contrato_api.md](https://github.com/rsc3-pixel/Projeto3-2026.2/blob/main/docs/contrato_api.md) |
| Histórias de usuário | [docs/historias-de-usuario.md](https://github.com/rsc3-pixel/Projeto3-2026.2/blob/main/docs/historias-de-usuario.md) |
| Issue / Bug tracker | [github.com/…/issues](https://github.com/rsc3-pixel/Projeto3-2026.2/issues) |
| Screencast do sistema | [assistir](https://luvaplay.com.br/game/Video01-%20O%20sistema.mp4) |
| Screencast do código | [assistir](https://luvaplay.com.br/game/Video02-Ocodigo.mp4) |

#### Histórias implementadas

**HU-07 — Monitorar temperatura durante o transporte**

| | |
|---|---|
| **Como** | técnico do hemocentro |
| **Quero** | ser avisado quando a temperatura de uma remessa sair da faixa exigida |
| **Para que** | eu possa agir antes que as bolsas se tornem inviáveis |

**Critérios de aceite:**
- A faixa aceita é a do componente transportado, não um valor único
- Remessa com componentes de faixas diferentes avalia cada um
- Leitura fora da faixa gera alerta imediato
- Histórico de leituras fica registrado por remessa
- A telemetria é simulada nesta fase do projeto

A faixa depende do componente: hemácias de 1 a 6 °C, plaquetas de 20 a 24 °C,
plasma e crioprecipitado de −25 a −18 °C. Uma remessa pode levar tipos
diferentes no mesmo compartimento, e nesse caso a mesma leitura pode estar
correta para um e ser excursão para outro. Por isso a resposta traz uma lista
de alertas, não um valor único.

**Implementação:** `TemperaturaServico.java` · `LeituraTemperatura.java` · endpoints `POST` e `GET /api/v1/rotas/{id}/temperaturas`

---

**HU-08 — Alocar respeitando compatibilidade ABO/Rh**

| | |
|---|---|
| **Como** | técnico do hemocentro |
| **Quero** | que o sistema só me ofereça bolsas compatíveis com o grupo do paciente |
| **Para que** | eu não dependa de consultar a tabela de compatibilidade de cabeça |

**Critérios de aceite:**
- Bolsa compatível de grupo diferente é oferecida, não apenas a de grupo idêntico
- Bolsa incompatível nunca entra na seleção, mesmo sendo a única disponível
- A compatibilidade é aplicada antes da ordenação por validade
- Entre bolsas compatíveis, a regra FEFO continua valendo
- A relação não é tratada como simétrica

Antes desta história a alocação comparava o grupo por igualdade, o que recusava
doação válida: um paciente A+ só recebia bolsa A+, embora possa receber de O−,
O+ e A− também. A regra varia por hemocomponente, porque plasma e
crioprecipitado carregam anticorpos e seguem tabela invertida em relação às
hemácias.

**Implementação:** `MatrizCompatibilidade.java` · `RequisicaoServico.java` · endpoint `POST /api/v1/requisicoes/{id}/itens/{itemId}/alocacoes`

A compatibilidade implementada é didática e não substitui protocolo clínico.

---

#### Issue / Bug tracker

![Bug tracker da Entrega 03](docs/img/issue-tracker-e03.png)

Nove issues resolvidas e três em aberto. As duas abertas nesta sprint vieram de
defeitos encontrados durante a implementação:

| Issue | O que é |
|---|---|
| [#57](https://github.com/rsc3-pixel/Projeto3-2026.2/issues/57) | existem dois caminhos de alocação, e o endpoint real ignora o índice e o FEFO |
| [#58](https://github.com/rsc3-pixel/Projeto3-2026.2/issues/58) | `proxy_read_timeout` do Nginx corta o cold start e devolve 504 |

### Entrega 04

Fora deste bloco: ver [Entrega 04 · POO (Módulo II)](#entrega-04--poo-módulo-ii).

</details>
