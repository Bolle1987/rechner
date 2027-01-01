# Settings module

App settings.

## App icon shortcuts

In App & data → Shortcuts, choose up to four entries from Settings and the eight tools. A lower launcher limit takes precedence. Settings, Calculator and Unit converter are selected by default. A checkbox change or a completed drag updates the shortcuts. The menu order and the starting tool are independent.

Backups store the order in `shortcutOrder`, the selection in `enabledShortcuts` and the icon style in `shortcutGraphite`. The Settings shortcut uses `launcher_settings` in the selection and `settings_route` for Android and the deep link. The launcher controls pinned shortcuts. Bolle wrote `digital.boll.rechner.core.common.ShortcutSelection` independently. Calculator-specific routing, resources and settings adapters remain part of this GPL app.

## Dialog design

Dialogs and sheets use the current theme's `surfaceContainerHigh` with no additional tonal elevation. Main text uses `onSurface`; action buttons use the accent. About and Licenses keep their bottom position, use the Material dialog width and shape, and share a scrollable body with equal neutral footer buttons.

App background offers Neutral and Tinted. For Neutral, choose Standard or Black in dark mode. Black uses the code `BLACK` in the `background` field. Launcher shortcuts group the Transparent/Graphite segmented control under Icons and the existing selection/order controls under Entries & order. Input forms and choice content scroll together with their actions when the keyboard leaves very little height; in normal windows, actions remain below the scrolling fields.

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
    :core:datastore["datastore"]
    :core:designsystem["designsystem"]
    :core:licenses["licenses"]
    :core:model["model"]
    :core:navigation["navigation"]
    :core:theme["theme"]
    :core:ui["ui"]
  end
  subgraph :feature
    :feature:settings["settings"]
  end
  :sharedApp --> :feature:settings
  :feature:settings --> :core:common
  :feature:settings --> :core:ui
  :feature:settings --> :core:navigation
  :feature:settings --> :core:designsystem
  :feature:settings --> :core:data
  :feature:settings --> :core:datastore
  :feature:settings --> :core:database
  :feature:settings --> :core:model
  :feature:settings --> :core:theme
  :feature:settings --> :core:licenses
  :feature:settings --> :core:backup

classDef focus fill:#769566,stroke:#fff,stroke-width:2px,color:#fff;
class :feature:settings focus
```
