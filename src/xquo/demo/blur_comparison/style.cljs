(ns xquo.demo.blur-comparison.style
  (:require [react-native.utils :refer [defstyle style]]
            [xquo.foundations.colors :as colors]))

(defn root [theme top bottom]
  (style {:flex             1
          :padding-top      (+ top 56)
          :padding-bottom   bottom
          :background-color (colors/themed theme :color/white :color/neutral-95)}))

(defstyle content
  {:align-items :center
   :gap         12
   :padding-top 12})

(defstyle sample
  {:width         375
   :height        240
   :overflow      :hidden
   :border-radius 24})

(defstyle artwork
  {:position :absolute
   :top      0
   :left     0
   :width    375
   :height   240})

(defstyle foreground
  {:position :absolute
   :top      44
   :left     0
   :width    375
   :height   56})

(def ^:private content-top
  {:theme/light -220 :theme/dark -221})

(def ^:private photo-gap
  {:theme/light 1 :theme/dark 1.5})

(defn sample-background [theme reference-colors?]
  ;; Match the source as well as the tint when isolating native blur differences.
  (let [dark-color (if reference-colors? "#0D1625" :color/neutral-95)]
    (style {:background-color (colors/themed theme :color/white dark-color)})))

(defn messages [theme]
  (style {:position           :absolute
          :top                (content-top theme)
          :left               0
          :right              0
          :padding-horizontal 8}))

(defstyle message
  {:flex-direction     :row
   :align-items        :flex-start
   :padding-horizontal 12
   :padding-vertical   8
   :column-gap         8
   :border-radius      16})

(defn photo-message [theme reference-colors?]
  (let [dark-color (if reference-colors? "#131D2F" :color/neutral-90)]
    (style {:background-color (colors/themed theme :color/white dark-color)})))

(defstyle message-avatar
  {:margin-top 4})

(defstyle message-content
  {:flex      1
   :min-width 0})

(defstyle author
  {:flex-direction :row
   :align-items    :flex-end
   :column-gap     8})

(defstyle author-name
  {:flex-direction :row
   :align-items    :center
   :column-gap     4})

(defstyle name-text
  {:height               18
   :line-height          18
   :include-font-padding false})

(defstyle contact-icon
  {:margin-top 2})

(defstyle metadata
  {:flex-direction :row
   :align-items    :center
   :column-gap     2})

(defn secondary-text [theme]
  (style {:height               16
          :line-height          16
          :include-font-padding false
          :color                (colors/themed theme :color/neutral-40 :color/neutral-50)}))

(defstyle message-text
  {:line-height          22
   :include-font-padding false})

(defn gallery [theme]
  (style {:margin-top       2
          :padding-vertical 4
          :row-gap          (photo-gap theme)}))

(defn photo-row [theme height]
  (style {:flex-direction :row
          :height         height
          :column-gap     (photo-gap theme)}))

(defstyle photo
  {:flex      1
   :min-width 0
   :height    "100%"})

(defstyle photo-top-left
  [photo {:border-top-left-radius 12}])

(defstyle photo-top-right
  [photo {:border-top-right-radius 12}])

(defstyle photo-bottom-left
  [photo {:border-bottom-left-radius 12}])

(defstyle photo-bottom-right
  [photo {:border-bottom-right-radius 12}])

(defstyle controls
  {:align-self         :stretch
   :padding-horizontal 20
   :padding-bottom     20})

(defstyle composer-sample
  {:border-radius 20})

(defn composer-messages [{:keys [light-theme?]}]
  (style {:position           :absolute
          :top                (if light-theme? -20 -20.5)
          :left               0
          :right              0
          :padding-horizontal 8}))

(defstyle composer-gallery
  {:flex-direction   :row
   :margin-top       2
   :padding-vertical 4
   :column-gap       1})

(defstyle composer-main-photo
  {:flex                      1
   :height                    263
   :border-top-left-radius    12
   :border-bottom-left-radius 12})

(defstyle composer-side-photos
  {:width   98
   :row-gap 1})

(defstyle composer-top-photo
  {:width                   98
   :height                  131
   :border-top-right-radius 12})

(defstyle composer-bottom-photo
  {:width                      98
   :height                     131
   :border-bottom-right-radius 12})

(defstyle composer-backdrop
  {:height 140})

(defstyle composer-banner
  {:position :absolute
   :top      100
   :left     0
   :width    375
   :height   40})

(defstyle composer-reference-banner-tint
  {:background-color "#2A4AF533"})

(defstyle channel-title
  {:flex-direction :row
   :align-items    :center
   :column-gap     4})

(defstyle channel-emoji
  {:width                20
   :font-size            16
   :line-height          22
   :include-font-padding false})

(defn backdrop [{:keys [light-theme?]} figma-tint?]
  ;; Literal Figma tint is a diagnostic control, never a production palette override.
  (let [tint (cond
               light-theme? (colors/get-color :color/white-70)
               figma-tint?  "#0D1625B3"
               :else        (colors/get-color :color/neutral-95-70))]
    (style {:position         :absolute
            :top              0
            :left             0
            :width            375
            :height           100
            :background-color tint})))
