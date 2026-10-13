(ns xquo.tab.list.view
  (:require [react-native.react.core :as react]
            [react-native.utils :as rn.utils :refer [defstyle style]]
            [xquo.components.button.view :as button]
            [xquo.tab.item.view :as item]
            [xquo.tab.selection :as selection]))

(defstyle ^:private root
  {:width "100%" :flex-direction :row :align-items :center})

(defstyle ^:private scroll
  {:flex-grow 1 :flex-shrink 1 :min-width 0})

(defstyle ^:private content
  {:padding-left 20 :padding-vertical 12 :flex-direction :row :align-items :center :gap 12})

(defstyle ^:private actions-style
  {:padding-left 16 :padding-right 20 :padding-vertical 12 :gap 12 :flex-direction :row})

(defstyle ^:private action-scroll
  {:flex-grow 0 :flex-shrink 0 :max-width "60%"})

(defn- tab-item [{:keys [entry index selected select! size type blur? disabled?]}]
  (let [{:keys [id label on-press]} entry
        press!                      (react/use-callback (fn [event]
                                                          (select! id index)
                                                          (when on-press (on-press event)))
                                                        [id index select! on-press])]
    [item/item (-> entry
                   (dissoc :id :label)
                   (assoc :size (:size entry size)
                          :type (:type entry type)
                          :blur? (:blur? entry blur?)
                          :selected? (= id selected)
                          :disabled? (or disabled? (:disabled? entry))
                          :on-press press!))
     label]))

(defn tabs [{:keys [items actions size type blur? disabled? scroll-props]
             :or   {size 32 type :grey}
             :as   props}]
  (let [[selected select!] (selection/use-selection props)
        actions?           (seq actions)]
    [:rn/view (-> props
                  (dissoc :items :actions :size :type :blur? :disabled? :scroll-props :selected :default-selected :on-select)
                  (assoc :style (rn.utils/add-styles root (:style props))))
     (into [:rn/scroll-view (assoc scroll-props
                                   :horizontal true
                                   :shows-horizontal-scroll-indicator false
                                   :fading-edge-length (if actions? {:start 0 :end 64} 0)
                                   :style (rn.utils/add-styles scroll (:style scroll-props))
                                   :content-container-style (rn.utils/add-styles content
                                                                                 (when-not actions? (style {:padding-right 20}))
                                                                                 (:content-container-style scroll-props)))]
           (map-indexed (fn [index entry]
                          [tab-item {:entry     entry
                                     :index     index
                                     :selected  selected
                                     :select!   select!
                                     :size      size
                                     :type      type
                                     :blur?     blur?
                                     :disabled? disabled?}]))
           items)
     (when actions?
       (into [:rn/scroll-view {:horizontal                        true
                               :shows-horizontal-scroll-indicator false
                               :style                             action-scroll
                               :content-container-style           actions-style}]
             (map (fn [{:keys [label] :as action}]
                    [button/button (-> action
                                       (dissoc :id :label)
                                       (assoc :size (:size action size)
                                              :type (:type action :outline)
                                              :blur? (:blur? action (and blur? (not (:photo? action))))
                                              :disabled? (or disabled? (:disabled? action))))
                     label]))
             actions))]))
