# Network module

IPv4 and IPv6 subnet calculator.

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
    :core:remote["remote"]
    :core:ui["ui"]
  end
  subgraph :feature
    :feature:network["network"]
  end
  :sharedApp --> :feature:network
  :feature:network --> :core:common
  :feature:network --> :core:ui
  :feature:network --> :core:navigation
  :feature:network --> :core:designsystem
  :feature:network --> :core:datastore
  :feature:network --> :core:remote

classDef focus fill:#769566,stroke:#fff,stroke-width:2px,color:#fff;
class :feature:network focus
```
