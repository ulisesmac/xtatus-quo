(ns xquo.components.icon.svg
  (:require [react-native.utils :refer [defstyle]]))

(def default-color "#09101C")
(def white-color "white")
(def loading-circle-background-color "#647084")

(defstyle loading-spin
  {:animation-name            {"0%"   {:transform [{:rotate "0deg"} {:scale 0.985}]}
                               "50%"  {:transform [{:rotate "180deg"} {:scale 1}]}
                               "100%" {:transform [{:rotate "360deg"} {:scale 0.985}]}}
   :animation-duration        "920ms"
   :animation-timing-function "linear"
   :animation-iteration-count "infinite"})

(defn- icon-color [color]
  (or color default-color))

(defn loading-12 [{:keys [color size style]}]
  (let [color (icon-color color)]
    [:animated/view {:style [style loading-spin]}
     [:svg/svg {:width   size
                :height  size
                :viewBox "0 0 12 12"
                :fill    "none"}
      [:svg/path {:d            "M11 6C11 6.98891 10.7068 7.95561 10.1573 8.77785C9.60794 9.6001 8.82705 10.241 7.91342 10.6194C6.99979 10.9978 5.99445 11.0969 5.02455 10.9039C4.05464 10.711 3.16373 10.2348 2.46447 9.53553C1.7652 8.83627 1.289 7.94536 1.09607 6.97545C0.903147 6.00555 1.00216 5.00021 1.3806 4.08658C1.75904 3.17295 2.3999 2.39206 3.22215 1.84265C4.04439 1.29324 5.01109 1 6 1"
                   :stroke       color
                   :stroke-width 1.1}]
      [:svg/path {:opacity      0.2
                  :d            "M6 1A5 5 0 0 1 7.91342 1.3806"
                  :stroke       color
                  :stroke-width 1.1}]
      [:svg/path {:opacity      0.45
                  :d            "M7.91342 1.3806A5 5 0 0 1 9.53553 2.46447"
                  :stroke       color
                  :stroke-width 1.1}]
      [:svg/path {:opacity      0.7
                  :d            "M9.53553 2.46447A5 5 0 0 1 10.6194 4.08658"
                  :stroke       color
                  :stroke-width 1.1}]
      [:svg/path {:d            "M10.6194 4.08658A5 5 0 0 1 11 6"
                  :stroke       color
                  :stroke-width 1.1}]]]))

(defn bridge-12 [{:keys [color size style]}]
  (let [color (icon-color color)]
    [:svg/svg {:width   size
               :height  size
               :viewBox "0 0 12 12"
               :fill    "none"
               :style   style}
     [:svg/defs
      [:svg/linear-gradient {:id             "xquo-bridge-12-gradient"
                             :x1             "7.8"
                             :y1             "2.7"
                             :x2             "9.3"
                             :y2             "4.8"
                             :gradient-units "userSpaceOnUse"}
       [:svg/stop {:stop-color   color
                   :stop-opacity 0}]
       [:svg/stop {:offset     "1"
                   :stop-color color}]]
      [:svg/mask {:id         "xquo-bridge-12-mask"
                  :mask-type  "alpha"
                  :mask-units "userSpaceOnUse"
                  :x          0
                  :y          0
                  :width      12
                  :height     12}
       [:svg/rect {:width     12
                   :height    12
                   :transform "matrix(4.37114e-08 -1 -1 -4.37114e-08 12 12)"
                   :fill      "url(#xquo-bridge-12-gradient)"}]]]
     [:svg/g {:mask "url(#xquo-bridge-12-mask)"}
      [:svg/path {:d              "M2.7 6C2.7 6 3.30021 3 6.00018 3C8.70018 3 9.3 6 9.3 6"
                  :stroke         color
                  :stroke-width   1.1
                  :stroke-linecap "round"}]]
     [:svg/circle {:cx           2.7
                   :cy           7.5
                   :r            1.5
                   :stroke       color
                   :stroke-width 1}]
     [:svg/circle {:cx           9.3
                   :cy           7.5
                   :r            1.5
                   :stroke       color
                   :stroke-width 1}]]))

