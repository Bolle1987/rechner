# Geometry module

Area, perimeter, volume and surface of plane and solid shapes.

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
    :feature:geometry["geometry"]
  end
  :sharedApp --> :feature:geometry
  :feature:geometry --> :core:common
  :feature:geometry --> :core:ui
  :feature:geometry --> :core:navigation
  :feature:geometry --> :core:designsystem
  :feature:geometry --> :core:datastore

classDef focus fill:#769566,stroke:#fff,stroke-width:2px,color:#fff;
class :feature:geometry focus
```
