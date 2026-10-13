(ns xquo.settings.section-title.view
  (:require [react-native.utils :as rn.utils]
            [xquo.components.counter.view :as counter]
            [xquo.components.icon.view :as icon]
            [xquo.components.text.view :as text]
            [xquo.context :as context]
            [xquo.settings.section-title.style :as style]))

(defn section-title [{:keys [label counter icon blur?] :as props}]
  (let [{:keys [dark-theme?] :as theme-color} (context/use-theme-color)
        counter-type                          (if (and dark-theme? blur?) :secondary :grey)]
    [:rn/view (-> props
                  (dissoc :label :counter :icon :blur?)
                  (assoc :style (rn.utils/add-styles style/container (:style props))))
     [:rn/view {:style style/content}
      [text/text {:font            :font/semibold-15
                  :number-of-lines 1
                  :style           (style/label theme-color)}
       label]
      (when counter
        [counter/counter (-> counter
                             (dissoc :value)
                             (assoc :type  (:type counter counter-type)
                                    :blur? (:blur? counter blur?)))
         (:value counter)])]
     (when icon
       [icon/view (assoc icon
                         :name  (:name icon :icon/info-outline)
                         :size  (:size icon 20)
                         :color (:color icon (style/icon-color theme-color)))])]))