(defn bridge-16 [{:keys [color size style]}]
  (let [color (icon-color color)]
    [:svg/svg {:width   size
               :height  size
               :viewBox "0 0 16 16"
               :fill    "none"
               :style   style}
     [:svg/path {:fill-rule "evenodd"
                 :clip-rule "evenodd"
                 :d         "M11.6 4.92363C12.2235 5.56968 13.1538 6.09994 14.5 6.09994V4.89994C13.243 4.89994 12.5387 4.2889 12.1242 3.66712C11.9114 3.34792 11.7761 3.02454 11.6942 2.77896C11.6536 2.65712 11.627 2.55707 11.611 2.48988C11.603 2.45636 11.5978 2.43125 11.5947 2.41597L11.5917 2.40066L11.5917 2.40078L11.5893 2.4013L10.4103 2.4013L10.4082 2.40087L10.408 2.40219L10.4048 2.41911C10.4016 2.43549 10.3963 2.46176 10.3884 2.49647C10.3727 2.56606 10.3471 2.66874 10.309 2.79335C10.2322 3.04477 10.1081 3.37391 9.91924 3.69759C9.54243 4.34352 8.95764 4.89988 8 4.89988C7.04236 4.89988 6.45757 4.34352 6.08076 3.69759C5.89195 3.37391 5.76782 3.04477 5.691 2.79335C5.65292 2.66874 5.62732 2.56606 5.61158 2.49647C5.60373 2.46176 5.59838 2.43549 5.59519 2.41911L5.59201 2.40219L5.59184 2.4013L5.59176 2.40087L5.58974 2.4013L4.41066 2.4013L4.40825 2.40078L4.40833 2.40031L4.40845 2.39959L4.40857 2.39893L4.40825 2.40066L4.4053 2.41597C4.40225 2.43125 4.39695 2.45636 4.38897 2.48988C4.37298 2.55707 4.3464 2.65712 4.30579 2.77896C4.22393 3.02454 4.08857 3.34792 3.87577 3.66712C3.46126 4.2889 2.75696 4.89994 1.5 4.89994V6.09994C2.84622 6.09994 3.77647 5.56968 4.4 4.92363V8.39994H2V9.59994H4.4V13.4999H5.6V9.59994H10.4V13.4999H11.6V9.59994H14V8.39994H11.6V4.92363ZM10.4 5.05556C9.86244 5.63123 9.08696 6.09988 8 6.09988C6.91304 6.09988 6.13755 5.63123 5.6 5.05556V8.39994H10.4V5.05556ZM10.4084 2.39967C10.4084 2.39964 10.4084 2.39964 10.4084 2.39968V2.39967Z"
                 :fill      color}]]))

(defn bridge-20 [{:keys [color size style]}]
  (let [color (icon-color color)]
    [:svg/svg {:width   size
               :height  size
               :viewBox "0 0 20 20"
               :fill    "none"
               :style   style}
     [:svg/defs
      [:svg/linear-gradient {:id             "xquo-bridge-20-gradient"
                             :x1             "13"
                             :y1             "4.5"
                             :x2             "15.5"
                             :y2             "8"
                             :gradient-units "userSpaceOnUse"}
       [:svg/stop {:stop-color   color
                   :stop-opacity 0}]
       [:svg/stop {:offset     "1"
                   :stop-color color}]]
      [:svg/mask {:id         "xquo-bridge-20-mask"
                  :mask-type  "alpha"
                  :mask-units "userSpaceOnUse"
                  :x          0
                  :y          0
                  :width      20
                  :height     20}
       [:svg/rect {:width     20
                   :height    20
                   :transform "matrix(4.37114e-08 -1 -1 -4.37114e-08 20 20)"
                   :fill      "url(#xquo-bridge-20-gradient)"}]]]
     [:svg/g {:mask "url(#xquo-bridge-20-mask)"}
      [:svg/path {:d      "M4.5 10C4.5 10 5.50035 5 10.0003 5C14.5003 5 15.5 10 15.5 10"
                  :stroke color}]]
     [:svg/circle {:cx           4.5
                   :cy           12.5
                   :r            2.5
                   :stroke       color
                   :stroke-width 1.2}]
     [:svg/circle {:cx           15.5
                   :cy           12.5
                   :r            2.5
                   :stroke       color
                   :stroke-width 1.2}]]))

