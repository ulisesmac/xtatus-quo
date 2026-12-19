(ns xquo.settings.item.view
  (:require [applied-science.js-interop :as j]
            [react-native.react.core :as react]
            [react-native.utils :as rn.utils]
            [xquo.components.avatar.view :as avatar]
            [xquo.components.button.style :as button-style]
            [xquo.components.button.view :as button]
            [xquo.components.counter.view :as counter]
            [xquo.components.icon.view :as icon]
            [xquo.components.selectors.selector.view :as selector]
            [xquo.components.text.view :as text]
            [xquo.context :as context]
            [xquo.foundations.colors :as colors]
            [xquo.settings.category.context :as category-context]
            [xquo.settings.item.style :as styles]))

(defn- text-view [{:keys [value props font color line-height]}]
  (if (string? value)
    [text/text (assoc props
                      :font            (:font props font)
                      :number-of-lines (:number-of-lines props 1)
                      :ellipsize-mode  (:ellipsize-mode props :tail)
                      :style           (rn.utils/add-styles (styles/text-style color line-height) (:style props)))
     value]
    value))

(defn- leading-view [{:keys [content theme-color blur? pressed?]}]
  (case (:type content)
    :icon
    [icon/view (assoc (:icon content)
                      :size  (get-in content [:icon :size] 20)
                      :color (get-in content [:icon :color] (styles/icon-color theme-color blur? pressed?)))]

    :image
    (let [{:keys [source url] :as props} (:image content)]
      [:rn/image (-> props
                     (dissoc :url)
                     (assoc :source      (or source {:uri url})
                            :resize-mode (:resize-mode props :contain)
                            :style       (rn.utils/add-styles styles/image (:style props))))])

    :avatar
    [avatar/avatar (assoc (:avatar content)
                          :size  (get-in content [:avatar :size] 32)
                          :blur? (get-in content [:avatar :blur?] blur?))]

    :emoji
    [:rn/text {:style styles/emoji} (:text content)]

    :custom
    (:view content)

    nil))

(defn- description-view [{:keys [description props theme-color blur? pressed?]}]
  (let [{:keys [text icon status parts]} (when (map? description) description)
        {:keys [dark-theme?]}            theme-color
        color                            (styles/secondary theme-color blur? pressed?)
        status-color                     (when status (colors/get-color status (if dark-theme? 60 50)))
        text-props                       {:value       (if (string? description) description text)
                                          :props       props
                                          :font        :font/regular-13
                                          :color       color
                                          :line-height 18}]
    (cond
      (vector? description)
      description

      parts
      (into [:rn/view {:style styles/description}]
            (interpose [:rn/view {:style (styles/dot color 2)}])
            (map (fn [part]
                   [text-view (assoc text-props :value part)])
                 parts))

      :else
      [:rn/view {:style [styles/description (when status styles/status-description)]}
       (when status
         [:rn/view {:style (styles/dot status-color 8)}])
       [text-view (assoc-in text-props [:props :style] (rn.utils/add-styles styles/shrink (:style props)))]
       (when icon
         [icon/view (assoc icon
                           :size  (:size icon 16)
                           :color (:color icon color))])])))

(defn- value-view [{:keys [entry theme-color blur? pressed?]}]
  (let [color (styles/secondary theme-color blur? pressed?)]
    (case (:type entry)
      :text
      (let [{:keys [value] :as props} (:text entry)]
        [text-view {:value       value
                    :props       (-> props
                                     (dissoc :value)
                                     (assoc :style (rn.utils/add-styles styles/value (:style props))))
                    :font        :font/regular-15
                    :color       color
                    :line-height 22}])

      :color
      [:rn/view {:style styles/color-slot}
       [:rn/view {:style (styles/dot (colors/get-color (:color entry)) 15)}]]

      :counter
      [counter/counter (-> (:counter entry)
                           (dissoc :value)
                           (assoc :blur? (get-in entry [:counter :blur?] blur?)))
       (get-in entry [:counter :value])]

      :icon
      [icon/view (assoc (:icon entry)
                        :size  (get-in entry [:icon :size] 20)
                        :color (get-in entry [:icon :color] color))]

      :custom
      (:view entry)

      nil)))

(defn- action-button [{:keys [props blur? disabled?]}]
  (let [{:keys [on-press on-press-in on-press-out label]} props
        press!                                            (react/use-callback (fn [event]
                                                                                (j/call event :stopPropagation)
                                                                                (when on-press (on-press event)))
                                                                              [on-press])
        press-in!                                         (react/use-callback (fn [event]
                                                                                (j/call event :stopPropagation)
                                                                                (when on-press-in (on-press-in event)))
                                                                              [on-press-in])
        press-out!                                        (react/use-callback (fn [event]
                                                                                (j/call event :stopPropagation)
                                                                                (when on-press-out (on-press-out event)))
                                                                              [on-press-out])]
    [button/button (-> props
                       (dissoc :label)
                       (assoc :size         (:size props 24)
                              :type         (:type props :outline)
                              :blur?        (:blur? props (and blur? (not (:photo? props))))
                              :disabled?    (or disabled? (:disabled? props))
                              :on-press     press!
                              :on-press-in  press-in!
                              :on-press-out press-out!
                              :style (rn.utils/add-styles (:style props) (when disabled? styles/inherited-disabled))))
     label]))

