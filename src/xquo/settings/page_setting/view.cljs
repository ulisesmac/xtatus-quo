(ns xquo.settings.page-setting.view
  (:require [react-native.utils :as rn.utils]
            [xquo.components.selectors.selector.view :as selector]
            [xquo.components.text.view :as text]
            [xquo.context :as context]
            [xquo.settings.page-setting.style :as style]))

(defn page-setting [{:keys [label selected? on-select disabled? blur?
                            on-press on-press-in on-press-out hit-slop]
                     :or   {hit-slop 6}
                     :as   props}]
  (let [theme-color (context/use-theme-color)]
    [:rn/view (-> props
                  (dissoc :label :selected? :on-select :disabled? :blur?
                          :on-press :on-press-in :on-press-out :hit-slop)
                  (assoc :style (rn.utils/add-styles style/container
                                                     (style/surface theme-color blur? disabled?)
                                                     (:style props))))
     [text/text {:font            :font/medium-15
                 :number-of-lines 1
                 :style           (style/label theme-color)}
      label]
     [selector/selector {:type         :toggle
                         :selected?    selected?
                         :on-select    on-select
                         :disabled?    disabled?
                         :blur?        blur?
                         :on-press     on-press
                         :on-press-in  on-press-in
                         :on-press-out on-press-out
                         :hit-slop     hit-slop
                         :style        [style/toggle-base (style/toggle theme-color blur? selected?)]}]]))
