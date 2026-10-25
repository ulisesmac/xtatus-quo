(ns xquo.notification.host.view
  (:require [react-native.react.core :as react]
            [react-native.safe-area-context.core :as safe-area]
            [xquo.context :as context]
            [xquo.notification.host.style :as style]
            [xquo.worklets.notification :as worklets]))

(defonce ^:private controller (atom nil))

(defn- dismiss! [id]
  (let [{:keys [dismiss!]} @controller]
    (dismiss! id)))

(defn- item [{:keys [instance-id content duration dismissing? on-dismiss top offset measure! remove!]}]
  (let [removed!                           (react/use-callback (fn [reason]
                                                                 (remove! instance-id)
                                                                 (when on-dismiss (on-dismiss (keyword reason))))
                                                               [instance-id remove! on-dismiss])
        measured!                          (react/use-callback #(measure! instance-id %) [instance-id measure!])
        [gesture animated-style on-layout] (worklets/use-notification-motion duration
                                                                             (+ top 8)
                                                                             offset
                                                                             dismissing?
                                                                             removed!
                                                                             measured!)]
    [:animated/view {:collapsable false
                     :on-layout   on-layout
                     :style       [style/item animated-style]}
     [:gh/gesture-detector {:gesture gesture}
      content]]))

(defn provider [& children]
  (let [[items set-items!] (react/use-state [])
        top                (safe-area/use-top)
        show!              (react/use-callback (fn [content options]
                                                 (let [instance-id (random-uuid)
                                                       id          (:id options instance-id)
                                                       entry       (assoc options
                                                                          :id          id
                                                                          :instance-id instance-id
                                                                          :content     content
                                                                          :duration    (:duration options 5000))]
                                                   (set-items! (fn [items]
                                                                 (if (some #(= id (:id %)) items)
                                                                   (mapv (fn [current]
                                                                           (cond-> current
                                                                             (= id (:id current)) (assoc :dismissing? true
                                                                                                        :replacement entry)))
                                                                         items)
                                                                   (into [entry] items))))
                                                   id))
                                               [])
        dismiss!           (react/use-callback (fn [id]
                                                 (set-items! (fn [items]
                                                               (mapv (fn [entry]
                                                                       (cond-> entry
                                                                         (= id (:id entry)) (assoc :dismissing? true)
                                                                         (= id (:id entry)) (dissoc :replacement)))
                                                                     items))))
                                               [])
        remove!            (react/use-callback (fn [instance-id]
                                                 (set-items! (fn [items]
                                                               (into []
                                                                     (keep (fn [entry]
                                                                             (if (= instance-id (:instance-id entry))
                                                                               (:replacement entry)
                                                                               entry)))
                                                                     items))))
                                               [])
        measure!           (react/use-callback (fn [instance-id height]
                                                 (set-items! (fn [items]
                                                               (mapv (fn [entry]
                                                                       (if (= instance-id (:instance-id entry))
                                                                         (assoc entry :height height)
                                                                         entry))
                                                                     items))))
                                               [])
        offsets            (reductions (fn [offset {:keys [height]}]
                                         (if height (+ offset height 8) offset))
                                       0
                                       items)
        value              (react/use-memo (fn [] {:show! show! :dismiss! dismiss!}) [show! dismiss!])]
    (react/use-layout-effect (fn []
                               (reset! controller value)
                               #(compare-and-set! controller value nil))
                             [value])
    [:<>
     (into [:<>] children)
     (when (seq items)
       [:notification/overlay
        [:gh/gesture-handler-root-view {:pointer-events :box-none
                                        :style          style/root}
         [:rn/view {:pointer-events :box-none :style style/stack}
          (for [[entry offset] (map vector items offsets)]
            ^{:key (str (:instance-id entry))}
            [item (assoc entry
                         :top      top
                         :offset   offset
                         :measure! measure!
                         :remove!  remove!)])]]])]))

(defn use-notifications []
  (let [{:keys [theme color]} (context/use-theme-color)
        show!                 (react/use-callback (fn show!
                                                    ([content]
                                                     (show! content nil))
                                                    ([content options]
                                                     (let [{:keys [show!]} @controller]
                                                       (show! [context/provider {:theme theme :color color} content] options))))
                                                  [theme color])]
    {:show! show! :dismiss! dismiss!}))
