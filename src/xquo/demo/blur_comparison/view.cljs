(ns xquo.demo.blur-comparison.view
  (:require [react-native.react.core :as react]
            [react-native.safe-area-context.core :as safe-area]
            [react-native.utils :as rn.utils :refer [asset-require]]
            [xquo.context :as context]
            [xquo.core :as xquo]
            [xquo.demo.blur-comparison.style :as style]
            [xquo.demo.controls :as controls]
            [xquo.demo.navbar :as navbar]
            [xquo.foundations.colors :as colors]))

(def ^:private references
  {:theme/light (asset-require "xquo-demo/blur-comparison/light-figma.png")
   :theme/dark  (asset-require "xquo-demo/blur-comparison/dark-figma.png")})

(def ^:private composer-references
  {:theme/light (asset-require "xquo-demo/blur-comparison/composer-light-figma.png")
   :theme/dark  (asset-require "xquo-demo/blur-comparison/composer-dark-figma.png")})

(def ^:private examples
  [{:value :messenger :label "Messenger"}
   {:value :composer :label "Composer"}])

(def ^:private alisher
  {:name    "Alisher Yakupov"
   :address "zQ3...9d4Gs0"
   :photo   (asset-require "xquo-demo/blur-comparison/alisher.png")})

(def ^:private alicia
  {:name     "Alicia Peterson"
   :address  "zQ3…r2d2YC"
   :contact? true
   :photo    (asset-require "xquo-demo/blur-comparison/alicia.png")})

(def ^:private photo-rows
  [[{:source      (asset-require "xquo-demo/blur-comparison/photo-1.jpg")
     :resize-mode :cover
     :style       style/photo-top-left}
    {:source      (asset-require "xquo-demo/blur-comparison/photo-2.jpg")
     :resize-mode :cover
     :style       style/photo-top-right}]
   [{:source      (asset-require "xquo-demo/blur-comparison/photo-3.png")
     :resize-mode :cover
     :style       style/photo-bottom-left}
    {:source      (asset-require "xquo-demo/blur-comparison/photo-4.jpg")
     :resize-mode :cover
     :style       style/photo}
    {:source      (asset-require "xquo-demo/blur-comparison/photo-5.jpg")
     :resize-mode :cover
     :style       style/photo}
    {:source      (asset-require "xquo-demo/blur-comparison/photo-6.jpg")
     :resize-mode :cover
     :style       style/photo-bottom-right}]])

(defn- pressed! []
  (js/alert "Pressed"))

(defn- gallery []
  (let [theme (context/use-theme)]
    (into [:rn/view {:style (style/gallery theme)}]
          (map (fn [photos height]
                 (into [:rn/view {:style (style/photo-row theme height)}]
                       (map (fn [props] [:rn/image props]))
                       photos))
               photo-rows
               [146 73]))))

(defn- message [{:keys           [name address photo time text contact?]
                 container-style :style}
                & children]
  (let [{:keys [theme color]} (context/use-theme-color)]
    [:rn/view {:style (rn.utils/add-styles style/message container-style)}
     [xquo/avatar {:size     32
                   :content  {:type :image :image {:source photo}}
                   :badge    {:status :online}
                   :on-press pressed!
                   :style    style/message-avatar}]
     (into [:rn/view {:style style/message-content}
            [:rn/view {:style style/author}
             [:rn/view {:style style/author-name}
              [xquo/text {:font :font/semibold-13 :style style/name-text} name]
              (when contact?
                [xquo/icon {:name  :icon/user-circle
                            :size  12
                            :color [(colors/themed theme color)
                                    (colors/get-color :color/white)]
                            :style style/contact-icon}])]
             [:rn/view {:style style/metadata}
              [xquo/text {:font :font/monospace-11 :style (style/secondary-text theme)} address]
              [xquo/text {:font :font/regular-11 :style (style/secondary-text theme)} "·"]
              [xquo/text {:font :font/regular-11 :style (style/secondary-text theme)} time]]]
            [xquo/text {:font :font/regular-15 :style style/message-text} text]]
           children)]))

