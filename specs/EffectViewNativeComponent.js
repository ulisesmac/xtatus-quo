/**
 * @flow strict-local
 */

import type {CodegenTypes, HostComponent, ViewProps} from 'react-native';

import {codegenNativeComponent} from 'react-native';

type EffectKind = 'blur' | 'glass';
type EffectIntensity =
  | 'clear'
  | 'ultra-thin'
  | 'thin'
  | 'regular'
  | 'thick'
  | 'chrome';
type EffectTheme =
  | 'system'
  | 'light'
  | 'dark';

type NativeProps = $ReadOnly<{|
  ...ViewProps,
  blurIntensity?: CodegenTypes.WithDefault<CodegenTypes.Int32, 100>,
  blurAmount?: CodegenTypes.WithDefault<CodegenTypes.Float, -1>,
  blurEdgeMode?: CodegenTypes.WithDefault<'clamp' | 'extend', 'clamp'>,
  blurScope?: CodegenTypes.WithDefault<'window' | 'sheet', 'window'>,
  effect?: CodegenTypes.WithDefault<EffectKind, 'blur'>,
  intensity?: CodegenTypes.WithDefault<EffectIntensity, 'regular'>,
  theme?: CodegenTypes.WithDefault<EffectTheme, 'system'>,
  interactive?: CodegenTypes.WithDefault<boolean, false>,
|}>;

export default (codegenNativeComponent<NativeProps>(
  'MTREffectView',
): HostComponent<NativeProps>);
