(ns xquo.settings.section-label.view
  (:require [react-native.utils :as rn.utils]
            [xquo.components.text.view :as text]
            [xquo.context :as context]
            [xquo.settings.section-label.style :as style]))

(defn section-label [{:keys [label counter description blur?] :as props}]
  (let [theme-color (context/use-theme-color)
        text-style  (style/text-style theme-color blur? description nil)]
    [:rn/view (-> props
                  (dissoc :label :counter :description :blur?)
                  (assoc :style (rn.utils/add-styles style/container (:style props))))
     [:rn/view {:style style/row}
      [text/text {:font            (if description :font/medium-15 :font/medium-13)
                  :number-of-lines 1
                  :style           [style/label text-style]}
       label]
      (when counter
        [text/text {:font            :font/regular-13
                    :number-of-lines 1
                    :style           (style/text-style theme-color blur? nil true)}
         (str counter)])]
     (when description
       [text/text {:font :font/regular-15 :style text-style} description])]))
