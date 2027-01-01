# Remote module

Network requests: currency rates, tax rates of the EU member states and the public IP address.

## Graph

```mermaid
%%{
  init: {
    'theme': 'dark'
  }
}%%

graph LR
  subgraph :core
    :core:data["data"]
    :core:remote["remote"]
  end
  subgraph :feature
    :feature:network["network"]
  end
  :core:data --> :core:remote
  :feature:network --> :core:remote

classDef focus fill:#769566,stroke:#fff,stroke-width:2px,color:#fff;
class :core:remote focus
```
