(ns xquo.selectors.button.style
  (:require [react-native.utils :refer [defstyle style]]
            [xquo.foundations.colors :as colors]))

(defn container [theme]
  (style {:height           32
          :max-width        "100%"
          :border-radius    10
          :padding-left     8
          :padding-right    12
          :padding-top      5
          :padding-bottom   5
          :background-color (colors/themed theme :color/neutral-5 :color/neutral-90)}))

(defstyle content
  {:flex-direction :row
   :align-items    :center
   :flex-shrink    1
   :min-width      0
   :gap            8})

(defstyle label
  {:line-height          22
   :include-font-padding false
   :flex-shrink          1})
