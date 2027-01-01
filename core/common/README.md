# Common module

Utilities, objects and resources shared between modules. 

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
    :core:database["database"]
    :core:datastore["datastore"]
    :core:expression["expression"]
    :core:model["model"]
    :core:navigation["navigation"]
    :core:ui["ui"]
  end
  subgraph :feature
    :feature:bodymass["bodymass"]
    :feature:calculator["calculator"]
    :feature:converter["converter"]
    :feature:datecalculator["datecalculator"]
    :feature:geometry["geometry"]
    :feature:glance["glance"]
    :feature:network["network"]
    :feature:percent["percent"]
    :feature:settings["settings"]
    :feature:timezone["timezone"]
  end
  :androidApp --> :core:common
  :core:model --> :core:common
  :core:navigation --> :core:common
  :core:ui --> :core:common
  :core:database --> :core:common
  :core:data --> :core:common
  :core:expression --> :core:common
  :core:datastore --> :core:common
  :feature:bodymass --> :core:common
  :feature:calculator --> :core:common
  :feature:converter --> :core:common
  :feature:datecalculator --> :core:common
  :feature:glance --> :core:common
  :feature:timezone --> :core:common
  :feature:percent --> :core:common
  :feature:geometry --> :core:common
  :feature:network --> :core:common
  :feature:settings --> :core:common

classDef focus fill:#769566,stroke:#fff,stroke-width:2px,color:#fff;
class :core:common focus
```
