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

`tab-segmented` has 20px horizontal and 8px vertical padding, with a 2px track
inset. Size 32 uses 28px segments and 2px gaps. Size 24 uses 20px segments
without gaps. The highlight reveals the selected colors as it moves across
the labels, icons and counters. Ordinary selection changes animate for 300ms.

## Swipeable pages

Call `xquo/use-tab-pager` with the same items and the width of one page.
Attach its gesture to a parent of the controls and pages. Pass `tab-props` to
the control and use `translate-x` for the pages.

```clojure
(defn pages [{:keys [items width]} children]
  (let [{:keys [gesture tab-props translate-x]}
        (xquo/use-tab-pager {:items items :width width})]
    [:gh/gesture-detector {:gesture gesture}
     [:rn/view {:style style/pages}
      [xquo/tab-segmented tab-props]
      (into [xquo/unified-tab-content {:translate-x translate-x}] children)]]))
```

Give `style/pages` the available space. The hook accepts `:default-selected` or
a controlled `:selected` ID. It updates `:index` and calls `:on-select` with
the ID and index when a new page lands. Set `:disabled?` on the hook or on an
item to disable both taps and swipes. An optional `:on-reveal` UI worklet
can bring the control into view when a tab is pressed or a swipe commits.

If you already have a pager, pass its Reanimated shared value as `:progress`
directly to `tab-segmented`. It uses zero-based page units, so 0.5 places the
highlight halfway between the first two tabs. The pager owns that value.

## Migration

`segmented-tab` remains an adapter: `:symbol` becomes `:content`, and `:label-style`
becomes `[:label-props :style]`. Camera zoom now uses `tab-segmented-item` directly.
`unified-tab` keeps its existing `:selected-tab`, `:initial-selected`, callback and
swipe-content contract, but its bar renders through `tab-segmented`. The existing
page gesture worklet and its continuous indicator position are preserved. The
old namespaces only forward to the implementation under `tab.*`.

New code should use the four `tab.*` exports above. The old segmented showcase route
opens the new segmented-item showcase; the index lists all four components.
