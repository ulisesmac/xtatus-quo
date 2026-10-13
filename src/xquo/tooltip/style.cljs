(ns xquo.tooltip.style
  (:require [react-native.utils :refer [defstyle style]]
            [xquo.foundations.colors :as colors]))

(defstyle container
  {:align-self         :flex-start
   :max-width          "100%"
   :min-width          40
   :min-height         40
   :padding-horizontal 12
   :padding-vertical   8})

(defstyle background
  {:position :absolute
   :left     -20
   :top      -16})

(defn title [{:keys [dark-theme?]}]
  (style {:color                (colors/get-color (if dark-theme? :color/white-100 :color/neutral-100))
          :line-height          22
          :include-font-padding false}))

(defn description [{:keys [dark-theme?]}]
  (style {:color                (colors/get-color (if dark-theme? :color/neutral-40 :color/neutral-50))
          :line-height          18
          :include-font-padding false}))