(defn loading-16 [{:keys [color size style]}]
  (let [color (icon-color color)]
    [:animated/view {:style [style loading-spin]}
     [:svg/svg {:width   size
                :height  size
                :viewBox "0 0 16 16"
                :fill    "none"}
      [:svg/path {:d            "M14.5332 7.99989C14.5332 9.29206 14.15 10.5552 13.4322 11.6296C12.7143 12.704 11.6939 13.5414 10.5001 14.0359C9.30627 14.5304 7.99264 14.6598 6.7253 14.4077C5.45795 14.1556 4.29382 13.5334 3.38012 12.6197C2.46642 11.7059 1.84418 10.5418 1.59209 9.27448C1.34 8.00713 1.46938 6.6935 1.96387 5.49969C2.45837 4.30588 3.29576 3.28551 4.37016 2.56762C5.44456 1.84973 6.70771 1.46655 7.99989 1.46655"
                   :stroke       color
                   :stroke-width 1.2}]
      [:svg/path {:opacity      0.2
                  :d            "M8 1.46655C8.85797 1.46655 9.70754 1.63554 10.5002 1.96387"
                  :stroke       color
                  :stroke-width 1.2}]
      [:svg/path {:opacity      0.45
                  :d            "M10.5002 1.96387C11.2929 2.2922 12.0131 2.77345 12.6198 3.38012"
                  :stroke       color
                  :stroke-width 1.2}]
      [:svg/path {:opacity      0.7
                  :d            "M12.6198 3.38012C13.2264 3.9868 13.7077 4.70703 14.036 5.49969"
                  :stroke       color
                  :stroke-width 1.2}]
      [:svg/path {:d            "M14.036 5.49969C14.3643 6.29235 14.5333 7.14192 14.5333 7.99989"
                  :stroke       color
                  :stroke-width 1.2}]]]))

(defn loading-20 [{:keys [color size style]}]
  (let [color (icon-color color)]
    [:animated/view {:style [style loading-spin]}
     [:svg/svg {:width   size
                :height  size
                :viewBox "0 0 20 20"
                :fill    "none"}
      [:svg/defs
       [:svg/linear-gradient {:id             "xquo-loading-20-gradient"
                              :x1             "11"
                              :y1             "3"
                              :x2             "15.3957"
                              :y2             "5.9094"
                              :gradient-units "userSpaceOnUse"}
        [:svg/stop {:stop-color   color
                    :stop-opacity 0}]
        [:svg/stop {:offset     "1"
                    :stop-color color}]]
       [:svg/mask {:id         "xquo-loading-20-mask"
                   :mask-type  "alpha"
                   :mask-units "userSpaceOnUse"
                   :x          9
                   :y          1
                   :width      10
                   :height     10}
        [:svg/rect {:x      9
                    :y      1
                    :width  10
                    :height 10
                    :fill   "url(#xquo-loading-20-gradient)"}]]]
      [:svg/path {:d            "M17 10C17 11.3845 16.5895 12.7378 15.8203 13.889C15.0511 15.0401 13.9579 15.9373 12.6788 16.4672C11.3997 16.997 9.99223 17.1356 8.63437 16.8655C7.2765 16.5954 6.02922 15.9287 5.05025 14.9497C4.07128 13.9708 3.4046 12.7235 3.1345 11.3656C2.86441 10.0078 3.00303 8.6003 3.53284 7.32122C4.06266 6.04213 4.95986 4.94888 6.11101 4.17971C7.26215 3.41054 8.61553 3 10 3"
                   :stroke       color
                   :stroke-width 1.2}]
      [:svg/g {:mask "url(#xquo-loading-20-mask)"}
       [:svg/path {:d            "M10 3C10.9193 3 11.8295 3.18106 12.6788 3.53284C13.5281 3.88463 14.2997 4.40024 14.9497 5.05025C15.5998 5.70026 16.1154 6.47194 16.4672 7.32122C16.8189 8.1705 17 9.08075 17 10"
                   :stroke       color
                   :stroke-width 1.2}]]]]))

