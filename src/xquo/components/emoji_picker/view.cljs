(ns xquo.components.emoji-picker.view
  (:require [applied-science.js-interop :as j]
            ["react-native" :refer [AccessibilityInfo I18nManager]]
            [clojure.string :as string]
            [react-native.core :as rn]
            [react-native.safe-area-context.core :as safe-area]
            [react-native.react.core :as react]
            [reagent.core :as reagent]
            [xquo.components.button.view :as button]
            [xquo.divider.label.view :as divider-label]
            [xquo.components.emoji-picker.data :as emoji-picker.data]
            [xquo.components.emoji-picker.style :as style]
            [xquo.input.text.view :as input]
            [xquo.context :as context]))

(def ^:private emojis-per-row 7)
(def ^:private search-debounce-ms 200)

(def ^:private section-sorted
  (sort-by val emoji-picker.data/section-header-indexes))

(defn- emoji-size [window-width]
  (let [available-space (- window-width (* style/row-inset 2))
        min-emoji-space (* style/cell-gap (dec emojis-per-row))]
    (/ (- available-space min-emoji-space) emojis-per-row)))

(defn- emoji-row-height [emoji-size]
  (+ emoji-size 16))

(def ^:private emoji-section-height 42)

(defn- data-layout-offsets [row-height section-height]
  (reduce (fn [offsets {:keys [header?]}]
            (conj offsets (+ (peek offsets)
                             (if header? section-height row-height))))
          [0]
          emoji-picker.data/flatten-data))

(defn- current-focused-index [layout-offsets offset]
  (loop [low 0
         high (dec (count layout-offsets))
         focused-index -1]
    (if (> low high)
      focused-index
      (let [mid (quot (+ low high) 2)]
        (if (<= (nth layout-offsets mid) offset)
          (recur (inc mid) high mid)
          (recur low (dec mid) focused-index))))))

(defn- index->category [index]
  (or (reduce (fn [category [next-category section-index]]
                (if (<= section-index index)
                  next-category
                  (reduced category)))
              nil
              section-sorted)
      (ffirst section-sorted)))

(defn- search-term? [input]
  (seq (emoji-picker.data/normalize-search-text input)))

(defn- indexed-candidates [search-string]
  (reduce (fn [smallest gram]
            (let [matches (get emoji-picker.data/emoji-search-index gram [])]
              (if (or (nil? smallest)
                      (< (count matches) (count smallest)))
                matches
                smallest)))
          nil
          (emoji-picker.data/search-grams search-string)))

(defn- search-candidates [search-string]
  (if (< (count search-string) 2)
    emoji-picker.data/emoji-data
    (or (indexed-candidates search-string) [])))

(defn- matching-emoji-rows [emojis search-string]
  (let [emoji-count (count emojis)]
    (loop [index 0
           rows     (transient [])
           row      (transient [])
           row-size 0]
      (if (< index emoji-count)
        (let [emoji (nth emojis index)]
          (if (string/includes? (:search-text emoji) search-string)
            (let [row      (conj! row emoji)
                  row-size (inc row-size)]
              (if (= row-size emojis-per-row)
                (recur (inc index) (conj! rows (persistent! row)) (transient []) 0)
                (recur (inc index) rows row row-size)))
            (recur (inc index) rows row row-size)))
        (let [rows (if (pos? row-size)
                     (conj! rows (persistent! row))
                     rows)]
          (persistent! rows))))))

(defn- emojis-to-render [search-string]
  (if (seq search-string)
    (matching-emoji-rows (search-candidates search-string) search-string)
    emoji-picker.data/flatten-data))

(def ^:private title-kw->text
  {:t/emoji-people   "Personas"
   :t/emoji-food     "Comida"
   :t/emoji-nature   "Naturaleza"
   :t/emoji-travel   "Viajes"
   :t/emoji-activity "Actividades"
   :t/emoji-symbols  "Símbolos"
   :t/emoji-objects  "Objetos"
   :t/emoji-flags    "Banderas"})

(defn- emoji-section [{:keys [title]}]
  [divider-label/divider-label {:title        (get title-kw->text title title)
                                :compact?     false
                                :collapsible? false}])