(defn- live-scene [{:keys [blur? figma-tint?]}]
  (let [{:keys [theme light-theme?] :as theme-color} (context/use-theme-color)]
    [:rn/view {:style [style/sample (style/sample-background theme figma-tint?)]}
     [:rn/view {:style (style/messages theme)}
      [message (assoc alisher
                      :time  "09:30"
                      :text  "Some photos from my trip to Hong Kong!"
                      :style (style/photo-message theme figma-tint?))
       [gallery]]
      [message (assoc alisher
                      :time "09:30"
                      :text "Oh wow! Those are some great pictures! Let me show you some I took!")]
      [message (assoc alicia
                      :time "22:41"
                      :text (if light-theme?
                              "Can’t wait either!\nOff topic: You already buy the NFT?"
                              "Can’t wait either! Off topic: You already buy the NFT?"))]
      [message (assoc alisher
                      :time "22:48"
                      :text "Some photos from my trip to Dubai!")]]
     [:effect/view {:pointer-events :none
                    :effect         :blur
                    :blur-amount    (if blur? 40 0)
                    :theme          theme
                    :style          (style/backdrop theme-color figma-tint?)}]
     [xquo/page-nav {:blur?  true
                     :left   {:icon {:name :icon/cross} :on-press pressed!}
                     :center {:title       (:name alicia)
                              :description "Online"
                              :content     {:type   :avatar
                                            :avatar {:size    32
                                                     :content {:type :image :image {:source (:photo alicia)}}
                                                     :badge   {:status :online}}}
                              :on-press    pressed!}
                     :right  [{:icon {:name :icon/options} :on-press pressed!}]
                     :style  style/foreground}]]))

(defn- composer-scene [{:keys [blur? figma-tint?]}]
  (let [{:keys [theme] :as theme-color} (context/use-theme-color)]
    [:rn/view {:style [style/sample style/composer-sample (style/sample-background theme figma-tint?)]}
     [:rn/view {:style (style/composer-messages theme-color)}
      [message (assoc alisher
                      :time "22:48"
                      :text "Some photos from my trip to Hong Kong!")
       [:rn/view {:style style/composer-gallery}
        [:rn/image {:source      (asset-require "xquo-demo/blur-comparison/composer-street.jpg")
                    :resize-mode :cover
                    :style       style/composer-main-photo}]
        [:rn/view {:style style/composer-side-photos}
         [:rn/image {:source      (asset-require "xquo-demo/blur-comparison/composer-table.jpg")
                     :resize-mode :cover
                     :style       style/composer-top-photo}]
         [:rn/image {:source      (asset-require "xquo-demo/blur-comparison/composer-pears.jpg")
                     :resize-mode :cover
                     :style       style/composer-bottom-photo}]]]]]
     [:effect/view {:pointer-events :none
                    :effect         :blur
                    :blur-amount    (if blur? 40 0)
                    :theme          theme
                    :style          [(style/backdrop theme-color figma-tint?) style/composer-backdrop]}]
     [xquo/page-nav {:blur?  true
                     :left   {:icon {:name :icon/arrow-left} :on-press pressed!}
                     :center {:title [:rn/view {:style style/channel-title}
                                      [xquo/text {:style style/channel-emoji} "🍑"]
                                      [xquo/text {:font :font/semibold-15} "# general"]]
                              :icons [{:name :icon/lock-open}]}
                     :right  [{:icon {:name :icon/options} :on-press pressed!}]
                     :style  style/foreground}]
     [:effect/view {:pointer-events :none
                    :effect         :blur
                    :blur-amount    (if blur? 40 0)
                    :theme          theme
                    :style          style/composer-banner}]
     [xquo/banner-standard {:title    "Be respectful of fellow community member..."
                            :icon     {:name :icon/pin}
                            :counter  2
                            :on-press pressed!
                            :style    [style/composer-banner
                                       (when figma-tint? style/composer-reference-banner-tint)]}]]))

(defn screen [_]
  (let [{:keys [top bottom]}          (safe-area/use-insets)
        [theme set-theme!]          (react/use-state (context/use-theme))
        [blur? set-blur!]           (react/use-state true)
        [figma-tint? set-figma-tint!] (react/use-state false)
        [example set-example!]      (react/use-state :composer)
        composer?                   (= example :composer)
        reference                   (if composer? composer-references references)
        scene                       (if composer? composer-scene live-scene)]
    [context/provider {:theme theme}
     [:rn/view {:style (style/root theme top bottom)}
      [:rn/scroll-view {:content-container-style style/content}
       [xquo/text {:font :font/semibold-15} "Figma reference"]
       [:rn/view {:style [style/sample (when composer? style/composer-sample)]}
        [:rn/image {:source (reference theme) :resize-mode :stretch :style style/artwork}]]
       [xquo/text {:font :font/semibold-15}
        (if blur? "Xquo components · blur 40" "Xquo components · tint only")]
       [scene {:blur? blur? :figma-tint? figma-tint?}]
       [:rn/view {:style style/controls}
        [controls/choice {:label     "Example"
                          :value     example
                          :options   examples
                          :on-change set-example!}]
        [controls/checkbox {:label "Blur enabled" :value blur? :on-change set-blur!}]
        [controls/checkbox {:label "Figma reference colors" :value figma-tint? :on-change set-figma-tint!}]
        [xquo/text {:font :font/regular-13}
         "Live Xquo components at 375 × 240 with original photo assets. OS status icons are excluded."]]]
      [navbar/view {:title "Blur comparison" :top top :on-theme-change set-theme!}]]]))
