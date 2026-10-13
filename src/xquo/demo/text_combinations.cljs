(ns xquo.demo.text-combinations
  (:require [react-native.react.core :as react]
            [react-native.utils :refer [style]]
            [xquo.core :as xquo]
            [xquo.demo.assets :as assets]
            [xquo.demo.controls :as controls]
            [xquo.demo.screen :as screen]))

(defn- pressed! [] (js/alert "Pressed"))

(defn- preview [{:keys [example title caption nickname? description right tag? avatar? search? blur?
                       status contact? locked? muted?]}]
  (let [page-top? (= example :page-top)
        component (case example
                    :page-top xquo/page-top
                    :username xquo/username
                    :channel  xquo/channel-name
                    xquo/title)]
    [:rn/view {:style (style {:width "100%" :padding-horizontal (when-not page-top? 20)})}
     [component (cond-> {:tag   (when tag? {:label "New"})
                        :right (case right
                                 :button {:type :button :button {:icon {:name :icon/add} :on-press pressed!}}
                                 :text   {:type :text :text {:value "12/24"}}
                                 :tag    {:type :tag :tag {:content {:type :icon :icon {:name :icon/info}}}}
                                 nil)
                        :blur? blur?}
                  (#{:standard :page-top} example) (assoc :title title)
                  (= example :username) (assoc :name     title
                                               :nickname (when nickname? caption)
                                               :status   status
                                               :contact? contact?)
                  (= example :channel) (assoc :name    title
                                              :locked? locked?
                                              :muted?  muted?)
                  page-top? (assoc :description description
                                   :content     (when avatar? {:type :avatar :avatar {:content {:type :image :image {:source assets/profile}}}})
                                   :search      (when search? {:placeholder "Search..."})))]]))

(def ^:private titles
  {:standard "Your collection" :username "Alex Morgan" :channel "general" :page-top "Community"})

(def ^:private screen-titles
  {:standard "Standard title" :username "Username" :channel "Channel name" :page-top "Page top"})

(defn- demo [{:keys [initial-example] :or {initial-example :standard}}]
  (let [[example set-example!]         (react/use-state initial-example)
        [title set-title!]             (react/use-state (titles initial-example))
        [caption set-caption!]         (react/use-state "Alex")
        [nickname? set-nickname!]      (react/use-state true)
        [status set-status!]           (react/use-state :verified)
        [contact? set-contact!]        (react/use-state nil)
        [locked? set-locked!]          (react/use-state true)
        [muted? set-muted!]            (react/use-state true)
        [description set-description!] (react/use-state "Share updates and ideas with your community.")
        [right set-right!]             (react/use-state nil)
        [tag? set-tag!]                (react/use-state nil)
        [avatar? set-avatar!]          (react/use-state true)
        [search? set-search!]          (react/use-state true)
        [blur? set-blur!]              (react/use-state nil)
        change-example!               (react/use-callback (fn [value]
                                                           (set-example! value)
                                                           (set-title! (titles value)))
                                                         [])]
    [screen/screen {:title   (screen-titles example)
                    :blur?   blur?
                    :preview [preview {:example     example
                                       :title       title
                                       :caption     caption
                                       :nickname?   nickname?
                                       :status      status
                                       :contact?    contact?
                                       :locked?     locked?
                                       :muted?      muted?
                                       :description description
                                       :right       right
                                       :tag?        tag?
                                       :avatar?     avatar?
                                       :search?     search?
                                       :blur?       blur?}]}
     [controls/choice {:label     "Example"
                       :value     example
                       :on-change change-example!
                       :options   [{:value :standard :label "Title"}
                                   {:value :username :label "Username"}
                                   {:value :channel :label "Channel"}
                                   {:value :page-top :label "Page top"}]}]
     [xquo/input {:label "Name / title" :value title :on-change-text set-title!}]
     (when (= example :username)
       [:<>
        [xquo/input {:label "Nickname" :value caption :on-change-text set-caption!}]
        [controls/checkbox {:label "Show nickname" :value nickname? :on-change set-nickname!}]
        [controls/choice {:label     "Status"
                          :value     status
                          :on-change set-status!
                          :options   [{:value nil :label "None"}
                                      {:value :verified :label "Verified"}
                                      {:value :untrustworthy :label "Untrustworthy"}
                                      {:value :blocked :label "Blocked"}]}]
        [controls/checkbox {:label "Contact" :value contact? :on-change set-contact!}]])
     (when (= example :channel)
       [:<>
        [controls/checkbox {:label "Lock indicator" :value locked? :on-change set-locked!}]
        [controls/checkbox {:label "Muted" :value muted? :on-change set-muted!}]])
     [controls/choice {:label     "Right"
                       :value     right
                       :on-change set-right!
                       :options   [{:value nil :label "None"}
                                   {:value :button :label "Button"}
                                   {:value :text :label "Counter"}
                                   {:value :tag :label "Tag"}]}]
     [controls/checkbox {:label "Title tag" :value tag? :on-change set-tag!}]
     (when (= example :page-top)
       [:<>
        [xquo/input {:label "Description" :value description :on-change-text set-description!}]
        [controls/checkbox {:label "Avatar" :value avatar? :on-change set-avatar!}]
        [controls/checkbox {:label "Search" :value search? :on-change set-search!}]])
     [controls/checkbox {:label "Blur" :value blur? :on-change set-blur!}]]))

(defn screen [_] [demo {:initial-example :standard}])
(defn title-screen [_] [demo {:initial-example :standard}])
(defn username-screen [_] [demo {:initial-example :username}])
(defn channel-screen [_] [demo {:initial-example :channel}])
(defn page-top-screen [_] [demo {:initial-example :page-top}])
