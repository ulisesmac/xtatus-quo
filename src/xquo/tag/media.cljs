(ns xquo.tag.media
  (:require [react-native.utils :as rn.utils :refer [style]]
            [xquo.components.avatar.view :as avatar]
            [xquo.components.icon.view :as icon]
            [xquo.components.text.view :as text]
            [xquo.foundations.colors :as colors]
            [xquo.tag.style :as styles]))

(declare view)

(defn- stack-media [{:keys [entry shape cut-shape size overlap]} options]
  [:svg/svg {:width    size
             :height   size
             :view-box (str "0 0 " size " " size)}
   [:svg/defs
    [:svg/clip-path {:id "tag-stack-shape"}
     [:svg/rect {:width size :height size :rx (styles/corner shape size)}]]
    [:svg/mask {:id         "tag-stack-gap"
                :x          0
                :y          0
                :width      size
                :height     size
                :mask-units :userSpaceOnUse}
     [:svg/rect {:width size :height size :fill :white}]
     [:svg/rect {:x      (- size overlap 1)
                 :y      -1
                 :width  (+ size 2)
                 :height (+ size 2)
                 :rx     (inc (styles/corner cut-shape size))
                 :fill   :black}]]]
   (if (= (:type entry) :image)
     (let [{:keys [image]} entry]
       [:svg/image {:href                  (or (:source image) {:uri (:url image)})
                    :width                 size
                    :height                size
                    :preserve-aspect-ratio (if (= (:resize-mode image) :contain) "xMidYMid meet" "xMidYMid slice")
                    :clip-path             "url(#tag-stack-shape)"
                    :mask                  "url(#tag-stack-gap)"}])
     [:svg/g {:mask "url(#tag-stack-gap)"}
      [:svg/foreign-object {:width size :height size}
       [:rn/view {:collapsable false
                  :style       (style {:width size :height size})}
        [view (assoc entry :size size) options]]]])])

(defn- stack [{:keys [items total size overlap shape count-shape overflow]}
              options]
  (let [size      (or size (:media-size options))
        shape     (or shape (:shape options) :rounded)
        overlap   (or overlap (get styles/stack-overlap size 4))
        overflow? (and total (> total (count items)))
        entries   (cond-> (vec items)
                    overflow? (conj (assoc overflow
                                           :type :count
                                           :value (- total (count items))
                                           :shape (or count-shape shape)
                                           :size size)))]
    (into [:rn/view {:style styles/row}]
          (map-indexed (fn [index entry]
                         (let [next-entry (get entries (inc index))]
                           [:rn/view {:style (style {:margin-left (when (pos? index) (- overlap))})}
                            (if (and (#{:image :avatar} (:type entry)) next-entry)
                              [stack-media {:entry     entry
                                            :shape     (:shape entry shape)
                                            :cut-shape (:shape next-entry shape)
                                            :size      size
                                            :overlap   overlap}
                               (assoc options :media-size size)]
                              [view (assoc entry :size (:size entry size))
                               (assoc options :media-size size)])])))
          entries)))

(defn- groups [{:keys [groups separator more? size overflow] :or {separator "or"}} options]
  (let [size                        (or size (:media-size options))
        {:keys [theme-color blur?]} options
        color                       (styles/secondary theme-color blur?)]
    (into [:rn/view {:style (style {:flex-direction :row :align-items :center :gap 4})}]
          (interpose [text/text {:font  (if (= size 28) :font/medium-13 :font/medium-11)
                                 :style (styles/text-style color (if (= size 28) 18 16))}
                      separator])
          (concat (map (fn [{:keys [items total] :as group}]
                         (let [total (or total (count items))]
                           [stack (assoc group
                                         :type :stack
                                         :count-shape (:count-shape group :rounded)
                                         :overflow (:overflow group overflow)
                                         :size size
                                         :total total
                                         :items (vec (take (if (> total 3) 2 3) items))) options]))
                       groups)
                  (when more? [[view (assoc overflow :type :count :size size) options]])))))

(defn view [{:keys [type size shape background-color] :as content}
            {:keys [theme-color blur? foreground icon-size media-size] :as options}]
  (let [shape      (or shape (:shape options) :rounded)
        size       (or size (if (#{:icon :emoji} type) icon-size media-size))
        background (when background-color (colors/get-color background-color))]
    (case type
      :icon
      (let [{props :icon} content]
        [:rn/view {:style (rn.utils/add-styles (styles/media size shape background)
                                              (when-not background styles/unclipped-icon))}
         [icon/view (assoc props :size (:size props size) :color (:color props (:icon-color options foreground)))]])

      :emoji
      [:rn/view {:style (styles/media size shape background)}
       [:rn/text {:style (styles/emoji size)} (:text content)]]

      :image
      (let [{:keys [source url] :as props} (:image content)]
        [:rn/image (-> props
                       (dissoc :url)
                       (assoc :source (or source {:uri url})
                              :resize-mode (:resize-mode props :cover)
                              :style (rn.utils/add-styles (styles/media size shape background) (:style props))))])

      :avatar
      [avatar/avatar (assoc (:avatar content)
                            :size (get-in content [:avatar :size] size)
                            :blur? (get-in content [:avatar :blur?] blur?))]

      :stack [stack content options]
      :groups [groups content options]

      :count
      [:rn/view {:style (styles/media size shape (or background (styles/fill theme-color blur? :filled nil true)))}
       (if-let [value (:value content)]
         [text/text {:font            (if (>= size 28) :font/medium-13 :font/medium-11)
                     :number-of-lines 1
                     :style           (styles/text-style (colors/get-color (:color content (styles/secondary theme-color blur?))) (if (>= size 28) 18 16))}
          (str "+" value)]
         [icon/view {:name  :icon/options
                     :size  (if (>= size 28) 20 12)
                     :color (colors/get-color (:color content (styles/secondary theme-color blur?)))}])]

      :text
      [text/text (assoc (:props content)
                        :font (get-in content [:props :font] (:font options))
                        :style (rn.utils/add-styles (styles/text-style foreground (:line-height options))
                                                    (get-in content [:props :style])))
       (:text content)]

      :divider
      [:rn/view {:style (style {:width            1
                                :height           (:tag-size options)
                                :background-color (styles/border-color theme-color blur? :outline nil nil nil)})}]

      :custom (:view content)
      nil)))
