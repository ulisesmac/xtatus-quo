(ns xquo.selectors.button.view
  (:require [react-native.react.core :as react]
            [react-native.utils :as rn.utils]
            [xquo.components.button.view :as button]
            [xquo.components.selectors.selector.view :as selector]
            [xquo.components.text.view :as text]
            [xquo.context :as context]
            [xquo.selectors.button.style :as style]))

(defn selector-button [{:keys [selected? on-select on-press] :as props} label]
  (let [theme                    (context/use-theme)
        controlled?              (contains? props :selected?)
        [internal? set-internal!] (react/use-state false)
        selected?                (if controlled? selected? internal?)
        press!                   (react/use-callback (fn [event]
                                                      (let [next-selected? (not selected?)]
                                                        (when-not controlled? (set-internal! next-selected?))
                                                        (when on-select (on-select next-selected?))
                                                        (when on-press (on-press event))))
                                                    [selected? controlled? on-select on-press])]
    [button/button (-> props
                       (dissoc :selected? :on-select)
                       (assoc :type     :ghost
                              :size     32
                              :on-press press!
                              :style    (rn.utils/add-styles (style/container theme) (:style props))))
     [:rn/view {:pointer-events :none :style style/content}
      [selector/selector {:type :checkbox :selected? selected?}]
      [text/text {:font            :font/medium-15
                  :number-of-lines 1
                  :ellipsize-mode  :tail
                  :style           style/label}
       label]]]))
