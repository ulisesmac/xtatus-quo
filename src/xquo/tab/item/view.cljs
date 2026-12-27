(ns xquo.tab.item.view
  (:require [applied-science.js-interop :as j]
            [react-native.react.core :as react]
            [react-native.utils :as rn.utils :refer [style]]
            [xquo.components.avatar.view :as avatar]
            [xquo.components.button.style :as button-style]
            [xquo.components.counter.view :as counter]
            [xquo.components.icon.view :as icon]
            [xquo.components.text.view :as text]
            [xquo.context :as context]
            [xquo.foundations.colors :as colors]
            [xquo.tab.style :as styles]))

(defn- content-view [{:keys [content size label selected? disabled? theme-color blur?]}]
  (case (:type content)
    :avatar
    (let [{avatar-size  :size
           avatar-blur? :blur?
           :or          {avatar-size  (styles/avatar-size size)
                         avatar-blur? blur?}
           :as          props} (:avatar content)]
      [avatar/avatar (cond-> props
                       :always (assoc :size  avatar-size
                                      :blur? avatar-blur?)
                       disabled? (dissoc :on-press))])
    :icon
    (let [{props :icon} content
          edge          (cond
                          (and (= size 28) (nil? label)) 20
                          :else (styles/icon-size size))]
      [icon/view (assoc props
                        :size (:size props edge)
                        :color (:color props (styles/icon-color theme-color size blur? selected?)))])
    :emoji [:rn/text {:style (styles/emoji size)} (:text content)]
    :image
    (let [{:keys [source url resize-mode style]
           :or   {resize-mode :contain}
           :as   props}                         (:image content)]
      [:rn/image (-> props
                     (dissoc :url)
                     (assoc :source (or source {:uri url})
                            :resize-mode resize-mode
                            :style (rn.utils/add-styles (styles/image size) style)))])
    :custom (:view content)
    nil))

(defn- background [{:keys [width size fill]}]
  [:svg/svg {:width width :height size :style styles/absolute :pointer-events :none}
   [:svg/defs
    [:svg/mask {:id "tab-notification"}
     [:svg/rect {:width width :height size :fill :white}]
     [:svg/circle {:cx (- width 2) :cy 2 :r 5 :fill :black}]]]
   [:svg/rect {:width width :height size :rx (styles/radius size) :fill fill :mask "url(#tab-notification)"}]])

(defn item
  ([props] (item props nil))
  ([{:keys [size type content counter selected? disabled? blur? notification? color label-props
            on-press-in on-press-out on-layout]
     :or   {size 32 type :grey}
     :as   props} label]
   (let [{accent :color :as theme-color} (context/use-theme-color)
         [pressed? set-pressed!]         (react/use-state false)
         [width set-width!]              (react/use-state 0)
         segmented?                      (#{20 28} size)
         fill                            (cond
                                           (and segmented? blur? (not selected?)) "transparent"
                                           ;; Figma's Grey/32 text-only disabled fixture uses Neutral70.
                                           (and disabled? (not selected?) (= type :grey) (= size 32)
                                                (:dark-theme? theme-color) (not blur?)
                                                (not content) (not counter) (not notification?))
                                           (colors/get-color :color/neutral-70)
                                           :else (styles/fill theme-color type blur? selected?))
         press-in!                       (react/use-callback (fn [event]
                                                               (set-pressed! true)
                                                               (when on-press-in (on-press-in event)))
                                                             [on-press-in])
         press-out!                      (react/use-callback (fn [event]
                                                               (set-pressed! false)
                                                               (when on-press-out (on-press-out event)))
                                                             [on-press-out])
         layout!                         (react/use-callback (fn [event]
                                                               (when notification? (set-width! (j/get-in event [:nativeEvent :layout :width])))
                                                               (when on-layout (on-layout event)))
                                                             [notification? on-layout])]
     [:animated/pressable (-> props
                              (dissoc :size :type :content :counter :selected? :disabled? :blur? :notification? :color :label-props)
                              (assoc :disabled disabled?
                                     :on-layout layout!
                                     :on-press-in press-in!
                                     :on-press-out press-out!
                                     :style (rn.utils/add-styles (styles/item theme-color type size content label counter selected? disabled?)
                                                                 (style {:background-color (if notification? "transparent" fill)})
                                                                 (if (and pressed? (not disabled?))
                                                                   button-style/pressable-pressed-state-style
                                                                   button-style/pressable-default-state-style)
                                                                 (:style props))))
      (when (and notification? (pos? width))
        [background {:width width :size size :fill fill}])
      (when content
        [content-view {:content     content
                       :size        size
                       :label       label
                       :selected?   selected?
                       :disabled?   disabled?
                       :theme-color theme-color
                       :blur?       blur?}])
      (when label
        [text/text (assoc label-props
                          :font (:font label-props (styles/font size))
                          :number-of-lines (:number-of-lines label-props 1)
                          :style (rn.utils/add-styles (styles/label theme-color size selected?) (:style label-props)))
         label])
      (when counter
        [context/provider {:theme (when selected? :theme/dark)}
         [counter/counter (-> counter
                              (dissoc :value)
                              (assoc :type (:type counter (if (and selected? (>= size 28)) :grey :secondary))
                                     :blur? (:blur? counter (or selected? blur?))))
          (:value counter)]])
      (when notification?
        [:rn/view {:pointer-events :none
                   :style          [styles/notification (style {:background-color (colors/get-color (or color accent) 50)})]}])])))
