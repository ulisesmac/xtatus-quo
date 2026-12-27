(ns xquo.tab.style
  (:require [react-native.utils :refer [defstyle style]]
            [xquo.foundations.colors :as colors]))

(def font {20 :font/medium-11 24 :font/medium-13 28 :font/medium-15 32 :font/medium-15})
(def radius {20 6 24 8 28 8 32 10})
(def text-height {20 16 24 18 28 22 32 22})
(def media-size {20 12 24 12 28 20 32 20})
(def avatar-size {20 16 24 16 28 20 32 20})
(def icon-size {20 16 24 12 28 16 32 20})
(def emoji-size {20 11 24 11 28 15 32 15})

(defn fill [{:keys [dark-theme?]} type blur? selected?]
  (colors/get-color
   (cond
     (and selected? blur? dark-theme?) :color/white-20
     (and selected? blur?) :color/neutral-80-60
     (and selected? dark-theme?) :color/neutral-60
     selected? :color/neutral-50
     (and blur? dark-theme?) :color/white-5
     blur? :color/neutral-80-5
     (and (= type :dark-grey) dark-theme?) :color/neutral-90
     (= type :dark-grey) :color/neutral-20
     dark-theme? :color/neutral-80
     :else :color/neutral-10)))

(defn foreground [{:keys [dark-theme?]} selected?]
  (colors/get-color (if (or dark-theme? selected?) :color/white-100 :color/neutral-100)))

(defn icon-color [{:keys [dark-theme?]} size blur? selected?]
  (colors/get-color (cond
                      selected? :color/white-100
                      (and blur? dark-theme? (#{24 32} size)) :color/white-70
                      (and blur? dark-theme?) :color/white-40
                      (and blur? (#{24 32} size)) :color/neutral-80-70
                      blur? :color/neutral-80-40
                      dark-theme? :color/neutral-40
                      :else :color/neutral-50)))

(defn item [{:keys [dark-theme? light-theme?]} type size content label counter? selected? disabled?]
  (style {:height          size
          :padding-left    (cond (<= size 24) 8 (and content label) 10 :else 12)
          :min-width       (when (and (= size 28) (= (:type content) :icon) (nil? label) light-theme?
                                      (or selected? disabled? (= type :dark-grey))) 51)
          :padding-right   (cond
                             (and counter? (= size 24)) 2
                             counter? 6
                             (<= size 24) 8
                             :else 12)
          :gap             (if (and counter? (= size 24)) 2 4)
          :border-radius   (radius size)
          :flex-direction  :row
          :align-items     :center
          :justify-content :center
          :opacity         (if (and disabled? (not (and dark-theme? (= size 20)))) 0.3 1)}))

(defn label [theme-color size selected?]
  (style {:color                (foreground theme-color selected?)
          :line-height          (text-height size)
          :include-font-padding false
          :text-align           :center
          :flex-shrink          1}))

(defn image [size]
  (style {:width (media-size size) :height (media-size size)}))

(defn emoji [size]
  (style {:font-size            (emoji-size size)
          :line-height          (media-size size)
          :width                (media-size size)
          :text-align           :center
          :include-font-padding false}))

(defstyle notification
  {:position :absolute :right -2 :top -2 :width 8 :height 8 :border-radius 4})

(defstyle absolute
  {:position :absolute :left 0 :top 0})

