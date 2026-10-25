# Unified tags

Use `[xquo/tag props label]`. Label can be text or Hiccup; omit it for media-only,
stack and count examples. One renderer implements all included tag families.
Summary, Axe and Nav tags are excluded.

## API

| Prop | Meaning |
| --- | --- |
| `:size` | Height: 14, 16, 20, 24 or 32. Default 24. |
| `:variant` | `:outline` default, `:filled`, `:tinted`, or `:plain`. Counts default to filled. |
| `:shape` | `:rounded` default (fully rounded) or `:squircle` (rounded square). Independent of media shape. |
| `:color` | Customization/semantic color family. Inherits context. Tinted colors determine fill, outline and text. |
| `:content` | Leading `:icon`, `:emoji`, `:image`, `:avatar`, `:stack`, `:groups` or `:count`. |
| `:left`, `:right` | Ordered content entries. Also accept `:text`, `:divider`, `:custom`. Right entries sit next to the label, supporting channel paths. |
| `:badge` | Full `:icon` map, optional `:outline?` and semantic `:color`. Measured cutout and placement are internal. |
| `:selected?` | Context-color selection outline. Host owns selection. |
| `:disabled?` | Disables presses and applies 30% opacity. |
| `:blur?` | Theme-aware treatment; parent supplies the actual backdrop blur. |
| `:label-props` | Full Text props, including `:font`, truncation and `:style`. |
| `:gap` | Optional numeric spacing override for Figma's optical differences. |
| `:style`, native props | Root overrides; preserve complete caller props. Press callbacks use shared Button feedback. |

Media entries use standard nested maps:

```clojure
{:type :icon
 :icon {:name :icon/browser}}

{:type  :image
 :image {:source photo}}

{:type   :avatar
 :avatar {:shape   :circle
          :content {:type  :image
                    :image {:source photo}}}}

{:type :emoji
 :text "🌿"}
```

Entries accept numeric `:size`, `:shape` and optional `:background-color` for a
filled media tile. Their image/Icon/Avatar props remain caller-owned. Stacks
accept `:items`, `:total` and numeric `:overlap`. Groups accept a vector of those
stacks plus `:separator` (default "or") and `:more?`. Each stack supports
`:count-shape` and an `:overflow` map with count `:color` / `:background-color`;
groups can supply a shared `:overflow`. Counts use `:value`; omitted
value displays the overflow icon. Do not use domain names such as `:token-tag`.

## Figma recipes

| Figma family | Generic configuration |
| --- | --- |
| Tag | Outline; numeric size 24/32; optional icon, emoji or small image. |
| Context Tag | Filled; Avatar/image/filled icon; optional text or right-side channel path. |
| Token tag | Filled rounded + image; `:label-props {:font :font/medium-13}` also at size 32. |
| Collectible tag | Filled squircle shape + image; font follows tag size. |
| Permissions / Collectibles Permissions | Filled squircle shape, lock icon on the left, grouped image stacks. Set each image's shape independently. |
| Status tag | Tinted + success/danger/neutral family and a caller-supplied status icon. |
| Number tag | `:content {:type :count :value n}`; omit value for dots. Rounded/squircle, supported numeric sizes. |
| Tiny tag | Size 16, squircle outline, text only. |
| Network tag | Size 24, squircle outline, stack size 14 with overlap 2. Error: tinted + danger. |
| Tags / Tags Swipe | `xquo/tags` containing the same tag component; fixed `:right` for the swipe example. |

The context image treatment is tighter than the asset image treatment at size 24:
use an Avatar for identity chips, or `:gap 4` and `:style {:padding-right 8}` for
an equivalent raw-image recipe. Asset defaults use gap 6 and trailing padding
10 for rounded shapes / 8 for squircles; both use gap 8 and padding 12 at size 32.
Text metrics follow the selected font. Shape, media size and text style are not
inferred from labels such as an address, account, token or collectible.
For address typography, pass the required Text font and tabular-number style
through `:label-props`. The collectible 24px solid-dark reference additionally
uses `:style (style {:opacity 0.8})`; the legacy adapter preserves that detail.

```clojure
[xquo/tag {:size    24
           :variant :filled
           :content {:type   :avatar
                     :avatar {:content {:type  :image
                                        :image {:source photo}}}}}
 "Alex"]

[xquo/tag {:variant :tinted
           :color   :color/success
           :content {:type :icon
                     :icon {:name  :icon/check-circle
                            :color [success-color white-color]}}}
 "Connected"]

[xquo/tag {:size    24
           :content {:type  :count
                     :value 48}}]

[xquo/tag {:variant :filled
           :shape   :squircle
           :left    [{:type :icon
                      :size 16
                      :icon {:name :icon/lock}}]
           :content {:type   :groups
                     :groups [{:items [{:type  :image
                                        :shape :rounded
                                        :image {:source first-image}}
                                       {:type  :image
                                        :shape :rounded
                                        :image {:source second-image}}]
                               :total 7}
                              {:items [{:type  :image
                                        :shape :squircle
                                        :image {:source third-image}}]}]}}]
```

Colors passed to Icon props follow Icon's existing contract: resolved native
colors, including per-layer vectors for two-color glyphs. Images use the app's
normal image map; the component does not fetch Figma assets or embed business
semantics. Network names and color mappings belong to the host.

## Collections

`[xquo/tags props & children]` is a horizontal collection, not another tag type.
It owns 20px horizontal padding, 8px vertical padding and 8px gaps. Optional
`:right` Hiccup remains fixed while the other children scroll. Native ScrollView
props and `:content-container-style` are supported. Android uses native edge
fading; the fixed action and scrolling also work on iOS, whose fade is not supplied
by that Android-only prop.

```clojure
[xquo/tags {:right [xquo/tag {:size     32
                              :content  {:type :icon
                                         :icon {:name :icon/add}}
                              :on-press add!}]}
 [xquo/tag {:size 32} "Design"]
 [xquo/tag {:size 32} "Music"]]
```

## Compatibility

`tag-standard`, `asset-tag`, `permissions-tag` and `context-tag` translate their
old props into `xquo/tag`; their separate renderers/styles were removed. Existing
imports continue working. `xquo/tag` is now callable; its old JavaScript properties
remain as aliases for compatibility. New code should use the direct component.
The demo index has one Tag screen with the generic controls and Figma-family
examples; old showcase routes remain reachable.

## Tags inside other components

Rewritten consumers import `xquo.tag.view` directly. Nested `:tag`, `:context-tag`,
`:context-tags`, community `:permissions`, and requirement-row `:items` accept
unified Tag props plus `:label`. Existing outer prop names remain unchanged.
Context-like slots default to `:variant :filled`; title/profile tags retain the
outline default. Caller `:variant`, media, style, size and blur overrides pass through.

Search uses one entry shape for every tag:

```clojure
[xquo/search-input {:tags [{:tag {:label   "Alex"
                                :variant :filled
                                :content {:type   :avatar
                                          :avatar {:content {:type  :image
                                                             :image {:source photo}}}}}}
                          {:tag {:label "Design"}}]}]
```

Replace old nested `:image-source`/`:icon` fields with `:content`, permissions
`:groups`/`:tokens` with `:content {:type :groups :groups [{:items ...}]}`, and
asset `:option` with explicit `:badge` props. The standalone legacy exports still
translate old props; newly rewritten composite components consume the new maps.
