(ns xquo.navigation.bottom-nav.style
  (:require [react-native.reanimated.core :as rnr]
            [react-native.utils :refer [defstyle style]]
            [xquo.foundations.colors :as colors]))

(defn container [item-count]
  (style {:width          "100%"
          :max-width      (+ 16 (* 68 item-count))
          :align-self     :center
          :flex-direction :row
          :padding        8
          :border-radius  18
          :overflow       :hidden}))

(defstyle tab
  {:width      :auto
   :flex-grow  1
   :flex-basis 0
   :min-width  0})

(def ^:private cursor-easing (rnr/cubic-bezier 0.25 0.1 0.25 1))

(defstyle cursor
  {:position                   :absolute
   :left                       0
   :top                        0
   :border-radius              10
   :background-color           (colors/get-color :color/white-10)
   :transition-property        [:transform :width :height]
   :transition-duration        "360ms"
   :transition-timing-function cursor-easing})

(defn cursor-layout [{:keys [x y width height]}]
  (style {:width     width
          :height    height
          :transform [{:translate-x x} {:translate-y y}]}))

(defn backdrop [background-color]
  (style {:position         :absolute
          :top              0
          :right            0
          :bottom           0
          :left             0
          :border-radius    18
          :background-color (or background-color (colors/get-color :color/neutral-100-70))}))
