(ns xquo.demo.tab
  (:require [react-native.react.core :as react]
            [react-native.utils :refer [style]]
            [xquo.core :as xquo]
            [xquo.demo.assets :as assets]
            [xquo.demo.controls :as controls]
            [xquo.demo.screen :as screen]))

(defn- pressed! [] (js/alert "Tab pressed"))
(defn- action! [] (js/alert "Tab action pressed"))

(def ^:private titles
  {:item "Tab item" :list "Tab list" :segmented-item "Tab segmented item" :segmented "Tab segmented"})

(def ^:private components
  {:item           xquo/tab-item
   :list           xquo/tab-list
   :segmented-item xquo/tab-segmented-item
   :segmented      xquo/tab-segmented})

(def ^:private action-icons [:icon/add :icon/options :icon/search :icon/filter])

(defn- demo [{:keys [kind]}]
  (let [single?                           (#{:item :segmented-item} kind)
        component                         (components kind)
        [size set-size!]                  (react/use-state (if (= kind :segmented-item) 28 32))
        [type set-type!]                  (react/use-state :grey)
        [symbol set-symbol!]              (react/use-state nil)
        [only? set-only!]                 (react/use-state nil)
        [label set-label!]                (react/use-state "Tab")
        [selected set-selected!]          (react/use-state 0)
        [selected? set-selected-state!]   (react/use-state true)
        [item-count set-count!]           (react/use-state 5)
        [action-count set-actions!]       (react/use-state (if (= kind :list) 3 0))
        [blur? set-blur!]                 (react/use-state (= kind :segmented))
        [disabled? set-disabled!]         (react/use-state nil)
        [notification? set-notification!] (react/use-state nil)
        [counter? set-counter!]           (react/use-state nil)
        content                           (case symbol
                                            :icon {:type :icon :icon {:name :icon/browser}}
                                            :emoji {:type :emoji :text "🌿"}
                                            :image {:type :image :image {:source assets/profile-testing-1}}
                                            nil)
        items                             (mapv (fn [id]
                                                  {:id            id
                                                   :label         (when-not only? label)
                                                   :content       content
                                                   :notification? notification?
                                                   :counter       (when counter? {:value 5})})
                                                (range item-count))
        select!                           (react/use-callback (fn [id _]
                                                                (set-selected! id)
                                                                (js/alert "Tab selected")) [])
        press!                            (react/use-callback (fn []
                                                                (set-selected-state! not)
                                                                (pressed!)) [])
        change-count!                     (react/use-callback (fn [amount]
                                                                (set-count! amount)
                                                                (when (>= selected amount) (set-selected! 0)))
                                                              [selected])
        preview-props                     (cond-> {:size      size
                                                   :type      type
                                                   :blur?     blur?
                                                   :disabled? disabled?}
                                            single? (assoc :content content
                                                           :counter (when counter? {:value 5})
                                                           :notification? notification?
                                                           :selected? selected?
                                                           :on-press press!
                                                           :style (style {:align-self :center}))
                                            (not single?) (assoc :items items
                                                                 :selected selected
                                                                 :on-select select!)
                                            (= kind :list) (assoc :actions (mapv (fn [index]
                                                                                   {:icon     {:name (action-icons index)}
                                                                                    :on-press action!})
                                                                                 (range action-count))))]
    [screen/screen {:title   (titles kind)
                    :blur?   blur?
                    :preview (if single?
                               [component preview-props (when-not only? label)]
                               [component preview-props])}
     [controls/choice {:label     "Size"
                       :value     size
                       :on-change set-size!
                       :options   (if (= kind :segmented-item)
                                    [{:value 20 :label "20"} {:value 28 :label "28"}]
                                    [{:value 24 :label "24"} {:value 32 :label "32"}])}]
     [controls/choice {:label     "Type"
                       :value     type
                       :on-change set-type!
                       :options   [{:value :grey :label "Grey"} {:value :dark-grey :label "Dark grey"}]}]
     [controls/choice {:label     "Content"
                       :value     symbol
                       :on-change set-symbol!
                       :options   [{:value nil :label "Text"} {:value :icon :label "Icon"}
                                   {:value :emoji :label "Emoji"} {:value :image :label "Image"}]}]
     [xquo/input {:label "Label" :value label :on-change-text set-label!}]
     [controls/checkbox {:label "Content only" :value only? :on-change set-only!}]
     (if single?
       [controls/checkbox {:label "Selected" :value selected? :on-change set-selected-state!}]
       [:<>
        [controls/choice {:label     "Items"
                          :value     item-count
                          :on-change change-count!
                          :options   [{:value 2 :label "2"} {:value 3 :label "3"} {:value 5 :label "5"} {:value 8 :label "8"}]}]
        [controls/choice {:label     "Selected item"
                          :value     selected
                          :on-change set-selected!
                          :options   (mapv (fn [index] {:value index :label (str (inc index))}) (range item-count))}]])
     (when (= kind :list)
       [controls/choice {:label     "Actions"
                         :value     action-count
                         :on-change set-actions!
                         :options   [{:value 0 :label "0"} {:value 1 :label "1"} {:value 2 :label "2"}
                                     {:value 3 :label "3"} {:value 4 :label "4"}]}])
     [controls/checkbox {:label "Counter" :value counter? :on-change set-counter!}]
     [controls/checkbox {:label "Notification" :value notification? :on-change set-notification!}]
     [controls/checkbox {:label "Disabled" :value disabled? :on-change set-disabled!}]
     [controls/checkbox {:label "Blur" :value blur? :on-change set-blur!}]]))

(defn item-screen [_] [demo {:kind :item}])
(defn list-screen [_] [demo {:kind :list}])
(defn segmented-item-screen [_] [demo {:kind :segmented-item}])
(defn segmented-screen [_] [demo {:kind :segmented}])
