(ns xquo.progress-bar.view
  (:require [react-native.utils :as rn.utils]
            [xquo.context :as context]
            [xquo.progress-bar.style :as styles]))

(defn progress-bar [{:keys [progress color] :or {progress 0} :as props}]
  (let [{context-color :color :as theme-color} (context/use-theme-color)
        color                                  (or color context-color)
        progress                               (max 0 (min 1 progress))]
    [:rn/view (-> props
                  (dissoc :progress :color)
                  (assoc :style (rn.utils/add-styles styles/container (:style props))))
     [:rn/view {:pointer-events :none :style (styles/track theme-color)}]
     (when (pos? progress)
       [:rn/view {:pointer-events :none :style (styles/fill theme-color color progress)}])]))
