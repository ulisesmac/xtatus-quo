(ns xquo.tab.segmented.view
  (:require [react-native.react.core :as react]
            [react-native.utils :as rn.utils]
            [xquo.context :as context]
            [xquo.tab.segmented-item.view :as item]
            [xquo.tab.segmented.style :as styles]
            [xquo.tab.selection :as selection]))

(defn- segment [{:keys [entry index selected size type blur? disabled? select!]}]
  (let [{:keys [id label on-press]} entry
        press!                      (react/use-callback (fn [event]
                                                          (select! id index)
                                                          (when on-press (on-press event)))
                                                        [id index select! on-press])]
    [item/segmented-item (-> entry
                             (dissoc :id :label)
                             (assoc :size (- size 4)
                                    :type (:type entry type)
                                    :blur? (:blur? entry blur?)
                                    :selected? (= id selected)
                                    :disabled? (or disabled? (:disabled? entry))
                                    :on-press press!
                                    :style (rn.utils/add-styles styles/item (:style entry))))
     label]))

(defn control
  ([props] (control props nil))
  ([{:keys [items size type blur? disabled?] :or {size 32 type :grey} :as props} position]
   (let [theme-color        (context/use-theme-color)
         [selected select!] (selection/use-selection props)
         selected-index     (first (keep-indexed (fn [index item]
                                                   (when (= (:id item) selected) index)) items))]
     [:rn/view (-> props
                   (dissoc :items :size :type :blur? :disabled? :selected :default-selected :on-select)
                   (assoc :style (rn.utils/add-styles styles/root (:style props))))
      (into [:rn/view {:style (styles/track theme-color size type blur?)}
             (when selected-index
               (into [:rn/view {:pointer-events :none :style (styles/indicator-frame size)}]
                     (map-indexed (fn [index _]
                                    [:rn/view {:style styles/slot}
                                     (when (zero? index)
                                       [:animated/view {:style (styles/indicator theme-color size type blur? selected-index position)}])]))
                     items))]
            (map-indexed (fn [index entry]
                           [segment {:entry     entry
                                     :index     index
                                     :selected  selected
                                     :size      size
                                     :type      type
                                     :blur?     blur?
                                     :disabled? disabled?
                                     :select!   select!}]))
            items)])))
