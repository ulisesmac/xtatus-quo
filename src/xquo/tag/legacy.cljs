(ns xquo.tag.legacy
  (:require [react-native.utils :as rn.utils :refer [style]]
            [xquo.context :as context]
            [xquo.foundations.colors :as colors]
            [xquo.tag.view :as tag]))

(defn standard
  ([props] (standard props nil))
  ([props label]
   [tag/tag (assoc props :size (:size props 32) :variant :outline) label]))

(defn asset [{:keys [variant size option image label blur?] :or {variant :token size 24} :as props}]
  (let [{:keys [dark-theme?]} (context/use-theme-color)
        success               (colors/get-color :color/success (if dark-theme? 60 50))
        badge                 (case option
                                :hold {:icon     {:name :icon/check-circle :color [success (colors/get-color :color/white)]}
                                       :outline? true
                                       :color    :color/success}
                                :add {:icon {:name  :icon/add-circle
                                             :color [(colors/get-color :color/neutral-50) (colors/get-color :color/white)]}}
                                :loading {:icon {:name :icon/loading-circle}}
                                nil)]
    [tag/tag (-> props
                 (dissoc :variant :option :image :label)
                 (assoc :variant :filled
                        :shape (if (= variant :collectible) :squircle :rounded)
                        :size size
                        :content {:type :image :shape :rounded :image image}
                        :badge badge
                        :label-props {:font (if (or (= variant :token) (= size 24)) :font/medium-13 :font/medium-15)}
                        :style (rn.utils/add-styles (when (and (= variant :collectible) (= size 24) dark-theme? (not blur?))
                                                      (style {:opacity 0.8}))
                                                    (:style props))))
     label]))

(defn permissions [{:keys [groups size locked? blur? more-groups? separator-label background-color]
                    :or   {size 24 separator-label "or"}
                    :as   props}]
  (let [{:keys [dark-theme?]} (context/use-theme-color)
        overflow              (cond-> {}
                                (and dark-theme? (= background-color :color/neutral-80)) (assoc :background-color :color/neutral-70)
                                (and dark-theme? blur? (= size 24)) (assoc :color :color/white-80))]
    [tag/tag (-> props
                 (dissoc :groups :locked? :more-groups? :separator-label :background-color)
                 (assoc :size size
                        :variant :filled
                        :shape :squircle
                        :left [{:type :icon
                                :size (if (= size 24) 16 20)
                                :icon {:name (if locked? :icon/lock :icon/lock-open)}}]
                        :content {:type      :groups
                                  :overflow  overflow
                                  :separator separator-label
                                  :more?     more-groups?
                                  :groups    (mapv (fn [{:keys [tokens] :as group}]
                                                     (-> group
                                                         (dissoc :tokens)
                                                         (assoc :items (mapv (fn [image] {:type :image :shape :rounded :image image}) tokens))))
                                                   groups)}
                        :style (rn.utils/add-styles (when background-color (style {:background-color (colors/get-color background-color)}))
                                                    (:style props))))]))

(defn context-tag
  ([props] (context-tag props nil))
  ([{:keys [size type shape image-source image-sources icon icons emoji number number-position prefix prefix-icon
            prefix-divider? suffix chevron-icon chevron-style color state border embedded?]
     :or   {size 24 type :default number-position :end prefix-divider? true chevron-icon :icon/chevron-right}
     :as   props} label]
   (let [{accent :color} (context/use-theme-color)
         color           (or color accent)
         squircle?       (or (= shape :squircle) (and emoji (= type :image)))
         shape           (if squircle? :squircle :rounded)
         media-size      (if (= size 24) 20 28)
         small-icon      (if (= size 24) 12 16)
         content         (cond
                           (= type :multi)
                           {:type  :stack
                            :shape shape
                            :items (into []
                                         (concat
                                          (when (and number (= number-position :start)) [{:type :count :value number}])
                                          (map (fn [source] {:type :image :shape shape :image {:source source :resize-mode :contain}}) image-sources)
                                          (map (fn [{:keys [background-color] :as props}]
                                                 {:type             :icon
                                                  :size             media-size
                                                  :background-color background-color
                                                  :shape            shape
                                                  :icon             (assoc (dissoc props :background-color) :size small-icon
                                                                           :color (:color props (colors/get-color :color/white)))}) icons)
                                          (when (and number (= number-position :end)) [{:type :count :value number}])))}
                           image-source {:type :image :shape shape :image {:source image-source :resize-mode :contain}}
                           (and (= type :image) emoji) {:type             :emoji
                                                        :size             media-size
                                                        :shape            shape
                                                        :background-color (colors/get-color color 50 20)
                                                        :text             emoji}
                           (#{:group :audio} type) {:type             :icon
                                                    :size             media-size
                                                    :background-color (colors/get-color color 50)
                                                    :icon             (assoc icon :size (:size icon small-icon)
                                                                             :color (:color icon (colors/get-color :color/white)))}
                           (= type :icon) {:type :icon :icon icon})
         left            (into [] (concat (when prefix-icon [{:type :icon :size (if (= size 24) 16 20) :icon prefix-icon}])
                                          (when prefix [{:type (if (string? prefix) :text :custom) :text prefix :view prefix}])
                                          (when (and prefix-divider? (or prefix prefix-icon)) [{:type :divider}])
                                          (when (and (= type :multi) icon) [{:type :icon :size (if (= size 24) 16 20) :icon icon}])))]
     [tag/tag (-> props
                  (dissoc :type :image-source :image-sources :icon :icons :emoji :number :number-position :prefix :prefix-icon
                          :prefix-divider? :suffix :chevron-icon :chevron-style :state :border :embedded?)
                  (assoc :size size
                         :shape shape
                         :variant (cond embedded? :plain (= border :outline) :outline :else :filled)
                         :color color
                         :selected? (= state :selected)
                         :content content
                         :gap (cond
                                (= size 24) 4
                                (= type :icon) 2
                                :else 8)
                         :left left
                         :right (when suffix
                                  [{:type :icon
                                    :size (if (= size 24) 16 20)
                                    :icon {:name chevron-icon :style chevron-style}}
                                   {:type (if (string? suffix) :text :custom) :text suffix :view suffix}])
                         :style (rn.utils/add-styles (when (#{:default :image :group :audio} type)
                                                       (style {:padding-right (if (= size 24) 8 12)}))
                                                     (when embedded? (style {:padding-left 0 :padding-right 0}))
                                                     (:style props))))
      label])))
