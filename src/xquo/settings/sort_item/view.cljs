(ns xquo.settings.sort-item.view
  (:require [react-native.react.core :as react]
            [react-native.utils :as rn.utils]
            [xquo.components.selectors.filter.view :as filter]
            [xquo.components.text.view :as text]
            [xquo.context :as context]
            [xquo.settings.sort-item.style :as style]))

(defn sort-item [{:keys [label selected on-select disabled? blur?] :as props}]
  (let [theme-color (context/use-theme-color)
        ascending!  (react/use-callback (fn [] (when on-select (on-select :ascending))) [on-select])
        descending! (react/use-callback (fn [] (when on-select (on-select :descending))) [on-select])]
    [:rn/view (-> props
                  (dissoc :label :selected :on-select :disabled? :blur?)
                  (assoc :style (rn.utils/add-styles style/container (:style props))))
     [text/text {:font            :font/medium-15
                 :number-of-lines 1
                 :style           (style/label theme-color)}
      label]
     [:rn/view {:style style/actions}
      [filter/filter {:size      24
                      :icon      {:name :icon/arrow-top}
                      :selected? (= selected :ascending)
                      :disabled? disabled?
                      :blur?     blur?
                      :on-press  ascending!}]
      [filter/filter {:size      24
                      :icon      {:name :icon/arrow-down}
                      :selected? (= selected :descending)
                      :disabled? disabled?
                      :blur?     blur?
                      :on-press  descending!}]]]))
