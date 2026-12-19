(ns xquo.tag.view
  (:require [applied-science.js-interop :as j]
            [react-native.react.core :as react]
            [react-native.utils :as rn.utils]
            [xquo.components.button.style :as button-style]
            [xquo.components.icon.view :as icon]
            [xquo.components.text.view :as text]
            [xquo.context :as context]
            [xquo.foundations.colors :as colors]
            [xquo.foundations.typography :as typography]
            [xquo.tag.media :as media]
            [xquo.tag.style :as styles]))

(defn- cap-path [size shape width radius inset left]
  (if (= shape :rounded)
    (str "M" left " " (- inset) "H0"
         "A" (+ width inset) " " (+ (/ size 2) inset) " 0 0 1 " (+ width inset) " " (/ size 2)
         "A" (+ width inset) " " (+ (/ size 2) inset) " 0 0 1 0 " (+ size inset)
         "H" left "Z")
    (str "M" left " " (- inset) "H" (- width radius)
         "A" (+ radius inset) " " (+ radius inset) " 0 0 1 " (+ width inset) " " radius
         "V" (- size radius)
         "A" (+ radius inset) " " (+ radius inset) " 0 0 1 " (- width radius) " " (+ size inset)
         "H" left "Z")))

(defn- badge-background [{:keys [size shape fill border outline? border-inset border-overlap]}]
  (let [width       (get styles/badge-cap-width size)
        radius      (get (if (pos? border-inset) styles/radius styles/badge-radius) size)
        path        (cap-path size shape width radius 0 0)
        border-left (- border-overlap)
        center-x    (- width (if (= size 24) 2 4))
        center-y    (if (= size 24) 2 4)
        fill-radius (if (= shape :rounded) 7.75 8)]
    [:rn/view {:pointer-events :none :style styles/badge-background}
     [:rn/view {:style (styles/badge-body-clip width border-inset outline?)}
      [:rn/view {:style (styles/badge-body size shape width fill border outline? border-inset)}]]
     [:svg/svg {:width    (+ width 2)
                :height   (+ size 2)
                :view-box (str "-1 -1 " (+ width 2) " " (+ size 2))
                :style    (styles/badge-cap border-inset)}
      [:svg/defs
       [:svg/mask {:id         "tag-badge-fill"
                   :x          -1
                   :y          -1
                   :width      (+ width 2)
                   :height     (+ size 2)
                   :mask-units :userSpaceOnUse}
        [:svg/rect {:x      -1
                    :y      -1
                    :width  (+ width 2)
                    :height (+ size 2)
                    :fill   :white}]
        [:svg/circle {:cx center-x :cy center-y :r fill-radius :fill :black}]]
       [:svg/mask {:id         "tag-badge-border"
                   :x          -1
                   :y          -1
                   :width      (+ width 2)
                   :height     (+ size 2)
                   :mask-units :userSpaceOnUse}
        [:svg/rect {:x      -1
                    :y      -1
                    :width  (+ width 2)
                    :height (+ size 2)
                    :fill   :white}]
        [:svg/circle {:cx center-x :cy center-y :r 8 :fill :black}]]]
      [:svg/path {:d path :fill fill :mask "url(#tag-badge-fill)"}]
      (when outline?
        [:svg/path {:d         (str (cap-path size shape width radius (- 1 border-inset) border-left)
                                    (cap-path size shape width radius (- border-inset) border-left))
                    :fill      border
                    :fill-rule :evenodd
                    :mask      "url(#tag-badge-border)"}])]]))

