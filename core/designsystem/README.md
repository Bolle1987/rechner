# Design system module

Basic branding resources: color scheme, icons and shapes.

## Graph

```mermaid
%%{
  init: {
    'theme': 'dark'
  }
}%%

graph LR
  subgraph :core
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
  :androidApp --> :core:designsystem
  :core:navigation --> :core:designsystem
  :core:ui --> :core:designsystem
  :feature:bodymass --> :core:designsystem
  :feature:calculator --> :core:designsystem
  :feature:converter --> :core:designsystem
  :feature:datecalculator --> :core:designsystem
  :feature:glance --> :core:designsystem
  :feature:timezone --> :core:designsystem
  :feature:percent --> :core:designsystem
  :feature:geometry --> :core:designsystem
  :feature:network --> :core:designsystem
  :feature:settings --> :core:designsystem

classDef focus fill:#769566,stroke:#fff,stroke-width:2px,color:#fff;
class :core:designsystem focus
```
