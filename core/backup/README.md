# Backup module

- Saves settings (DataStore) and database tables as one JSON file
- Restores them from such a file after checking structure, types and sizes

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
  end
  subgraph :feature
    :feature:settings["settings"]
  end
  :sharedApp --> :core:backup
  :core:backup --> :core:database
  :core:backup --> :core:datastore
  :feature:settings --> :core:backup

classDef focus fill:#769566,stroke:#fff,stroke-width:2px,color:#fff;
class :core:backup focus
```
