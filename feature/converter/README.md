# Unit converter module

Unit and currency converter. Main feature.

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
    :core:datastore["datastore"]
    :core:designsystem["designsystem"]
    :core:expression["expression"]
    :core:model["model"]
    :core:navigation["navigation"]
    :core:ui["ui"]
  end
  subgraph :feature
    :feature:converter["converter"]
  end
  :sharedApp --> :feature:converter
  :feature:converter --> :core:common
  :feature:converter --> :core:ui
  :feature:converter --> :core:navigation
  :feature:converter --> :core:designsystem
  :feature:converter --> :core:datastore
  :feature:converter --> :core:expression
  :feature:converter --> :core:data
  :feature:converter --> :core:model

classDef focus fill:#769566,stroke:#fff,stroke-width:2px,color:#fff;
class :feature:converter focus
```
