(ns xquo.preview-list.view
  (:require [react-native.utils :as rn.utils]
            [xquo.components.avatar.view :as avatar]
            [xquo.components.icon.view :as icon]
            [xquo.components.text.view :as text]
            [xquo.context :as context]
            [xquo.preview-list.geometry :as geometry]
            [xquo.preview-list.style :as style]))

(defn- media [{:keys [entry size shape blur?]}]
  (case (:type entry)
    :image
    (let [{:keys [source url] :as props} (:image entry)]
      [:rn/image (-> props
                     (dissoc :url)
                     (assoc :source      (or source {:uri url})
                            :resize-mode (:resize-mode props :cover)
                            :style       (rn.utils/add-styles (style/frame size shape) (:style props))))])

    :avatar
    (let [props (:avatar entry)]
      [:rn/view {:style (style/frame size shape)}
       [:rn/view {:style (when (= size 14) style/small-avatar)}
        [avatar/avatar (assoc props
                              :size  (max 16 size)
                              :shape shape
                              :blur? (:blur? props blur?))]]])

    :custom
    [:rn/view {:style (style/frame size shape)} (:view entry)]

    nil))

(defn- cut-media [{:keys [entry size shape next-shape step blur?]}]
  (let [gap (geometry/separator size)]
    [:svg/svg {:width size :height size :view-box (str "0 0 " size " " size)}
     [:svg/defs
      [:svg/clip-path {:id "preview-shape"}
       [:svg/rect {:width size :height size :rx (geometry/radius size shape)}]]
      [:svg/mask {:id "preview-gap" :x 0 :y 0 :width size :height size :mask-units :userSpaceOnUse}
       [:svg/rect {:width size :height size :fill :white}]
       [:svg/rect {:x      (- step gap)
                   :y      (- gap)
                   :width  (+ size (* 2 gap))
                   :height (+ size (* 2 gap))
                   :rx     (+ gap (geometry/radius size next-shape))
                   :fill   :black}]]]
     (if (and (= (:type entry) :image) (not (get-in entry [:image :style])))
       (let [{:keys [source url resize-mode]} (:image entry)]
         [:svg/image {:href                  (or source {:uri url})
                      :width                 size
                      :height                size
                      :preserve-aspect-ratio (if (= resize-mode :contain) "xMidYMid meet" "xMidYMid slice")
                      :clip-path             "url(#preview-shape)"
                      :mask                  "url(#preview-gap)"}])
       [:svg/g {:clip-path "url(#preview-shape)" :mask "url(#preview-gap)"}
        [:svg/foreign-object {:width size :height size}
         [:rn/view {:collapsable false :style (style/frame size shape)}
          [media {:entry entry :size size :shape shape :blur? blur?}]]]])]))

(defn preview-list [{:keys [items total size shape max-visible blur?]
                     :or   {size 24 shape :circle max-visible 3}
                     :as   props}]
  (let [{:keys [visible remaining step width overflow-width]} (geometry/layout (count items) (or total (count items)) max-visible size shape)
        theme-color                                          (context/use-theme-color)
        entries                                              (vec (take visible items))
        color                                                (style/more-color theme-color blur?)]
    (into [:rn/view (-> props
                        (dissoc :items :total :size :shape :max-visible :blur?)
                        (assoc :style (rn.utils/add-styles (style/container width size) (:style props))))]
          (concat
           (map-indexed (fn [index entry]
                          (let [next-entry (get entries (inc index))
                                item-shape (or (:shape entry) (get-in entry [:avatar :shape]) shape)
                                next-shape (or (:shape next-entry) (get-in next-entry [:avatar :shape]) shape)
                                cut?       (or next-entry (pos? remaining))]
                            [:rn/view {:style (style/position index step size)}
                             (if cut?
                               [cut-media {:entry      entry
                                           :size       size
                                           :shape      item-shape
                                           :next-shape next-shape
                                           :step       step
                                           :blur?      blur?}]
                               [media {:entry entry :size size :shape item-shape :blur? blur?}])]))
                        entries)
           (when (pos? remaining)
             [[:rn/view {:style (style/position visible step size)}
               [:rn/view {:style (style/more theme-color blur? size shape overflow-width)}
                (if (< size 24)
                  [icon/view {:name :icon/options :size 12 :color color}]
                  [text/text {:font            (if (= size 32) :font/medium-13 :font/medium-11)
                              :number-of-lines 1
                              :style           (style/more-text size overflow-width color)}
                   (str "+" remaining)])]]])))))
