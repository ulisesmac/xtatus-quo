(ns xquo.demo.index.data)

(def sections
  [{:label "Navigation"
    :items [{:title "Blur comparison" :screen :screen/xquo-demo.blur-comparison}
            {:title "Page nav" :screen :screen/xquo-demo.page-nav}
            {:title "Page top" :screen :screen/xquo-demo.page-top}
            {:title "Bottom nav" :screen :screen/xquo-demo.bottom-nav}
            {:title "Bottom nav tab" :screen :screen/xquo-demo.bottom-nav-tab}
            {:title "Tab item" :screen :screen/xquo-demo.tab-item}
            {:title "Tab list" :screen :screen/xquo-demo.tab-list}
            {:title "Tab segmented" :screen :screen/xquo-demo.tab-segmented}
            {:title "Tab segmented item" :screen :screen/xquo-demo.tab-segmented-item}]}
   {:label "Inputs & selection"
    :items [{:title "Input" :screen :screen/xquo-demo.input}
            {:title "Search input" :screen :screen/xquo-demo.search-input}
            {:title "Profile input" :screen :screen/xquo-demo.profile-input}
            {:title "Dropdown input" :screen :screen/xquo-demo.dropdown-input}
            {:title "Dropdown button" :screen :screen/xquo-demo.dropdown-button}
            {:title "Selector" :screen :screen/xquo-demo.selector}
            {:title "Selector button" :screen :screen/xquo-demo.selector-button}
            {:title "Filter selector" :screen :screen/xquo-demo.filter}
            {:title "Button" :screen :screen/xquo-demo.button}]}
   {:label "Lists & settings"
    :items [{:title "List item" :screen :screen/xquo-demo.list-item}
            {:title "List Preview" :screen :screen/xquo-demo.preview-list}
            {:title "Category" :screen :screen/xquo-demo.category}
            {:title "Settings item" :screen :screen/xquo-demo.settings-item}
            {:title "Showcase item" :screen :screen/xquo-demo.showcase-item}
            {:title "Page setting" :screen :screen/xquo-demo.page-setting}
            {:title "Section label" :screen :screen/xquo-demo.section-label}
            {:title "Section title" :screen :screen/xquo-demo.section-title}
            {:title "Sort header" :screen :screen/xquo-demo.sort-header}
            {:title "Sort item" :screen :screen/xquo-demo.sort-item}]}
   {:label "Text & labels"
    :items [{:title "Standard title" :screen :screen/xquo-demo.text-title}
            {:title "Text combinations" :screen :screen/xquo-demo.text-combinations}
            {:title "Channel name" :screen :screen/xquo-demo.channel-name}
            {:title "Username" :screen :screen/xquo-demo.username}
            {:title "Markdown text" :screen :screen/xquo-demo.markdown-text}
            {:title "Markdown list item" :screen :screen/xquo-demo.markdown-list-item}
            {:title "Tag" :screen :screen/xquo-demo.tag}]}
   {:label "Feedback & status"
    :items [{:title "Banner alert" :screen :screen/xquo-demo.banner-alert}
            {:title "Banner global" :screen :screen/xquo-demo.banner-global}
            {:title "Banner standard" :screen :screen/xquo-demo.banner-standard}
            {:title "Notification in-app" :screen :screen/xquo-demo.notification-in-app}
            {:title "Notification toast" :screen :screen/xquo-demo.notification-toast}
            {:title "Info message" :screen :screen/xquo-demo.info-message}
            {:title "Information box" :screen :screen/xquo-demo.information-box}
            {:title "List info box" :screen :screen/xquo-demo.list-info-box}
            {:title "Disclaimer" :screen :screen/xquo-demo.disclaimer}
            {:title "Empty state" :screen :screen/xquo-demo.empty-state}
            {:title "Tooltip" :screen :screen/xquo-demo.tooltip}
            {:title "Counter" :screen :screen/xquo-demo.counter}
            {:title "Step" :screen :screen/xquo-demo.step}
            {:title "Progress bar" :screen :screen/xquo-demo.progress-bar}]}
   {:label "Cards & profiles"
    :items [{:title "Avatar" :screen :screen/xquo-demo.avatar}
            {:title "Profile card" :screen :screen/xquo-demo.profile-card}
            {:title "Profile tile" :screen :screen/xquo-demo.profile-tile}
            {:title "Link card" :screen :screen/xquo-demo.link-card}
            {:title "Showcase card" :screen :screen/xquo-demo.showcase-card}
            {:title "Card banner" :screen :screen/xquo-demo.card-banner}
            {:title "Card wallet" :screen :screen/xquo-demo.card-wallet}
            {:title "Option card" :screen :screen/xquo-demo.option-card}
            {:title "Link preview" :screen :screen/xquo-demo.link-preview}
            {:title "URL preview" :screen :screen/xquo-demo.url-preview}
            {:title "Favicon" :screen :screen/xquo-demo.favicon}]}
   {:label "Drawers & dividers"
    :items [{:title "Drawer" :screen :screen/xquo-demo.drawer}
            {:title "Divider label" :screen :screen/xquo-demo.divider-label}
            {:title "Divider line" :screen :screen/xquo-demo.divider-line}
            {:title "Divider new" :screen :screen/xquo-demo.divider-new}
            {:title "Divider strength" :screen :screen/xquo-demo.divider-strength}]}
   {:label "Calendar"
    :items [{:title "Calendar day" :screen :screen/xquo-demo.calendar-day}
            {:title "Calendar picker" :screen :screen/xquo-demo.calendar-picker}
            {:title "Calendar year" :screen :screen/xquo-demo.calendar-year}]}
   {:label "Audio & camera"
    :items [{:title "Audio player" :screen :screen/xquo-demo.audio-player}
            {:title "Audio recorder" :screen :screen/xquo-demo.audio-recorder}
            {:title "Audio soundtrack" :screen :screen/xquo-demo.audio-soundtrack}
            {:title "Camera controls" :screen :screen/xquo-demo.camera-controls}
            {:title "Camera crop" :screen :screen/xquo-demo.camera-crop}
            {:title "Camera shutter" :screen :screen/xquo-demo.camera-shutter}]}
   {:label "Browser & dApps"
    :items [{:title "Browser dapp item" :screen :screen/xquo-demo.browser-dapp-item}
            {:title "Browser favorites" :screen :screen/xquo-demo.browser-favorites}
            {:title "Browser input" :screen :screen/xquo-demo.browser-input}
            {:title "Browser navigation" :screen :screen/xquo-demo.browser-navigation}
            {:title "Browser new tab" :screen :screen/xquo-demo.browser-new-tab}
            {:title "dApp activity" :screen :screen/xquo-demo.dapp-activity}
            {:title "dApp approvals" :screen :screen/xquo-demo.dapp-approvals}
            {:title "dApp group" :screen :screen/xquo-demo.dapp-group}
            {:title "dApp list card" :screen :screen/xquo-demo.dapp-list-card}]}
   {:label "Communities"
    :items [{:title "Community channel action" :screen :screen/xquo-demo.community-channel-action}
            {:title "Community channel actions" :screen :screen/xquo-demo.community-channel-actions}
            {:title "Community main card" :screen :screen/xquo-demo.community-main-card}
            {:title "Community role" :screen :screen/xquo-demo.community-role}
            {:title "Community stat" :screen :screen/xquo-demo.community-stat}
            {:title "Community token gating" :screen :screen/xquo-demo.community-token-gating}]}])
