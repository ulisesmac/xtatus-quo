(ns xquo.settings.category.context
  (:require [applied-science.js-interop :as j]
            [react-native.react.core :as react]))

(defonce ^:private grouped-context (react/create-context false))

(def provider (j/get grouped-context :Provider))

(defn use-grouped? []
  (react/use-context grouped-context))
