import {useCallback, useEffect, useLayoutEffect, useMemo, useState} from 'react';
import {useNativeGesture, usePanGesture} from 'react-native-gesture-handler';
import {
  cancelAnimation,
  measure,
  scrollTo,
  useAnimatedReaction,
  useAnimatedRef,
  useAnimatedScrollHandler,
  useAnimatedStyle,
  useDerivedValue,
  useFrameCallback,
  useSharedValue,
  withSpring,
  withTiming,
} from 'react-native-reanimated';
import {scheduleOnRN} from 'react-native-worklets';

const SPRING = {damping: 28, stiffness: 300, mass: 0.8, overshootClamping: true};

export function layoutFor(order, heights, gap) {
  'worklet';
  const tops = {};
  let height = 0;
  let ready = true;
  for (const key of order) {
    tops[key] = height;
    const rowHeight = heights[key] || 0;
    ready = ready && rowHeight > 0;
    height += rowHeight + gap;
  }
  return {tops, height: Math.max(0, height - gap), ready};
}

export function projectOrder(original, current, activeKey, top, heights, gap) {
  'worklet';
  const others = original.filter(key => key !== activeKey);
  const currentIndex = current.indexOf(activeKey);
  let nearest = currentIndex;
  let nearestDistance = Infinity;
  let currentDistance = 0;
  let slotTop = 0;
  for (let index = 0; index <= others.length; index++) {
    const distance = Math.abs(top - slotTop);
    if (index === currentIndex) {
      currentDistance = distance;
    }
    if (distance < nearestDistance) {
      nearest = index;
      nearestDistance = distance;
    }
    if (index < others.length) {
      slotTop += heights[others[index]] + gap;
    }
  }
  // A small dead band prevents the destination flickering at slot boundaries.
  if (nearest === currentIndex || currentDistance - nearestDistance < 4) {
    return current;
  }
  others.splice(nearest, 0, activeKey);
  return others;
}

export function edgeVelocity(y, height) {
  'worklet';
  const edge = Math.min(48, height / 3);
  if (edge <= 0) {
    return 0;
  }
  if (y < edge) {
    return -400 * Math.min(1, (edge - y) / edge);
  }
  if (y > height - edge) {
    return 400 * Math.min(1, (y - height + edge) / edge);
  }
  return 0;
}

function updateDrag(state) {
  'worklet';
  const key = state.activeKey.value;
  const top = state.fingerY.value - state.viewport.value.y + state.scrollOffset.value -
    state.containerTop.value - state.grabOffset.value;
  state.dragTop.value = Math.max(0, Math.min(
    state.layout.value.height - state.heights.value[key], top,
  ));
  state.order.value = projectOrder(
    state.original.value, state.order.value, key, state.dragTop.value,
    state.heights.value, state.gap,
  );
}

export function useSortableList(keys, gap, bottomInset, onDrop, onDraggingChange) {
  const scrollRef = useAnimatedRef();
  const scrollGesture = useNativeGesture();
  const [dragging, setDragging] = useState(false);
  const changeDragging = useCallback(value => {
    setDragging(value);
    onDraggingChange?.(value);
  }, [onDraggingChange]);
  const activeKey = useSharedValue(null);
  const phase = useSharedValue(0);
  const order = useSharedValue(keys);
  const original = useSharedValue(keys);
  const heights = useSharedValue({});
  const dragTop = useSharedValue(0);
  const placeholderTop = useSharedValue(0);
  const fingerY = useSharedValue(0);
  const grabOffset = useSharedValue(0);
  const scrollOffset = useSharedValue(0);
  const containerTop = useSharedValue(0);
  const contentHeight = useSharedValue(0);
  const viewport = useSharedValue({y: 0, height: 0});
  const layout = useDerivedValue(() => layoutFor(order.value, heights.value, gap));
  const state = useMemo(() => ({
    activeKey, phase, order, original, heights, dragTop, fingerY, grabOffset,
    scrollOffset, containerTop, viewport, layout, gap,
  }), [activeKey, phase, order, original, heights, dragTop, fingerY, grabOffset,
    scrollOffset, containerTop, viewport, layout, gap]);

  useLayoutEffect(() => {
    cancelAnimation(dragTop);
    phase.value = 0;
    activeKey.value = null;
    order.value = keys;
    original.value = keys;
    changeDragging(false);
  }, [keys, activeKey, dragTop, order, original, phase, changeDragging]);
  useEffect(() => () => cancelAnimation(dragTop), [dragTop]);

  const onScroll = useAnimatedScrollHandler(event => {
    scrollOffset.value = event.contentOffset.y;
    if (phase.value === 1) {
      updateDrag(state);
    }
  });
  const onContainerLayout = useCallback(event => {
    containerTop.value = event.nativeEvent.layout.y;
  }, [containerTop]);
  const onContentSizeChange = useCallback((width, height) => {
    contentHeight.value = height;
  }, [contentHeight]);
  const frame = useFrameCallback(info => {
    if (phase.value !== 1) {
      return;
    }
    const speed = edgeVelocity(
      fingerY.value - viewport.value.y, viewport.value.height - bottomInset,
    );
    const next = Math.max(0, Math.min(
      Math.max(0, contentHeight.value - viewport.value.height),
      scrollOffset.value + speed * Math.min(info.timeSincePreviousFrame || 16, 32) / 1000,
    ));
    if (next !== scrollOffset.value) {
      scrollOffset.value = next;
      scrollTo(scrollRef, 0, next, false);
      updateDrag(state);
    }
  }, false);
  useEffect(() => {
    frame.setActive(dragging);
    return () => frame.setActive(false);
  }, [dragging, frame]);

  const containerStyle = useAnimatedStyle(() => ({height: layout.value.height}));
  useAnimatedReaction(
    () => ({key: activeKey.value, top: layout.value.tops[activeKey.value] || 0}),
    (next, previous) => {
      if (next.key === null) {
        cancelAnimation(placeholderTop);
      } else if (next.key !== previous?.key) {
        // A new drag starts at its own row, never at the previous placeholder position.
        placeholderTop.value = next.top;
      } else if (next.top !== previous.top) {
        placeholderTop.value = withSpring(next.top, SPRING);
      }
    },
  );
  const placeholderStyle = useAnimatedStyle(() => ({
    opacity: activeKey.value === null ? 0 : 1,
    height: heights.value[activeKey.value] || 0,
    transform: [{translateY: placeholderTop.value}],
  }));
  const controller = useMemo(() => ({state, scrollRef, scrollGesture, changeDragging, onDrop}),
    [state, scrollRef, scrollGesture, changeDragging, onDrop]);

  return [scrollRef, scrollGesture, controller, onScroll, onContainerLayout,
    onContentSizeChange, containerStyle, placeholderStyle, dragging];
}

