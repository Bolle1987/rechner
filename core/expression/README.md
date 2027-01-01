# Expression module

Tokenizer and evaluator for calculator expressions (`Tokenizer`, `Expression`, `BigDecimalMath`), based on the tokens of `core/common` (`Token`).

## Graph

```mermaid
%%{
  init: {
    'theme': 'dark'
  }
}%%

graph LR
  subgraph :core
    :core:common["common"]
    :core:data["data"]
    :core:expression["expression"]
  end
  subgraph :feature
    :feature:calculator["calculator"]
    :feature:converter["converter"]
    :feature:glance["glance"]
  end
  :core:data --> :core:expression
  :core:expression --> :core:common
  :feature:calculator --> :core:expression
  :feature:converter --> :core:expression
  :feature:glance --> :core:expression

classDef focus fill:#769566,stroke:#fff,stroke-width:2px,color:#fff;
class :core:expression focus
```
