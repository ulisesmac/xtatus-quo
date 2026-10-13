(ns xquo.demo.index.style
  (:require [react-native.utils :refer [defstyle style]]
            [xquo.foundations.colors :as colors]))

(defn root [theme]
  (style {:flex             1
          :background-color (colors/themed theme :color/white-100 :color/neutral-95)}))

(defstyle scroll
  {:flex 1})

(defn content [header-height bottom left right]
  (style {:padding-top    header-height
          :padding-bottom (+ bottom 20)
          :padding-left   left
          :padding-right  right}))

(defn header [top left right]
  (style {:position      :absolute
          :top           0
          :left          0
          :right         0
          :padding-top   top
          :padding-left  left
          :padding-right right}))

(defn backdrop [theme]
  (style {:position         :absolute
          :top              0
          :right            0
          :bottom           0
          :left             0
          :background-color (colors/themed theme :color/white-70 :color/neutral-95-70)}))

(defstyle grouped-item
  {:border-radius 0})
