(ns xquo.preview-list.geometry-test
  (:require [clojure.test :refer [deftest is testing]]
            [xquo.preview-list.geometry :as geometry]))

(deftest figma-widths
  (testing "One through four circles use the measured Figma widths"
    (doseq [[size widths] {14 [14 26 38 50]
                           16 [16 28 40 52]
                           20 [20 36 52 68]
                           24 [24 44 64 84]
                           32 [32 56 80 104]}
            [n width]     (map-indexed (fn [index width] [(inc index) width]) widths)]
      (is (= width (:width (geometry/layout n n 4 size :circle))))))
  (testing "The 16px rounded-square family advances by 13px, not 12px"
    (is (= [16 29 42 55]
           (mapv (fn [n] (:width (geometry/layout n n 4 16 :rounded-square))) [1 2 3 4])))))

(deftest overflow-layout
  (testing "Three visible items plus one overflow cell matches Figma"
    (doseq [[size width] {14 50 16 52 20 68 24 84 32 104}]
      (let [{:keys [visible remaining] :as layout} (geometry/layout 6 6 3 size :circle)]
        (is (= 3 visible))
        (is (= 3 remaining))
        (is (= width (:width layout))))))
  (testing "Two-digit counts expand the last cell by 8px"
    (is (= 92 (:width (geometry/layout 51 51 3 24 :circle))))
    (is (= 112 (:width (geometry/layout 51 51 3 32 :circle)))))
  (testing "Small sizes retain dots; large counts do not widen them"
    (is (= 52 (:width (geometry/layout 100 100 3 16 :circle)))))
  (testing "The optional total includes items not yet loaded"
    (let [{:keys [visible remaining width]} (geometry/layout 2 15 3 24 :circle)]
      (is (= 2 visible))
      (is (= 13 remaining))
      (is (= 72 width)))))

(deftest empty-and-complete-lists
  (testing "No items means zero width and no overflow"
    (is (= {:visible 0 :remaining 0 :step 20 :width 0 :overflow-width 24}
           (geometry/layout 0 0 3 24 :circle))))
  (testing "Showing all four items does not create a +0 cell"
    (is (zero? (:remaining (geometry/layout 4 4 4 24 :circle))))))