(defn item [{:keys [title caption content description tags right action title-props description-props
                    blur? disabled? on-press on-press-in on-press-out on-long-press]
             :as   props}]
  (let [theme-color                            (context/use-theme-color)
        grouped?                               (category-context/use-grouped?)
        {:keys [type selector]}                action
        selector?                              (= type :selector)
        {selector-press :on-press
         selector-in    :on-press-in
         selector-out   :on-press-out
         :keys          [on-select selected?]} selector
        controlled?                            (contains? selector :selected?)
        [internal? set-internal!]              (react/use-state false)
        selected?                              (if controlled? selected? internal?)
        disabled?                              (or disabled? (and selector? (:disabled? selector)))
        [pressed? set-pressed!]                (react/use-state false)
        pressable?                             (or selector? on-press on-long-press)
        pressed?                               (and pressable? pressed? (not disabled?))
        component                              (if pressable? :rn/pressable :rn/view)
        row-component                          (if pressable? :animated/view :rn/view)
        content-type                           (:type content)
        tags?                                  (seq tags)
        press!                                 (react/use-callback (fn [event]
                                                                     (when selector?
                                                                       (let [next-selected? (not selected?)]
                                                                         (when-not controlled? (set-internal! next-selected?))
                                                                         (when on-select (on-select next-selected?))
                                                                         (when selector-press (selector-press event))))
                                                                     (when on-press (on-press event)))
                                                                   [selector? selected? controlled? on-select selector-press on-press])
        press-in!                              (react/use-callback (fn [event]
                                                                     (set-pressed! true)
                                                                     (when selector-in (selector-in event))
                                                                     (when on-press-in (on-press-in event)))
                                                                   [selector-in on-press-in])
        press-out!                             (react/use-callback (fn [event]
                                                                     (set-pressed! false)
                                                                     (when selector-out (selector-out event))
                                                                     (when on-press-out (on-press-out event)))
                                                                   [selector-out on-press-out])]
    [component (cond-> props
                 :always (dissoc :title :caption :content :description :tags :right :action
                                 :title-props :description-props :blur? :disabled?
                                 :on-press :on-press-in :on-press-out :on-long-press)
                 :always (assoc :pointer-events (if disabled? :none (:pointer-events props :auto))
                                :style          (rn.utils/add-styles styles/container
                                                                     (when grouped? styles/grouped)
                                                                     (styles/disabled disabled?)
                                                                     (:style props)))
                 pressable? (assoc :disabled      disabled?
                                   :on-press      press!
                                   :on-press-in   press-in!
                                   :on-press-out  press-out!
                                   :on-long-press on-long-press))
     (when pressable?
       [:animated/view {:pointer-events :none :style [(styles/overlay-color (:dark-theme? theme-color) blur?) (styles/overlay pressed?)]}])
     [row-component {:style [(styles/row content-type description tags?)
                             (when pressable?
                               (if pressed?
                                 button-style/pressable-pressed-state-style
                                 button-style/pressable-default-state-style))]}
      (when content
        [:rn/view {:style (styles/leading content-type description tags?)}
         [leading-view {:content content :theme-color theme-color :blur? blur? :pressed? pressed?}]])
      [:rn/view {:style styles/column}
       [:rn/view {:style styles/title-row}
        [text-view {:value       title
                    :props       (assoc title-props :style (rn.utils/add-styles styles/title (:style title-props)))
                    :font        :font/medium-15
                    :color       (styles/foreground theme-color)
                    :line-height 22}]
        (when caption
          [text-view {:value       caption
                      :props       {:style styles/shrink}
                      :font        :font/regular-15
                      :color       (styles/secondary theme-color blur? pressed?)
                      :line-height 22}])]
       (when description
         [description-view {:description description
                            :props       description-props
                            :theme-color theme-color
                            :blur?       blur?
                            :pressed?    pressed?}])
       (when tags?
         (into [:rn/view {:style styles/tags}] tags))]
      (when (or (seq right) action)
        (into [:rn/view {:style (styles/right tags? type (:type (last right)))}]
              (concat (map (fn [entry]
                             [value-view {:entry entry :theme-color theme-color :blur? blur? :pressed? pressed?}])
                           right)
                      [(case type
                         :arrow
                         [icon/view (assoc (:icon action)
                                           :name  (get-in action [:icon :name] :icon/chevron-right)
                                           :size  (get-in action [:icon :size] 20)
                                           :color (get-in action [:icon :color] (styles/secondary theme-color blur? pressed?)))]

                         :selector
                         [:rn/view {:pointer-events :none}
                          [selector/selector (assoc selector
                                                    :selected? selected?
                                                    :disabled? disabled?
                                                    :blur?     (:blur? selector blur?)
                                                    :style     (rn.utils/add-styles styles/inherited-disabled (:style selector)))]]

                         :button
                         [action-button {:props (:button action) :blur? blur? :disabled? disabled?}]

                         nil)])))]]))
