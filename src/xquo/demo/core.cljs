(ns xquo.demo.core
  (:require [applied-science.js-interop :as j]
            [react-native.react-navigation.native-stack :as native-stack]
            [xquo.core :as xquo]
            [xquo.demo.blur-comparison.view :as blur-comparison]
            [xquo.demo.index.view :as index]
            [xquo.demo.audio.player :as audio-player]
            [xquo.demo.audio.soundtrack :as audio-soundtrack]
            [xquo.demo.audio.recorder :as audio-recorder]
            [xquo.demo.favicon :as favicon]
            [xquo.demo.browser.dapp-item :as browser-dapp-item]
            [xquo.demo.browser.favorites :as browser-favorites]
            [xquo.demo.browser.new-tab :as browser-new-tab]
            [xquo.demo.browser.input :as browser-input]
            [xquo.demo.browser.navigation :as browser-navigation]
            [xquo.demo.banner.standard :as banner-standard]
            [xquo.demo.banner.alert :as banner-alert]
            [xquo.demo.banner.global :as banner-global]
            [xquo.demo.calendar.day :as calendar-day]
            [xquo.demo.calendar.year :as calendar-year]
            [xquo.demo.calendar.picker :as calendar-picker]
            [xquo.demo.camera.shutter :as camera-shutter]
            [xquo.demo.camera.controls :as camera-controls]
            [xquo.demo.camera.crop :as camera-crop]
            [xquo.demo.card.banner :as card-banner]
            [xquo.demo.card.wallet :as card-wallet]
            [xquo.demo.tab :as tab]
            [xquo.demo.tag.standard :as tag-standard]
            [xquo.demo.tag.unified :as tag-unified]
            [xquo.demo.tooltip :as tooltip]
            [xquo.demo.progress-bar :as progress-bar]
            [xquo.demo.tag.permissions :as tag-permissions]
            [xquo.demo.tag.asset :as tag-asset]
            [xquo.demo.community.stat :as community-stat]
            [xquo.demo.community.role :as community-role]
            [xquo.demo.community.channel-action :as community-channel-action]
            [xquo.demo.community.channel-actions :as community-channel-actions]
            [xquo.demo.community.main-card :as community-main-card]
            [xquo.demo.community.token-gating :as community-token-gating]
            [xquo.demo.dapp.list-card :as dapp-list-card]
            [xquo.demo.dapp.group :as dapp-group]
            [xquo.demo.dapp.approvals :as dapp-approvals]
            [xquo.demo.dapp.activity :as dapp-activity]
            [xquo.demo.drawer.core :as drawer]
            [xquo.demo.dropdown :as dropdown]
            [xquo.demo.empty-state :as empty-state]
            [xquo.demo.info :as info]
            [xquo.demo.input :as input]
            [xquo.demo.text-combinations :as text-combinations]
            [xquo.demo.search-input :as search-input]
            [xquo.demo.profile-input :as profile-input]
            [xquo.demo.profile.card :as profile-card]
            [xquo.demo.profile.tile :as profile-tile]
            [xquo.demo.profile.showcase-card :as showcase-card]
            [xquo.demo.list-item :as list-item]
            [xquo.demo.preview-list :as preview-list]
            [xquo.demo.navigation.bottom-nav-tab :as bottom-nav-tab]
            [xquo.demo.navigation.bottom-nav :as bottom-nav]
            [xquo.demo.navigation.page-nav :as page-nav]
            [xquo.demo.markdown.list-item :as markdown-list-item]
            [xquo.demo.markdown.text :as markdown-text]
            [xquo.demo.profile.link-card :as link-card]
            [xquo.demo.link-preview :as link-preview]
            [xquo.demo.url-preview :as url-preview]
            [xquo.demo.notification.core :as notification]
            [xquo.demo.avatar :as avatar]
            [xquo.demo.button :as button]
            [xquo.demo.counter :as counter]
            [xquo.demo.divider-label :as divider-label]
            [xquo.demo.divider-line :as divider-line]
            [xquo.demo.divider-new :as divider-new]
            [xquo.demo.divider-strength :as divider-strength]
            [xquo.demo.step :as step]
            [xquo.demo.sort-header :as sort-header]
            [xquo.demo.category :as category]
            [xquo.demo.settings :as settings]
            [xquo.demo.settings-item :as settings-item]
            [xquo.demo.settings.showcase-item :as showcase-item]
            [xquo.demo.selectors :as selectors]
            [xquo.demo.selector-button :as selector-button]
            [xquo.demo.option-card :as option-card]))


