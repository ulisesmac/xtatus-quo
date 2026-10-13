(ns xquo.settings.sort-item.style
  (:require [react-native.utils :refer [defstyle style]]
            [xquo.foundations.colors :as colors]))

(defstyle container
  {:flex-direction   :row
   :align-items      :center
   :padding-left     16
   :padding-right    12
   :padding-vertical 12
   :border-radius    12
   :gap              12})

(defstyle actions
  {:flex-direction :row
   :align-items    :center
   :gap            8})

(defn label [{:keys [dark-theme?]}]
  (style {:color                (colors/get-color (if dark-theme? :color/white-100 :color/neutral-100))
          :line-height          22
          :include-font-padding false
          :flex                 1
          :min-width            0}))
