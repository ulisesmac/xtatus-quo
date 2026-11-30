(ns xquo.settings.item.style
  (:require [react-native.utils :refer [defstyle style]]
            [xquo.foundations.animations :as animations]
            [xquo.foundations.colors :as colors]))

(defstyle container
  {:overflow      :hidden
   :border-radius 12})

(defstyle grouped
  {:border-radius 0})

(defstyle column
  {:flex      1
   :min-width 0})

(defstyle title-row
  {:flex-direction :row
   :align-items    :center
   :gap            4})

(defstyle title
  {:flex-shrink 1})

(defstyle tags
  {:flex-direction :row
   :flex-wrap      :wrap
   :gap            6
   :margin-top     8})

(defstyle description
  {:flex-direction :row
   :align-items    :center
   :gap            4})

(defstyle status-description
  {:gap 6})

(defstyle shrink
  {:flex-shrink 1})

(defstyle image
  {:width 20 :height 20})

(defstyle emoji
  {:width                20
   :height               20
   :font-size            16
   :line-height          20
   :text-align           :center
   :include-font-padding false})

(defstyle color-slot
  {:width           20
   :height          20
   :align-items     :center
   :justify-content :center})

(defstyle inherited-disabled
  {:opacity 1})

(defn row [content-type description? tags?]
  (let [small-media? (#{:icon :image :emoji} content-type)
        vertical     (cond
                       (or description? tags?) 12
                       (= content-type :avatar) 8
                       :else                    12)
        bottom       (if (and tags? small-media?) 16 vertical)]
    (style {:flex-direction :row
            :align-items    (if tags? "flex-start" "center")
            :gap            12
            :min-height     48
            :padding-left   (if content-type 12 16)
            :padding-right  12
            :padding-top    vertical
            :padding-bottom bottom})))

(defn leading [content-type description? tags?]
  (let [top? (and (#{:icon :image :emoji} content-type) (or description? tags?))]
    (style {:align-self (when top? "flex-start")
            :margin-top (when top? 1)})))

(defn right [tags? action-type last-type]
  (style {:flex-direction :row
          :align-items    :center
          :flex-shrink    0
          :gap            (if (#{:text :custom} last-type) 6 4)
          :margin-top     (when (and tags? (not= action-type :button)) 1)}))

(defn foreground [{:keys [dark-theme?]}]
  (colors/get-color (if dark-theme? :color/white-100 :color/neutral-100)))

(defn secondary [{:keys [dark-theme?]} blur? pressed?]
  (colors/get-color (cond
                      (and dark-theme? blur? pressed?) :color/white-70
                      (and dark-theme? blur?)          :color/white-40
                      (and dark-theme? pressed?)       :color/neutral-20
                      dark-theme?                      :color/neutral-40
                      pressed?                         :color/neutral-70
                      :else                            :color/neutral-50)))

(defn icon-color [{:keys [dark-theme?]} blur? pressed?]
  (colors/get-color (cond
                      (and dark-theme? blur? pressed?) :color/white-100
                      (and dark-theme? blur?)          :color/white-70
                      (and dark-theme? pressed?)       :color/white-70
                      dark-theme?                      :color/neutral-40
                      pressed?                         :color/neutral-100
                      :else                            :color/neutral-50)))

(defn text-style [color line-height]
  (style {:color                color
          :line-height          line-height
          :include-font-padding false}))

(defstyle value
  {:max-width   120
   :flex-shrink 1
   :text-align  :right})

(defn dot [color size]
  (style {:width            size
          :height           size
          :border-radius    (/ size 2)
          :background-color color}))

(defn overlay-color [dark-theme? blur?]
  (let [token (cond
                (and dark-theme? blur?) :color/white-10
                dark-theme?             :color/white-5
                blur?                   :color/neutral-80-10
                :else                   :color/neutral-80-5)]
    (style {:background-color (colors/get-color token)})))

(defn overlay [pressed?]
  (let [duration-key (if pressed? :pressed-duration :default-duration)
        easing-key   (if pressed? :pressed-timing-function :default-timing-function)]
    (style {:position                   :absolute
            :top                        0
            :right                      0
            :bottom                     0
            :left                       0
            :opacity                    (if pressed? 1 0)
            :transition-property        :opacity
            :transition-duration        (get animations/press-feedback duration-key)
            :transition-timing-function (get animations/press-feedback easing-key)})))

(defn disabled [disabled?]
  (style {:opacity (if disabled? 0.3 1)}))
