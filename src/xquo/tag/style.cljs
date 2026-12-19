(ns xquo.tag.style
  (:require [react-native.utils :refer [defstyle style]]
            [xquo.foundations.colors :as colors]))

(def font {14 :font/medium-11 16 :font/medium-11 20 :font/medium-11 24 :font/medium-13 32 :font/medium-15})
(def line-height {14 14 16 16 20 16 24 18 32 22})
(def icon-size {14 12 16 12 20 12 24 12 32 20})
(def more-size {14 12 16 12 20 12 24 16 32 20})
(def media-size {14 10 16 12 20 16 24 20 32 28})
(def stack-overlap {16 3.2 20 4 28 8})
(def radius {10 3 12 4 14 4 16 6 20 6 24 8 28 8 32 10})
(def count-font {14 :font/medium-11 16 :font/medium-11 20 :font/medium-11 24 :font/medium-11 32 :font/medium-13})

(defstyle root
  {:align-self :flex-start :max-width "100%" :flex-shrink 1})

(defstyle row
  {:flex-direction :row :align-items :center})

(defstyle label
  {:include-font-padding false :min-width 0 :flex-shrink 1})

(defstyle label-group
  {:flex-direction :row :align-items :center :min-width 0 :flex-shrink 1})

(defstyle badge
  {:position :absolute :width 20 :height 20})

(defstyle badge-background
  {:position :absolute :top 0 :right 0 :bottom 0 :left 0})

(def badge-cap-width {14 7 16 8 20 10 24 12 32 14})
(def badge-radius {14 4 16 6 20 6 24 8 32 8})

(defn badge-body-clip [width border-inset outline?]
  (let [outside (if (and outline? (zero? border-inset)) 1 0)
        offset  (- (+ border-inset outside))]
    (style {:position :absolute
            :top      offset
            :left     offset
            :bottom   offset
            :right    (- width border-inset)
            :overflow :hidden})))

(defn badge-body [size shape width fill border outline? border-inset]
  (let [outside (if (and outline? (zero? border-inset)) 1 0)
        radii   (if (pos? border-inset) radius badge-radius)]
    (style {:position         :absolute
            :top              0
            :left             0
            :bottom           0
            :right            (- (+ width outside))
            :background-color fill
            :border-radius    (+ (if (= shape :rounded) (/ size 2) (get radii size)) outside)
            :border-width     (if outline? 1 0)
            :border-color     border})))

(defn badge-cap [border-inset]
  (style {:position :absolute
          :right    (- -1 border-inset)
          :top      (- -1 border-inset)}))

(defn foreground [{:keys [dark-theme?]} variant color small? count?]
  (cond
    (and (= variant :tinted) (= color :color/neutral) dark-theme?) (colors/get-color :color/neutral-40)
    (and (= variant :tinted) (= color :color/neutral)) (colors/get-color :color/neutral-50)
    (and (= variant :tinted) dark-theme?) (colors/get-color color 60)
    (= variant :tinted) (colors/get-color color 50)
    (and (or small? count?) dark-theme?) (colors/get-color :color/neutral-40)
    (or small? count?) (colors/get-color :color/neutral-50)
    dark-theme? (colors/get-color :color/white-100)
    :else (colors/get-color :color/neutral-100)))

(defn secondary [{:keys [dark-theme?]} blur?]
  (colors/get-color (cond
                      (and dark-theme? blur?) :color/white-70
                      dark-theme? :color/neutral-40
                      blur? :color/neutral-80-70
                      :else :color/neutral-50)))

(defn fill [{:keys [dark-theme?]} blur? variant color count?]
  (cond
    (and (= variant :tinted) (= color :color/neutral) dark-theme? blur?) (colors/get-color :color/white-5)
    (and (= variant :tinted) (= color :color/neutral) dark-theme?) (colors/get-color :color/neutral-80-40)
    (and (= variant :tinted) (= color :color/neutral)) (colors/get-color :color/neutral-10)
    (= variant :tinted) (colors/get-color color 50 10)
    (not= variant :filled) "transparent"
    (and dark-theme? blur? count?) (colors/get-color :color/white-10)
    (and dark-theme? blur?) (colors/get-color :color/white-5)
    (and blur? count?) (colors/get-color :color/neutral-80-10)
    blur? (colors/get-color :color/neutral-80-5)
    (and dark-theme? count?) (colors/get-color :color/neutral-80)
    dark-theme? (colors/get-color :color/neutral-90)
    count? (colors/get-color :color/neutral-20)
    :else (colors/get-color :color/neutral-10)))

