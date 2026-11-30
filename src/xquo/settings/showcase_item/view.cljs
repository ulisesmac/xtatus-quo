(ns xquo.settings.showcase-item.view
  (:require [applied-science.js-interop :as j]
            [react-native.react.core :as react]
            [react-native.utils :as rn.utils]
            [xquo.components.avatar.view :as avatar]
            [xquo.components.button.view :as button]
            [xquo.components.button.style :as button-style]
            [xquo.components.icon.view :as icon]
            [xquo.components.selectors.selector.view :as selector]
            [xquo.components.text.view :as text]
            [xquo.context :as context]
            [xquo.settings.item.style :as item-style]
            [xquo.settings.showcase-item.style :as style]))

(defn- media [{:keys [content blur? color]}]
  (case (:type content)
    :avatar
    [avatar/avatar (assoc (:avatar content)
                          :size (get-in content [:avatar :size] 32)
                          :blur? (get-in content [:avatar :blur?] blur?))]

    :image
    (let [{:keys [source url] :as props} (:image content)]
      [:rn/image (-> props
                     (dissoc :url)
                     (assoc :source (or source {:uri url})
                            :resize-mode (:resize-mode props :cover)
                            :style (rn.utils/add-styles style/image (:style props))))])

    :icon
    [:rn/view {:style style/media}
     [icon/view (assoc (:icon content)
                       :size (get-in content [:icon :size] 20)
                       :color (get-in content [:icon :color] color))]]

    :custom (:view content)
    nil))

