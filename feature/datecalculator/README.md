# Date calculator

Tool to calculate dates. Business logic is here.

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
    :core:datastore["datastore"]
    :core:designsystem["designsystem"]
    :core:navigation["navigation"]
    :core:ui["ui"]
  end
  subgraph :feature
    :feature:datecalculator["datecalculator"]
  end
  :sharedApp --> :feature:datecalculator
  :feature:datecalculator --> :core:common
  :feature:datecalculator --> :core:ui
  :feature:datecalculator --> :core:navigation
  :feature:datecalculator --> :core:designsystem
  :feature:datecalculator --> :core:datastore

classDef focus fill:#769566,stroke:#fff,stroke-width:2px,color:#fff;
class :feature:datecalculator focus
```
