(ns xquo.text.username.view
  (:require [xquo.context :as context]
            [xquo.foundations.colors :as colors]
            [xquo.text.title.view :as title]))

(def ^:private status-icons
  {:verified :icon/check-verified :untrustworthy :icon/alert-octagon :blocked :icon/block})

(def ^:private status-colors
  {:verified :color/success :untrustworthy :color/danger :blocked :color/danger})

(defn username [{:keys [name nickname status contact? icons] :as props}]
  (let [{:keys [theme color]} (context/use-theme-color)
        heading              (or nickname name)
        caption              (when nickname name)
        icons                (cond-> []
                               status (conj {:name  (status-icons status)
                                             :color [(colors/themed theme (status-colors status))
                                                     (colors/get-color :color/white)]})
                               contact? (conj {:name  :icon/user-circle
                                               :color [(colors/themed theme color)
                                                       (colors/get-color :color/white)]})
                               :always (into icons))]
    [title/title (-> props
                     (dissoc :name :nickname :status :contact?)
                     (assoc :title   heading
                            :caption caption
                            :type    :username
                            :icons   icons))]))
