(ns xquo.drawer.bottom-actions.view
  (:require [applied-science.js-interop :as j]
            [react-native.react.core :as react]
            [react-native.utils :as rn.utils]
            [xquo.components.button.view :as button]
            [xquo.components.icon.view :as icon]
            [xquo.components.info.info-message.view :as info-message]
            [xquo.tag.view :as tag]
            [xquo.components.text.view :as text]
            [xquo.context :as context]
            [xquo.drawer.bottom-actions.style :as style]))

(defn- error-description [{:keys [text text-style]}]
  (let [[position set-position!] (react/use-state nil)
        measure!                 (react/use-callback
                                  (fn [event]
                                    (when-let [line (j/get-in event [:nativeEvent :lines 0])]
                                      (let [next-position [(j/get line :x)
                                                           (+ (j/get line :y) (/ (- (j/get line :height) 16) 2))]]
                                        (set-position! (fn [previous]
                                                         (if (= previous next-position) previous next-position))))))
                                  [])]
    [:rn/view {:style style/description-message}
     [text/text {:font :font/regular-13 :style text-style :on-text-layout measure!}
      [:rn/view {:style style/error-icon-space}]
      text]
     (when position
       [icon/view {:name  :icon/alert-outline
                   :size  16
                   :color (.-color text-style)
                   :style (style/error-icon position)}])]))

(defn- description-view [{:keys [blur? scroll? description context-tag]}]
  (let [theme-color                    (context/use-theme-color)
        {:keys [position status text]
         icon-props :icon}             description
        error?                         (= status :error)
        text-style                     (style/text theme-color blur? scroll? position error?)]
    [:rn/view {:style (style/description position error?)}
     (cond
       icon-props
       [info-message/info-message {:icon       icon-props
                                   :text-align :center
                                   :status     status
                                   :blur?      blur?
                                   :color      (.-color text-style)
                                   :style      style/description-message}
        text]

       error?
       [error-description {:text text :text-style text-style}]

       :else
       [text/text {:font :font/regular-13 :style text-style} text])
     (when context-tag
       [tag/tag (-> context-tag
                    (dissoc :label)
                    (assoc :variant (:variant context-tag :filled)
                           :blur? (:blur? context-tag blur?)))
        (:label context-tag)])]))

(defn bottom-actions [{:keys [buttons description context-tag blur? scroll?] :as props}]
  (let [{:keys [dark-theme?]} (context/use-theme-color)
        description-position  (:position description)
        dark-solid?           (and dark-theme? (not blur?) (not scroll?))
        secondary-type        (if (and dark-solid? (not= description-position :top)) :dark-grey :grey)
        secondary-blur?       (or scroll? (and dark-theme? blur?))]
    [:rn/view (-> props
                  (dissoc :buttons :description :context-tag :blur? :scroll?)
                  (assoc :style (rn.utils/add-styles style/container (:style props))))
     (when (= description-position :top)
       [description-view {:blur?       blur?
                          :scroll?     scroll?
                          :description description
                          :context-tag context-tag}])
     (into [:rn/view {:style style/actions}]
           (map-indexed (fn [index action]
                          (let [primary? (or (= (count buttons) 1) (pos? index))]
                            [button/button (-> action
                                               (dissoc :label)
                                               (assoc :size  (:size action 40)
                                                      :type  (:type action (if primary? :primary secondary-type))
                                                      :blur? (:blur? action (and (not primary?)
                                                                                 (not (:photo? action))
                                                                                 secondary-blur?))
                                                      :style (rn.utils/add-styles style/action (:style action))))
                             (:label action)])))
           buttons)
     (when (= description-position :bottom)
       [description-view {:blur?       blur?
                          :scroll?     scroll?
                          :description description}])]))
