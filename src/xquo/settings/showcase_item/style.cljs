(ns xquo.settings.showcase-item.style
  (:require [react-native.utils :refer [defstyle style]]
            [xquo.foundations.colors :as colors]))

(defstyle container
  {:height        56
   :border-radius 16})

(defstyle row
  {:flex-direction     :row
   :align-items        :center
   :padding-horizontal 12
   :padding-vertical   8
   :height             56
   :gap                12})

(defstyle identity-row
  {:flex           1
   :min-width      0
   :flex-direction :row
   :align-items    :center
   :gap            8})

(defstyle media
  {:width 32 :height 32 :align-items :center :justify-content :center})

(defstyle image
  {:width 32 :height 32 :border-radius 8})

(defstyle text-column
  {:flex 1 :min-width 0})

(defstyle title-row
  {:flex-direction :row :align-items :center :gap 4})

(defstyle title
  {:flex-shrink 1})

(defstyle actions
  {:flex-direction :row :align-items :center :gap 4})

(defstyle empty-container
  {:height 56 :padding-horizontal 12 :justify-content :center})

(defstyle centered
  {:text-align :center})

(defstyle overlay
  {:position :absolute :top 0 :right 0 :bottom 0 :left 0 :border-radius 16 :overflow :hidden})

(defstyle handle
  {:width 20 :height 40 :align-items :center :justify-content :center})

(defstyle drop-actions
  {:height 56 :flex-direction :row :padding 4 :gap 4})

(defstyle drop-overlay
  {:position :absolute :top 0 :left 0 :right 0 :bottom 0})

(defstyle drop-slot
  {:flex 1 :height 48})

(defstyle drop-button
  {:height 48 :padding-left 8 :padding-right 8 :gap 4 :border-radius 12})

(defn foreground [{:keys [dark-theme?]}]
  (colors/get-color (if dark-theme? :color/white-100 :color/neutral-100)))

(defn secondary [{:keys [dark-theme?]} blur?]
  (colors/get-color (cond
                      (and dark-theme? blur?) :color/white-40
                      dark-theme?             :color/neutral-40
                      :else                   :color/neutral-50)))

(defn icon-color [{:keys [dark-theme?] :as theme-color} blur?]
  (if (and dark-theme? blur?)
    (colors/get-color :color/white-70)
    (secondary theme-color blur?)))

(defn text-style [color line-height]
  (style {:color color :line-height line-height :include-font-padding false}))

(defn border-color [{:keys [dark-theme?]} blur?]
  (colors/get-color (cond
                      (and dark-theme? blur?) :color/white-10
                      dark-theme?             :color/neutral-80
                      :else                   :color/neutral-20)))

(defn surface [{:keys [dark-theme?]} blur? reorder? state disabled?]
  (let [token (cond
                (and (= state :drop) dark-theme? blur?) :color/neutral-90-70
                (and (= state :drop) dark-theme?)       :color/neutral-95
                (= state :drop)                         :color/neutral-5
                (#{:hidden :empty} state)                nil
                (and reorder? dark-theme? blur?)         :color/white-5
                (and reorder? dark-theme?)               :color/neutral-90
                reorder?                                :color/neutral-2.5)]
    (style {:background-color (when token (colors/get-color token))
            :opacity          (if disabled? 0.3 1)})))

(defn drop-border [{:keys [dark-theme?]} blur?]
  (colors/get-color (cond
                      (and dark-theme? blur?) :color/white-10
                      dark-theme?             :color/neutral-60
                      :else                   :color/neutral-30)))

(defn drop-button-state [{:keys [dark-theme?]} blur? selected?]
  (let [fill (cond
               (not selected?)        nil
               (and dark-theme? blur?) :color/white-5
               dark-theme?             :color/neutral-90
               :else                   :color/neutral-20)]
    (style {:background-color (if fill (colors/get-color fill) "transparent")
            :border-width     0})))
