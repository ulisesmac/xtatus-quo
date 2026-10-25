(ns xquo.demo.category
  (:require [react-native.react.core :as react]
            [react-native.utils :refer [style]]
            [xquo.context :as context]
            [xquo.core :as xquo]
            [xquo.demo.controls :as controls]
            [xquo.demo.screen :as screen]
            [xquo.demo.settings.showcase-item :as showcase]
            [xquo.foundations.colors :as colors]))

(defn- pressed! [] (js/alert "Pressed"))

(defn- preview [{:keys [label label? separated? blur? mixed? counter? selected? on-select]}]
  (let [{:keys [dark-theme?]} (context/use-theme-color)
        background            (cond
                                (and dark-theme? blur?) :color/white-5
                                dark-theme?             :color/neutral-90
                                :else                   :color/neutral-2.5)
        row-style             (when separated?
                                (style {:background-color (colors/get-color background)}))]
    [xquo/category {:label       (when label? label)
                    :label-props {:counter (when counter? "5/5")}
                    :separated?  separated?
                    :blur?       blur?}
     [xquo/settings-item {:title    "Profile"
                          :content  {:type :icon :icon {:name :icon/user}}
                          :action   {:type :arrow}
                          :blur?    blur?
                          :style    row-style
                          :on-press pressed!}]
     [xquo/settings-item {:title       "Notifications"
                          :description (when mixed? "Choose what you receive")
                          :content     {:type :icon :icon {:name :icon/bell}}
                          :action      (if mixed?
                                         {:type :selector :selector {:selected? selected? :on-select on-select}}
                                         {:type :arrow})
                          :blur?       blur?
                          :style       row-style
                          :on-press    pressed!}]
     [xquo/settings-item {:title    "Appearance"
                          :content  {:type :icon :icon {:name :icon/light}}
                          :right    (when mixed? [{:type :text :text {:value "System"}}])
                          :action   {:type :arrow}
                          :blur?    blur?
                          :style    row-style
                          :on-press pressed!}]
     [xquo/settings-item {:title    "Communities"
                          :content  {:type :icon :icon {:name :icon/users}}
                          :right    (when mixed? [{:type :counter :counter {:value 3}}])
                          :action   {:type :arrow}
                          :blur?    blur?
                          :style    row-style
                          :on-press pressed!}]
     [xquo/settings-item {:title    "Privacy"
                          :content  {:type :icon :icon {:name :icon/lock}}
                          :action   {:type :arrow}
                          :blur?    blur?
                          :style    row-style
                          :on-press pressed!}]]))

(defn screen [_]
  (let [[showcase? set-showcase!]   (react/use-state nil)
        [label set-label!]          (react/use-state "Settings")
        [label? set-label-visible!] (react/use-state true)
        [separated? set-separated!] (react/use-state nil)
        [blur? set-blur!]           (react/use-state nil)
        [mixed? set-mixed!]         (react/use-state nil)
        [counter? set-counter!]     (react/use-state nil)
        [selected? set-selected!]   (react/use-state true)]
    [screen/screen {:title   "Category"
                    :blur?   blur?
                    :preview (if showcase?
                               [showcase/category-preview {:label (when label? label) :separated? separated? :blur? blur?}]
                               [preview {:label  label  :label?   label?   :separated? separated? :blur?     blur?
                                         :mixed? mixed? :counter? counter? :selected?  selected?  :on-select set-selected!}])}
     [xquo/input {:label "Label" :value label :on-change-text set-label!}]
     [controls/checkbox {:label "Showcase items" :value showcase? :on-change set-showcase!}]
     [controls/checkbox {:label "Separated rows" :value separated? :on-change set-separated!}]
     [controls/checkbox {:label "Blur" :value blur? :on-change set-blur!}]
     [controls/checkbox {:label "Mixed settings items" :value mixed? :on-change set-mixed!}]
     [controls/checkbox {:label "Show label" :value label? :on-change set-label-visible!}]
     [controls/checkbox {:label "Label counter" :value counter? :on-change set-counter!}]]))
