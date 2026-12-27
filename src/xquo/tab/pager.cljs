(ns xquo.tab.pager
  (:require [react-native.react.core :as react]
            [react-native.reanimated.core :as rnr]
            [xquo.tab.selection :as selection]
            [xquo.worklets.unified-tab :as tabs]))

(defn use-tab-pager [{:keys [items width disabled? on-reveal] :as props}]
  (let [[selected select!] (selection/use-selection props)
        index              (or (selection/index-of items selected) 0)
        progress           (rnr/use-shared-value index)
        translate-x        (tabs/use-content-translate-x progress width)
        disabled-tabs      (react/use-memo
                            (fn [] (to-array (map #(or disabled? (:disabled? %)) items)))
                            [disabled? items])
        settle!            (react/use-callback #(select! (:id (nth items %)) %) [items select!])
        [gesture press!]   (tabs/use-tab-swipe progress index disabled-tabs width settle! on-reveal)]
    (react/use-effect
     #(tabs/select-tab progress index)
     [progress index])
    {:index       index
     :gesture     gesture
     :translate-x translate-x
     :tab-props   {:items     items
                   :disabled? disabled?
                   :selected  (:id (nth items index nil))
                   :progress  progress
                   :on-select press!}}))
