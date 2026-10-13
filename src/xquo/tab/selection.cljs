(ns xquo.tab.selection
  (:require [react-native.react.core :as react]))

(defn use-selection [{:keys [items selected default-selected on-select] :as props}]
  (let [[internal set-internal!] (react/use-state (if (contains? props :default-selected) default-selected (:id (first items))))
        controlled?              (contains? props :selected)
        selected                 (if controlled? selected internal)
        select!                  (react/use-callback (fn [id index]
                                                       (when-not controlled? (set-internal! id))
                                                       (when on-select (on-select id index)))
                                                     [controlled? on-select])]
    [selected select!]))
