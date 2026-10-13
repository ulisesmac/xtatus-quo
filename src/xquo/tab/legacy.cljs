(ns xquo.tab.legacy
  (:require [applied-science.js-interop :as j]
            [react-native.core :as rn]
            [react-native.gesture-handler.core :as gh]
            [react-native.reanimated.core :as rnr]
            [react-native.safe-area-context.core :as safe-area]
            [xquo.tab.pager.style :as style]
            [xquo.tab.segmented.view :as segmented]
            [xquo.worklets.unified-tab :as unified-tab-worklets]))

(defn- create-pan-gesture
  [content-count gesture-start-index last-tab-index select-index! tab-progress window-width]
  (let [gesture (gh/gesture-pan)]
    (j/call gesture :enabled (> content-count 1))
    (j/call gesture :activeOffsetX #js[-12 12])
    (j/call gesture :failOffsetY #js[-14 14])
    (j/call gesture :onBegin (unified-tab-worklets/pan-on-begin tab-progress gesture-start-index))
    (j/call gesture :onUpdate (unified-tab-worklets/pan-on-update tab-progress
                                                                  gesture-start-index
                                                                  last-tab-index
                                                                  window-width))
    (j/call gesture :onEnd (unified-tab-worklets/pan-on-end tab-progress
                                                            gesture-start-index
                                                            window-width
                                                            last-tab-index
                                                            select-index!))
    (j/call gesture :onFinalize (unified-tab-worklets/pan-on-finalize tab-progress
                                                                      gesture-start-index))
    gesture))

(defn- selected-tab-index [items selected-tab]
  (first (keep-indexed (fn [index {:keys [id]}]
                         (when (= id selected-tab)
                           index))
                       items)))

(defn unified-tab-content [{:keys [active-index translate-x]} & children]
  (let [content-count (count children)
        track-state   (if translate-x
                        (style/content-track-animated-state translate-x)
                        (style/content-track-state active-index content-count))]
    [:rn/view {:style style/content-root}
     (into [:animated/view {:style [style/content-track
                                    (style/content-track-layout content-count)
                                    track-state]}]
           (map (fn [child]
                  [:rn/view {:style style/content-page}
                   child]))
           children)]))

(defn- tabs-section
  [{:keys [blur? current-selected-tab items select-tab! size tab-progress type]}]
  (let [indicator-x   (unified-tab-worklets/use-indicator-translate-x tab-progress)
        indicator-gap (unified-tab-worklets/use-indicator-gap-translate-x tab-progress)
        press!        (rn/use-callback (fn [id index]
                                         (unified-tab-worklets/select-tab tab-progress index)
                                         (select-tab! id index))
                                       [tab-progress select-tab!])
        items         (mapv (fn [{:keys [id content icon emoji selected-icon] :as item}]
                              (-> item
                                  (dissoc :content :icon :emoji :selected-icon)
                                  (assoc :label content
                                         :content (cond
                                                    icon {:type :icon
                                                          :icon (cond-> icon
                                                                  (= id current-selected-tab) (into selected-icon))}
                                                    emoji {:type :emoji :text emoji}))))
                            items)]
    [segmented/control {:items     items
                        :selected  current-selected-tab
                        :on-select press!
                        :size      (or size 32)
                        :type      (or type :grey)
                        :blur?     blur?}
     {:translate-x     indicator-x
      :gap-translate-x (if (= size 24) 0 indicator-gap)}]))

(defn- content-section
  [{:keys [items select-tab! selected-index tab-progress]}
   & children]
  (let [content-count       (count children)
        last-tab-index      (dec (count items))
        window-width        (:width (safe-area/use-window))
        gesture-start-index (rnr/use-shared-value selected-index)
        content-translate-x (unified-tab-worklets/use-content-translate-x tab-progress window-width)
        select-index!       (rn/use-callback
                             (fn [index]
                               (select-tab! (:id (nth items index)) index))
                             [items select-tab!])
        pan-gesture         (rn/use-memo
                             (fn []
                               (create-pan-gesture content-count
                                                   gesture-start-index
                                                   last-tab-index
                                                   select-index!
                                                   tab-progress
                                                   window-width))
                             [content-count last-tab-index select-index! window-width])]
    [:gh/gesture-detector {:gesture pan-gesture}
     (into [unified-tab-content {:active-index selected-index
                                 :translate-x  content-translate-x}]
           children)]))

(defn view
  [{:keys [blur? initial-selected items on-select selected-tab size type]}
   & children]
  (let [[internal-selected-tab
         set-internal-selected-tab!] (rn/use-state (or initial-selected (:id (first items))))
        current-selected-tab         (or selected-tab internal-selected-tab)
        selected-index               (selected-tab-index items current-selected-tab)
        tab-progress                 (rnr/use-shared-value selected-index)
        select-tab!                  (rn/use-callback
                                      (fn [id index]
                                        (when-not selected-tab
                                          (set-internal-selected-tab! id))
                                        (when on-select
                                          (on-select id index)))
                                      [on-select selected-tab])]
    (rn/use-effect
     (fn []
       (unified-tab-worklets/select-tab tab-progress selected-index))
     [selected-index])
    (if (seq children)
      [:rn/view {:style style/root-with-content}
       [tabs-section {:blur?                blur?
                      :current-selected-tab current-selected-tab
                      :items                items
                      :select-tab!          select-tab!
                      :selected-index       selected-index
                      :size                 size
                      :tab-progress         tab-progress
                      :type                 type}]
       (into [content-section {:items          items
                               :select-tab!    select-tab!
                               :selected-index selected-index
                               :tab-progress   tab-progress}]
             children)]
      [tabs-section {:blur?                blur?
                     :current-selected-tab current-selected-tab
                     :items                items
                     :select-tab!          select-tab!
                     :selected-index       selected-index
                     :size                 size
                     :tab-progress         tab-progress
                     :type                 type}])))
