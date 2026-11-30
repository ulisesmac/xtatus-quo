# List Preview

`xquo/preview-list` implements Figma's List Preview (`2214:33298`).
It composes images and existing Avatar, Icon and Text components; it does not own example assets.

```clojure
[xquo/preview-list {:size        24
                    :max-visible 3
                    :items       [{:type :image :image {:source portrait}}
                                  {:type :avatar :avatar {:content {:type :initials :text "AY"}}}
                                  {:type :image :image {:source logo}}]
                    :total       6}]
```

- `:items`: tagged `:image` (image props), `:avatar` (Avatar props), or `:custom` (`:view` Hiccup).
- `:size`: 14, 16, 20, 24 (default), or 32.
- `:shape`: `:circle` (default) or `:rounded-square`; individual items may set their shape.
- `:max-visible`: media items before overflow, default 3. Set 4 for Figma's four-item/no-overflow variant.
- `:total`: optional total including unloaded items; defaults to the item count.
- `:blur?`: theme-aware styling only; the parent owns the blurred backdrop.
- Root `:style` and native props are passed through. No built-in press behavior.

User, Community, Token, Network, dApp and Link variants use circles. Account and Collectible
variants use rounded squares. Supply the appropriate content rather than a domain-specific type.
No hardcoded network logos, account colors or demo portraits live in this component.

## Measured geometry

| Size | Circle advance | Square advance | Transparent separator | Square radius | Overflow |
|---|---|---|---|---|---|
| 14 | 12 | 12* | 1 | 4* | 12px options icon |
| 16 | 12 | 13 | 1 | 5 | 12px options icon |
| 20 | 16 | 16 | 1 | 6 | 12px options icon |
| 24 | 20 | 20 | 1 | 8 | Medium 11, `+N` |
| 32 | 24 | 24 | 2 | 10 | Medium 13, `+N` |

*14px rounded squares are a consistent extension, not a Figma-defined variant.
Two-digit overflow counts widen the final cell by 8px; larger counts continue that rule.
SVG is limited to clipped overlapping media: its transparent subtractive mask keeps the
separator correct over arbitrary surfaces and blur. The last item and overflow badge are native.

Overflow uses Neutral-20/Neutral-50 in light, Neutral-90/Neutral-40 in dark, and
Neutral-80-5/Neutral-80-70 or White-5/White-70 on light/dark blur respectively.
Separators are transparent, never painted with an assumed page background.

Some Figma singleton User variants labelled 14px have 16px bounds. This implementation
consistently honors the requested 14px size. Avatar content at 14px scales the existing 16px
Avatar; images and outer geometry render directly at 14px. Other families at sizes absent
from Figma reuse the same geometry as an extension.
Six Token variants also have 32.222px group bounds despite each child being 32px;
the component preserves the declared 32px size rather than that sample-artwork overflow.

## Showcase and verification

**Lists & settings → List Preview** provides all eight content families, five sizes,
zero through many items, visible-item limits, light/dark theme and blur. Existing List Item,
Settings Item and Showcase Card demos compose this component instead of temporary previews.
The app's Editar perfil → Enlaces uses size 24, first three items in saved order, then `+N`.

Focused geometry tests: `test/xquo/preview_list/geometry_test.clj`. These check measured
widths, square/circle differences, single/two-digit overflow, unloaded totals and empty lists.
44 assertions pass. A separate comparison against all 540 Figma variant bounds matched
532 exactly within 0.001px; the eight exceptions are the two 14px singleton bounds and
six Token group bounds described above. This comparison covers geometry, not rendered pixels.
Static checks and the development compiler do not establish device rendering fidelity;
no device interaction was performed during this implementation.
