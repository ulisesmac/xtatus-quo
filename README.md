# Xquo

## Install

Consumers must register xquo in two places because the CLJS library and the
native package are resolved by different toolchains.

Add this repository to the CLJS runtime in `deps.edn`:

```clojure
xtatus-quo/xtatus-quo {:local/root "<path-to-xquo>"}
```

This provides `xquo.*`, `xquo.$init`, and xquo resources through `deps.edn`.

Add the native package to React Native in `package.json`:

```json
"xquo": "file:<path-to-xquo>"
```

The npm package is only for React Native autolinking/codegen of the Effect
component. It is not the xquo CLJS API surface. Without this package entry,
`xquo/effect` may compile from CLJS, but React Native will not autolink the
native `EffectView` package.

The app must provide the React Native JS libraries used by xquo CLJS:

```json
"react-native-gesture-handler": "...",
"react-native-nano-icons": "...",
"react-native-reanimated": "...",
"react-native-safe-area-context": "...",
"react-native-svg": "..."
```

Then install native deps and rebuild the app:

```sh
npm install
(cd ios && pod install)
```

The effect native component is installed by React Native autolinking/codegen.
Check that React Native can see it before rebuilding:

```sh
node -p "require.resolve('xquo/effect')"
npx react-native config
```

The config output must include `dependencies.xquo`, the iOS `xquo.podspec`,
and the Android `EffectViewPackage`.

## Init

`xquo.$init` only defines compiler props. The app creates and installs the
Reagent compiler:

```clojure
(ns app.$init
  (:require [react-native.reagent-compiler.core :as rec]
            [reagent.core :as r]
            [xquo.$init :as xquo-init]))

(defonce reagent-compiler
  (rec/create xquo-init/compiler-props))

(r/set-default-compiler! reagent-compiler)
```

If the app has extra JS component libs, merge them into xquo's props:

```clojure
(rec/create (update xquo-init/compiler-props
                    :js-component-libs
                    conj
                    {:edge-to-edge edge-to-edge}))
```

Do not register `xquo/effect` again in the app compiler. `xquo.$init` already
registers `:effect/view`, `:effect/pressable`, `:animated/effect-view`, and
`:animated/effect-pressable`.

Wrap the app with xquo context. It provides xquo theme/color, Gesture Handler
root view, and Safe Area provider:

```clojure
[xquo.context/provider {:theme theme :color color}
 [app-root]]
```

## Fonts

Fonts live in `resources/fonts`.

Register `resources/fonts` with the consuming React Native app.

After adding, removing, or renaming fonts, update the app's font registration:

```sh
npx react-native-asset
```

On iOS, keep the app's `Info.plist` `UIAppFonts` aligned with the actual font
filenames, then rebuild the native app.

## Icons

Icon SVG sources live in `resources/icons/12`, `resources/icons/16`, and
`resources/icons/20`.

With Nano Icons 1.0, the consuming app owns `.nanoicons.json` at its root.
Point its icon sets at these SVG folders and write the generated files into
this repository's `resources/icons`. Run generation from the app root:

```json
"icons:generate": "react-native-nano-icons"
```

Before a native release build, regenerate and link the icon fonts and glyph maps:

```sh
npm run icons:generate
```

Wrap the app's Metro config with `withNanoIcons` to enable icon hot reload in
development. See [ADR: Nano Icons wiring](docs/adr-nano-icons.md) for the setup
and rebuild requirements.

Apps using Shadow CLJS must also resolve `react-native-nano-icons` to the
React Native module build in the app build config:

```clojure
:js-options {:resolve {"react-native-nano-icons"
                       {:target  :npm
                        :require "react-native-nano-icons/lib/module/index.js"}}}
```

This prevents Metro from loading the package's Node/CommonJS entry. That entry
references `./createNanoIconsSet`, which is not shipped in the package's
CommonJS build.

## Background blur

Use the Figma blur value directly:

```clojure
[:effect/view {:effect :blur :blur-amount 40 :style {:flex 1}}]
```

`:blur-amount` is the only blur-strength control: default 40, zero disables blur.
Set the view's background color when a tint is needed. Do not combine it with material
`:intensity` presets or percentage `:blur-intensity`. Android has the calibrated Figma
mapping; iOS currently retains its native-material fallback for positive values.

Photo buttons (`:photo? true`) supply their own Figma amount-40 backdrop blur. Buttons
with `:blur? true` only adapt styling to an already blurred background.
