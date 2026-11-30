(ns xquo.preview-list.style
  (:require [react-native.utils :refer [defstyle style]]
            [xquo.foundations.colors :as colors]
            [xquo.preview-list.geometry :as geometry]))

(defn container [width size]
  (style {:width width :height size :flex-shrink 0}))

(defn position [index step size]
  (style {:position :absolute :top 0 :left (* index step) :width size :height size}))

(defn frame [size shape]
  (style {:width size :height size :border-radius (geometry/radius size shape) :overflow :hidden}))

(defstyle small-avatar
  {:width     16
   :height    16
   :margin    -1
   :transform [{:scale 0.875}]})

(defn more-color [{:keys [theme]} blur?]
  (if blur?
    (colors/themed theme :color/neutral-80-70 :color/white-70)
    (colors/themed theme :color/neutral-50 :color/neutral-40)))

(defn more [theme-color blur? size shape width]
  (let [{:keys [theme]} theme-color
        background      (if blur?
                          (colors/themed theme :color/neutral-80-5 :color/white-5)
                          (colors/themed theme :color/neutral-20 :color/neutral-90))]
    (style {:width            width
            :height           size
            :border-radius    (geometry/radius size shape)
            :align-items      :center
            :justify-content  :center
            :background-color background})))

(defn more-text [size width color]
  (style {:width                (- width 2)
          :height               size
          :line-height          size
          :text-align           :center
          :text-align-vertical  :center
          :align-self           :flex-start
          :include-font-padding false
          :color                color}))
