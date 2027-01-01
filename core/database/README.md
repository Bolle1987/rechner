# Database module

Room database with user data: calculator history, converter widget unit pairs, currency rates, tax rates, time zones and units.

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
  end
  subgraph :feature
    :feature:glance["glance"]
    :feature:settings["settings"]
  end
  :sharedApp --> :core:database
  :core:database --> :core:common
  :core:data --> :core:database
  :core:backup --> :core:database
  :feature:glance --> :core:database
  :feature:settings --> :core:database

classDef focus fill:#769566,stroke:#fff,stroke-width:2px,color:#fff;
class :core:database focus
```
