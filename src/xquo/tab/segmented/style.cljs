(ns xquo.tab.segmented.style
  (:require [react-native.utils :as rn.utils :refer [defstyle style]]
            [xquo.foundations.animations :as animations]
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

(defn indicator-frame [size]
  (style {:position :absolute :left 2 :right 2 :top 2 :bottom 2 :flex-direction :row :gap (gap size)}))

(defstyle slot
  {:flex 1 :min-width 0})

(defn indicator [theme-color size type blur? index position]
  (let [{:keys [translate-x gap-translate-x]} position]
    (rn.utils/add-styles (style {:width            "100%"
                                 :height           "100%"
                                 :border-radius    (tab/radius (- size 4))
                                 :background-color (tab/fill theme-color type blur? true)})
                         (if position
                           (style {:transform [{:translate-x translate-x} {:translate-x gap-translate-x}]})
                           (style {:transform                  [{:translate-x (str (* 100 index) "%")}
                                                                {:translate-x (* (gap size) index)}]
                                   :transition-property        :transform
                                   :transition-duration        (:toggle-duration animations/state-change)
                                   :transition-timing-function (:transition-timing-function animations/state-change)})))))
