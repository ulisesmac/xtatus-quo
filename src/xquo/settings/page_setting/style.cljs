(ns xquo.settings.page-setting.style
  (:require [react-native.utils :refer [defstyle style]]
            [xquo.foundations.colors :as colors]))

(defstyle container
  {:flex-direction     :row
   :align-items        :center
   :padding-horizontal 11
   :padding-vertical   12
   :border-width       1
   :border-radius      16
   :gap                12})

(defn surface [{:keys [dark-theme?]} blur? disabled?]
  (let [background (cond
                     (and dark-theme? blur?) :color/white-5
                     dark-theme?             :color/neutral-90
                     :else                   :color/neutral-2.5)
        border     (cond
                     (and dark-theme? blur?) :color/white-10
                     dark-theme?             :color/neutral-80
                     :else                   :color/neutral-10)]
    (style {:background-color (colors/get-color background)
            :border-color     (colors/get-color border)
            :opacity          (if disabled? 0.3 1)})))

(defn label [{:keys [dark-theme?]}]
  (style {:color                (colors/get-color (if dark-theme? :color/white-100 :color/neutral-100))
          :line-height          22
          :include-font-padding false
          :flex                 1
          :min-width            0}))

(defstyle toggle-base
  {:opacity 1})

(defn toggle [{:keys [dark-theme? color]} blur? selected?]
  (when (and dark-theme? blur? selected?)
    (style {:background-color (colors/get-color color 60)})))
