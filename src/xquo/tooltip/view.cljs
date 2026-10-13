(ns xquo.tooltip.view
  (:require [applied-science.js-interop :as j]
            [react-native.react.core :as react]
            [react-native.utils :as rn.utils]
            [xquo.components.text.view :as text]
            [xquo.context :as context]
            [xquo.foundations.colors :as colors]
            [xquo.foundations.shadows :as shadows]
            [xquo.tooltip.style :as styles]))

(def ^:private shadow (shadows/get-shadow :theme/light 2))

(defn- outline [width height]
  (let [center (/ width 2)]
    (str "M19.2 0H" (- width 19.2)
         "c6.7206 0 10.0809 0 12.6479 1.30792"
         "c2.25794 1.15048 4.09371 2.98625 5.24419 5.24419"
         "C" width " 9.11905 " width " 12.4794 " width " 19.2"
         "V" (- height 19.2)
         "c0 6.7206 0 10.0809 -1.30792 12.6479"
         "c-1.15048 2.25794 -2.98625 4.09371 -5.24419 5.24419"
         "C" (- width 9.11905) " " height " " (- width 12.4794) " " height " " (- width 19.2) " " height
         "H" (+ center 5.4) "l-4.1196 3.433"
         "c-0.7417 0.6181 -1.8191 0.6181 -2.5608 0"
         "L" (- center 5.4) " " height "H19.2"
         "c-6.7206 0 -10.0809 0 -12.6479 -1.30792"
         "c-2.25794 -1.15048 -4.09371 -2.98625 -5.24419 -5.24419"
         "C0 " (- height 9.11905) " 0 " (- height 12.4794) " 0 " (- height 19.2)
         "V19.2C0 12.4794 0 9.11905 1.30792 6.55211"
         "C2.4584 4.29417 4.29417 2.4584 6.55211 1.30792"
         "C9.11905 0 12.4794 0 19.2 0Z")))

(defn- background [{:keys [width height dark-theme?]}]
  (let [path   (outline width height)
        fill   (colors/get-color (if dark-theme? :color/neutral-80-40 :color/white-100))
        border (colors/get-color (if dark-theme? :color/neutral-80 :color/neutral-10))]
    [:svg/svg {:width          (+ width 40)
               :height         (+ height 44)
               :view-box       (str "-20 -16 " (+ width 40) " " (+ height 44))
               :pointer-events :none
               :style          styles/background}
     [:svg/defs
      [:svg/clip-path {:id "tooltip-contour"}
       [:svg/path {:d path}]]
      [:svg/filter {:id           "tooltip-shadow"
                    :x            -20
                    :y            -16
                    :width        (+ width 40)
                    :height       (+ height 44)
                    :filter-units :userSpaceOnUse}
       [:svg/fe-offset {:dx (:x shadow) :dy (:y shadow) :in :SourceAlpha}]
       [:svg/fe-gaussian-blur {:std-deviation (/ (:blur shadow) 2) :result "blur"}]
       [:svg/fe-flood {:flood-color   (colors/get-color :color/neutral-100)
                       :flood-opacity (:opacity shadow)}]
       [:svg/fe-composite {:in2 "blur" :operator :in}]]]
     [:svg/path {:d path :fill :white :filter "url(#tooltip-shadow)"}]
     [:svg/path {:d            path
                 :fill         fill
                 :stroke       border
                 :stroke-width 2
                 :clip-path    "url(#tooltip-contour)"}]]))

(defn tooltip [{:keys [title description title-props description-props on-layout] :as props}]
  (let [{:keys [dark-theme?] :as theme-color} (context/use-theme-color)
        [bounds set-bounds!]                  (react/use-state nil)
        layout!                               (react/use-callback (fn [event]
                                                                    (let [layout      (j/get-in event [:nativeEvent :layout])
                                                                          next-bounds [(j/get layout :width) (j/get layout :height)]]
                                                                      (set-bounds! (fn [previous]
                                                                                     (if (= previous next-bounds) previous next-bounds))))
                                                                    (when on-layout (on-layout event)))
                                                                  [on-layout])]
    [:rn/view (-> props
                  (dissoc :title :description :title-props :description-props)
                  (assoc :on-layout layout!
                         :style     (rn.utils/add-styles styles/container (:style props))))
     (when bounds
       [background {:width (first bounds) :height (second bounds) :dark-theme? dark-theme?}])
     [text/text (assoc title-props
                       :font  (:font title-props :font/semibold-15)
                       :style (rn.utils/add-styles (styles/title theme-color) (:style title-props)))
      title]
     (when description
       [text/text (assoc description-props
                         :font  (:font description-props :font/regular-13)
                         :style (rn.utils/add-styles (styles/description theme-color) (:style description-props)))
        description])]))
