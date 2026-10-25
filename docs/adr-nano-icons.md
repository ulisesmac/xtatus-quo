# ADR: Nano Icons wiring

Status: Accepted. Date: 2026-10-14.

## Context

Xquo owns the SVGs and icon component; the consuming app owns Metro and the
native projects. Nano Icons 1.0 resolves paths relative to its config and
treats a config folder containing `package.json` as the native app root.

## Decision

- Install `react-native-nano-icons` 1.0.0 in the app.
- Keep `.nanoicons.json` in the app root. In Horarios, its three icon sets read
  `xtatus-quo/resources/icons/{12,16,20}` and write `icons12`, `icons16`, and
  `icons20` fonts and glyph maps into `xtatus-quo/resources/icons`.
- Run `react-native-nano-icons` from the app root (`npm run icons:generate`).
  Do not pass `--path xtatus-quo`: that folder has its own `package.json`.
- Wrap the app's Metro config with
  `withNanoIcons` from `react-native-nano-icons/metro`. It reads the same config
  and rebuilds changed SVG sets for development. These folders are already
  inside Horarios' Metro project root.
- Keep `createNanoIconSet(glyphMap)` in `xquo.components.icon.view` and the
  app's Shadow CLJS override to `react-native-nano-icons/lib/module/index.js`.
  `asset-require` copies glyph maps into Shadow's output and records them as
  resource dependencies; keep both Shadow and Metro watching.

## Consequences

Generated output filenames stay stable; font family names and Android asset
filenames include a build fingerprint. The CLI stages iOS fonts in
`ios/nanoicons-fonts` and Android fonts in `android/app/src/main/assets/fonts`.
Generate fonts before a release build: Metro's development watcher does not
link fonts into the native projects.

After upgrading the library, generate fonts and rebuild Android/iOS once;
run `pod install` in `ios/` before the iOS build. Restart Metro after changing
its configuration.

Reference: [Nano Icons 1.0](https://www.npmjs.com/package/react-native-nano-icons/v/1.0.0).
