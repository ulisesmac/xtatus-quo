# Tabs

Account Selector is excluded. All implementations live under `xquo.tab.*`.

## Individual items

`[xquo/tab-item props label]` renders the separate tab at `:size` 24 or 32 (default).
`[xquo/tab-segmented-item props label]` renders a segment at 20 or 28 (default).
Both share:

- `:type`: `:grey` (default) or `:dark-grey`.
- `:content` accepts `:icon`, `:emoji`, `:image`, `:avatar` or `:custom` with the normal nested map.
  An avatar such as `{:type :avatar :avatar {:content {:type :initials :text "MA"}}}`
  defaults to 16px in compact tabs and 20px in regular tabs and inherits the tab's blur setting.
- `:counter`: full Counter props plus `:value`; placed after the label.
- `:selected?`, `:disabled?`, `:blur?`; parent owns backdrop blur.
- `:notification?`: 8px context-color dot with a transparent cutout; optional `:color` override.
- Full `:label-props`, root `:style`, native Pressable props and callbacks.

Label is an ordinary child. Omit it for symbol-only items. Content and counter may
coexist even though the source file separates those examples. Existing Icon, Counter,
Text and Button press feedback are reused.

## Lists and segmented controls

Both use `:items` (item props plus stable `:id` and `:label`), `:selected` (ID),
`:default-selected`, and `:on-select` called with `(id index)`. Supplying `:selected`
makes selection controlled, including explicit nil. Otherwise the component owns
selection and initially uses `:default-selected` or the first item. `:size` is
24 or 32 (default), with shared `:type`, `:blur?`, `:disabled?`, root native props and
`:style`. Per-item media/style/disabled overrides remain available.

```clojure
[xquo/tab-list {:items     [{:id :all :label "All"}
                           {:id :unread :label "Unread" :counter {:value 5}}]
               :selected  selected
               :on-select select!}]

[xquo/tab-segmented {:items     [{:id :day :label "Day"}
                                {:id :week :label "Week"}
                                {:id :month :label "Month"}]
                    :selected  selected
                    :on-select select!}]
```

`tab-list` covers both **Tabs** and **Tabs Swipe**. It scrolls horizontally with
20px leading padding, 12px vertical padding and 12px gaps. Optional `:actions`
accepts any number of full Button maps plus `:label`; defaults are Outline and the
list size. The actions stay separate from scrolling tabs, with 16px leading/20px
trailing padding and 12px gaps. Excess actions scroll within their own area so tabs
retain space. `:scroll-props` customizes the tab ScrollView. Android uses a 64px
native fading edge beside actions; this fade is not implemented on iOS.

```clojure
[xquo/tab-list {:items     items
               :selected  selected
               :on-select select!
               :actions   [{:icon {:name :icon/add} :on-press add!}
                           {:icon {:name :icon/search} :on-press search!}
                           {:icon {:name :icon/options} :on-press options!}]}]
```

`tab-segmented` owns 20px horizontal/8px vertical outer padding and a shared track
with 2px inset. Size32 uses 28px segments and 2px gaps; size24 uses 20px segments
without gaps. The single selection indicator slides for 300ms using the shared
state-change timing. Segment backgrounds stay transparent inside the track,
avoiding doubled opacity on blur. Selection is independent of page navigation.

## Migration

`segmented-tab` remains an adapter: `:symbol` becomes `:content`, and `:label-style`
becomes `[:label-props :style]`. Camera zoom now uses `tab-segmented-item` directly.
`unified-tab` keeps its existing `:selected-tab`, `:initial-selected`, callback and
swipe-content contract, but its bar renders through `tab-segmented`. The existing
page gesture worklet and its continuous indicator position are preserved. The
old namespaces only forward to the implementation under `tab.*`.

New code should use the four `tab.*` exports above. The old segmented showcase route
opens the new segmented-item showcase; the index lists all four components.
