(ns xquo.demo.sort-header
  (:require [react-native.react.core :as react]
            [xquo.core :as xquo]
            [xquo.demo.controls :as controls]
            [xquo.demo.screen :as screen]))

(defn- options! [] (js/alert "Sort options"))

(defn screen [_]
  (let [[label set-label!]         (react/use-state "Sorting value")
        [direction set-direction!] (react/use-state :ascending)
        [button? set-button!]      (react/use-state true)
        change-direction!          (react/use-callback (fn [value]
                                                         (set-direction! value)
                                                         (js/alert "Sort direction changed"))
                                                       [])]
    [screen/screen {:title   "Sort header"
                    :preview [xquo/sort-header {:label               label
                                                :direction           direction
                                                :on-direction-change change-direction!
                                                :button              (when button? {:on-press options!})}]}
     [xquo/input {:label "Label" :value label :on-change-text set-label!}]
     [controls/choice {:label     "Direction"
                       :value     direction
                       :on-change set-direction!
                       :options   [{:value :ascending :label "Ascending"}
                                   {:value :descending :label "Descending"}
                                   {:value nil :label "Hidden"}]}]
     [controls/checkbox {:label "Options button" :value button? :on-change set-button!}]]))
