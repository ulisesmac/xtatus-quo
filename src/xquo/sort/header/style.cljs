(ns xquo.sort.header.style
  (:require [react-native.utils :refer [defstyle style]]
            [xquo.foundations.colors :as colors]))

(defstyle container
  {:width              "100%"
   :min-height         36
   :padding-top        4
   :padding-bottom     8
   :padding-horizontal 20
   :flex-direction     :row
   :align-items        :center
   :gap                4})

(defstyle title
  {:flex           1
   :min-width      0
   :min-height     24
   :flex-direction :row
   :align-items    :center
   :gap            4})

(defn foreground [theme]
  (colors/themed theme :color/neutral-40 :color/neutral-50))

(defn label [theme]
  (style {:flex-shrink          1
          :line-height          18
          :include-font-padding false
          :color                (foreground theme)}))

(defstyle arrow
  {:flex-shrink 0})
