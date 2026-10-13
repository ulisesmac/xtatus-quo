(ns xquo.settings.section-label.style
  (:require [react-native.utils :refer [defstyle style]]
            [xquo.foundations.colors :as colors]))

(defstyle container
  {:gap 2})

(defstyle row
  {:flex-direction :row
   :align-items    :center
   :gap            12})

(defstyle label
  {:flex      1
   :min-width 0})

(defn text-style [{:keys [dark-theme?]} blur? description? counter?]
  (let [token (cond
                (and dark-theme? blur?)    :color/white-40
                (and dark-theme? counter?) :color/neutral-50
                dark-theme?                :color/neutral-40
                counter?                   :color/neutral-40
                :else                      :color/neutral-50)]
    (style {:color                (colors/get-color token)
            :line-height          (if description? 22 18)
            :include-font-padding false})))
