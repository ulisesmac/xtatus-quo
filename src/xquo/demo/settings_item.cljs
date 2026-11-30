(ns xquo.demo.settings-item
  (:require [react-native.react.core :as react]
            [xquo.context :as context]
            [xquo.core :as xquo]
            [xquo.demo.assets :as assets]
            [xquo.demo.controls :as controls]
            [xquo.demo.screen :as screen]
            [xquo.foundations.colors :as colors]))

(defn- pressed! [] (js/alert "Row pressed"))
(defn- button-pressed! [] (js/alert "Button pressed"))

(defn- positive-tag []
  (let [{:keys [dark-theme?]} (context/use-theme-color)
        color                 (colors/get-color :color/success (if dark-theme? 60 50))]
    [xquo/tag {:size    24
               :variant :tinted
               :color   :color/success
               :content {:type :icon
                         :icon {:name :icon/check-circle :color [color (colors/get-color :color/white)]}}}
     "Connected"]))

(def ^:private examples
  {:basic     {:content :icon :right :text :action :arrow}
   :details   {:content :icon :description :text :right :counter :action :arrow}
   :tagged    {:content :icon :description :text :tag :positive :action :arrow}
   :avatar    {:content :avatar :description :text :tag :context :action :button}
   :selection {:content :emoji :description :text :caption "~45s" :action :selector :selector :radio}
   :breakdown {:description :parts :action :arrow}
   :preview   {:content :image :right :preview :action :arrow}})

