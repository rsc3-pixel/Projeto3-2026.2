# Spec: Bolsa descartada deixa de contar para o pedido (contextos Estoque → Requisição)

Escrita antes do código (SDD, U2 Parte 3). Cada tarefa abaixo vira um commit.

## Objetivo

Quando o hemocentro descarta uma bolsa que já estava alocada a um pedido (por exemplo, a bolsa estourou na câmara fria ou chegou fora da temperatura), o pedido precisa saber que perdeu essa bolsa. Hoje ele continua contando a bolsa como alocada: o item aparece atendido com uma bolsa que foi para o lixo, e o hospital fica sem receber.

## Linguagem

Termos do glossário da Parte 2 usados aqui:

- **Bolsa** (Estoque): o objeto físico, com status DISPONIVEL, RESERVADA, EM_TRANSITO, ENTREGUE ou DESCARTADA.
- **Descartar** (Estoque): tirar a bolsa de circulação; é estado final.
- **Requisição** e **item** (Requisição): o pedido do hospital e cada linha dele.
- **Alocação** (Requisição): o vínculo entre uma bolsa e um item.

## Regras

1. Só uma bolsa **descartada** sai da alocação por este caminho. Uma bolsa ainda reservada sai pelo "desfazer alocação", que a devolve ao estoque.
2. Ao perder a bolsa, o status da requisição é recalculado pelas alocações que restam (invariante I3: o status deriva das alocações).
3. O Estoque não conhece a Requisição: ele só anuncia o fato. Quem é dono das alocações decide o que fazer.
4. O descarte e a retirada da alocação acontecem na mesma transação: ou os dois, ou nenhum.

## Critérios

Viram o cenário no `.feature` da história âncora:

```gherkin
Cenário: Bolsa reservada descartada deixa de contar para o item
  Dado uma bolsa "B-5" de CONCENTRADO_HEMACIAS O- disponível, dentro da validade
  E que a técnica alocou a bolsa "B-5" ao item
  Quando o hemocentro descartar a bolsa "B-5"
  Então a bolsa "B-5" fica DESCARTADA
  E o item não tem mais a bolsa "B-5" alocada
  E a requisição fica PENDENTE
```

## Eventos

| Evento | Publica | Consome | Quando |
|---|---|---|---|
| `BolsaDescartada(codigoRastreio)` | Estoque (`BolsaServico`) | Requisição | uma bolsa passa para DESCARTADA |

Evento em memória (`ApplicationEventPublisher` e `@EventListener`), síncrono, para a regra 4. Numa decomposição em microsserviços, o mesmo evento iria para uma fila.

## Fora do escopo

- Escolher automaticamente outra bolsa para o item: o pedido volta a ter falta, e a alocação automática já existente resolve quando a técnica pedir.
- Avisar o hospital por e-mail ou mensagem.
- Bolsas descartadas antes de qualquer alocação: não há pedido a avisar.

## Tarefas

- [x] Especificação e cenário Gherkin (este commit; o cenário fica vermelho até a implementação)
- [x] Teste unitário do agregado: a Requisição retira a bolsa descartada e recalcula o status (vermelho)
- [x] `Requisicao.retirarBolsaDescartada` (verde)
- [x] Evento `BolsaDescartada` publicado pelo Estoque e consumido pela Requisição, com teste de integração
- [x] Passos do Cucumber para o cenário novo