(defn- render-tag
  [{:keys [size variant shape content left right badge label-props gap color selected? disabled? blur?
           on-press-in on-press-out on-layout]
    :or   {size 24 shape :rounded}
    :as   props}
   label
   theme-color
   pressable?
   pressed?]
  (let [color                                  (or color (:color theme-color))
        count?                                 (= (:type content) :count)
        small-label?                           (and (<= size 20) (not= (:type content) :avatar))
        variant                                (or variant (when count? :filled) :outline)
        component                              (if pressable? :animated/pressable :rn/view)
        pressed?                               (and pressable? pressed? (not disabled?))
        fill                                   (styles/fill theme-color blur? variant color
                                                            (or (and count? (not blur?))
                                                                (and (= (:type content) :groups) blur?)))
        border                                 (styles/border-color theme-color blur? variant color selected? pressed?)
        outlined?                              (or (= variant :outline) (and (= variant :tinted) (= shape :squircle)))
        border-inset                           (if outlined? 1 0)
        badge-outline?                         (when badge (or selected? (:outline? badge) outlined?))
        badge-border                           (when badge
                                                 (if (and (:outline? badge) (not selected?))
                                                   (colors/get-color (:color badge color) (if (:dark-theme? theme-color) 60 50))
                                                   border))
        secondary-color                        (styles/secondary theme-color blur?)
        foreground                             (if (and blur? (or count? small-label? (and (= variant :tinted) (= color :color/neutral))))
                                                 secondary-color
                                                 (styles/foreground theme-color variant color small-label? count?))
        font                                   (:font label-props (if count? (styles/count-font size) (styles/font size)))
        height                                 (min size (js/Math.round (j/get (typography/get-style font) :lineHeight)))
        left-seq                               (seq left)
        right-seq                              (seq right)
        options                                (when (or left-seq right-seq (and content (not count?)))
                                                 {:theme-color theme-color
                                                  :blur?       blur?
                                                  :foreground  secondary-color
                                                  :icon-color  secondary-color
                                                  :icon-size   (styles/icon-size size)
                                                  :media-size  (if (= variant :outline) (styles/more-size size) (styles/media-size size))
                                                  :shape       shape
                                                  :font        font
                                                  :line-height height
                                                  :tag-size    size})]
    [component (cond-> props
                 :always (dissoc :size :variant :shape :content :left :right :badge :label-props :gap :color
                                 :selected? :disabled? :blur? :on-press-in :on-press-out)
                 :always (assoc :pointer-events (if disabled? :none (:pointer-events props :auto))
                                :on-layout on-layout
                                :style (rn.utils/add-styles styles/root
                                                            (styles/layout size shape variant content label left-seq right-seq badge gap)
                                                            (styles/state (if badge "transparent" fill) disabled?)
                                                            (styles/border variant shape (if badge "transparent" border))
                                                            (when pressable?
                                                              (if pressed?
                                                                button-style/pressable-pressed-state-style
                                                                button-style/pressable-default-state-style))
                                                            (:style props)))
                 pressable? (assoc :disabled disabled?
                                   :on-press-in on-press-in
                                   :on-press-out on-press-out))
     (when badge
       [badge-background {:size           size
                          :shape          shape
                          :fill           fill
                          :border         badge-border
                          :outline?       badge-outline?
                          :border-inset   border-inset
                          :border-overlap (if (or selected? (:outline? badge)) 1 0)}])
     (when (and (not badge) (or (and selected? (= variant :filled)) (and (= variant :tinted) (= shape :rounded))))
       [:rn/view {:pointer-events :none
                  :style          (styles/outline size shape border true true)}])
     (when left-seq
       (into [:<>]
             (map (fn [entry] [media/view entry options]))
             left-seq))
     (when (and content (not count?)) [media/view content options])
     (when count?
       (if-let [value (:value content)]
         [text/text {:font font :number-of-lines 1 :style (styles/text-style foreground height)} (str "+" value)]
         [icon/view {:name :icon/options :size (styles/more-size size) :color foreground}]))
     (cond
       right-seq
       (into [:rn/view {:style styles/label-group}
              (when label
                (if (or (string? label) (number? label))
                  [text/text (assoc label-props
                                    :font font
                                    :number-of-lines (:number-of-lines label-props 1)
                                    :style (rn.utils/add-styles styles/label (styles/text-style foreground height) (:style label-props)))
                   label]
                  label))]
             (map (fn [entry] [media/view entry (assoc options :foreground foreground)]))
             right-seq)

       label
       (if (or (string? label) (number? label))
         [text/text (assoc label-props
                           :font font
                           :number-of-lines (:number-of-lines label-props 1)
                           :style (rn.utils/add-styles styles/label (styles/text-style foreground height) (:style label-props)))
          label]
         label))
     (when badge
       [:rn/view {:pointer-events :none :style [styles/badge (styles/badge-position size border-inset)]}
        [icon/view (assoc (:icon badge) :size (get-in badge [:icon :size] 20))]])]))

(defn- pressable-tag [{:keys [on-press-in on-press-out] :as props} label theme-color]
  (let [[pressed? set-pressed!] (react/use-state false)
        press-in!               (react/use-callback (fn [event]
                                                      (set-pressed! true)
                                                      (when on-press-in (on-press-in event)))
                                                    [on-press-in])
        press-out!              (react/use-callback (fn [event]
                                                      (set-pressed! false)
                                                      (when on-press-out (on-press-out event)))
                                                    [on-press-out])]
    (render-tag (assoc props :on-press-in press-in! :on-press-out press-out!) label theme-color true pressed?)))

(defn tag
  ([props] (tag props nil))
  ([props label]
   (let [theme-color (context/use-theme-color)]
     (if (or (:on-press props) (:on-long-press props))
       [pressable-tag props label theme-color]
       (render-tag props label theme-color false false)))))
