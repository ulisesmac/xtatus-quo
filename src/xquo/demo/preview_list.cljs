(ns xquo.demo.preview-list
  (:require [react-native.react.core :as react]
            [react-native.utils :refer [defstyle]]
            [xquo.core :as xquo]
            [xquo.demo.assets :as assets]
            [xquo.demo.controls :as controls]
            [xquo.demo.preview-assets :as preview-assets]
            [xquo.demo.screen :as screen]))

(defstyle ^:private previews
  {:align-items :center :gap 20})

(def ^:private examples
  {:users        [{:type :image :image {:source assets/profile-testing-1}}
                  {:type :avatar :avatar {:variant :solid :content {:type :initials :text "AY"}}}
                  {:type :image :image {:source assets/profile-testing-2}}
                  {:type :image :image {:source assets/profile-testing-3}}]
   :communities  [{:type :image :image {:source preview-assets/coast}}
                  {:type :avatar :avatar {:color :color/success :content {:type :icon :icon {:name :icon/compass}}}}
                  {:type :image :image {:source preview-assets/ceramics}}]
   :accounts     [{:type :avatar :avatar {:variant :solid :content {:type :emoji :text "🔥"}}}
                  {:type :avatar :avatar {:variant :solid :color :color/warning :content {:type :emoji :text "🌱"}}}
                  {:type :avatar :avatar {:variant :solid :color :color/success :content {:type :emoji :text "🌙"}}}]
   :tokens       [{:type :avatar :avatar {:variant :solid :content {:type :initials :text "A"}}}
                  {:type :avatar :avatar {:variant :solid :color :color/warning :content {:type :initials :text "B"}}}
                  {:type :avatar :avatar {:variant :solid :color :color/success :content {:type :initials :text "C"}}}]
   :collectibles [{:type :image :image {:source preview-assets/coast}}
                  {:type :image :image {:source preview-assets/ceramics}}
                  {:type :image :image {:source assets/profile-testing-3}}]
   :dapps        [{:type :avatar :avatar {:content {:type :icon :icon {:name :icon/globe}}}}
                  {:type :avatar :avatar {:color :color/success :content {:type :icon :icon {:name :icon/compass}}}}
                  {:type :avatar :avatar {:color :color/warning :content {:type :icon :icon {:name :icon/link}}}}]
   :links        [{:type :avatar :avatar {:content {:type :icon :icon {:name :icon/link}}}}
                  {:type :avatar :avatar {:content {:type :icon :icon {:name :icon/envelope}}}}
                  {:type :avatar :avatar {:content {:type :icon :icon {:name :icon/globe}}}}]
   :networks     [{:type :avatar :avatar {:variant :solid :content {:type :initials :text "E"}}}
                  {:type :avatar :avatar {:variant :solid :color :color/success :content {:type :initials :text "O"}}}
                  {:type :avatar :avatar {:variant :solid :color :color/warning :content {:type :initials :text "A"}}}]})

(defn screen [_]
  (let [[family set-family!]           (react/use-state :users)
        [size set-size!]               (react/use-state 24)
        [count-value set-count!]       (react/use-state 6)
        [max-visible set-max-visible!] (react/use-state 3)
        [blur? set-blur!]              (react/use-state false)
        shape                          (if (#{:accounts :collectibles} family) :rounded-square :circle)
        items                          (vec (take count-value (cycle (examples family))))]
    [screen/screen {:title   "List Preview"
                    :blur?   blur?
                    :preview [:rn/view {:style previews}
                              [xquo/preview-list {:items       items       :size  size  :shape shape
                                                  :max-visible max-visible :blur? blur?}]
                              [xquo/settings-item {:title  "Preview in a row"
                                                   :blur?  blur?
                                                   :right  [{:type :custom
                                                             :view [xquo/preview-list {:items       items       :size  size  :shape shape
                                                                                       :max-visible max-visible :blur? blur?}]}]
                                                   :action {:type :arrow}}]]}
     [controls/choice {:label   "Content family"                                                                     :value family :on-change set-family!
                       :options (mapv (fn [value] {:value value :label (name value)})
                                      [:users :communities :accounts :tokens :collectibles :dapps :links :networks])}]
     [controls/choice {:label   ":size"                                                                :value size :on-change set-size!
                       :options (mapv (fn [value] {:value value :label (str value)}) [14 16 20 24 32])}]
     [controls/choice {:label   "Item count"                                                              :value count-value :on-change set-count!
                       :options (mapv (fn [value] {:value value :label (str value)}) [0 1 2 3 4 6 16 51])}]
     [controls/choice {:label   ":max-visible"                                                  :value max-visible :on-change set-max-visible!
                       :options (mapv (fn [value] {:value value :label (str value)}) [1 2 3 4])}]
     [controls/checkbox {:label ":blur?" :value blur? :on-change set-blur!}]]))
