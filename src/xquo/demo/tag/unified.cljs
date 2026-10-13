(ns xquo.demo.tag.unified
  (:require [react-native.react.core :as react]
            [react-native.utils :refer [style]]
            [xquo.context :as context]
            [xquo.core :as xquo]
            [xquo.demo.assets :as assets]
            [xquo.demo.preview-assets :as preview-assets]
            [xquo.demo.controls :as controls]
            [xquo.demo.screen :as screen]
            [xquo.foundations.colors :as colors]))

(defn- pressed! [] (js/alert "Tag pressed"))

(def ^:private pictures
  [{:type :image :image {:source assets/profile-testing-1}}
   {:type :image :image {:source assets/profile-testing-2}}
   {:type :image :image {:source assets/profile-testing-3}}])

(def ^:private defaults
  {:standard   {:variant :outline :shape :rounded :size 32}
   :identity   {:variant :filled :shape :rounded :size 24}
   :image      {:variant :filled :shape :squircle :size 24}
   :badge      {:variant :filled :shape :rounded :size 24}
   :status     {:variant :tinted :shape :rounded :size 24}
   :count      {:variant :filled :shape :rounded :size 24}
   :tiny       {:variant :outline :shape :squircle :size 16}
   :stack      {:variant :filled :shape :rounded :size 24}
   :groups     {:variant :filled :shape :squircle :size 24}
   :network    {:variant :outline :shape :squircle :size 24}
   :channel    {:variant :filled :shape :rounded :size 24}
   :collection {:variant :outline :shape :rounded :size 32}})

