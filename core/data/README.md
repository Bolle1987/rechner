# Data module

Main data provider for feature modules. All repositories are stored in one module for simplicity.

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
    :core:remote["remote"]
  end
  subgraph :feature
    :feature:calculator["calculator"]
    :feature:converter["converter"]
    :feature:glance["glance"]
    :feature:percent["percent"]
    :feature:settings["settings"]
    :feature:timezone["timezone"]
  end
  :core:data --> :core:model
  :core:data --> :core:common
  :core:data --> :core:expression
  :core:data --> :core:database
  :core:data --> :core:remote
  :core:datastore --> :core:data
  :feature:calculator --> :core:data
  :feature:converter --> :core:data
  :feature:glance --> :core:data
  :feature:timezone --> :core:data
  :feature:percent --> :core:data
  :feature:settings --> :core:data

classDef focus fill:#769566,stroke:#fff,stroke-width:2px,color:#fff;
class :core:data focus
```
