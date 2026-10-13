(ns xquo.text.channel-name.view
  (:require [xquo.context :as context]
            [xquo.foundations.colors :as colors]
            [xquo.text.title.style :as style]
            [xquo.text.title.view :as title]))

(defn channel-name [{:keys [name prefix locked? muted? blur? icons]
                     :or   {prefix "#"}
                     :as   props}]
  (let [{:keys [dark-theme?] :as theme-color} (context/use-theme-color)
        heading                             (if prefix (str prefix " " name) name)
        muted-color                         (colors/get-color (cond
                                                               (and dark-theme? blur?) :color/white-40
                                                               dark-theme?             :color/neutral-50
                                                               :else                   :color/neutral-40))
        icons                               (cond-> []
                                              locked? (conj {:name  :icon/lock-open
                                                             :color (style/icon-color theme-color blur?)})
                                              muted? (conj {:name :icon/bell-mute :color muted-color})
                                              :always (into icons))]
    [title/title (-> props
                     (dissoc :name :prefix :locked? :muted?)
                     (assoc :title heading :icons icons))]))