export function useSortableItem(controller, key) {
  const {state, scrollRef, scrollGesture, changeDragging, onDrop} = controller;
  const y = useSharedValue(0);
  const enabled = useDerivedValue(() => state.layout.value.ready &&
    (state.phase.value === 0 || (state.phase.value === 1 && state.activeKey.value === key)));
  const lift = useDerivedValue(() => withTiming(state.activeKey.value === key ? 1 : 0, {duration: 160}));

  useAnimatedReaction(
    () => ({ready: state.layout.value.ready, top: state.layout.value.tops[key] || 0}),
    (next, previous) => {
      if (next.ready) {
        y.value = previous?.ready ? withSpring(next.top, SPRING) : next.top;
      }
    },
  );
  const onLayout = useCallback(event => {
    const height = event.nativeEvent.layout.height;
    state.heights.modify(current => {
      'worklet';
      return current[key] === height ? current : {...current, [key]: height};
    }, false);
  }, [key, state]);
  const config = useMemo(() => ({
    enabled,
    block: scrollGesture,
    minDistance: 0,
    maxPointers: 1,
    onActivate: event => {
      'worklet';
      const bounds = measure(scrollRef);
      if (!bounds) {
        return;
      }
      state.viewport.value = {y: bounds.pageY, height: bounds.height};
      state.original.value = state.order.value;
      state.dragTop.value = state.layout.value.tops[key];
      state.fingerY.value = event.absoluteY;
      state.grabOffset.value = event.absoluteY - bounds.pageY + state.scrollOffset.value -
        state.containerTop.value - state.dragTop.value;
      state.activeKey.value = key;
      state.phase.value = 1;
      scheduleOnRN(changeDragging, true);
    },
    onUpdate: event => {
      'worklet';
      if (state.activeKey.value === key && state.phase.value === 1) {
        state.fingerY.value = event.absoluteY;
        updateDrag(state);
      }
    },
    onFinalize: event => {
      'worklet';
      if (state.activeKey.value !== key || state.phase.value !== 1) {
        return;
      }
      state.phase.value = 2;
      const finalOrder = event.canceled ? state.original.value : state.order.value;
      const changed = finalOrder.some((id, index) => id !== state.original.value[index]);
      state.order.value = finalOrder;
      const target = layoutFor(finalOrder, state.heights.value, state.gap).tops[key];
      const complete = finished => {
        if (finished) {
          y.value = target;
          state.activeKey.value = null;
          state.phase.value = 0;
          scheduleOnRN(changeDragging, false);
          if (changed) {
            scheduleOnRN(onDrop, finalOrder);
          }
        }
      };
      if (Math.abs(state.dragTop.value - target) < 0.5) {
        state.dragTop.value = target;
        complete(true);
      } else {
        state.dragTop.value = withSpring(target, SPRING, complete);
      }
    },
  }), [enabled, key, onDrop, scrollGesture, scrollRef, changeDragging, state, y]);
  const gesture = usePanGesture(config);
  const animatedStyle = useAnimatedStyle(() => ({
    opacity: state.layout.value.ready ? 1 : 0,
    zIndex: state.activeKey.value === key ? 2 : 1,
    transform: [{translateY: state.activeKey.value === key ? state.dragTop.value : y.value}],
    shadowOpacity: lift.value * 0.22,
    shadowRadius: lift.value * 12,
    elevation: lift.value * 8,
  }));
  return [gesture, animatedStyle, onLayout];
}
