(ns xquo.settings.category.view
  (:require [react-native.utils :as rn.utils]
            [xquo.context :as context]
            [xquo.settings.category.context :as category-context]
            [xquo.settings.category.style :as style]
            [xquo.settings.item.legacy :as legacy]
            [xquo.settings.section-label.view :as section-label]))

(defn category [{:keys [label label-props separated? blur? items] :as props} & children]
  (let [{:keys [dark-theme?] :as theme-color} (context/use-theme-color)
        content                               (filter identity
                                                      (concat (map (fn [item]
                                                                     [legacy/settings-item (assoc item :blur? (:blur? item blur?))])
                                                                   items)
                                                              children))]
    [:rn/view (-> props
                  (dissoc :label :label-props :separated? :blur? :items :glass? :intensity)
                  (assoc :style (rn.utils/add-styles style/container (:style props))))
     (when label
       [section-label/section-label (assoc label-props
                                           :label label
                                           :blur? (:blur? label-props blur?))])
     (when (seq content)
       [:> category-context/provider {:value (not separated?)}
        (if separated?
          (into [:rn/view {:style style/separated}] content)
          (into [:rn/view {:style [style/grouped (style/surface theme-color blur?)]}]
                (concat (interpose [:rn/view {:style (style/divider theme-color blur?)}] content)
                        (when-not (and dark-theme? blur?)
                          [[:rn/view {:pointer-events :none :style (style/border theme-color)}]]))))])]))
