## Window insets

The shared navigation root keeps every page and drawer viewport above Android's gesture or three-button navigation bar, including side insets in landscape. It applies and consumes the union of safe drawing and keyboard insets on the bottom and sides. Existing scaffolds retain their top-bar handling and do not add the same navigation inset again. `adjustResize` delivers keyboard changes without panning the entire app. Scroll-list content padding remains the page's own spacing.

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
    :core:theme["theme"]
  end
  :androidApp --> :sharedApp
  :androidApp --> :core:common
  :androidApp --> :core:theme
  :androidApp --> :core:datastore
  :androidApp --> :core:designsystem
  :androidApp --> :core:navigation

classDef focus fill:#769566,stroke:#fff,stroke-width:2px,color:#fff;
class :androidApp focus
```
