/** @flow strict-local */

import type {CodegenTypes, HostComponent, ViewProps} from 'react-native';
import {codegenNativeComponent} from 'react-native';

type NativeProps = $ReadOnly<{|
  ...ViewProps,
  emojis: $ReadOnlyArray<string>,
  columns: CodegenTypes.Int32,
  cellSize: CodegenTypes.Float,
  cellGap: CodegenTypes.Float,
|}>;

export default (codegenNativeComponent<NativeProps>('MTRXquoEmojiRow', {
  excludedPlatforms: ['iOS'],
}): HostComponent<NativeProps>);