(defn- example [{:keys [pattern size variant shape color label selected? disabled? blur?]}]
  (let [{:keys [dark-theme?]} (context/use-theme-color)
        semantic              (colors/get-color color (if dark-theme? 60 50))
        white                 (colors/get-color :color/white)
        content               (case pattern
                                :standard {:type :emoji :text "🌿"}
                                :identity {:type :avatar :avatar {:content {:type :image :image {:source assets/profile-testing-1}}}}
                                :image {:type :image :image {:source preview-assets/ceramics}}
                                :badge {:type :image :image {:source preview-assets/coast}}
                                :status {:type :icon
                                         :icon {:name  (if (= color :color/danger) :icon/cross-circle :icon/check-circle)
                                                :color [semantic white]}}
                                :count {:type :count :value 48}
                                :stack {:type :stack :items (subvec pictures 0 2) :total 7 :shape shape}
                                :groups {:type   :groups
                                         :groups [{:items (subvec pictures 0 2) :total 7}
                                                  {:items [(last pictures)]}]}
                                :network {:type :stack :size 14 :shape :rounded :overlap 2 :items pictures}
                                :channel {:type :avatar :avatar {:content {:type :image :image {:source assets/profile-testing-2}}}}
                                nil)]
    (if (= pattern :collection)
      [xquo/tags {:right [xquo/tag {:size size :content {:type :icon :icon {:name :icon/add}} :blur? blur? :on-press pressed!}]}
       [xquo/tag {:size size :content {:type :emoji :text "🌿"} :blur? blur? :on-press pressed!} "Nature"]
       [xquo/tag {:size size :content {:type :emoji :text "🎨"} :blur? blur? :on-press pressed!} "Design"]
       [xquo/tag {:size size :content {:type :emoji :text "🎵"} :blur? blur? :on-press pressed!} "Music"]
       [xquo/tag {:size size :content {:type :emoji :text "📷"} :blur? blur? :on-press pressed!} "Photos"]]
      [xquo/tag {:style     (style {:align-self :center})
                 :size      size
                 :variant   variant
                 :shape     shape
                 :color     color
                 :content   content
                 :left      (when (= pattern :groups)
                              [{:type :icon :size (if (= size 32) 20 16) :icon {:name :icon/lock}}])
                 :right     (when (= pattern :channel)
                              [{:type :icon :size (if (= size 32) 20 16) :icon {:name :icon/chevron-right}}
                               {:type :text :text "#general"}])
                 :badge     (when (= pattern :badge)
                              {:icon     {:name :icon/check-circle :color [semantic white]}
                               :outline? true
                               :color    color})
                 :selected? selected?
                 :disabled? disabled?
                 :blur?     blur?
                 :on-press  pressed!}
       (when-not (#{:count :stack :groups} pattern) label)])))

(def ^:private gallery-items
  [[:standard "Outline"]
   [:identity "Avatar"]
   [:image "Rounded image"]
   [:badge "Badge"]
   [:status "Semantic"]
   [:count "Count"]
   [:tiny "Tiny"]
   [:stack "Stack"]
   [:groups "Groups"]
   [:network "Small stack"]])

(defn- gallery [{:keys [blur? selected? disabled?]}]
  (into [:rn/view {:style (style {:flex-direction :row :flex-wrap :wrap :justify-content :center :gap 8})}]
        (map (fn [[pattern label]]
               [:rn/view {:style (style {:width 132 :min-height 44 :gap 4 :align-items :center})}
                [xquo/text {:font :font/regular-11} label]
                [example (assoc (defaults pattern)
                                :pattern pattern
                                :label "Tag"
                                :color (if (#{:status :badge} pattern) :color/success :color/primary)
                                :blur? blur?
                                :selected? selected?
                                :disabled? disabled?)]]))
        gallery-items))

(defn screen [{:keys [pattern] :or {pattern :standard}}]
  (let [[gallery? set-gallery!]   (react/use-state true)
        [pattern set-pattern!]    (react/use-state pattern)
        [label set-label!]        (react/use-state "Tag")
        [size set-size!]          (react/use-state (:size (defaults pattern)))
        [variant set-variant!]    (react/use-state (:variant (defaults pattern)))
        [shape set-shape!]        (react/use-state (:shape (defaults pattern)))
        [color set-color!]        (react/use-state :color/primary)
        [selected? set-selected!] (react/use-state nil)
        [disabled? set-disabled!] (react/use-state nil)
        [blur? set-blur!]         (react/use-state nil)
        choose!                   (react/use-callback (fn [pattern]
                                                        (let [{:keys [size variant shape]} (defaults pattern)]
                                                          (set-gallery! false)
                                                          (set-pattern! pattern)
                                                          (set-size! size)
                                                          (set-variant! variant)
                                                          (set-shape! shape)
                                                          (set-color! (if (#{:status :badge} pattern) :color/success :color/primary))))
                                                      [])]
    [screen/screen {:title   "Tag"
                    :blur?   blur?
                    :preview (if gallery?
                               [gallery {:blur? blur? :selected? selected? :disabled? disabled?}]
                               [:rn/view {:style (style {:align-items :center})}
                                [example {:pattern   pattern
                                          :label     label
                                          :size      size
                                          :variant   variant
                                          :shape     shape
                                          :color     color
                                          :selected? selected?
                                          :disabled? disabled?
                                          :blur?     blur?}]])}
     [controls/checkbox {:label "Gallery" :value gallery? :on-change set-gallery!}]
     [controls/checkbox {:label "Blur" :value blur? :on-change set-blur!}]
     [controls/choice {:label     "Examples"
                       :value     pattern
                       :on-change choose!
                       :options   [{:value :standard :label "Outline"}
                                   {:value :identity :label "Avatar"}
                                   {:value :image :label "Image"}
                                   {:value :badge :label "Badge"}
                                   {:value :status :label "Semantic"}
                                   {:value :count :label "Count"}
                                   {:value :tiny :label "Tiny"}
                                   {:value :stack :label "Stack"}
                                   {:value :groups :label "Groups"}
                                   {:value :network :label "Small stack"}
                                   {:value :channel :label "Channel"}
                                   {:value :collection :label "Collection"}]}]
     [xquo/input {:label "Label" :value label :on-change-text set-label!}]
     [controls/choice {:label     "Size"
                       :value     size
                       :on-change set-size!
                       :options   [{:value 14 :label "14"} {:value 16 :label "16"} {:value 20 :label "20"}
                                   {:value 24 :label "24"} {:value 32 :label "32"}]}]
     [controls/choice {:label     "Variant"
                       :value     variant
                       :on-change set-variant!
                       :options   [{:value :outline :label "Outline"} {:value :filled :label "Filled"}
                                   {:value :tinted :label "Tinted"} {:value :plain :label "Plain"}]}]
     [controls/choice {:label     "Shape"
                       :value     shape
                       :on-change set-shape!
                       :options   [{:value :rounded :label "Rounded"} {:value :squircle :label "Squircle"}]}]
     [controls/choice {:label     "Color"
                       :value     color
                       :on-change set-color!
                       :options   [{:value :color/primary :label "Context"} {:value :color/success :label "Success"}
                                   {:value :color/danger :label "Danger"} {:value :color/neutral :label "Neutral"}]}]
     [controls/checkbox {:label "Selected" :value selected? :on-change set-selected!}]
     [controls/checkbox {:label "Disabled" :value disabled? :on-change set-disabled!}]]))
