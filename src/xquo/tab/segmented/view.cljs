(ns xquo.tab.segmented.view
  (:require [applied-science.js-interop :as j]
            [react-native.react.core :as react]
            [react-native.reanimated.core :as rnr]
            [react-native.utils :as rn.utils]
            [xquo.context :as context]
            [xquo.tab.segmented-item.view :as item]
            [xquo.tab.segmented.style :as styles]
            [xquo.tab.selection :as selection]
            [xquo.worklets.unified-tab :as tabs]))

(defn- item-props [{:keys [size type blur? disabled?]} entry]
  (assoc entry
         :size      (- size 4)
         :type      (:type entry type)
         :blur?     (:blur? entry blur?)
         :disabled? (or disabled? (:disabled? entry))
         :style     (rn.utils/add-styles styles/item (:style entry))))

(defn- segment [{:keys [entry index select! options]}]
  (let [{:keys [id label on-press]} entry
        press!                      (react/use-callback
                                     (fn [event]
                                       (select! id index)
                                       (when on-press (on-press event)))
                                     [id index select! on-press])]
    [item/segmented-item (-> (item-props options entry)
                             (dissoc :id :label)
                             (assoc :selected? false :on-press press!))
     label]))

(defn- indicator [{:keys [items index progress options]}]
  (let [{:keys [size type blur?]} options
        theme-color              (context/use-theme-color)
        [width set-width!]       (react/use-state 0)
        measure!                 (react/use-callback #(set-width! (j/get-in % [:nativeEvent :layout :width])) [])
        local                    (rnr/use-shared-value index)
        position                 (or progress local)
        gap                      (styles/gap size)
        step                     (/ (+ width gap) (count items))
        highlight-x              (tabs/use-content-translate-x position (- step))
        content-x                (tabs/use-content-translate-x position step)]
    (react/use-effect
     (fn []
       (when-not progress (tabs/select-tab local index)))
     [progress local index])
    ;; Counter-translate the selected artwork under the moving clip. Only the
    ;; original segments own presses, refs and layout callbacks.
    [:rn/view {:style                         styles/indicator-frame
               :on-layout                     measure!
               :pointer-events                :none
               :accessibility-elements-hidden true
               :important-for-accessibility   :no-hide-descendants}
     (when (pos? width)
       [:animated/view {:style (styles/indicator theme-color size type blur? (- step gap) highlight-x)}
        (into [:animated/view {:style (styles/selected-row width gap content-x)}]
              (map (fn [{:keys [id label] :as entry}]
                     [item/segmented-item (-> (item-props options entry)
                                              (select-keys [:size :type :blur? :disabled? :content :counter
                                                            :color :notification? :label-props :style])
                                              (assoc :key id :selected? true))
                      label]))
              items)])]))

(defn control [{:keys [items size type blur? disabled? progress]
                :or   {size 32 type :grey}
                :as   props}]
  (let [theme-color        (context/use-theme-color)
        [selected select!] (selection/use-selection props)
        index              (selection/index-of items selected)
        options            {:size size :type type :blur? blur? :disabled? disabled?}]
    [:rn/view (-> props
                  (dissoc :items :size :type :blur? :disabled? :selected :default-selected :on-select :progress)
                  (assoc :style (rn.utils/add-styles styles/root (:style props))))
     [:rn/view {:style (styles/track theme-color size type blur?)}
      (map-indexed (fn [i entry]
                     [segment {:key     (:id entry)
                               :entry   entry
                               :index   i
                               :options options
                               :select! select!}])
                   items)
      (when index
        [indicator {:items    items
                    :index    index
                    :progress progress
                    :options  options}])]]))
