(ns xquo.preview-list.geometry)

(def sizes [14 16 20 24 32])
(def overlap {14 2 16 4 20 4 24 4 32 8})
(def separator {14 1 16 1 20 1 24 1 32 2})
(def square-radius {14 4 16 5 20 6 24 8 32 10})

(defn radius [size shape]
  (if (= shape :rounded-square) (square-radius size) (/ size 2)))

(defn step [size shape]
  (if (and (= size 16) (= shape :rounded-square))
    13
    (- size (overlap size))))

(defn overflow-width [size remaining]
  (if (>= size 24)
    (+ size (* 8 (max 0 (dec (count (str remaining))))))
    size))

(defn layout [item-count total max-visible size shape]
  (let [visible    (min item-count max-visible)
        remaining  (max 0 (- total visible))
        advance    (step size shape)
        more?      (pos? remaining)
        more-width (overflow-width size remaining)
        width      (cond
                     more?        (+ (* visible advance) more-width)
                     (pos? visible) (+ (* (dec visible) advance) size)
                     :else        0)]
    {:visible        visible
     :remaining      remaining
     :step           advance
     :width          width
     :overflow-width more-width}))
