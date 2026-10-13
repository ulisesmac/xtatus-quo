(ns xquo.demo.settings.showcase-item
  (:require [react-native.react.core :as react]
            [react-native.utils :refer [style]]
            [xquo.core :as xquo]
            [xquo.demo.assets :as assets]
            [xquo.demo.preview-assets :as preview-assets]
            [xquo.demo.controls :as controls]
            [xquo.demo.screen :as screen]))

(defn- pressed! [] (js/alert "Pressed"))

(def ^:private examples
  [{:id      :account                                                                                             :title    "Travel fund" :description "0x39c…Bd2" :description-props {:font :font/monospace-13}
    :content {:type :avatar :avatar {:shape :rounded-square :variant :solid :content {:type :emoji :text "🏝️"}}}
    :action  {:type :privacy}                                                                                     :on-press pressed!}
   {:id      :community                                                                                              :title    "Weekend explorers" :description "Member"
    :content {:type :avatar :avatar {:shape :hexagon :content {:type :image :image {:source preview-assets/coast}}}}
    :action  {:type :privacy}                                                                                        :on-press pressed!}
   {:id      :link                                                   :title    "Studio notes" :description "@formandfield"
    :content {:type :image :image {:source preview-assets/ceramics}}
    :action  {:type :arrow}                                          :on-press pressed!}])

(defn category-preview [{:keys [blur? separated? label] :or {label "Showcase"}}]
  (let [[items set-items!] (react/use-state examples)]
    (if separated?
      [xquo/category {:label label :separated? true :blur? blur?}
       [:rn/view {:style (style {:height 176})}
        [xquo/settings.showcase-list {:items items :on-reorder set-items! :blur? blur?}]]]
      (into [xquo/category {:label label :blur? blur?}]
            (map (fn [props] [xquo/settings.showcase-item (-> props (dissoc :id) (assoc :blur? blur?))]))
            items))))

(defn screen [_]
  (let [[title set-title!]             (react/use-state "Travel fund")
        [description set-description!] (react/use-state "0x39c…Bd2")
        [kind set-kind!]               (react/use-state :account)
        [state set-state!]             (react/use-state nil)
        [action-type set-action!]      (react/use-state :privacy)
        [selected? set-selected!]      (react/use-state true)
        [blur? set-blur!]              (react/use-state nil)
        [disabled? set-disabled!]      (react/use-state nil)
        [sorting? set-sorting!]        (react/use-state nil)
        [drops? set-drops!]            (react/use-state nil)
        content                        (case kind
                                         :account {:type :avatar :avatar {:shape :rounded-square :variant :solid :content {:type :emoji :text "🏝️"}}}
                                         :community {:type :avatar :avatar {:shape :hexagon :content {:type :image :image {:source preview-assets/coast}}}}
                                         :image {:type :image :image {:source preview-assets/ceramics}}
                                         :profile {:type :avatar :avatar {:content {:type :image :image {:source assets/profile-testing-1}}}})]
    [screen/screen {:title   "Showcase item"
                    :blur?   blur?
                    :preview (if sorting?
                               [category-preview {:blur? blur? :separated? true}]
                               [xquo/settings.showcase-item {:title             title
                                                             :description       description
                                                             :description-props {:font (if (= kind :account) :font/monospace-13 :font/regular-13)}
                                                             :content           content
                                                             :state             state
                                                             :empty-label       "Drop an item here"
                                                             :drop-actions      (when drops?
                                                                                  [{:label "Public" :icon {:name :icon/globe} :selected? true :on-press pressed!}
                                                                                   {:label "Friends" :icon {:name :icon/contact-book} :on-press pressed!}
                                                                                   {:label "Private" :icon {:name :icon/lock} :on-press pressed!}])
                                                             :action            (case action-type
                                                                                  :selector {:type :selector :selector {:selected? selected? :on-select set-selected!}}
                                                                                  :privacy {:type :privacy}
                                                                                  :icon {:type :icon :icon {:name :icon/external}}
                                                                                  :arrow {:type :arrow}
                                                                                  nil)
                                                             :blur?             blur?
                                                             :disabled?         disabled?
                                                             :on-press          pressed!}])}
     [controls/checkbox {:label "Drag to reorder in Category" :value sorting? :on-change set-sorting!}]
     [controls/checkbox {:label "Blur" :value blur? :on-change set-blur!}]
     [controls/choice {:label   "State"                                                        :value state :on-change set-state!
                       :options [{:value nil :label "Normal"} {:value :hidden :label "Hidden"}
                                 {:value :empty :label "Empty"} {:value :drop :label "Drop"}]}]
     [controls/checkbox {:label "Drop actions" :value drops? :on-change set-drops!}]
     [xquo/input {:label "Title" :value title :on-change-text set-title!}]
     [xquo/input {:label "Description" :value description :on-change-text set-description!}]
     [controls/choice {:label   "Content"                                                                        :value kind :on-change set-kind!
                       :options [{:value :account :label "Emoji avatar"} {:value :community :label "Hex avatar"}
                                 {:value :image :label "Image"} {:value :profile :label "Profile"}]}]
     [controls/choice {:label   "Action"                                                       :value action-type :on-change set-action!
                       :options [{:value nil :label "None"} {:value :privacy :label "Privacy"}
                                 {:value :arrow :label "Arrow"} {:value :icon :label "Icon"}
                                 {:value :selector :label "Selector"}]}]
     [controls/checkbox {:label "Disabled" :value disabled? :on-change set-disabled!}]]))