(defn- emoji-button [{:keys [on-emoji-press cell-style unicode]}]
  (let [on-press! (react/use-callback #(on-emoji-press unicode) [on-emoji-press unicode])]
    (if rn/android?
      [:rn/text {:style              cell-style
                 :allow-font-scaling false
                 :number-of-lines    1
                 :on-press           on-press!}
       unicode]
      [:rn/pressable {:style    [style/emoji-pressable-base cell-style]
                      :on-press on-press!}
       [:rn/text {:style                style/emoji-text
                  :adjustsFontSizeToFit true}
        unicode]])))

(defn- emoji-row [{:keys [emojis on-emoji-press cell-style]}]
  (into [:rn/view {:style style/emoji-row}]
        (map (fn [{:keys [unicode]}]
               [emoji-button {:on-emoji-press on-emoji-press
                              :cell-style     cell-style
                              :unicode        unicode}]))
        emojis))

(defn- android-blocks [rows row-height]
  ;; Batch only within a category. Navigation offsets still refer to the
  ;; original rows, including the short last row before each divider.
  (loop [remaining (seq rows)
         offset    0
         blocks    []]
    (if-let [item (first remaining)]
      (if (:header? item)
        (recur (next remaining)
               (+ offset emoji-section-height)
               (conj blocks (assoc item :offset offset :height emoji-section-height)))
        (let [batch  (take-while #(not (:header? %)) (take 6 remaining))
              height (* row-height (count batch))]
          (recur (drop (count batch) remaining)
                 (+ offset height)
                 (conj blocks {:offset offset
                               :height height
                               :glyphs (into [] (comp cat (map :unicode)) batch)}))))
      blocks)))

(defn- android-block [{:keys [glyphs on-emoji-press size height]}]
  (let [select! (react/use-callback
                 (fn [event]
                   (let [x     (j/get-in event [:nativeEvent :locationX])
                         y     (j/get-in event [:nativeEvent :locationY])
                         step  (+ size style/cell-gap)
                         width (- (* emojis-per-row step) style/cell-gap)
                         pos   (if (.-isRTL I18nManager) (- width x) x)
                         col   (js/Math.floor (/ (+ pos (/ style/cell-gap 2)) step))
                         row   (js/Math.floor (/ y (emoji-row-height size)))
                         index (+ (* row emojis-per-row) col)]
                     (when-let [glyph (get glyphs index)]
                       (when (and (<= 0 pos width) (<= 0 y height))
                         (on-emoji-press glyph)))))
                 [glyphs height on-emoji-press size])]
    [:rn/pressable {:style                              (style/native-row height)
                    :render-to-hardware-texture-android true
                    :on-press                           select!}
     [:emoji/row {:style     style/root
                  :columns   emojis-per-row
                  :cell-size size
                  :cell-gap  style/cell-gap
                  :emojis    glyphs}]]))

(defn- key-extractor [item index]
  (if (:header? item)
    (str "header-" index)
    (or (first (:glyphs item)) (:unicode (first item)))))

(defn- get-item-layout [layout-offsets header-height index]
  (let [offset      (get layout-offsets index)
        next-offset (get layout-offsets (inc index))]
    #js{:length (- next-offset offset)
        :offset (+ header-height offset)
        :index  index}))

(defn- get-search-item-layout [row-height header-height index]
  #js{:length row-height
      :offset (+ header-height (* row-height index))
      :index  index})

(defn- release-scroll-target [state next-category]
  (-> state
      (assoc :category next-category)
      (dissoc :scroll-target-category)))

(defn- category-scroll-state [state next-category release-target?]
  (let [{:keys [category scroll-target-category]} state]
    (cond
      release-target?
      (if (or scroll-target-category (not= category next-category))
        (release-scroll-target state (or scroll-target-category next-category))
        state)

      (= scroll-target-category next-category)
      (release-scroll-target state next-category)

      scroll-target-category
      state

      (= category next-category)
      state

      :else
      (assoc state :category next-category))))

(defn- category-from-scroll-event [layout-offsets event]
  (let [offset (j/get-in event [:nativeEvent :contentOffset :y])]
    (index->category (current-focused-index layout-offsets offset))))

(defn- sync-category-from-scroll! [state* layout-offsets release-target? event]
  (let [next-category (category-from-scroll-event layout-offsets event)
        state         @state*
        next-state    (category-scroll-state state next-category release-target?)]
    (when-not (identical? state next-state)
      (reset! state* next-state))))

(defn- emoji-list
  [{:keys [state*]}]
  (let [input* (reagent/cursor state* [:input])]
    (fn [{:keys [on-emoji-press overlay-header? scroll-ref state*]}]
      (let [{:keys [width]}  (safe-area/use-window)
            header-height    (if overlay-header? style/header-height 0)
            size             (emoji-size width)
            row-height       (emoji-row-height size)
            [reader? set-reader!] (react/use-state false)
            blocks?          (and rn/android? (not reader?))
            cell-style       (react/use-memo #(if rn/android?
                                                (style/android-emoji size)
                                                (style/emoji-pressable-size size))
                                             [size])
            layout-offsets   (react/use-memo #(data-layout-offsets row-height emoji-section-height)
                                             [row-height])
            layout-id        (peek layout-offsets)
            input            @input*
            [search-term set-search-term!] (react/use-state nil)
            search-string      (emoji-picker.data/normalize-search-text search-term)
            searching?         (seq search-string)
            data               (react/use-memo
                                (fn []
                                  (let [rows (emojis-to-render search-string)]
                                    (to-array (if blocks? (android-blocks rows row-height) rows))))
                                [search-string blocks? row-height])
            scroll!            (react/use-callback (fn [event]
                                                     (sync-category-from-scroll! state* layout-offsets false event))
                                                   [layout-id state*])
            scroll-end!        (react/use-callback (fn [event]
                                                     (sync-category-from-scroll! state* layout-offsets true event))
                                                   [layout-id state*])
            render-item!       (react/use-callback
                                (fn [js-data]
                                  (let [item (j/get js-data :item)]
                                    (reagent/as-element
                                     (cond
                                       (:header? item)
                                       [emoji-section item]

                                       blocks?
                                       [android-block {:glyphs         (:glyphs item)
                                                       :height         (:height item)
                                                       :on-emoji-press on-emoji-press
                                                       :size           size}]

                                       :else
                                       [emoji-row {:emojis         item
                                                   :on-emoji-press on-emoji-press
                                                   :cell-style     cell-style}]))))
                                [on-emoji-press cell-style size blocks?])
            get-item-layout!   (react/use-callback
                                (fn [items index]
                                  (cond
                                    blocks?
                                    (let [{:keys [offset height]} (aget items index)]
                                      #js {:length height :offset (+ header-height offset) :index index})

                                    searching?
                                    (get-search-item-layout row-height header-height index)

                                    :else
                                    (get-item-layout layout-offsets header-height index)))
                                [blocks? searching? row-height layout-offsets header-height])]
        ;; Keep individually focusable emoji controls for screen readers.
        (react/use-effect
         (fn []
           (when rn/android?
             (let [subscription (j/call AccessibilityInfo :addEventListener "screenReaderChanged" set-reader!)]
               (.then (j/call AccessibilityInfo :isScreenReaderEnabled) set-reader!)
               #(j/call subscription :remove))))
         [])
        (react/use-effect
         (fn []
           (swap! state* assoc
                  :layout-id layout-id
                  :layout-offsets layout-offsets
                  :scroll-ref scroll-ref))
         [layout-id scroll-ref state*])
        (react/use-effect
         (fn []
           (let [timer (js/setTimeout #(set-search-term! input) search-debounce-ms)]
             #(js/clearTimeout timer)))
         [input])
        [:rn/flat-list (cond-> {:ref                             scroll-ref
                                :style                           style/list-root
                                :content-container-style         (when overlay-header? style/list-under-header)
                                :data                            data
                                :render-item                     render-item!
                                :key-extractor                   key-extractor
                                :initial-num-to-render           (if blocks? 4 10)
                                :max-to-render-per-batch         (if blocks? 4 10)
                                :window-size                     7
                                :update-cells-batching-period    50
                                :remove-clipped-subviews         true
                                :shows-vertical-scroll-indicator false
                                :keyboard-should-persist-taps    :always
                                :get-item-layout                 get-item-layout!}
                         (not searching?) (assoc :scroll-event-throttle 32
                                                 :on-scroll scroll!
                                                 :on-momentum-scroll-end scroll-end!))]))))

(def ^:private category-icons
  {:people   :icon/face-happy
   :nature   :icon/leaf
   :food     :icon/food
   :activity :icon/activity
   :travel   :icon/ship
   :objects  :icon/floor-lamp
   :symbols  :icon/hashtag
   :flags    :icon/flag})

(defn- scroll-to-category! [scroll-ref layout-offsets category previous-category]
  (let [index (get emoji-picker.data/section-header-indexes category)]
    (when (and index scroll-ref)
      (when-let [scroll-list (j/get scroll-ref :current)]
        (let [offset (get layout-offsets index)]
          (cond
            (and (some? offset) (j/get scroll-list :scrollToOffset))
            (let [previous-index (get emoji-picker.data/section-header-indexes previous-category)
                  previous       (get layout-offsets previous-index)]
              ;; Bound travel on distant jumps so Android doesn't rasterize
              ;; every intervening category in a single scroll animation.
              (when (and rn/android? previous (> (js/Math.abs (- offset previous)) 800))
                (j/call scroll-list :scrollToOffset
                        #js {:offset   (max 0 (+ offset (if (> offset previous) -200 200)))
                             :animated false}))
              (j/call scroll-list :scrollToOffset #js{:offset   offset
                                                      :animated true})
              true)

            (j/get scroll-list :scrollToIndex)
            (do
              (j/call scroll-list :scrollToIndex #js{:index        index
                                                     :animated     true
                                                     :viewPosition 0})
              true)))))))

(defn- on-category-press [scroll-ref layout-offsets category state*]
  (let [previous-category (:category @state*)]
    (swap! state* assoc
           :category category
           :scroll-target-category category)
    (reagent/flush)
    (when-not (scroll-to-category! scroll-ref layout-offsets category previous-category)
      (swap! state* dissoc :scroll-target-category))))

(defn- category-button [{:keys [category layout-id layout-offsets scroll-ref selected? state*]}]
  (let [on-press! (react/use-callback (fn []
                                        (on-category-press scroll-ref layout-offsets category state*))
                                      [category layout-id scroll-ref state*])]
    [button/button {:type     (if selected? :grey :ghost)
                    :blur?    true
                    :icon     {:name (get category-icons category)}
                    :size     32
                    :on-press on-press!}]))

(defn- backdrop [{:keys [bottom]}]
  (let [theme (context/use-theme)]
    [:effect/view {:pointer-events :none
                   :effect         :blur
                   :blur-scope     :sheet
                   :blur-amount    40
                   :theme          theme
                   :style          (style/backdrop theme bottom)}]))

(defn emoji-picker-header [{:keys [state*]}]
  (let [set-input! (react/use-callback #(swap! state* assoc :input %) [state*])]
    [:rn/view {:style style/search-input-container}
     [backdrop {:bottom 0}]
     [input/input {:size           32
                   :blur?          true
                   :placeholder    "Busca emojis"
                   :content        {:type :icon :icon {:name :icon/search}}
                   :on-change-text set-input!}]]))

(defn- category-footer [{:keys [category layout-id layout-offsets scroll-ref state*]}]
  (let [bottom (safe-area/use-bottom)]
    (into [:rn/view {:style style/category-footer-container}
           [backdrop {:bottom bottom}]]
          (map (fn [{:keys [id]}]
                 [category-button {:category       id
                                   :layout-id      layout-id
                                   :layout-offsets layout-offsets
                                   :scroll-ref     scroll-ref
                                   :selected?      (= category id)
                                   :state*         state*}]))
          emoji-picker.data/categories)))

(defn emoji-picker [{:keys [on-emoji-press overlay-header? scroll-ref state*]}]
  (let [theme-color (context/use-theme-color)
        local-ref   (react/use-ref nil)]
    [:rn/view {:style [style/root (style/sheet-region-background theme-color)]}
     [emoji-list {:on-emoji-press  on-emoji-press
                  :overlay-header? overlay-header?
                  :scroll-ref      (or scroll-ref local-ref)
                  :state*          state*}]]))

(defn emoji-picker-footer [{:keys [state*]}]
  (when-let [{:keys [category input layout-id layout-offsets scroll-ref]} @state*]
    (when-not (search-term? input)
      [category-footer {:category         (or category :people)
                        :layout-id        layout-id
                        :layout-offsets   layout-offsets
                        :scroll-ref       scroll-ref
                        :state*           state*}])))