(defn border-color [{:keys [dark-theme?]} blur? variant color selected? pressed?]
  (cond
    selected? (colors/get-color color 50)
    (and (= variant :tinted) (= color :color/neutral) dark-theme? blur?) (colors/get-color :color/white-5)
    (and (= variant :tinted) (= color :color/neutral) dark-theme?) (colors/get-color :color/neutral-80)
    (and (= variant :tinted) (= color :color/neutral)) (colors/get-color :color/neutral-20)
    (= variant :tinted) (colors/get-color color 50 20)
    (and dark-theme? blur? pressed?) (colors/get-color :color/white-20)
    (and dark-theme? blur?) (colors/get-color :color/white-10)
    (and dark-theme? pressed?) (colors/get-color :color/neutral-60)
    dark-theme? (colors/get-color :color/neutral-80)
    (and blur? pressed?) (colors/get-color :color/neutral-80-10)
    blur? (colors/get-color :color/neutral-80-5)
    pressed? (colors/get-color :color/neutral-30)
    :else (colors/get-color :color/neutral-20)))

(defn corner [shape size]
  (if (= shape :squircle) (radius size) (/ size 2)))

(defn layout [size shape variant content label? left? right? badge? gap]
  (let [{:keys [type]}  content
        count?          (= type :count)
        outlined?       (or (= variant :outline) (and (= variant :tinted) (= shape :squircle)))
        edge?           (and (not outlined?) (or (#{:image :avatar :stack :groups} type) (:background-color content)))
        bare?           (and (not label?) (not left?) (not right?) (not (#{:stack :groups} type)))
        small?          (<= size 20)
        compact-avatar? (and (= size 20) (#{:avatar :stack} type) (= variant :filled))
        left            (cond
                          bare? 0
                          compact-avatar? 2
                          small? 4
                          (= type :groups) 4
                          edge? 2
                          (and outlined? (#{:image :avatar} type) (= size 32)) 6
                          (and outlined? (#{:image :avatar} type)) 4
                          (and outlined? (= shape :squircle)) 6
                          (and (= size 32) content) 10
                          (= size 32) 12
                          :else 8)
        right           (cond
                          bare? 0
                          (and compact-avatar? (not label?) (not right?)) 2
                          compact-avatar? 6
                          small? 4
                          (and edge? (not label?) (not right?)) 2
                          (and (= type :image) (= size 24) (or badge? (= shape :rounded))) 10
                          (and outlined? (= shape :squircle)) 6
                          (= size 32) 12
                          :else 8)
        gap             (or gap (cond
                                  small? 2
                                  (#{:groups :stack} type) 4
                                  (and edge? (= size 32)) 8
                                  (and (= type :image) edge?) 6
                                  (and (= size 32) (= type :icon)) 2
                                  :else 4))
        width           (cond
                          (and count? (:value content) (>= (:value content) 10)) (+ size 8)
                          bare? size)]
    (style {:height          size
            :width           width
            :min-width       size
            :padding-left    (if outlined? (max 0 (dec left)) left)
            :padding-right   (if outlined? (max 0 (dec right)) right)
            :gap             gap
            :border-radius   (corner shape size)
            :flex-direction  :row
            :align-items     :center
            :justify-content (if bare? "center" "flex-start")})))

(defn state [fill disabled?]
  (style {:background-color fill :opacity (if disabled? 0.3 1)}))

(defn outline [size shape color selected? outside?]
  (let [inset (if (and selected? outside?) -1 0)]
    (style {:position      :absolute
            :top           inset
            :right         inset
            :bottom        inset
            :left          inset
            :border-width  1
            :border-color  color
            :border-radius (- (corner shape size) inset)})))

(defn text-style [color height]
  (style {:color color :line-height height :include-font-padding false}))

(defn media [size shape background]
  (style {:width            size
          :height           size
          :border-radius    (corner shape size)
          :background-color background
          :overflow         :hidden
          :align-items      :center
          :justify-content  :center}))

(defstyle unclipped-icon
  {:overflow :visible})

(defn emoji [size]
  (style {:font-size (* size 0.75) :line-height size :include-font-padding false :text-align :center}))

(defn badge-position [size border-inset]
  (let [offset (- (if (= size 24) -8 -6) border-inset)]
    (style {:right offset :top offset})))

(defn border [variant shape color]
  (style {:border-width (if (or (= variant :outline) (and (= variant :tinted) (= shape :squircle))) 1 0)
          :border-color color}))