(defn loading-circle-20 [{:keys [size style]}]
  [:animated/view {:style [style loading-spin]}
   [:svg/svg {:width   size
              :height  size
              :viewBox "0 0 20 20"
              :fill    "none"}
    [:svg/path {:fill-rule "evenodd"
                :clip-rule "evenodd"
                :d         "M3 10C3 6.13401 6.13401 3 10 3C13.866 3 17 6.13401 17 10C17 13.866 13.866 17 10 17C6.13401 17 3 13.866 3 10Z"
                :fill      loading-circle-background-color}]
    [:svg/path {:d            "M14 10C14 10.7911 13.7654 11.5645 13.3259 12.2223C12.8864 12.8801 12.2616 13.3928 11.5307 13.6955C10.7998 13.9983 9.99556 14.0775 9.21964 13.9231C8.44371 13.7688 7.73098 13.3878 7.17157 12.8284C6.61216 12.269 6.2312 11.5563 6.07686 10.7804C5.92252 10.0044 6.00173 9.20017 6.30448 8.46927C6.60723 7.73836 7.11992 7.11365 7.77772 6.67412C8.43552 6.2346 9.20887 6 10 6"
                :stroke       white-color
                :stroke-width 1.2}]
    [:svg/path {:opacity      0.2
                :d            "M10 6C10.5253 6 11.0454 6.10346 11.5307 6.30448"
                :stroke       white-color
                :stroke-width 1.2}]
    [:svg/path {:opacity      0.55
                :d            "M11.5307 6.30448C12.016 6.5055 12.457 6.80014 12.8284 7.17157"
                :stroke       white-color
                :stroke-width 1.2}]
    [:svg/path {:d            "M12.8284 7.17157C13.5714 7.91444 14 8.92893 14 10"
                :stroke       white-color
                :stroke-width 1.2}]]])

(defn bridge-blur-20 [{:keys [color size style]}]
  (let [color (icon-color color)]
    [:svg/svg {:width   size
               :height  size
               :viewBox "0 0 20 20"
               :fill    "none"
               :style   style}
     [:svg/defs
      [:svg/linear-gradient {:id             "xquo-bridge-blur-20-gradient"
                             :x1             "13"
                             :y1             "4.5"
                             :x2             "15.5"
                             :y2             "8"
                             :gradient-units "userSpaceOnUse"}
       [:svg/stop {:stop-color   color
                   :stop-opacity 0}]
       [:svg/stop {:offset     "1"
                   :stop-color color}]]
      [:svg/mask {:id         "xquo-bridge-blur-20-mask"
                  :mask-type  "alpha"
                  :mask-units "userSpaceOnUse"
                  :x          0
                  :y          0
                  :width      20
                  :height     20}
       [:svg/rect {:x         -0.5
                   :y         -0.5
                   :width     19
                   :height    19
                   :transform "matrix(4.37114e-08 -1 -1 -4.37114e-08 19 19)"
                   :fill      "url(#xquo-bridge-blur-20-gradient)"
                   :stroke    "#647084"}]]]
     [:svg/g {:mask "url(#xquo-bridge-blur-20-mask)"}
      [:svg/path {:fill-rule "evenodd"
                  :clip-rule "evenodd"
                  :d         "M4.99017 10.0984C4.9902 10.0983 4.99024 10.0981 4.49996 10C4.00967 9.90191 4.00972 9.90168 4.00977 9.90144L4.00988 9.90085L4.01019 9.89933L4.0111 9.89493L4.01409 9.88075C4.01662 9.86896 4.02024 9.85252 4.02502 9.83174C4.03458 9.7902 4.0488 9.73125 4.06833 9.65737C4.10736 9.50973 4.16775 9.30179 4.25465 9.05355C4.42789 8.5587 4.7095 7.89499 5.14342 7.22749C6.01477 5.8871 7.52768 4.5 10.0003 4.5C12.4729 4.5 13.9857 5.88711 14.8569 7.22753C15.2907 7.89504 15.5722 8.55875 15.7454 9.05361C15.8323 9.30185 15.8926 9.50979 15.9316 9.65743C15.9511 9.73131 15.9654 9.79026 15.9749 9.83181C15.9797 9.85258 15.9833 9.86902 15.9858 9.88082L15.9888 9.89499L15.9897 9.8994L15.99 9.90092L15.9902 9.9015C15.9902 9.90175 15.9903 9.90198 15.5 10C15.0097 10.098 15.0097 10.0982 15.0097 10.0984L15.0096 10.0978L15.0081 10.0905C15.0065 10.0834 15.004 10.0717 15.0003 10.0559C14.9931 10.0242 14.9814 9.97572 14.9648 9.91288C14.9316 9.78709 14.8787 9.6044 14.8015 9.3839C14.6466 8.94125 14.397 8.35496 14.0184 7.77247C13.2647 6.61289 12.0277 5.5 10.0003 5.5C7.97293 5.5 6.73567 6.61291 5.98184 7.77252C5.60318 8.35501 5.35345 8.9413 5.19849 9.38396C5.1213 9.60446 5.06838 9.78715 5.03512 9.91295C5.01851 9.97579 5.00685 10.0243 4.99956 10.056C4.99591 10.0718 4.99336 10.0834 4.99183 10.0906L4.9903 10.0978L4.99017 10.0984Z"
                  :fill      color}]]
     [:svg/circle {:cx           4.5
                   :cy           12.5
                   :r            2.5
                   :stroke       color
                   :stroke-width 1.2}]
     [:svg/circle {:cx           15.5
                   :cy           12.5
                   :r            2.5
                   :stroke       color
                   :stroke-width 1.2}]]))

