(ns xquo.components.emoji-picker.style
  (:require [react-native.core :as rn]
            [react-native.utils :refer [defstyle style]]
            [xquo.foundations.colors :as colors]))

(defstyle root
  {:flex 1})

(def header-height (+ 20 32 12))

(defstyle search-input-container
  {:padding-horizontal 20
   :padding-top        20
   :padding-bottom     12
   :height             header-height})

(defstyle list-under-header
  {:padding-top header-height})

(defn backdrop [theme bottom]
  (style {:position         :absolute
          :top              0
          :left             0
          :right            0
          :bottom           (- bottom)
          :background-color (colors/themed theme :color/white-70 :color/neutral-95-70)}))

(defn sheet-region-background [{:keys [theme dark-theme?]}]
  (style {:background-color (cond
                              (and rn/ios? dark-theme?)
                              (colors/get-color :color/neutral-95-40)

                              rn/ios?
                              (colors/get-color :color/white-70)

                              :else
                              (colors/themed theme :color/white-95 :color/neutral-95-95))}))

(def cell-gap 18.5)
(def row-inset 20)

(defstyle emoji-row
  {:flex-direction     :row
   :column-gap         cell-gap
   :justify-content    :flex-start
   :padding-vertical   8
   :padding-horizontal row-inset})

(defn native-row [height]
  (style {:height height :margin-horizontal row-inset}))

(defstyle emoji-pressable-base
  {:justify-content :center
   :align-items     :center})

(defn emoji-pressable-size [size]
  (style {:width  size
          :height size}))

(defstyle emoji-text
  {:font-size            50
   :include-font-padding false})

(defn android-emoji [size]
  (style {:width                size
          :height               size
          :font-size            (min 50 (* size 0.8))
          :text-align           :center
          :text-align-vertical  :center
          :include-font-padding false}))

(defstyle list-root
  {:flex 1})

(defstyle category-footer-container
  {:flex-direction     :row
   :align-items        :center
   :justify-content    :space-between
   :padding-horizontal 20
   :padding-vertical   12})
