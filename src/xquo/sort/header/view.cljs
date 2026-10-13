(ns xquo.sort.header.view
  (:require [react-native.react.core :as react]
            [react-native.utils :as rn.utils]
            [xquo.components.button.style :as button-style]
            [xquo.components.button.view :as button]
            [xquo.components.icon.view :as icon]
            [xquo.components.text.view :as text]
            [xquo.context :as context]
            [xquo.sort.header.style :as style]))

(def ^:private direction-icons
  {:ascending :icon/arrow-top :descending :icon/arrow-down})

(defn- title [{:keys [label direction on-direction-change theme]}]
  (let [[pressed? set-pressed!] (react/use-state false)
        component              (if on-direction-change :animated/pressable :rn/view)
        next-direction         (if (= direction :ascending) :descending :ascending)
        feedback               (if pressed?
                                 button-style/pressable-pressed-state-style
                                 button-style/pressable-default-state-style)
        press-in!              (react/use-callback #(set-pressed! true) [])
        press-out!             (react/use-callback #(set-pressed! false) [])
        press!                 (react/use-callback #(on-direction-change next-direction)
                                                  [on-direction-change next-direction])]
    [component (cond-> {:style (rn.utils/add-styles style/title
                                                  (when on-direction-change feedback))}
                 on-direction-change (assoc :on-press     press!
                                            :on-press-in  press-in!
                                            :on-press-out press-out!))
     [text/text {:font            :font/regular-13
                 :number-of-lines 1
                 :ellipsize-mode  :tail
                 :style           (style/label theme)}
      label]
     (when direction
       [icon/view {:name  (direction-icons direction)
                   :size  16
                   :color (style/foreground theme)
                   :style style/arrow}])]))

(defn header [{:keys [label direction on-direction-change button]
              :or   {direction :ascending}
              :as   props}]
  (let [theme (context/use-theme)]
    [:rn/view (-> props
                  (dissoc :label :direction :on-direction-change :button)
                  (assoc :style (rn.utils/add-styles style/container (:style props))))
     [title {:label               label
             :direction           direction
             :on-direction-change on-direction-change
             :theme               theme}]
     (when button
       (let [{:keys [label type size icon]
              :or   {type :outline size 24 icon {:name :icon/advanced}}} button]
         [button/button (-> button
                            (dissoc :label)
                            (assoc :type type
                                   :size size
                                   :icon icon))
          label]))]))
