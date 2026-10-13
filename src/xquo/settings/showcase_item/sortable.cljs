(ns xquo.settings.showcase-item.sortable
  (:require [react-native.react.core :as react]
            [react-native.utils :as rn.utils :refer [asset-require defstyle]]
            [xquo.components.icon.view :as icon]
            [xquo.context :as context]
            [xquo.settings.showcase-item.style :as styles]
            [xquo.settings.showcase-item.view :as item]))

(def ^:private animation (asset-require "xquo/worklets/sortable_list.js"))

(defstyle ^:private row-style
  {:position     :absolute :top           0                    :left 0 :right 0 :border-radius 16
   :shadow-color :black    :shadow-offset {:width 0 :height 4}})

(defstyle ^:private scroll-style
  {:flex 1})

(defn- row [{:keys [item item-key controller render-item dragging? item-props blur?]}]
  (let [theme-color                       (context/use-theme-color)
        [gesture animated-style measure!] (.useSortableItem animation controller item-key)]
    [:animated/view {:collapsable false :on-layout measure! :style [row-style animated-style]}
     [render-item (assoc item-props
                         :item item
                         :dragging? dragging?
                         :blur? blur?
                         :drag-handle [:gh/gesture-detector {:gesture gesture}
                                       [:rn/view {:collapsable false :style styles/handle}
                                        [icon/view {:name :icon/drag :size 20 :color (styles/icon-color theme-color blur?)}]]])]]))

(defn- render-item [{:keys [item drag-handle dragging? blur?]}]
  [item/showcase-item (-> item (dissoc :id) (assoc :drag-handle drag-handle :dragging? dragging? :blur? (:blur? item blur?)))])

(defn sortable [{:keys [items key-fn render-item on-reorder on-dragging-change item-props blur?]
                 :or   {key-fn :id render-item render-item}
                 :as   props}]
  (let [theme-color                                   (context/use-theme-color)
        keys                                          (react/use-memo #(to-array (map (comp str key-fn) items)) [items key-fn])
        reorder!                                      (react/use-callback (fn [keys]
                                                                            (let [by-key (into {} (map (juxt (comp str key-fn) identity)) items)]
                                                                              (when on-reorder (on-reorder (mapv by-key (array-seq keys))))))
                                                                          [items key-fn on-reorder])
        [scroll-ref scroll-gesture controller
         scroll! layout! content-size!
         container-style placeholder-style dragging?] (.useSortableList animation keys 4 0 reorder! on-dragging-change)]
    [:gh/gesture-detector {:gesture scroll-gesture}
     [:animated/scroll-view (-> props
                                (dissoc :items :key-fn :render-item :on-reorder :on-dragging-change :item-props :blur?)
                                (assoc :ref scroll-ref
                                       :style (rn.utils/add-styles scroll-style (:style props))
                                       :on-scroll scroll!
                                       :scroll-event-throttle 16
                                       :on-content-size-change content-size!
                                       :nested-scroll-enabled true
                                       :bounces false
                                       :remove-clipped-subviews false))
      (into [:animated/view {:collapsable false :on-layout layout! :style container-style}
             [:animated/view {:pointer-events :none
                              :style          [row-style (styles/surface theme-color blur? nil :drop nil) placeholder-style]}]]
            (map (fn [item]
                   ^{:key (str (key-fn item))}
                   [row {:item        item        :item-key  (str (key-fn item)) :controller controller
                         :render-item render-item :dragging? dragging?           :item-props item-props :blur? blur?}]))
            items)]]))
