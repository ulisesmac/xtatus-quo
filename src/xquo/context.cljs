(ns xquo.context
  (:require [applied-science.js-interop :as j]
            [react-native.core :as rn]
            [react-native.react.core :as react]
            [reagent.core :as r]))

(defonce ^:private app-context (react/create-context nil))
(defonce ^:private theme-atom (r/atom nil))
(defonce ^:private color-atom (r/atom :color/primary))

(defn provider [{new-theme :theme new-color :color :keys [drawer?]} & children]
  (let [prev-context   (react/use-context app-context)
        theme          (or new-theme (j/get prev-context :theme))
        value          (or new-color (j/get prev-context :color))
        drawer?        (or drawer? (j/get prev-context :drawer))
        provider-value (react/use-memo (fn [] #js{:theme theme :color value :drawer drawer?})
                                       [theme value drawer?])]
    (into [:> (j/get app-context :Provider) {:value provider-value}]
          children)))

(defn use-theme-color
  ([] (use-theme-color nil))
  ([theme]
   (let [context     (react/use-context app-context)
         theme-value (or theme (j/get context :theme))
         color-value (j/get context :color)]
     {:theme        theme-value
      :color        color-value
      :dark-theme?  (= theme-value :theme/dark)
      :light-theme? (= theme-value :theme/light)})))

(defn current-color [] @color-atom)

(defn use-theme []
  (:theme (use-theme-color)))

(defn use-color []
  (:color (use-theme-color)))

(defn use-in-drawer? []
  (j/get (react/use-context app-context) :drawer))

(defn use-current-theme []
  (or @theme-atom (rn/use-color-scheme)))

(defn set-theme! [theme]
  (reset! theme-atom theme))

(defn set-light-theme! []
  (set-theme! :theme/light))

(defn set-dark-theme! []
  (set-theme! :theme/dark))

(defn set-color! [color]
  (reset! color-atom color))

;; Atom to arbitrarily set the app context. Use it to set app context in a runtime
(defonce runtime-context (r/atom nil))

(defn set-runtime-context! [{:keys [context]}]
  (reset! runtime-context context)
  nil)

(defn runtime-provider [child]
  [provider @runtime-context
   child])
