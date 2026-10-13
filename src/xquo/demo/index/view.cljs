(ns xquo.demo.index.view
  (:require [applied-science.js-interop :as j]
            [react-native.react.core :as react]
            [react-native.react-navigation.native :as navigation]
            [react-native.safe-area-context.core :as safe-area]
            [xquo.context :as context]
            [xquo.core :as xquo]
            [xquo.demo.index.data :as data]
            [xquo.demo.index.style :as styles]))

(defn- item [{:keys [title screen]}]
  (let [{:keys [navigate]} (navigation/use-navigation)
        open!              (react/use-callback #(navigate (name screen)) [navigate screen])]
    [xquo/settings.item {:title    title
                         :action   {:type :arrow}
                         :style    styles/grouped-item
                         :on-press open!}]))

(defn screen [_]
  (let [{:keys [top bottom left right]}    (safe-area/use-insets)
        device-theme                       (context/use-current-theme)
        [selected-theme set-theme!]        (react/use-state nil)
        [header-height set-header-height!] (react/use-state 0)
        {:keys [theme dark-theme?]}        (context/use-theme-color (or selected-theme device-theme))
        {:keys [go-back]}                  (navigation/use-navigation)
        next-theme                         (if dark-theme? :theme/light :theme/dark)
        toggle-theme!                      (react/use-callback #(set-theme! next-theme) [next-theme])
        measure-header!                    (react/use-callback #(set-header-height! (j/get-in % [:nativeEvent :layout :height])) [])]
    [context/provider {:theme theme}
     [:rn/view {:style (styles/root theme)}
      [:rn/status-bar {:bar-style (if dark-theme? :light-content :dark-content)}]
      (into [:rn/scroll-view {:style                               styles/scroll
                              :content-container-style             (styles/content header-height bottom left right)
                              :content-inset-adjustment-behavior   :never
                              :automatically-adjust-content-insets false
                              :scroll-indicator-insets             {:top header-height :bottom bottom :right right}}]
            (map (fn [{:keys [label items]}]
                   (into [xquo/category {:label label}]
                         (map (fn [entry] [item entry]))
                         items)))
            data/sections)
      [:rn/view {:pointer-events :box-none
                 :on-layout      measure-header!
                 :style          (styles/header top left right)}
       [:effect/view {:pointer-events :none
                      :effect         :blur
                      :blur-amount    40
                      :theme          theme
                      :style          (styles/backdrop theme)}]
       [xquo/navigation.page-nav {:blur? true
                                  :left  {:icon {:name :icon/arrow-left} :on-press go-back}
                                  :right [{:icon     {:name (if dark-theme? :icon/light :icon/dark)}
                                           :on-press toggle-theme!}]}]
       [xquo/page-top {:title "Xquo components" :blur? true}]]]]))
