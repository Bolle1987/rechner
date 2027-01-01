# Percent module

Percent calculator.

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
    :core:navigation["navigation"]
    :core:ui["ui"]
  end
  subgraph :feature
    :feature:percent["percent"]
  end
  :sharedApp --> :feature:percent
  :feature:percent --> :core:common
  :feature:percent --> :core:ui
  :feature:percent --> :core:navigation
  :feature:percent --> :core:designsystem
  :feature:percent --> :core:datastore
  :feature:percent --> :core:data

classDef focus fill:#769566,stroke:#fff,stroke-width:2px,color:#fff;
class :feature:percent focus
```
