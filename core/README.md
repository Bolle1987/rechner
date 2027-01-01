# Core modules

Building blocks for `:feature` modules.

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
    :core:database["database"]
    :core:datastore["datastore"]
    :core:designsystem["designsystem"]
    :core:expression["expression"]
    :core:licenses["licenses"]
    :core:model["model"]
    :core:navigation["navigation"]
    :core:remote["remote"]
    :core:theme["theme"]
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
  :sharedApp --> :core:theme
  :sharedApp --> :core:navigation
  :sharedApp --> :core:database
  :sharedApp --> :core:datastore
  :sharedApp --> :core:ui
  :sharedApp --> :core:backup
  :androidApp --> :core:common
  :androidApp --> :core:theme
  :androidApp --> :core:datastore
  :androidApp --> :core:designsystem
  :androidApp --> :core:navigation
  :core:model --> :core:common
  :core:navigation --> :core:common
  :core:navigation --> :core:designsystem
  :core:ui --> :core:common
  :core:ui --> :core:navigation
  :core:ui --> :core:designsystem
  :core:database --> :core:common
  :core:data --> :core:model
  :core:data --> :core:common
  :core:data --> :core:expression
  :core:data --> :core:database
  :core:data --> :core:remote
  :core:expression --> :core:common
  :core:backup --> :core:database
  :core:backup --> :core:datastore
  :core:datastore --> :core:common
  :core:datastore --> :core:model
  :core:datastore --> :core:theme
  :core:datastore --> :core:data
  :core:datastore --> :core:navigation
  :feature:bodymass --> :core:common
  :feature:bodymass --> :core:ui
  :feature:bodymass --> :core:navigation
  :feature:bodymass --> :core:designsystem
  :feature:bodymass --> :core:datastore
  :feature:calculator --> :core:designsystem
  :feature:calculator --> :core:common
  :feature:calculator --> :core:model
  :feature:calculator --> :core:ui
  :feature:calculator --> :core:navigation
  :feature:calculator --> :core:expression
  :feature:calculator --> :core:datastore
  :feature:calculator --> :core:data
  :feature:converter --> :core:common
  :feature:converter --> :core:ui
  :feature:converter --> :core:navigation
  :feature:converter --> :core:designsystem
  :feature:converter --> :core:datastore
  :feature:converter --> :core:expression
  :feature:converter --> :core:data
  :feature:converter --> :core:model
  :feature:datecalculator --> :core:common
  :feature:datecalculator --> :core:ui
  :feature:datecalculator --> :core:navigation
  :feature:datecalculator --> :core:designsystem
  :feature:datecalculator --> :core:datastore
  :feature:glance --> :core:common
  :feature:glance --> :core:data
  :feature:glance --> :core:database
  :feature:glance --> :core:datastore
  :feature:glance --> :core:designsystem
  :feature:glance --> :core:expression
  :feature:glance --> :core:model
  :feature:glance --> :core:navigation
  :feature:glance --> :core:theme
  :feature:glance --> :core:ui
  :feature:timezone --> :core:common
  :feature:timezone --> :core:ui
  :feature:timezone --> :core:navigation
  :feature:timezone --> :core:designsystem
  :feature:timezone --> :core:data
  :feature:timezone --> :core:model
  :feature:percent --> :core:common
  :feature:percent --> :core:ui
  :feature:percent --> :core:navigation
  :feature:percent --> :core:designsystem
  :feature:percent --> :core:datastore
  :feature:percent --> :core:data
  :feature:geometry --> :core:common
  :feature:geometry --> :core:ui
  :feature:geometry --> :core:navigation
  :feature:geometry --> :core:designsystem
  :feature:geometry --> :core:datastore
  :feature:network --> :core:common
  :feature:network --> :core:ui
  :feature:network --> :core:navigation
  :feature:network --> :core:designsystem
  :feature:network --> :core:datastore
  :feature:network --> :core:remote
  :feature:settings --> :core:common
  :feature:settings --> :core:ui
  :feature:settings --> :core:navigation
  :feature:settings --> :core:designsystem
  :feature:settings --> :core:data
  :feature:settings --> :core:datastore
  :feature:settings --> :core:database
  :feature:settings --> :core:model
  :feature:settings --> :core:theme
  :feature:settings --> :core:licenses
  :feature:settings --> :core:backup

classDef focus fill:#769566,stroke:#fff,stroke-width:2px,color:#fff;
class :core:backup focus
class :core:common focus
class :core:data focus
class :core:database focus
class :core:datastore focus
class :core:designsystem focus
class :core:expression focus
class :core:licenses focus
class :core:model focus
class :core:navigation focus
class :core:remote focus
class :core:theme focus
class :core:ui focus
```
