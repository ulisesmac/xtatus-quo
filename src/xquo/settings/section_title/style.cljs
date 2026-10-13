(ns xquo.settings.section-title.style
  (:require [react-native.utils :refer [defstyle style]]
            [xquo.foundations.colors :as colors]))

(defstyle container
  {:flex-direction     :row
   :align-items        :center
   :padding-horizontal 20
   :padding-top        8
   :gap                12})

(defstyle content
  {:flex-direction :row
   :align-items    :center
   :flex           1
   :min-width      0
   :gap            4})

(defn label [{:keys [dark-theme?]}]
  (style {:color                (colors/get-color (if dark-theme? :color/white-100 :color/black))
          :line-height          22
          :include-font-padding false
          :flex-shrink          1}))

(defn icon-color [{:keys [dark-theme?]}]
  (colors/get-color (if dark-theme? :color/neutral-40 :color/neutral-50)))