(def ^:private navigator
  (j/call (native-stack/create-native-stack-navigator {:initial-route-name :screen/xquo-demo.index
                                                       :screen-options     {:header-shown false}
                                                       :screens            {:screen/xquo-demo.index                     #'index/screen
                                                                            :screen/xquo-demo.blur-comparison           #'blur-comparison/screen
                                                                            :screen/xquo-demo.audio-player              #'audio-player/screen
                                                                            :screen/xquo-demo.audio-soundtrack          #'audio-soundtrack/screen
                                                                            :screen/xquo-demo.audio-recorder            #'audio-recorder/screen
                                                                            :screen/xquo-demo.favicon                   #'favicon/screen
                                                                            :screen/xquo-demo.browser-dapp-item         #'browser-dapp-item/screen
                                                                            :screen/xquo-demo.browser-favorites         #'browser-favorites/screen
                                                                            :screen/xquo-demo.browser-new-tab           #'browser-new-tab/screen
                                                                            :screen/xquo-demo.browser-input             #'browser-input/screen
                                                                            :screen/xquo-demo.browser-navigation        #'browser-navigation/screen
                                                                            :screen/xquo-demo.banner-standard           #'banner-standard/screen
                                                                            :screen/xquo-demo.banner-alert              #'banner-alert/screen
                                                                            :screen/xquo-demo.banner-global             #'banner-global/screen
                                                                            :screen/xquo-demo.calendar-day              #'calendar-day/screen
                                                                            :screen/xquo-demo.calendar-year             #'calendar-year/screen
                                                                            :screen/xquo-demo.calendar-picker           #'calendar-picker/screen
                                                                            :screen/xquo-demo.camera-shutter            #'camera-shutter/screen
                                                                            :screen/xquo-demo.camera-controls           #'camera-controls/screen
                                                                            :screen/xquo-demo.camera-crop               #'camera-crop/screen
                                                                            :screen/xquo-demo.card-banner               #'card-banner/screen
                                                                            :screen/xquo-demo.card-wallet               #'card-wallet/screen
                                                                            :screen/xquo-demo.segmented-tab             #'tab/segmented-item-screen
                                                                            :screen/xquo-demo.tab-item                  #'tab/item-screen
                                                                            :screen/xquo-demo.tab-list                  #'tab/list-screen
                                                                            :screen/xquo-demo.tab-segmented              #'tab/segmented-screen
                                                                            :screen/xquo-demo.tab-segmented-item         #'tab/segmented-item-screen
                                                                            :screen/xquo-demo.tag                       #'tag-unified/screen
                                                                            :screen/xquo-demo.tooltip                   #'tooltip/screen
                                                                            :screen/xquo-demo.progress-bar              #'progress-bar/screen
                                                                            :screen/xquo-demo.tag-standard              #'tag-standard/screen
                                                                            :screen/xquo-demo.tag-permissions           #'tag-permissions/screen
                                                                            :screen/xquo-demo.tag-asset                 #'tag-asset/screen
                                                                            :screen/xquo-demo.community-stat            #'community-stat/screen
                                                                            :screen/xquo-demo.community-role            #'community-role/screen
                                                                            :screen/xquo-demo.community-channel-action  #'community-channel-action/screen
                                                                            :screen/xquo-demo.community-channel-actions #'community-channel-actions/screen
                                                                            :screen/xquo-demo.community-main-card       #'community-main-card/screen
                                                                            :screen/xquo-demo.community-token-gating    #'community-token-gating/screen
                                                                            :screen/xquo-demo.dapp-list-card            #'dapp-list-card/screen
                                                                            :screen/xquo-demo.dapp-group                #'dapp-group/screen
                                                                            :screen/xquo-demo.dapp-approvals            #'dapp-approvals/screen
                                                                            :screen/xquo-demo.dapp-activity             #'dapp-activity/screen
                                                                            :screen/xquo-demo.drawer                    #'drawer/screen
                                                                            :screen/xquo-demo.dropdown-button           #'dropdown/button-screen
                                                                            :screen/xquo-demo.dropdown-input            #'dropdown/input-screen
                                                                            :screen/xquo-demo.empty-state               #'empty-state/screen
                                                                            :screen/xquo-demo.info-message              #'info/message-screen
                                                                            :screen/xquo-demo.information-box           #'info/box-screen
                                                                            :screen/xquo-demo.text-combinations         #'text-combinations/screen
                                                                            :screen/xquo-demo.text-title                #'text-combinations/title-screen
                                                                            :screen/xquo-demo.username                  #'text-combinations/username-screen
                                                                            :screen/xquo-demo.channel-name              #'text-combinations/channel-screen
                                                                            :screen/xquo-demo.page-top                  #'text-combinations/page-top-screen
                                                                            :screen/xquo-demo.input                     #'input/screen
                                                                            :screen/xquo-demo.search-input              #'search-input/screen
                                                                            :screen/xquo-demo.profile-input             #'profile-input/screen
                                                                            :screen/xquo-demo.profile-card              #'profile-card/screen
                                                                            :screen/xquo-demo.showcase-card             #'showcase-card/screen
                                                                            :screen/xquo-demo.profile-tile              #'profile-tile/screen
                                                                            :screen/xquo-demo.list-info-box             #'info/list-screen
                                                                            :screen/xquo-demo.link-card                 #'link-card/screen
                                                                            :screen/xquo-demo.link-preview              #'link-preview/screen
                                                                            :screen/xquo-demo.url-preview               #'url-preview/screen
                                                                            :screen/xquo-demo.list-item                 #'list-item/screen
                                                                            :screen/xquo-demo.preview-list              #'preview-list/screen
                                                                            :screen/xquo-demo.markdown-list-item        #'markdown-list-item/screen
                                                                            :screen/xquo-demo.markdown-text             #'markdown-text/screen
                                                                            :screen/xquo-demo.notification-toast        #'notification/toast-screen
                                                                            :screen/xquo-demo.notification-in-app       #'notification/in-app-screen
                                                                            :screen/xquo-demo.button                    #'button/screen
                                                                            :screen/xquo-demo.counter                   #'counter/screen
                                                                            :screen/xquo-demo.divider-label             #'divider-label/screen
                                                                            :screen/xquo-demo.divider-line              #'divider-line/screen
                                                                            :screen/xquo-demo.divider-new               #'divider-new/screen
                                                                            :screen/xquo-demo.divider-strength          #'divider-strength/screen
                                                                            :screen/xquo-demo.selector                  #'selectors/selector-screen
                                                                            :screen/xquo-demo.selector-button           #'selector-button/screen
                                                                            :screen/xquo-demo.filter                    #'selectors/filter-screen
                                                                            :screen/xquo-demo.disclaimer                #'selectors/disclaimer-screen
                                                                            :screen/xquo-demo.page-setting              #'settings/page-setting-screen
                                                                            :screen/xquo-demo.section-label             #'settings/section-label-screen
                                                                            :screen/xquo-demo.section-title             #'settings/section-title-screen
                                                                            :screen/xquo-demo.sort-item                 #'settings/sort-item-screen
                                                                            :screen/xquo-demo.category                  #'category/screen
                                                                            :screen/xquo-demo.showcase-item             #'showcase-item/screen
                                                                            :screen/xquo-demo.settings-item             #'settings-item/screen
                                                                            :screen/xquo-demo.sort-header               #'sort-header/screen
                                                                            :screen/xquo-demo.step                      #'step/screen
                                                                            :screen/xquo-demo.avatar                    #'avatar/screen
                                                                            :screen/xquo-demo.bottom-nav-tab            #'bottom-nav-tab/screen
                                                                            :screen/xquo-demo.bottom-nav                #'bottom-nav/screen
                                                                            :screen/xquo-demo.page-nav                  #'page-nav/screen
                                                                            :screen/xquo-demo.option-card               #'option-card/screen}})
          :getComponent))

(defn screen [_]
  [xquo/notification-provider
   [:> navigator]])
