# Model module

Common classes and interfaces that need to be shared between modules (didn't fit in `:core:data` module)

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
    :core:model["model"]
  end
  subgraph :feature
    :feature:calculator["calculator"]
    :feature:converter["converter"]
    :feature:glance["glance"]
    :feature:settings["settings"]
    :feature:timezone["timezone"]
  end
  :core:model --> :core:common
  :core:data --> :core:model
  :core:datastore --> :core:model
  :feature:calculator --> :core:model
  :feature:converter --> :core:model
  :feature:glance --> :core:model
  :feature:timezone --> :core:model
  :feature:settings --> :core:model

classDef focus fill:#769566,stroke:#fff,stroke-width:2px,color:#fff;
class :core:model focus
```
