(ns xquo.settings.category.style
  (:require [react-native.utils :refer [defstyle style]]
            [xquo.foundations.colors :as colors]))

(defstyle container
  {:padding-horizontal 20
   :padding-top        12
   :padding-bottom     8
   :gap                12})

(defstyle grouped
  {:align-self    :stretch
   :border-radius 16
   :overflow      :hidden})

(defstyle separated
  {:align-self :stretch
   :gap        4})

(defn surface [{:keys [dark-theme?]} blur?]
  (let [token (cond
                (and dark-theme? blur?) :color/white-5
                dark-theme?             :color/neutral-95
                :else                   :color/white-100)]
    (style {:background-color (colors/get-color token)})))

(defn divider [{:keys [dark-theme?]} blur?]
  (let [token (cond
                (and dark-theme? blur?) :color/white-5
                dark-theme?             :color/neutral-80
                :else                   :color/neutral-10)]
    (style {:height           1
            :background-color (colors/get-color token)})))

(defn border [{:keys [dark-theme?]}]
  (style {:position      :absolute
          :top           0
          :right         0
          :bottom        0
          :left          0
          :border-radius 16
          :border-width  1
          :border-color  (colors/get-color (if dark-theme? :color/neutral-80 :color/neutral-10))}))
