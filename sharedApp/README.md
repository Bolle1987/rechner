# App module

Main module that glues everything together. The navigation host and the theme controller built from the settings (`ThemeControllerFromPrefs.kt`) live here.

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
    :core:database["database"]
    :core:datastore["datastore"]
    :core:navigation["navigation"]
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
  :sharedApp --> :feature:calculator
  :sharedApp --> :feature:converter
  :sharedApp --> :feature:bodymass
  :sharedApp --> :feature:datecalculator
  :sharedApp --> :feature:timezone
  :sharedApp --> :feature:percent
  :sharedApp --> :feature:geometry
  :sharedApp --> :feature:network
  :sharedApp --> :feature:settings
  :sharedApp --> :core:backup
  :sharedApp --> :feature:glance
  :androidApp --> :sharedApp

classDef focus fill:#769566,stroke:#fff,stroke-width:2px,color:#fff;
class :sharedApp focus
```