(defn arrow-down-fade-20 [{:keys [color size style]}]
  (let [color (icon-color color)]
    [:svg/svg {:width   size
               :height  size
               :viewBox "0 0 20 20"
               :fill    "none"
               :style   style}
     [:svg/defs
      [:svg/linear-gradient {:id             "xquo-arrow-down-fade-20-gradient"
                             :x1             "6.5"
                             :y1             "0.708333"
                             :x2             "6.5"
                             :y2             "8.5"
                             :gradient-units "userSpaceOnUse"}
       [:svg/stop {:stop-color   color
                   :stop-opacity 0}]
       [:svg/stop {:offset     "1"
                   :stop-color color}]]
      [:svg/mask {:id         "xquo-arrow-down-fade-20-mask"
                  :mask-type  "alpha"
                  :mask-units "userSpaceOnUse"
                  :x          3
                  :y          2
                  :width      14
                  :height     17}
       [:svg/rect {:width     13
                   :height    17
                   :transform "matrix(-1 8.74228e-08 8.74228e-08 1 16.5 2)"
                   :fill      "url(#xquo-arrow-down-fade-20-gradient)"}]]]
     [:svg/g {:mask "url(#xquo-arrow-down-fade-20-mask)"}
      [:svg/path {:fill-rule "evenodd"
                  :clip-rule "evenodd"
                  :d         "M9.39996 13.1469L4.9043 9.05994L4.09709 9.94787L9.59709 14.9479L10.0007 15.3148L10.4043 14.9479L15.9043 9.94787L15.0971 9.05994L10.6 13.1482L10.6 2.5L9.39996 2.5L9.39996 13.1469Z"
                  :fill      color}]]]))

(defn arrow-up-fade-20 [{:keys [color size style]}]
  (let [color (icon-color color)]
    [:svg/svg {:width   size
               :height  size
               :viewBox "0 0 20 20"
               :fill    "none"
               :style   style}
     [:svg/path {:fill-rule "evenodd"
                 :clip-rule "evenodd"
                 :d         "M10.0008 4.68909L10.4044 5.056L15.9044 10.056L15.0972 10.9439L10.0008 6.31084L4.90438 10.9439L4.09717 10.056L9.59717 5.056L10.0008 4.68909Z"
                 :fill      color}]
     [:svg/defs
      [:svg/linear-gradient {:id             "xquo-arrow-up-fade-20-gradient"
                             :x1             "12"
                             :y1             "18"
                             :x2             "12"
                             :y2             "23.5"
                             :gradient-units "userSpaceOnUse"}
       [:svg/stop {:stop-color   color
                   :stop-opacity 0}]
       [:svg/stop {:offset     "1"
                   :stop-color color}]]
      [:svg/mask {:id         "xquo-arrow-up-fade-20-mask"
                  :mask-type  "alpha"
                  :mask-units "userSpaceOnUse"
                  :x          9
                  :y          5
                  :width      2
                  :height     13}
       [:svg/rect {:x         11
                   :y         17.5
                   :width     2
                   :height    12
                   :transform "rotate(-180 11 17.5)"
                   :fill      "url(#xquo-arrow-up-fade-20-gradient)"}]]]
     [:svg/g {:mask "url(#xquo-arrow-up-fade-20-mask)"}
      [:svg/path {:d            "M10 17.5L10 6"
                  :stroke       color
                  :stroke-width 1.2}]]]))

