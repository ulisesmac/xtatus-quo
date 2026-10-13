(ns xquo.demo.progress-bar
  (:require [react-native.react.core :as react]
            [react-native.utils :refer [defstyle style]]
            [xquo.context :as context]
            [xquo.core :as xquo]
            [xquo.demo.controls :as controls]
            [xquo.demo.screen :as screen]))

(defstyle ^:private gallery
  {:gap 16 :align-items :center})

(defstyle ^:private sample
  {:gap 8})

(def ^:private values [0 0.25 0.5 0.75 1])

(defn screen [_]
  (let [[progress set-progress!] (react/use-state 0.5)
        [color set-color!]       (react/use-state nil)
        [wide? set-wide!]        (react/use-state nil)]
    [screen/screen {:title   "Progress bar"
                    :preview [context/provider {:color color}
                              [:rn/view {:style (style {:width "100%" :padding-horizontal 20 :gap 20 :align-items :center})}
                               (into [:rn/view {:style gallery}]
                                     (map (fn [value]
                                            [:rn/view {:style sample}
                                             [xquo/text {:font :font/regular-11} (str (* value 100) "%")]
                                             [xquo/progress-bar {:progress value}]]))
                                     values)
                               [:rn/view {:style (style {:width "100%" :align-items :center :gap 8})}
                                [xquo/text {:font :font/regular-11} "Preview"]
                                [xquo/progress-bar {:progress progress
                                                    :style    (when wide? (style {:width "100%"}))}]]]]}
     [controls/choice {:label     "Progress"
                       :value     progress
                       :on-change set-progress!
                       :options   [{:value 0 :label "0%"}
                                   {:value 0.25 :label "25%"}
                                   {:value 0.5 :label "50%"}
                                   {:value 0.75 :label "75%"}
                                   {:value 1 :label "100%"}]}]
     [controls/choice {:label     "Color"
                       :value     color
                       :on-change set-color!
                       :options   [{:value nil :label "Context"}
                                   {:value :color/success :label "Success"}
                                   {:value :color/danger :label "Danger"}]}]
     [controls/checkbox {:label "Full width" :value wide? :on-change set-wide!}]]))
