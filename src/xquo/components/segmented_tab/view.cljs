(ns xquo.components.segmented-tab.view
  (:require [react-native.utils :as rn.utils]
            [xquo.tab.segmented-item.view :as item]))

(defn segmented-tab [{:keys [symbol label-style label-props] :as props} label]
  [item/segmented-item (-> props
                           (dissoc :symbol :label-style)
                           (assoc :content (:content props symbol)
                                  :label-props (assoc label-props :style (rn.utils/add-styles label-style (:style label-props)))))
   label])
