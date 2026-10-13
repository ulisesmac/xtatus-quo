(ns xquo.progress-bar.style
  (:require [react-native.utils :refer [defstyle style]]
            [xquo.foundations.colors :as colors]))

(defstyle container
  {:width         160
   :max-width     "100%"
   :height        12
   :border-radius 3
   :overflow      :hidden})

(defn track [{:keys [dark-theme?]}]
  (style {:position         :absolute
          :top              0
          :right            0
          :bottom           0
          :left             0
          :border-radius    3
          :border-width     1
          :border-color     (colors/get-color (if dark-theme? :color/neutral-70 :color/neutral-80-5))
          :background-color (colors/get-color (if dark-theme? :color/neutral-80 :color/neutral-5))}))

(defn fill [{:keys [dark-theme?]} color progress]
  (style {:position         :absolute
          :top              0
          :left             0
          :height           "100%"
          :width            (str (* progress 100) "%")
          :border-radius    3
          :border-width     1
          :border-color     (colors/get-color (if dark-theme? :color/white-5 :color/neutral-80-5))
          :background-color (colors/get-color color (if dark-theme? 60 50))}))
