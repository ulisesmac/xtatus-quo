(ns xquo.tab.segmented-item.view
  (:require [xquo.tab.item.view :as item]))

(defn segmented-item
  ([props] (segmented-item props nil))
  ([props label]
   [item/item (assoc props :size (:size props 28)) label]))
