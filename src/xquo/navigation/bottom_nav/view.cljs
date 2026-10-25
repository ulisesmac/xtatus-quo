(ns xquo.navigation.bottom-nav.view
  (:require [applied-science.js-interop :as j]
            [react-native.react.core :as react]
            [react-native.utils :as rn.utils]
            [xquo.context :as context]
            [xquo.navigation.bottom-nav.style :as style]
            [xquo.navigation.bottom-nav-tab.view :as tab]))

(defn bottom-nav [{:keys [items background-color blur-amount cursor-style]
                   :or   {blur-amount 40}
                   :as   props}]
  (let [[layouts set-layouts!] (react/use-state {})
        active-index          (first (keep-indexed (fn [index item]
                                                     (when (:active? item) index))
                                                   items))
        active-layout         (get layouts active-index)]
    [context/provider {:theme :theme/dark}
   (into [:rn/view (-> props
                       (dissoc :items :background-color :blur-amount :cursor-style)
                       (assoc :style (rn.utils/add-styles (style/container (count items)) (:style props))))
          [:effect/view {:pointer-events :none
                         :effect         :blur
                         :blur-amount    blur-amount
                         :blur-edge-mode :extend
                         :theme          :theme/dark
                         :style          (style/backdrop background-color)}]
          (when active-layout
            [:animated/view {:pointer-events :none
                              :style          [style/cursor cursor-style (style/cursor-layout active-layout)]}])]
         (map-indexed (fn [index {:keys [on-layout] :as item}]
                        ^{:key index}
                        [tab/bottom-nav-tab
                         (assoc item
                                :style     (rn.utils/add-styles style/tab (:style item))
                                :on-layout (fn [event]
                                             (let [{:keys [x y width height]} (j/lookup (j/get-in event [:nativeEvent :layout]))
                                                   layout                    {:x x :y y :width width :height height}]
                                               (set-layouts! (fn [layouts]
                                                               (if (= layout (get layouts index))
                                                                 layouts
                                                                 (assoc layouts index layout))))
                                               (when on-layout (on-layout event)))))]))
         items)]))