(defn screen [_]
  (let [[title set-title!]                       (react/use-state "Account")
        [caption set-caption!]                   (react/use-state "")
        [description set-description!]           (react/use-state "This is a description")
        [description-type set-description-type!] (react/use-state :text)
        [content-type set-content!]              (react/use-state :icon)
        [right-type set-right!]                  (react/use-state :counter)
        [action-type set-action!]                (react/use-state :arrow)
        [selector-type set-selector!]            (react/use-state :toggle)
        [tag-type set-tag!]                      (react/use-state nil)
        [selected? set-selected!]                (react/use-state false)
        [disabled? set-disabled!]                (react/use-state nil)
        [blur? set-blur!]                        (react/use-state nil)
        [color set-color!]                       (react/use-state :color/primary)
        example!                                 (react/use-callback (fn [key]
                                                                       (let [{:keys [content description right action selector tag caption]} (examples key)]
                                                                         (set-content! content)
                                                                         (set-description-type! description)
                                                                         (set-right! right)
                                                                         (set-action! action)
                                                                         (set-selector! (or selector :toggle))
                                                                         (set-tag! tag)
                                                                         (set-caption! (or caption ""))
                                                                         (set-selected! false)
                                                                         (set-disabled! nil)))
                                                                     [])
        content                                  (case content-type
                                                   :icon {:type :icon :icon {:name :icon/browser}}
                                                   :image {:type :image :image {:source assets/profile-testing-1}}
                                                   :avatar {:type :avatar :avatar {:content {:type :icon :icon {:name :icon/user}}}}
                                                   :emoji {:type :emoji :text "🚀"}
                                                   nil)
        description-value                        (case description-type
                                                   :text description
                                                   :icon {:text description :icon {:name :icon/external}}
                                                   :status {:text "Online now" :status :color/success}
                                                   :parts {:parts ["8.2 GWEI" "€1.45"]}
                                                   nil)
        action                                   (case action-type
                                                   :arrow {:type :arrow}
                                                   :selector {:type :selector :selector {:type selector-type :selected? selected? :on-select set-selected!}}
                                                   :button {:type :button :button {:label "Button" :on-press button-pressed!}}
                                                   nil)]
    [screen/screen {:title   "Settings item"
                    :blur?   blur?
                    :preview [context/provider {:color color}
                              [xquo/settings-item {:title       title
                                                   :caption     (when (seq caption) caption)
                                                   :content     content
                                                   :description description-value
                                                   :right       (case right-type
                                                                  :text [{:type :text :text {:value "Label"}}]
                                                                  :color [{:type :color :color color}]
                                                                  :counter [{:type :counter :counter {:value 3}}]
                                                                  :icon [{:type :icon :icon {:name :icon/lock}}]
                                                                  :preview [{:type :custom
                                                                             :view [xquo/preview-list {:size  24
                                                                                                       :blur? blur?
                                                                                                       :items [{:type :image :image {:source assets/profile-testing-1}}
                                                                                                               {:type :image :image {:source assets/profile-testing-2}}]}]}]
                                                                  nil)
                                                   :tags        (case tag-type
                                                                  :context [[xquo/tag {:variant :filled :size 24 :content {:type :icon :icon {:name :icon/browser}} :blur? blur?} "Context"]]
                                                                  :positive [[positive-tag]]
                                                                  :both [[positive-tag] [xquo/tag {:variant :filled :size 24 :content {:type :icon :icon {:name :icon/browser}} :blur? blur?} "Context"]]
                                                                  nil)
                                                   :action      action
                                                   :blur?       blur?
                                                   :disabled?   disabled?
                                                   :on-press    pressed!}]]}
     [controls/choice {:label     "Examples"
                       :value     nil
                       :on-change example!
                       :options   [{:value :basic :label "Basic"}
                                   {:value :details :label "Description"}
                                   {:value :tagged :label "Tagged"}
                                   {:value :avatar :label "Avatar + button"}
                                   {:value :selection :label "Selector"}
                                   {:value :breakdown :label "Breakdown"}
                                   {:value :preview :label "Preview"}]}]
     [xquo/input {:label "Title" :value title :on-change-text set-title!}]
     [xquo/input {:label "Caption beside title" :value caption :on-change-text set-caption!}]
     [controls/choice {:label     "Leading content"
                       :value     content-type
                       :on-change set-content!
                       :options   [{:value nil :label "None"}
                                   {:value :icon :label "Icon"}
                                   {:value :image :label "Image"}
                                   {:value :avatar :label "Avatar"}
                                   {:value :emoji :label "Emoji"}]}]
     [controls/choice {:label     "Description"
                       :value     description-type
                       :on-change set-description-type!
                       :options   [{:value nil :label "None"}
                                   {:value :text :label "Text"}
                                   {:value :icon :label "Text + icon"}
                                   {:value :status :label "Status"}
                                   {:value :parts :label "Breakdown"}]}]
     [xquo/input {:label "Description text" :value description :on-change-text set-description!}]
     [controls/choice {:label     "Right value"
                       :value     right-type
                       :on-change set-right!
                       :options   [{:value nil :label "None"}
                                   {:value :text :label "Text"}
                                   {:value :color :label "Color"}
                                   {:value :counter :label "Counter"}
                                   {:value :icon :label "Icon"}
                                   {:value :preview :label "Preview"}]}]
     [controls/choice {:label     "Action"
                       :value     action-type
                       :on-change set-action!
                       :options   [{:value nil :label "None"}
                                   {:value :arrow :label "Arrow"}
                                   {:value :selector :label "Selector"}
                                   {:value :button :label "Button"}]}]
     [controls/choice {:label     "Selector type"
                       :value     selector-type
                       :on-change set-selector!
                       :options   [{:value :toggle :label "Toggle"}
                                   {:value :radio :label "Radio"}
                                   {:value :checkbox :label "Checkbox"}]}]
     [controls/choice {:label     "Tags"
                       :value     tag-type
                       :on-change set-tag!
                       :options   [{:value nil :label "None"}
                                   {:value :context :label "Context"}
                                   {:value :positive :label "Positive"}
                                   {:value :both :label "Both"}]}]
     [controls/checkbox {:label "Selected" :value selected? :on-change set-selected!}]
     [controls/checkbox {:label "Disabled" :value disabled? :on-change set-disabled!}]
     [controls/checkbox {:label "Blur" :value blur? :on-change set-blur!}]
     [controls/choice {:label     "Customization color"
                       :value     color
                       :on-change set-color!
                       :options   [{:value :color/primary :label "Primary"}
                                   {:value :color/success :label "Green"}
                                   {:value :color/danger :label "Red"}]}]]))
