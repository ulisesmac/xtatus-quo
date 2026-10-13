(ns xquo.demo.tooltip
  (:require [react-native.react.core :as react]
            [react-native.utils :refer [style]]
            [xquo.core :as xquo]
            [xquo.demo.controls :as controls]
            [xquo.demo.screen :as screen]))

(defn screen [_]
  (let [[title set-title!]                      (react/use-state "75 ETH")
        [description set-description!]          (react/use-state "11 ETH remaining")
        [description? set-description-enabled!] (react/use-state true)
        [visible? set-visible!]                 (react/use-state true)
        toggle!                                 (react/use-callback #(set-visible! not) [])]
    [screen/screen {:title   "Tooltip"
                    :preview [:rn/view {:style (style {:align-items :center :gap 24 :padding-horizontal 20})}
                              (when visible?
                                [xquo/tooltip {:title       title
                                               :description (when description? description)
                                               :style       (style {:align-self :center})}])
                              [xquo/button {:size 32 :type :outline :on-press toggle!}
                               (if visible? "Hide tooltip" "Show tooltip")]]}
     [xquo/input {:label "Title" :value title :on-change-text set-title!}]
     [xquo/input {:label "Description" :value description :on-change-text set-description!}]
     [controls/checkbox {:label "Description" :value description? :on-change set-description-enabled!}]]))