(defn- action-view [{:keys [action blur? disabled? color secondary selected? select!]}]
  (let [{:keys [type on-press]} action
        component               (if on-press :rn/pressable :rn/view)
        press!                  (react/use-callback (fn [event]
                                                      (j/call event :stopPropagation)
                                                      (when on-press (on-press event)))
                                                    [on-press])
        selector-press!         (react/use-callback (fn [event]
                                                      (j/call event :stopPropagation)
                                                      (when-let [callback (get-in action [:selector :on-press])]
                                                        (callback event)))
                                                    [action])]
    (if (= type :selector)
      [selector/selector (assoc (:selector action)
                                :selected? selected?
                                :disabled? disabled?
                                :blur? (get-in action [:selector :blur?] blur?)
                                :on-select select!
                                :on-press selector-press!)]
      [component (cond-> {:style style/actions}
                   on-press (assoc :on-press press! :disabled disabled? :hit-slop 6))
       (when (#{:privacy :icon} type)
         [icon/view (assoc (:icon action)
                           :name (get-in action [:icon :name] :icon/globe)
                           :size (get-in action [:icon :size] 20)
                           :color (get-in action [:icon :color] color))])
       (when (#{:privacy :arrow} type)
         [icon/view (assoc (:arrow action)
                           :name (get-in action [:arrow :name] :icon/chevron-right)
                           :size (get-in action [:arrow :size] 20)
                           :color (get-in action [:arrow :color] secondary))])])))

(defn- drop-action [{:keys [props theme-color blur? disabled?]}]
  (let [{:keys [label icon selected? on-press]} props
        [width set-width!]                      (react/use-state 0)
        measure!                                (react/use-callback #(set-width! (j/get-in % [:nativeEvent :layout :width])) [])
        press!                                  (react/use-callback (fn [event]
                                                                      (j/call event :stopPropagation)
                                                                      (when on-press (on-press event)))
                                                                    [on-press])]
    [:rn/view {:on-layout measure! :style style/drop-slot}
     [button/button (-> props
                        (dissoc :label :selected?)
                        (assoc :size (:size props 40)
                               :type (:type props :ghost)
                               :on-press press!
                               :blur? (:blur? props (and blur? (not (:photo? props))))
                               :disabled? (or disabled? (:disabled? props))
                               :icon (when icon (assoc icon :side :left :color (:color icon (style/foreground theme-color))))
                               :style (rn.utils/add-styles style/drop-button
                                                           (style/drop-button-state theme-color blur? selected?)
                                                           (:style props))))
      label]
     (when (and (not selected?) (pos? width))
       [:svg/svg {:pointer-events :none :width width :height 48 :style style/drop-overlay}
        [:svg/rect {:x                0.5
                    :y                0.5
                    :width            (- width 1)
                    :height           47
                    :rx               11.5
                    :fill             :none
                    :stroke           (style/drop-border theme-color blur?)
                    :stroke-width     1
                    :stroke-dasharray "3 4"}]])]))

(defn- drop-actions-view [{:keys [actions theme-color blur? disabled?]}]
  (into [:rn/view {:style style/drop-actions}]
        (map (fn [props]
               [drop-action {:props props :theme-color theme-color :blur? blur? :disabled? disabled?}]))
        actions))

(defn showcase-item [{:keys [title description title-props description-props title-icons content
                             action drag-handle dragging? state empty-label drop-actions
                             blur? disabled? on-press on-press-in on-press-out]
                      :as   props}]
  (let [{:keys [dark-theme?] :as theme-color} (context/use-theme-color)
        [width set-width!]                    (react/use-state 0)
        [pressed? set-pressed!]               (react/use-state false)
        [internal? set-internal!]             (react/use-state false)
        state                                 (if (seq drop-actions) :drop state)
        selector?                             (= (:type action) :selector)
        controlled?                           (contains? (:selector action) :selected?)
        selected?                             (if controlled? (get-in action [:selector :selected?]) internal?)
        blocked?                              (or disabled? dragging? (get-in action [:selector :disabled?]))
        pressed?                              (and pressed? (not blocked?))
        pressable?                            (and (not= state :drop) (or on-press selector?))
        component                             (if pressable? :rn/pressable :rn/view)
        color                                 (style/icon-color theme-color blur?)
        secondary                             (style/secondary theme-color blur?)
        select!                               (react/use-callback (fn [value]
                                                                    (when-not controlled? (set-internal! value))
                                                                    (when-let [callback (get-in action [:selector :on-select])]
                                                                      (callback value)))
                                                                  [controlled? action])
        press!                                (react/use-callback (fn [event]
                                                                    (when selector? (select! (not selected?)))
                                                                    (when on-press (on-press event)))
                                                                  [selector? selected? select! on-press])
        press-in!                             (react/use-callback (fn [event]
                                                                    (set-pressed! true)
                                                                    (when on-press-in (on-press-in event)))
                                                                  [on-press-in])
        press-out!                            (react/use-callback (fn [event]
                                                                    (set-pressed! false)
                                                                    (when on-press-out (on-press-out event)))
                                                                  [on-press-out])
        feedback-style                        (when pressable?
                                                (if pressed?
                                                  button-style/pressable-pressed-state-style
                                                  button-style/pressable-default-state-style))
        measure!                              (react/use-callback (fn [event]
                                                                    (set-width! (j/get-in event [:nativeEvent :layout :width]))
                                                                    (when-let [callback (:on-layout props)] (callback event)))
                                                                  [(:on-layout props)])]
    [component (cond-> props
                 :always (dissoc :title :description :title-props :description-props :title-icons :content
                                 :action :drag-handle :dragging? :state :empty-label :drop-actions
                                 :blur? :disabled? :on-press :on-press-in :on-press-out)
                 :always (assoc :on-layout measure!
                                :style (rn.utils/add-styles style/container
                                                            (style/surface theme-color blur? drag-handle state disabled?)
                                                            (:style props)))
                 pressable? (assoc :disabled blocked? :on-press press! :on-press-in press-in! :on-press-out press-out!))
     [:animated/view {:pointer-events :none
                      :style          [style/overlay (item-style/overlay-color dark-theme? blur?) (item-style/overlay pressed?)]}]
     (cond
       (seq drop-actions)
       [drop-actions-view {:actions drop-actions :theme-color theme-color :blur? blur? :disabled? blocked?}]

       (= state :empty)
       [:rn/view {:style style/empty-container}
        [text/text {:font :font/regular-13 :style [style/centered (style/text-style secondary 18)]} empty-label]]

       (= state :drop)
       nil

       :else
       [:animated/view {:style [style/row feedback-style]}
        drag-handle
        [:rn/view {:style style/identity-row}
         (when content [media {:content content :blur? blur? :color color}])
         [:rn/view {:style style/text-column}
          (into [:rn/view {:style style/title-row}
                 [text/text (assoc title-props
                                   :font (:font title-props :font/medium-15)
                                   :number-of-lines (:number-of-lines title-props 1)
                                   :style (rn.utils/add-styles style/title
                                                               (style/text-style (style/foreground theme-color) 22)
                                                               (:style title-props))) title]]
                (map (fn [props]
                       [icon/view (assoc props :size (:size props 20) :color (:color props color))]))
                (cond-> (vec title-icons)
                  (= state :hidden) (conj {:name :icon/hide})))
          (when description
            [text/text (assoc description-props
                              :font (:font description-props :font/regular-13)
                              :number-of-lines (:number-of-lines description-props 1)
                              :style (rn.utils/add-styles (style/text-style secondary 18) (:style description-props)))
             description])]]
        (when action
          [action-view {:action    action    :blur?     blur?     :disabled? blocked? :color color
                        :secondary secondary :selected? selected? :select!   select!}])])
     (when (and (#{:hidden :empty} state) (pos? width))
       [:svg/svg {:pointer-events :none :width width :height 56 :style style/overlay}
        [:svg/rect {:x                0.5
                    :y                0.5
                    :width            (- width 1)
                    :height           55
                    :rx               15.5
                    :fill             :none
                    :stroke           (style/border-color theme-color blur?)
                    :stroke-width     1
                    :stroke-dasharray "3 4"}]])]))
