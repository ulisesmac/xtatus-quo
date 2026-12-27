(ns xquo.tab.segmented.style
  (:require [react-native.utils :refer [defstyle style]]
            [xquo.tab.style :as tab]))

(def gap {24 0 32 2})

(defstyle root
  {:width "100%" :padding-horizontal 20 :padding-vertical 8})

(defn track [theme-color size type blur?]
  (style {:height           size
          :border-radius    (tab/radius size)
          :padding          2
          :flex-direction   :row
          :gap              (gap size)
          :background-color (tab/fill theme-color type blur? nil)}))

(defstyle item
  {:flex 1 :min-width 0 :background-color :transparent})

(defstyle indicator-frame
  {:position :absolute :left 2 :right 2 :top 2 :bottom 2 :overflow :hidden})

(defn indicator [theme-color size type blur? width offset]
  (style {:width            width
          :height           "100%"
          :overflow         :hidden
          :border-radius    (tab/radius (- size 4))
          :background-color (tab/fill theme-color type blur? true)
          :transform        [{:translate-x offset}]}))

(defn selected-row [width gap offset]
  (style {:width          width
          :flex-direction :row
          :gap            gap
          :transform      [{:translate-x offset}]}))
