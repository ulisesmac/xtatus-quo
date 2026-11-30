# Drawers

Register the drawer as a **TrueSheet navigation screen**. `drawer-content` renders
the pieces inside that screen; mounting it alone does not present a sheet.

## Register and open

```clojure
(ns app.drawer-example
  (:require [applied-science.js-interop :as j]
            [react-native.react-navigation.navigation :as nav]
            [react-native.react-navigation.true-sheet :as sheets]
            [xquo.core :as xquo]))

(def ^:private appearance
  {:theme :theme/dark
   :blur? true})

(defn options-drawer [_]
  (let [{:keys [blur?]} appearance]
    [xquo/drawer-content appearance
     [xquo/drawer-top {:title "Options" :blur? blur?}]
     [xquo/drawer-actions {:blur? blur?
                           :items [{:title    "Share"
                                    :content  {:type :icon :icon {:name :icon/share}}
                                    :on-press nav/go-back!}
                                   :divider
                                   {:title "Remove" :danger? true :on-press nav/go-back!}]}]
     [xquo/drawer-bottom-actions {:blur?   blur?
                                  :buttons [{:label "Close" :on-press nav/go-back!}]}]]))

(defn- open-drawer! []
  (nav/navigate! :screen/example-drawer))

(defn example-screen [_]
  [xquo/button {:on-press open-drawer!} "Show drawer"])

(def ^:private navigator
  (j/call (sheets/create-true-sheet-navigator {:initial-route-name :screen/example
                                               :screens            {:screen/example        #'example-screen
                                                                    :screen/example-drawer {:screen  #'options-drawer
                                                                                            :options (xquo/drawer-screen-options appearance)}}})
          :getComponent))

(defn screen [_]
  [:> navigator])
```

Mount `screen` in the app's existing navigation tree, which uses `nav/navigation-ref`.
The navigator's first route is the underlying screen; navigating to another route
presents a drawer. `nav/navigate!` accepts a screen keyword and an ordinary Clojure
params map, and handles encoding internally. `nav/go-back!` closes the presented
drawer, including a non-dismissible one. Keep callbacks inside the drawer screen;
do not put functions or Hiccup in navigation params.

For example, `(nav/navigate! :screen/example-drawer {:item-id item-id})` passes
content data; the drawer receives it as `:route-params`.

## Appearance and behavior

Define fixed appearance with the drawer and its route options, as `appearance`
above. Opening the drawer should not require `:theme` or `:blur?` params.
Reuse that configuration for `drawer-screen-options` and `drawer-content`, and
pass `:blur?` to pieces that accept blur styling. Native route options do not
automatically supply these content props. Theme is inherited by children of content.

| Mode | Drawer configuration |
| --- | --- |
| Light | `{:theme :theme/light}` |
| Dark | `{:theme :theme/dark}` |
| Dark + blur | `{:theme :theme/dark :blur? true}` |
| No handle, non-dismissible | Add `:handle? false :dismissible false :draggable false` |

Default height is `:auto`. Extra TrueSheet options can be supplied to
`drawer-screen-options`; use explicit detents/scroll configuration only for content
that requires it. Do not wrap a normal content-sized drawer in a filling scroll view.

The native grabber defaults to 32×4, within 20 px of top space. Hiding it preserves
that space. Non-dismissible drawers need an explicit Close/Cancel action. TrueSheet
owns the 20 px corner radius, gestures and system insets; never draw an OS navigation
bar or add a fixed imitation bottom safe area.

The dimming overlay uses Neutral 100 at 70%. `:blur?` forces a dark sheet and applies
blur 40 plus white-5 once in `drawer-content`; its pieces only change their colors.

## Compose pieces

| Piece | Content/API |
| --- | --- |
| `drawer-top` | Title, optional secondary description, tagged `:content` (icon/image/avatar), counter, button or context tags. Main prompts belong in `drawer-body`. Use `:compact?` only for a reference that specifies the tighter variant. |
| `drawer-label` | `:label`, optional `:counter`. |
| `drawer-body` | Primary 15px text or Hiccup children; owns 4px top, 12px bottom, and 20px horizontal padding. |
| `drawer-actions` | `:items` of action maps; place `:divider` between sections. It applies the final bottom inset once. |
| `drawer-action` | Individual row: `:title`, description, tagged content, `:action` (arrow/toggle/input), selection and callbacks. |
| `drawer-divider` | The existing divider line with drawer-specific vertical spacing. |
| `drawer-bottom-actions` | Full Button maps in `:buttons`, each with `:label`; optional description and real context tag. Description accepts `:icon` (full Icon map, size 16 and text color by default). |
| `drawer-bottom-context` | Full Button maps in `:left` and `:right`. |
| `drawer-permissions-context` | Inline text/components as children, or a full `:button` map. |

These pieces own their spacing. Do not add horizontal padding or inter-piece gaps
around them. Keep action sections in one `drawer-actions` list to avoid duplicating
the group's bottom inset. Button maps preserve caller overrides.

For a full-screen drawer, place `page-nav` and `page-top` inside `drawer-content`.
The drawer context automatically gives `page-nav` a 44px row: 32px buttons followed
by 12px bottom padding. `drawer-content` supplies the 20px handle area, so the
buttons start exactly 20px from the sheet's top and side edges. Do not add another
top inset, safe-area inset, or navigation-row height override. For a native
TrueSheet header, wrap that header's `page-nav` in `drawer-content` too; do not
repeat the handle padding in its body.

For a decision drawer, compose `drawer-top`, `drawer-body`, then
`drawer-bottom-actions`. The default header's 12px bottom padding plus the body's
4px top padding provide the measured 16px separation. Consecutive body sections
also separate by 16px; body-to-buttons spacing is 24px (12px from each piece).
Keep the main question in primary body text. Bottom Actions descriptions are
supporting/status text, not the main prompt. Information Boxes and other body
components keep their own typography. TrueSheet owns the handle and system inset.

The showcase uses one configuration screen and one TrueSheet screen; navigation
params carry its selected content and appearance because the controls change both.
That is a showcase requirement, not the normal app usage pattern. Its local
`use-navigation` hook exposes raw JS methods, unlike the app's `nav/navigate!`;
the showcase keeps the conversion internal and does not depend on the host's global ref.
See [the demo](../src/xquo/demo/drawer/core.cljs) and
[API changes](component-api-changes.md#drawer).