(defn arrows-left-right-fade-20 [{:keys [color size style]}]
  (let [color (icon-color color)]
    [:svg/svg {:width   size
               :height  size
               :viewBox "0 0 20 20"
               :fill    "none"
               :style   style}
     [:svg/path {:fill-rule "evenodd"
                 :clip-rule "evenodd"
                 :d         "M12.4517 10.8953L15.952 6.8953L16.2978 6.50017L15.952 6.10505L12.4517 2.1051L11.5486 2.89535L14.7032 6.50018L11.5486 10.1051L12.4517 10.8953ZM7.5487 9.10511L4.0484 13.1052L3.70264 13.5003L4.0484 13.8954L7.5487 17.8954L8.45176 17.1051L5.29722 13.5003L8.45176 9.89535L7.5487 9.10511Z"
                 :fill      color}]
     [:svg/defs
      [:svg/linear-gradient {:id             "xquo-arrows-left-right-fade-20-gradient-a"
                             :x1             "4"
                             :y1             "8.00012"
                             :x2             "4"
                             :y2             "13.5001"
                             :gradient-units "userSpaceOnUse"}
       [:svg/stop {:stop-color   color
                   :stop-opacity 0}]
       [:svg/stop {:offset     "1"
                   :stop-color color}]]
      [:svg/linear-gradient {:id             "xquo-arrows-left-right-fade-20-gradient-b"
                             :x1             "1"
                             :y1             "0.5"
                             :x2             "1"
                             :y2             "6"
                             :gradient-units "userSpaceOnUse"}
       [:svg/stop {:stop-color   color
                   :stop-opacity 0}]
       [:svg/stop {:offset     "1"
                   :stop-color color}]]
      [:svg/mask {:id         "xquo-arrows-left-right-fade-20-mask-a"
                  :mask-type  "alpha"
                  :mask-units "userSpaceOnUse"
                  :x          3
                  :y          5
                  :width      12
                  :height     3}
       [:svg/rect {:x         3
                   :y         "7.50012"
                   :width     2
                   :height    12
                   :transform "rotate(-90 3 7.50012)"
                   :fill      "url(#xquo-arrows-left-right-fade-20-gradient-a)"}]]
      [:svg/mask {:id         "xquo-arrows-left-right-fade-20-mask-b"
                  :mask-type  "alpha"
                  :mask-units "userSpaceOnUse"
                  :x          5
                  :y          12
                  :width      12
                  :height     3}
       [:svg/rect {:width     2
                   :height    12
                   :transform "matrix(4.37114e-08 -1 -1 -4.37114e-08 17 14.5001)"
                   :fill      "url(#xquo-arrows-left-right-fade-20-gradient-b)"}]]]
     [:svg/g {:mask "url(#xquo-arrows-left-right-fade-20-mask-a)"}
      [:svg/path {:d            "M3.5 6.50018L15 6.50018"
                  :stroke       color
                  :stroke-width 1.2}]]
     [:svg/g {:mask "url(#xquo-arrows-left-right-fade-20-mask-b)"}
      [:svg/path {:d            "M16.5 13.5002L5 13.5002"
                  :stroke       color
                  :stroke-width 1.2}]]]))

