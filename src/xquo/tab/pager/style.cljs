(ns xquo.tab.pager.style
  (:require [react-native.reanimated.core :as rnr]
            [react-native.utils :refer [defstyle style]]))

(def ^:private tab-transition-easing (rnr/cubic-bezier 0.25 0.1 0.25 1))
(def ^:private tab-transition-duration "300ms")

(defstyle root-with-content
  {:flex 1 :width "100%"})

(defstyle content-root
  {:flex     1
   :width    "100%"
   :overflow :hidden})

(defstyle content-track
  {:flex           1
   :flex-direction :row})

(defn content-track-layout [content-count]
  (style {:width (str (* 100 content-count) "%")}))

(defstyle content-page
  {:flex        1
   :width       "100%"
   :flex-shrink 0})

(defn content-track-state [active-index content-count]
  (style {:transform                  [{:translate-x (str (* (/ -100 content-count) active-index) "%")}]
          :transition-property        "transform"
          :transition-duration        tab-transition-duration
          :transition-timing-function tab-transition-easing}))

(defn content-track-animated-state [translate-x]
  (style {:transform [{:translate-x translate-x}]}))

