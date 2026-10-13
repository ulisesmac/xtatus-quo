(ns xquo.settings.item.legacy
  (:require [xquo.context :as context]
            [xquo.foundations.colors :as colors]
            [xquo.settings.item.view :as item]
            [xquo.tag.view :as tag]))

(defn- legacy-content [{:keys [type name icon source url] :or {type :icon} :as image}]
  (case type
    :none nil
    :icon {:type :icon :icon (assoc icon :name (:name icon (or name :icon/browser)))}
    :avatar {:type :avatar :avatar (dissoc image :type)}
    :image {:type :image :image (assoc (dissoc image :type) :source (or source {:uri url}))}
    nil))

(defn- legacy-description [{:keys [type text name icon status-color status-text] :as description}]
  (case type
    :none nil
    :text text
    :text-icon {:text text :icon (assoc icon :name (:name icon (or name :icon/browser)))}
    :status {:text status-text :status (or status-color :color/success)}
    description))

(defn- legacy-label [{:keys [type text color counter name icon]}]
  (case type
    :text {:type :text :text {:value text}}
    :color {:type :color :color color}
    :counter {:type :counter :counter {:value counter}}
    :icon {:type :icon :icon (assoc icon :name (:name icon name))}
    nil))

(defn- legacy-action [{:keys [type selector-type button-text] :as action}]
  (case type
    :none nil
    :arrow action
    :selector {:type :selector :selector (assoc (dissoc action :selector-type) :type (or selector-type :toggle))}
    :button {:type :button :button (-> action (dissoc :type :button-text) (assoc :label button-text))}
    nil))

(defn- legacy-tag [{:keys [type label] :as props}]
  (let [{:keys [dark-theme?]} (context/use-theme-color)
        color                 (colors/get-color :color/success (if dark-theme? 60 50))]
    (case type
      :positive
      [tag/tag {:size    24
                :variant :tinted
                :color   :color/success
                :content {:type :icon
                          :icon {:name  :icon/check-circle
                                 :color [color (colors/get-color :color/white)]}}}
       (or label "Positive tag")]

      :context
      [tag/tag (-> props
                   (dissoc :label :type :icon)
                   (assoc :variant :filled
                          :size 24
                          :content {:type :icon :icon (:icon props)}))
       label]

      nil)))

(defn settings-item [{:keys [image description right tag tags] :as props}]
  (let [{:keys [label action]} right
        value                  (legacy-label label)]
    [item/item (-> props
                   (dissoc :image :tag :glass?)
                   (assoc :content           (legacy-content image)
                          :description       (legacy-description description)
                          :description-props (:text-props description)
                          :right             (when value [value])
                          :action            (legacy-action action)
                          :disabled?         (or (:disabled? props) (:disabled props))
                          :tags              (cond-> (vec tags)
                                               (#{:positive :context} (:type tag)) (conj [legacy-tag tag]))))]))
