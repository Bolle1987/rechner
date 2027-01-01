# Navigation module

App screen routes and shortcuts. Rechner uses type-safe navigation. This module doesn't have host.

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
  :sharedApp --> :core:navigation
  :androidApp --> :core:navigation
  :core:navigation --> :core:common
  :core:navigation --> :core:designsystem
  :core:ui --> :core:navigation
  :core:datastore --> :core:navigation
  :feature:bodymass --> :core:navigation
  :feature:calculator --> :core:navigation
  :feature:converter --> :core:navigation
  :feature:datecalculator --> :core:navigation
  :feature:glance --> :core:navigation
  :feature:timezone --> :core:navigation
  :feature:percent --> :core:navigation
  :feature:geometry --> :core:navigation
  :feature:network --> :core:navigation
  :feature:settings --> :core:navigation

classDef focus fill:#769566,stroke:#fff,stroke-width:2px,color:#fff;
class :core:navigation focus
```
