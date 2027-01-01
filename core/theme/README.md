# Theme module

Color schemes and theming state: `RechnerTheme`, `ThemeController`, the neutral palette (`NeutralColors.kt`), `ThemeMode` and `AppBackground`.

## Graph

```mermaid
%%{
  init: {
    'theme': 'dark'
  }
}%%

graph LR
  subgraph :core
    :core:datastore["datastore"]
    :core:theme["theme"]
  end
  subgraph :feature
    :feature:glance["glance"]
    :feature:settings["settings"]
  end
  :sharedApp --> :core:theme
  :androidApp --> :core:theme
  :core:datastore --> :core:theme
  :feature:glance --> :core:theme
  :feature:settings --> :core:theme

classDef focus fill:#769566,stroke:#fff,stroke-width:2px,color:#fff;
class :core:theme focus
```
