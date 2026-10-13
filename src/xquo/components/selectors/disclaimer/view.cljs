(ns xquo.components.selectors.disclaimer.view
  (:require [react-native.utils :as rn.utils]
            [xquo.components.icon.view :as icon]
            [xquo.components.selectors.disclaimer.style :as style]
            [xquo.components.selectors.selector.view :as selector]
            [xquo.components.text.view :as text]
            [xquo.context :as context]))

(defn disclaimer [{:keys [blur? disabled? icon text-props] :as props} content]
  (let [theme-color (context/use-theme-color)]
    [:rn/view (-> props
                  (dissoc :selected? :blur? :disabled? :icon :text-props :on-select
                          :on-press :on-press-in :on-press-out :hit-slop)
                  (assoc :style (rn.utils/add-styles style/container (:style props))))
     [:rn/view {:style (style/surface theme-color blur? disabled?)}
      [selector/selector (-> (select-keys props [:selected? :blur? :disabled? :on-select
                                                :on-press :on-press-in :on-press-out :hit-slop])
                             (assoc :type  :checkbox
                                    :style style/selector))]
      [:rn/view {:style style/text-wrapper}
       (if (string? content)
         [text/text (assoc text-props
                           :font  (:font text-props :font/regular-13)
                           :style (rn.utils/add-styles style/text (:style text-props)))
          content]
         content)]
      (when icon
        [icon/view (assoc icon
                          :size  (:size icon 20)
                          :color (:color icon (style/icon-color theme-color blur?)))])]]))