(defn arrows-top-bottom-fade-20 [{:keys [color size style]}]
  (let [color (icon-color color)]
    [:svg/svg {:width   size
               :height  size
               :viewBox "0 0 20 20"
               :fill    "none"
               :style   style}
     [:svg/path {:fill-rule "evenodd"
                 :clip-rule "evenodd"
                 :d         "M10.8952 7.54854L6.89517 4.04824L6.50005 3.70248L6.10493 4.04824L2.10498 7.54854L2.89523 8.4516L6.50006 5.29706L10.105 8.4516L10.8952 7.54854ZM9.10499 12.4515L13.105 15.9518L13.5002 16.2976L13.8953 15.9518L17.8952 12.4515L17.105 11.5485L13.5002 14.703L9.89522 11.5485L9.10499 12.4515Z"
                 :fill      color}]
     [:svg/defs
      [:svg/linear-gradient {:id             "xquo-arrows-top-bottom-fade-20-gradient-a"
                             :x1             "8.5"
                             :y1             "17.5002"
                             :x2             "8.5"
                             :y2             "23.0002"
                             :gradient-units "userSpaceOnUse"}
       [:svg/stop {:stop-color   color
                   :stop-opacity 0}]
       [:svg/stop {:offset     "1"
                   :stop-color color}]]
      [:svg/linear-gradient {:id             "xquo-arrows-top-bottom-fade-20-gradient-b"
                             :x1             "13.5"
                             :y1             "3.50024"
                             :x2             "13.5"
                             :y2             "9.00024"
                             :gradient-units "userSpaceOnUse"}
       [:svg/stop {:stop-color   color
                   :stop-opacity 0}]
       [:svg/stop {:offset     "1"
                   :stop-color color}]]
      [:svg/mask {:id         "xquo-arrows-top-bottom-fade-20-mask-a"
                  :mask-type  "alpha"
                  :mask-units "userSpaceOnUse"
                  :x          5
                  :y          5
                  :width      3
                  :height     13}
       [:svg/rect {:x         7.5
                   :y         "17.0002"
                   :width     2
                   :height    12
                   :transform "rotate(180 7.5 17.0002)"
                   :fill      "url(#xquo-arrows-top-bottom-fade-20-gradient-a)"}]]
      [:svg/mask {:id         "xquo-arrows-top-bottom-fade-20-mask-b"
                  :mask-type  "alpha"
                  :mask-units "userSpaceOnUse"
                  :x          12
                  :y          3
                  :width      3
                  :height     13}
       [:svg/rect {:x      12.5
                   :y      "3.00024"
                   :width  2
                   :height 12
                   :fill   "url(#xquo-arrows-top-bottom-fade-20-gradient-b)"}]]]
     [:svg/g {:mask "url(#xquo-arrows-top-bottom-fade-20-mask-a)"}
      [:svg/path {:d            "M6.5 16.5002L6.5 5.00024"
                  :stroke       color
                  :stroke-width 1.2}]]
     [:svg/g {:mask "url(#xquo-arrows-top-bottom-fade-20-mask-b)"}
      [:svg/path {:d            "M13.5 3.50024L13.5 15.0002"
                  :stroke       color
                  :stroke-width 1.2}]]]))

(def ^:private direction-paths
  {:positive "M8.38419 4.53909L8.00008 4.21899L7.61597 4.53909L4.61597 7.03909L5.38419 7.96095L7.40008 6.28104V11H8.60008V6.28104L10.616 7.96095L11.3842 7.03909L8.38419 4.53909Z"
   :negative "M8.60004 9.71901L10.616 8.03907L11.3842 8.96093L8.38419 11.4609L8.00008 11.781L7.61597 11.4609L4.61597 8.96093L5.38419 8.03907L7.40003 9.71894V4.5H8.60004V9.71901Z"})

(defn- direction-icon [direction {:keys [color size style]}]
  (let [color (icon-color color)]
    [:svg/svg {:width size :height size :view-box "0 0 16 16" :style style}
     [:svg/circle {:cx 8 :cy 8 :r 6.5 :fill :none :stroke color :stroke-width 1.2 :opacity 0.4}]
     [:svg/path {:d (direction-paths direction) :fill color}]]))

