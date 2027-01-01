# Datastore module

User settings in Preferences DataStore. Every key also needs its type in the JSON backup (`core/backup`).

## Graph

```mermaid
%%{
  init: {
    'theme': 'dark'
  }
}%%

graph LR
  subgraph :core
    :core:backup["backup"]
    :core:common["common"]
    :core:data["data"]
    :core:datastore["datastore"]
    :core:model["model"]
    :core:navigation["navigation"]
    :core:theme["theme"]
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
  end
  :sharedApp --> :core:datastore
  :androidApp --> :core:datastore
  :core:backup --> :core:datastore
  :core:datastore --> :core:common
  :core:datastore --> :core:model
  :core:datastore --> :core:theme
  :core:datastore --> :core:data
  :core:datastore --> :core:navigation
  :feature:bodymass --> :core:datastore
  :feature:calculator --> :core:datastore
  :feature:converter --> :core:datastore
  :feature:datecalculator --> :core:datastore
  :feature:glance --> :core:datastore
  :feature:percent --> :core:datastore
  :feature:geometry --> :core:datastore
  :feature:network --> :core:datastore
  :feature:settings --> :core:datastore

classDef focus fill:#769566,stroke:#fff,stroke-width:2px,color:#fff;
class :core:datastore focus
```
