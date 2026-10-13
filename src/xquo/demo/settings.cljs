(ns xquo.demo.settings
  (:require [react-native.react.core :as react]
            [xquo.context :as context]
            [xquo.core :as xquo]
            [xquo.demo.controls :as controls]
            [xquo.demo.screen :as screen]))

(defn- pressed! [] (js/alert "Pressed"))

(defn section-label-screen [_]
  (let [[label set-label!]                      (react/use-state "Account")
        [description set-description!]          (react/use-state "This is a description")
        [description? set-description-visible!] (react/use-state nil)
        [counter? set-counter!]                 (react/use-state nil)
        [blur? set-blur!]                       (react/use-state nil)]
    [screen/screen {:title   "Section label"
                    :blur?   blur?
                    :preview [xquo/settings.section-label {:label       label
                                                           :description (when description? description)
                                                           :counter     (when counter? "00/00")
                                                           :blur?       blur?}]}
     [xquo/input {:label "Label" :value label :on-change-text set-label!}]
     [controls/checkbox {:label "Description" :value description? :on-change set-description-visible!}]
     (when description?
       [xquo/input {:label "Description text" :value description :on-change-text set-description!}])
     [controls/checkbox {:label "Counter" :value counter? :on-change set-counter!}]
     [controls/checkbox {:label "Blur" :value blur? :on-change set-blur!}]]))

(defn section-title-screen [_]
  (let [[label set-label!]      (react/use-state "Title")
        [counter? set-counter!] (react/use-state true)
        [icon? set-icon!]       (react/use-state true)
        [blur? set-blur!]       (react/use-state nil)]
    [screen/screen {:title   "Section title"
                    :blur?   blur?
                    :preview [xquo/settings.section-title {:label   label
                                                           :counter (when counter? {:value 3})
                                                           :icon    (when icon? {:name :icon/info-outline})
                                                           :blur?   blur?}]}
     [xquo/input {:label "Label" :value label :on-change-text set-label!}]
     [controls/checkbox {:label "Counter" :value counter? :on-change set-counter!}]
     [controls/checkbox {:label "Info icon" :value icon? :on-change set-icon!}]
     [controls/checkbox {:label "Blur" :value blur? :on-change set-blur!}]]))

(defn sort-item-screen [_]
  (let [[label set-label!]        (react/use-state "Text")
        [selected set-selected!]  (react/use-state nil)
        [disabled? set-disabled!] (react/use-state nil)
        [blur? set-blur!]         (react/use-state nil)
        select!                   (react/use-callback (fn [direction]
                                                        (set-selected! direction)
                                                        (js/alert (str "Sort " (name direction))))
                                                      [])]
    [screen/screen {:title   "Sort item"
                    :blur?   blur?
                    :preview [xquo/settings.sort-item {:label     label
                                                       :selected  selected
                                                       :on-select select!
                                                       :disabled? disabled?
                                                       :blur?     blur?}]}
     [xquo/input {:label "Label" :value label :on-change-text set-label!}]
     [controls/choice {:label     "Selected"
                       :value     selected
                       :on-change set-selected!
                       :options   [{:value nil :label "Neither"}
                                   {:value :ascending :label "Ascending"}
                                   {:value :descending :label "Descending"}]}]
     [controls/checkbox {:label "Disabled" :value disabled? :on-change set-disabled!}]
     [controls/checkbox {:label "Blur" :value blur? :on-change set-blur!}]]))

(defn page-setting-screen [_]
  (let [[label set-label!]        (react/use-state "Text")
        [selected? set-selected!] (react/use-state true)
        [disabled? set-disabled!] (react/use-state nil)
        [blur? set-blur!]         (react/use-state nil)
        [color set-color!]        (react/use-state :color/primary)]
    [screen/screen {:title   "Page setting"
                    :blur?   blur?
                    :preview [context/provider {:color color}
                              [xquo/settings.page-setting {:label     label
                                                           :selected? selected?
                                                           :on-select set-selected!
                                                           :on-press  pressed!
                                                           :disabled? disabled?
                                                           :blur?     blur?}]]}
     [xquo/input {:label "Label" :value label :on-change-text set-label!}]
     [controls/checkbox {:label "Selected" :value selected? :on-change set-selected!}]
     [controls/checkbox {:label "Disabled" :value disabled? :on-change set-disabled!}]
     [controls/checkbox {:label "Blur" :value blur? :on-change set-blur!}]
     [controls/choice {:label     "Customization color"
                       :value     color
                       :on-change set-color!
                       :options   [{:value :color/primary :label "Primary"}
                                   {:value :color/success :label "Green"}
                                   {:value :color/danger :label "Red"}]}]]))
