(ns xquo.demo.selector-button
  (:require [react-native.react.core :as react]
            [react-native.utils :refer [defstyle style]]
            [xquo.context :as context]
            [xquo.core :as xquo]
            [xquo.demo.controls :as controls]
            [xquo.demo.screen :as screen]
            [xquo.foundations.colors :as colors]))

(defstyle ^:private preview
  {:align-items :center})

(defn- pressed! [] (js/alert "Pressed"))

(defn screen [_]
  (let [[label set-label!]         (react/use-state "Select")
        [selected? set-selected!] (react/use-state nil)
        [disabled? set-disabled!] (react/use-state nil)
        [black? set-black!]       (react/use-state nil)
        [color set-color!]        (react/use-state :color/primary)]
    [screen/screen {:title         "Selector button"
                    :preview-theme (when black? :theme/dark)
                    :preview       [context/provider {:color color}
                                    [:rn/view {:style preview}
                                     [xquo/selector-button {:selected? selected?
                                                            :disabled? disabled?
                                                            :on-select set-selected!
                                                            :on-press  pressed!
                                                            :style     (when black?
                                                                         (style {:background-color (colors/get-color :color/neutral-95)}))}
                                      label]]]}
     [xquo/input {:label "Label" :value label :on-change-text set-label!}]
     [controls/checkbox {:label "Selected" :value selected? :on-change set-selected!}]
     [controls/checkbox {:label "Disabled" :value disabled? :on-change set-disabled!}]
     [controls/checkbox {:label "Black surface" :value black? :on-change set-black!}]
     [controls/choice {:label     "Customization color"
                       :value     color
                       :on-change set-color!
                       :options   [{:value :color/primary :label "Primary"}
                                   {:value :color/success :label "Green"}
                                   {:value :color/danger :label "Red"}]}]]))
