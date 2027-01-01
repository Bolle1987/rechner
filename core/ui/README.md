# UI module

Custom UI components shared between `:feature` modules. Check for more custom UI components in `:feature` modules.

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
  :sharedApp --> :core:ui
  :core:ui --> :core:common
  :core:ui --> :core:navigation
  :core:ui --> :core:designsystem
  :feature:bodymass --> :core:ui
  :feature:calculator --> :core:ui
  :feature:converter --> :core:ui
  :feature:datecalculator --> :core:ui
  :feature:glance --> :core:ui
  :feature:timezone --> :core:ui
  :feature:percent --> :core:ui
  :feature:geometry --> :core:ui
  :feature:network --> :core:ui
  :feature:settings --> :core:ui

classDef focus fill:#769566,stroke:#fff,stroke-width:2px,color:#fff;
class :core:ui focus
```
