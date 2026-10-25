(ns xquo.tag.collection
  (:require [react-native.utils :as rn.utils :refer [defstyle]]))

(defstyle ^:private container
  {:flex-direction :row
   :align-items    :center})

(defstyle ^:private scroll
  {:flex-grow   1
   :flex-shrink 1
   :min-width   0})

(defstyle ^:private content
  {:flex-direction   :row
   :align-items      :center
   :gap              8
   :padding-left     20
   :padding-right    20
   :padding-vertical 8})

(defstyle ^:private content-with-action
  {:padding-right 0})

(defstyle ^:private trailing
  {:flex-shrink   0
   :padding-right 20
   :padding-left  8})

(defn tags [{:keys [right] :as props} & children]
  [:rn/view {:style (rn.utils/add-styles container (:style props))}
   (into [:rn/scroll-view (-> props
                              (dissoc :right)
                              (assoc :horizontal true
                                     :shows-horizontal-scroll-indicator false
                                     :fading-edge-length (when right {:start 0 :end 24})
                                     :style scroll
                                     :content-container-style (rn.utils/add-styles content
                                                                                   (when right content-with-action)
                                                                                   (:content-container-style props))))]
         children)
   (when right
     [:rn/view {:style trailing} right])])