(def ^:private keycard-path
  "M15.4008 9.99988C15.4008 8.38315 15.3373 7.14273 15.1742 6.1864C15.0111 5.2303 14.7564 4.61197 14.4125 4.19421C13.7396 3.37715 12.5349 3.09949 10.0004 3.09949C7.46583 3.09949 6.26113 3.37715 5.58826 4.19421C5.24438 4.61197 4.98963 5.2303 4.82654 6.1864C4.66344 7.14273 4.59998 8.38315 4.59998 9.99988C4.59998 11.6166 4.66344 12.857 4.82654 13.8134C4.98963 14.7695 5.24438 15.3878 5.58826 15.8055C6.26113 16.6226 7.46583 16.9003 10.0004 16.9003C12.5349 16.9003 13.7396 16.6226 14.4125 15.8055C14.7564 15.3878 15.0111 14.7695 15.1742 13.8134C15.3373 12.857 15.4008 11.6166 15.4008 9.99988ZM16.6 9.99988C16.6 11.633 16.5384 12.9553 16.3578 14.0145C16.1772 15.0736 15.8692 15.9245 15.3383 16.5692C14.2611 17.8768 12.4656 18.0995 10.0004 18.0995C7.53514 18.0995 5.73964 17.8768 4.66248 16.5692C4.13155 15.9245 3.82356 15.0736 3.64294 14.0145C3.46233 12.9553 3.40076 11.633 3.40076 9.99988C3.40076 8.36678 3.46233 7.04447 3.64294 5.98523C3.82356 4.92618 4.13155 4.07523 4.66248 3.43054C5.73964 2.12294 7.53514 1.90027 10.0004 1.90027C12.4656 1.90027 14.2611 2.12294 15.3383 3.43054C15.8692 4.07523 16.1772 4.92618 16.3578 5.98523C16.5384 7.04447 16.6 8.36678 16.6 9.99988ZM10.4004 7C10.4004 6.50294 9.99708 6.09961 9.50002 6.09961C9.00297 6.09961 8.59963 6.50294 8.59963 7C8.59963 7.49706 9.00297 7.90039 9.50002 7.90039C9.99708 7.90039 10.4004 7.49706 10.4004 7ZM10.0996 9.01279C10.9672 8.75483 11.5996 7.95144 11.5996 7C11.5996 5.8402 10.6598 4.90039 9.50002 4.90039C8.34023 4.90039 7.40041 5.8402 7.40041 7C7.40041 7.95144 8.03288 8.75483 8.90041 9.01279V14.5H10.0996V12.5996H10.1787L11.4457 14.5H12.8877L11.2427 12.0325L12.8688 9.99995H11.3313L10.211 11.4003H10.0996V9.01279Z")

(defn- keycard-20 [{:keys [color size]}]
  (let [color (icon-color color)]
    [:svg/svg {:width size :height size :view-box "0 0 20 20"}
     [:svg/defs
      [:svg/mask {:id "keycard-outline" :x 0 :y 0 :width 20 :height 20 :mask-units :userSpaceOnUse}
       [:svg/rect {:width 20 :height 20 :fill :white}]
       [:svg/path {:d keycard-path :fill :black :fill-rule :evenodd}]]]
     [:svg/path {:d keycard-path :fill color :fill-rule :evenodd}]
     [:svg/path {:d            keycard-path
                 :fill         :none
                 :stroke       color
                 :stroke-width 0.34
                 :mask         "url(#keycard-outline)"}]]))

(defn- drag-20 [{:keys [color size]}]
  [:svg/svg {:width size :height size :view-box "0 0 20 20"}
   [:svg/path {:d            "M4.5 6H15.5M4.5 10H15.5M4.5 14H15.5"
               :stroke       (icon-color color)
               :stroke-width 1.2}]])

(def icons
  {12 {:icon/bridge  bridge-12
       :icon/loading loading-12}
   16 {:icon/bridge   bridge-16
       :icon/loading  loading-16
       :icon/positive #(direction-icon :positive %)
       :icon/negative #(direction-icon :negative %)}
   20 {:icon/drag                   drag-20
       :icon/arrow-down-fade        arrow-down-fade-20
       :icon/arrow-top-fade          arrow-up-fade-20
       :icon/arrows-left-right-fade arrows-left-right-fade-20
       :icon/arrows-top-bottom-fade arrows-top-bottom-fade-20
       :icon/bridge                 bridge-20
       :icon/bridge-blur            bridge-blur-20
       :icon/keycard                keycard-20
       :icon/loading                loading-20
       :icon/loading-circle         loading-circle-20
       :icon/loading-fade           loading-20}})

(def iconset (->> icons vals (mapcat keys) set))
