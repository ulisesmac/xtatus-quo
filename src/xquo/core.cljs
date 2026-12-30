(ns xquo.core
  (:refer-clojure :exclude [filter list])
  (:require [xquo.markdown.list-item.view]
            [xquo.markdown.text.view]
            [xquo.link-preview.view]
            [xquo.url-preview.view]
            [xquo.preview-list.view]
            [xquo.dropdown.view]
            [xquo.drawer.action.view]
            [xquo.drawer.actions.view]
            [xquo.drawer.body.view]
            [xquo.drawer.bottom-actions.view]
            [xquo.drawer.bottom-context.view]
            [xquo.drawer.content.view]
            [xquo.drawer.divider.view]
            [xquo.drawer.label.view]
            [xquo.drawer.permissions-context.view]
            [xquo.drawer.sheet]
            [xquo.drawer.top.view]
            [xquo.dapp.activity.view]
            [xquo.dapp.group.view]
            [xquo.dapp.list-card.view]
            [xquo.community.token-gating.view]
            [xquo.community.main-card.view]
            [xquo.community.channel-actions.view]
            [xquo.community.channel-action.view]
            [xquo.community.role.view]
            [xquo.community.stat.view]
            [xquo.tag.asset.view]
            [xquo.tag.permissions.view]
            [xquo.tag.standard.view]
            [xquo.tag.view]
            [xquo.tag.collection]
            [xquo.tooltip.view]
            [xquo.progress-bar.view]
            [xquo.tab.item.view]
            [xquo.tab.list.view]
            [xquo.tab.pager]
            [xquo.tab.segmented-item.view]
            [xquo.tab.segmented.view]
            [xquo.card.wallet.view]
            [xquo.card.banner.view]
            [xquo.calendar.picker.view]
            [xquo.calendar.year.view]
            [xquo.calendar.day.view]
            [xquo.camera.crop.view]
            [xquo.camera.controls.view]
            [xquo.camera.shutter.view]
            [xquo.components.segmented-tab.view]
            [xquo.banner.global.view]
            [xquo.banner.alert.view]
            [xquo.banner.standard.view]
            [xquo.browser.navigation.view]
            [xquo.browser.input.view]
            [xquo.browser.new-tab.view]
            [xquo.browser.favorites.view]
            [xquo.browser.dapp-item.view]
            [xquo.components.favicon.view]
            [xquo.audio.recorder.view]
            [xquo.audio.player.view]
            [xquo.audio.soundtrack.view]
            [xquo.components.avatar.view]
            [xquo.components.button.view]
            [xquo.components.color-picker.color.view]
            [xquo.components.color-picker.picker.view]
            [xquo.components.counter.step.view]
            [xquo.components.counter.view]
            [xquo.divider.label.view]
            [xquo.divider.line.view]
            [xquo.divider.new.view]
            [xquo.divider.strength.view]
            [xquo.components.drawer.bottom-actions.view]
            [xquo.components.drawer.drawer-action.view]
            [xquo.components.drawer.drawer-label.view]
            [xquo.components.drawer.top.view]
            [xquo.components.emoji-picker.view]
            [xquo.components.empty-state.view]
            [xquo.components.icon.view]
            [xquo.components.info.info-message.view]
            [xquo.components.info.information-box.view]
            [xquo.components.info.list-info-box.view]
            [xquo.input.text.view]
            [xquo.input.search.view]
            [xquo.input.profile.view]
            [xquo.profile.card.view]
            [xquo.profile.tile.view]
            [xquo.profile.showcase-card.view]
            [xquo.profile.link-card.view]
            [xquo.components.list-items.result-list.view]
            [xquo.components.list-items.simple-item.view]
            [xquo.components.list.view]
            [xquo.list.item.view]
            [xquo.navigation.bottom-nav-tab.view]
            [xquo.navigation.bottom-nav.view]
            [xquo.navigation.page-nav.view]
            [xquo.notification.host.view]
            [xquo.notification.toast.view]
            [xquo.notification.in-app.view]
            [xquo.components.page-nav.view]
            [xquo.text.page-top.view]
            [xquo.text.title.view]
            [xquo.text.username.view]
            [xquo.text.channel-name.view]
            [xquo.components.selectors.disclaimer.view]
            [xquo.components.selectors.filter.view]
            [xquo.components.selectors.options.view]
            [xquo.components.selectors.selector.view]
            [xquo.selectors.button.view]
            [xquo.settings.category.view]
            [xquo.settings.item.view]
            [xquo.settings.showcase-item.view]
            [xquo.settings.showcase-item.sortable]
            [xquo.settings.item.legacy]
            [xquo.settings.page-setting.view]
            [xquo.settings.section-label.view]
            [xquo.settings.section-title.view]
            [xquo.settings.sort-item.view]
            [xquo.sort.header.view]
            [xquo.components.tags.context-tag.view]
            [xquo.components.text.view]
            [xquo.components.title-input.view]
            [xquo.components.unified-tab.view]
            [xquo.shell.option-card.view]))

(def audio-soundtrack
  ":progress (0–1, default 0), :time, :state (:default/:deleting/:listening),
  :warning?, :on-seek (progress), :style. Host owns media; inherits theme/color."
  xquo.audio.soundtrack.view/soundtrack)

(def audio-player
  ":progress, :time, :state (:default/:playing/:loading), :on-press,
  :on-seek (progress), :style. Host owns playback; reuses Soundtrack and Button."
  xquo.audio.player.view/player)

(def audio-recorder
  ":state, :time, :progress, :warning?, :on-record, :on-stop, :on-lock,
  :on-delete, :on-send, :on-play, :on-pause, :on-seek, :on-state-change, :style.
  Host owns recording; component owns transient drag feedback."
  xquo.audio.recorder.view/recorder)

(def favicon
  "16 px site mark. :content is {:type :image :image {...}} or
  {:type :initials :text ...}; supports :blur? and :style, inherits theme."
  xquo.components.favicon.view/favicon)

(def browser-dapp-item
  ":title, standard :image map, :on-press, :style. Host owns navigation."
  xquo.browser.dapp-item.view/dapp-item)

(def browser-favorites
  ":items of browser-dapp-item props, :style."
  xquo.browser.favorites.view/favorites)

(def browser-new-tab
  ":title, :on-press, full :button props, :style."
  xquo.browser.new-tab.view/new-tab)

(def browser-input
  ":value, :on-change-text, :on-submit-editing, :placeholder, :image,
  :secure?, :blur?, :style. Focus and selection are native."
  xquo.browser.input.view/input)

(def browser-navigation
  ":input, :avatar, :back, :forward, :reload props maps, :blur?, :style.
  Host owns web content, navigation, drawer chrome and safe-area insets."
  xquo.browser.navigation.view/navigation)

(def dropdown-button
  "[props text]: :type :outline/:grey/:customisation/:ghost, :size 24/32/40,
  tagged :content (icon/image), :active?, :disabled?, :blur?, :photo?, :color,
  :on-press, native Button press props and :style. Omit text for a square trigger.
  Host owns menu/selection. Photo owns blur 40; blur? adapts to parent blur."
  xquo.dropdown.view/dropdown-button)

(def dropdown-input
  "[props value]: :label, tagged :content, :active?, :disabled?, :blur?,
  :on-press, Button press props and :style. Fixed 40px trigger; host owns selection."
  xquo.dropdown.view/dropdown-input)

(def banner-standard
  ":title, optional :icon map/:counter, :blur?, :on-press, native press
  props and :style. Inherits context color/theme; parent owns blur."
  xquo.banner.standard.view/banner-standard)

(def banner-alert
  ":title, :icon (alert default), full :button props plus :label, :style.
  Danger tokens, wrapping text and an actual size-24 Button."
  xquo.banner.alert.view/banner-alert)

(def banner-global
  ":items of {:type :error|:alert :title ...}, :style. Semantic rows;
  parent owns system insets."
  xquo.banner.global.view/banner-global)

(def calendar-day
  "[props label]: :selected?, :today?, :disabled?, :on-press, :style.
  Inherits theme and customization color."
  xquo.calendar.day.view/calendar-day)

(def calendar-year
  "[props year]: :selected?, :on-press, :style. Inherits theme/color."
  xquo.calendar.year.view/calendar-year)

(def calendar-picker
  ":month (YYYY-MM), :mode :single/:range, :value (ISO date or :start/:end
  map), :on-change, :on-month-change, :today, :min-date/:max-date, :years,
  :locale, :first-day-of-week (0), :style. Device Spanish/English locale by default."
  xquo.calendar.picker.view/calendar-picker)

(def tab-item
  "[props label]: :size 24/32, :type :grey/:dark-grey, tagged :content,
  including {:type :avatar :avatar props} (16px compact, 20px regular),
  full :counter map plus :value, :notification?, :selected?, :disabled?, :blur?,
  :label-props, native press props and :style. Parent owns blur."
  xquo.tab.item.view/item)

(def tab-list
  ":items (tab-item maps plus :id/:label), :selected/:default-selected,
  :on-select (id index), :size 24/32, :type, :blur?, :disabled?, :style,
  :actions (any number of Button maps plus :label), :scroll-props."
  xquo.tab.list.view/tabs)

(def tab-segmented-item
  "[props label]: tab-item props, with :size 20/28. Parent owns blur."
  xquo.tab.segmented-item.view/segmented-item)

(def tab-segmented
  ":items (tab-item maps plus :id/:label), :selected/:default-selected,
  :on-select (id index), :size 24/32, :type, :blur?, :disabled?, :style.
  Optional :progress is a Reanimated shared value in page units (0 = first tab).
  Without it, the indicator animates to the selected item. Parent owns blur."
  xquo.tab.segmented.view/control)

(def use-tab-pager
  "Takes :items, :width (one page), optional :selected/:default-selected, :disabled?,
  :on-select (id index) after landing, and an optional :on-reveal UI worklet.
  Returns :tab-props for tab-segmented, :gesture for gesture-detector,
  the settled :index and a shared :translate-x for the page track."
  xquo.tab.pager/use-tab-pager)

(def segmented-tab
  "Segmented tab [props label] with numeric :size 28/20, :type :grey/:dark-grey,
  :selected?, :disabled?, :blur?, :on-press, :style and :label-style.
  Optional :symbol is tagged :icon/:image/:emoji using standard content maps."
  xquo.components.segmented-tab.view/segmented-tab)

(def camera-shutter
  ":action :shutter/:confirm, :on-press, :disabled?, :style. Host owns capture."
  xquo.camera.shutter.view/shutter)

(def camera-controls
  ":zoom, :zoom-options, :on-zoom-change, :flash?, full :flash/:flip/:shutter
  maps, :orientation :vertical/:horizontal, :style. Host owns capture and insets."
  xquo.camera.controls.view/controls)

(def camera-crop
  ":confirm shutter props, :rotate Button props, :orientation, :style.
  Reuses Button and Segmented Tab; host owns cropping."
  xquo.camera.crop.view/crop)

(def card-banner
  ":title, :description, standard :image map, :on-press, :style.
  Caller supplies image content; theme styling is internal."
  xquo.card.banner.view/banner)

(def card-wallet
  ":title, :description, standard :image map, :on-press, :on-dismiss, :style.
  Caller supplies image content; theme styling is internal."
  xquo.card.wallet.view/wallet)

(def tag
  "Unified Tag [props label]. Numeric :size (14/16/20/24/32; default 24),
  :variant (:outline default/:filled/:tinted/:plain), :shape (:rounded default/:squircle),
  :color (semantic/customization), :content (icon/emoji/image/avatar/stack/groups/
  count), :left/:right content entries, :badge {:icon ... :outline? ... :color ...},
  :selected?, :disabled?, :blur?, :label-props, :gap, native props and :style.
  Count without a value renders overflow dots. Media entries accept :size/:shape.
  Stack accepts :items, :total and :overlap; groups adds :separator and :more?.
  Parent owns blur. Existing tag-standard/asset-tag/permissions-tag and context-tag are
  compatibility adapters to this same renderer; new calls use xquo/tag directly."
  xquo.tag.view/tag)

(def tag-standard
  "Compatibility adapter for the previous standard Tag API. New usages use tag."
  xquo.tag.standard.view/tag)
(def asset-tag
  "Compatibility adapter for the previous asset Tag API. New usages use tag."
  xquo.tag.asset.view/asset-tag)
(def permissions-tag
  "Compatibility adapter for the previous permissions Tag API. New usages use tag."
  xquo.tag.permissions.view/permissions-tag)

(def tags
  "Horizontal tag collection [props & children]; optional fixed :right Hiccup.
  Owns 20px horizontal/8px vertical spacing and 8px tag gaps. Native scroll props
  and :content-container-style pass through. Uses native Android edge fading."
  xquo.tag.collection/tags)

(def progress-bar
  "Progress bar: :progress from 0 to 1 (default 0, clamped), optional context :color,
  root :style/native View props. Theme-aware fill and track; 160x12 default, radius 3.
  Override width through :style. No wallet-specific states or labels."
  xquo.progress-bar.view/progress-bar)

(def tooltip
  "Tooltip bubble: :title, optional :description, full :title-props/:description-props,
  root :style and native View props. Inherits theme; caller owns visibility/placement.
  12px corners, 12px horizontal/8px vertical padding, centered bottom pointer.
  The pointer extends 4px below the layout box; allow space and unclipped ancestors."
  xquo.tooltip.view/tooltip)

(def community-stat
  "[props value]: :icon map, :style. Inherits theme and context color."
  xquo.community.stat.view/stat)

(def community-role
  ":label, :tag (unified Tag props plus :label), :style."
  xquo.community.role.view/role)

(def community-channel-action
  ":title, :icon map, :counter, :disabled?, :on-press, :style."
  xquo.community.channel-action.view/channel-action)

(def community-channel-actions
  ":items of channel-action props, :columns (3), :style."
  xquo.community.channel-actions.view/channel-actions)

(def community-main-card
  ":title, :description, :avatar, :cover, :permissions, :stats, :tags,
  :loading?, :on-press, :style. Tags use unified Tag props plus :label;
  permissions default to filled/squircle/24. Host owns eligibility and navigation."
  xquo.community.main-card.view/main-card)

(def community-token-gating
  ":variant :community/:channel-list/:channel-detail/:community-detail,
  :sections of :groups of :rows of Tag :items, optional row :prefix; full
  :header/:info/:button/:information maps, :footer-text, :separator-label, :style.
  Host owns eligibility; channel/detail content composes inside a separate drawer."
  xquo.community.token-gating.view/token-gating)

(def dapp-list-card
  ":variant :account/:dapp/:smart-contract/:approval, full :avatar,
  :title, :description, :description-icon, :action, :blur?, :on-press, :style.
  Host owns navigation and approval decisions."
  xquo.dapp.list-card.view/list-card)

(def dapp-group
  ":header, :items (dapp-list-card props), :blur?, :style."
  xquo.dapp.group.view/group)

(def dapp-activity
  "[props & description]: :title, :timestamp, :icon, :status
  (:pending/:confirmed/:finalized/:error), :counter, :unread?, :blur?,
  :on-press, :style. Description children can compose Tags; host owns transactions."
  xquo.dapp.activity.view/activity)

(def avatar
  "Avatar with one tagged content slot. Theme/color inherit from Xquo context.

  :size        16, 20, 24, 28, 32, 36, 48, 56, 64, or 80; default 32.
  :shape       :circle (default), :rounded-square, or :hexagon.
  :content     {:type :image :image {:source ...}} (or :url, optional :style),
               {:type :icon :icon {...}}, {:type :emoji :text ...},
               {:type :emoji-image :image {...}}, or
               {:type :initials :text ...}. :type selects the renderer.
               Omit content for an empty frame. Images fill the whole shape;
               transparent pixels reveal the resolved context/color prop color.
  :color       Xquo color family; defaults to context color.
  :variant     :solid, :soft (default), or nil for no fill.
  :border      Optional :solid or :dashed edge.
  :blur?       When truthy, adapts styling to a blurred backdrop; never creates a blur view.
  :badge       Optional {:status :online/:offline/:pending/:confirmed/:finalized/:error},
               {:icon {...}}, or
               {:image {:source ...}} (or :url, optional :style).
               All badge types work at every supported size with every content type.
               Uses exact Figma metrics where specified and scaled metrics elsewhere.
  :on-press    Optional callback; enables button-timed scale-only press feedback.
               Also darkens the avatar with an overlay that excludes the badge.
               Without it, the avatar is static. No Y movement.
  :style       Container overrides. Rings are not supported."
  xquo.components.avatar.view/avatar)

(def button
  "Button with an optional label string or Hiccup child.

  :type        :primary (default), :positive, :grey, :dark-grey, :outline,
               :ghost, :danger, or :black.
  :size        40 (default), 32, or 24.
  :color       Primary color override; defaults to the Xquo context color.
  :photo?      Photo surface styling with a clipped 40 px backdrop blur.
  :blur?       Styling for an already blurred surface. Alternative to :photo?.
  :icon        Standard icon map; :side defaults to :right when there is content.
               Without a child, renders an icon-only button.
  :icons       {:left {...} :right {...}}; explicit sides override :icon placement.
  :disabled?   Disables interaction and applies the Figma disabled style.
  :style       Final layout and appearance overrides.
  :on-press-in / :on-press-out run alongside internal press feedback.
  Other pressable props, including :on-press and :on-long-press, are forwarded.

  Theme comes from Xquo context. Shape, padding, colors and opacity are internal.
  Keeps scale/Y press animations. Photo uses background blur, never glass.
  :blur? does not add blur; it adapts styling to an already blurred backdrop.
  Removed: :background, :glass?, :blur-amount, :blur-intensity, :container-style."
  xquo.components.button.view/button)
(def counter
  "[counter props value] renders a number or string without capping its value.
  :type defaults to :default; also :secondary, :grey, :outline, :outline-color,
  :warning and :error. :size is :default (11 px text) or :large (13 px text).
  Both sizes have a 20 px layout height. :blur? adapts to a blurred backdrop.
  Theme and color come only from Xquo context; the parent owns the blur.
  :style and other view props apply to the root. Longer labels grow to fit."
  xquo.components.counter.view/counter)
(def empty-state
  "Centered :title and :description (text/Hiccup), optional :image native source,
  :image-tint and :image-spacing (default 12). :buttons is [primary secondary],
  each accepting the full Button props plus :label. Defaults: size 32, Primary
  first, Grey second (Dark Grey in plain dark). Two actions share their natural
  widest width. :blur? styles the secondary action; the parent owns blur.
  :style and other native view props apply to the root. No placeholder image."
  xquo.components.empty-state.view/empty-state)
(def color
  "Color swatch with :color, :selected?, :blur?, :style and pressable props.
  :blur? selects dark + blur regardless of parent theme; otherwise inherits theme.
  Styling only: the component does not create a blur view."
  xquo.components.color-picker.color.view/color)
(def color-picker
  "Color picker with :colors, :default-selected, :on-select, :blur? and :style.
  :blur? makes every swatch use dark + blur regardless of parent theme."
  xquo.components.color-picker.picker.view/picker)
(def step
  "[step props value] renders a separate 20 px step indicator.
  :type is :neutral (default), :complete or :active. :blur? replaces :background.
  Theme and color come only from Xquo context; the parent owns the blur.
  :style and other view props apply to the root. Longer labels grow to fit."
  xquo.components.counter.step.view/step)
(def divider-label
  ":title, :compact? (true), :divider-line? (true), :blur?, :chevron,
  :chevron-icon, :counter, custom :right. :collapsible? (true), controlled :open?
  or :initial-open?, :disabled?, press callbacks, :toggle-duration and
  :toggle-timing-function. Counter selects a left chevron. Parent owns blur."
  xquo.divider.label.view/divider-label)

(def divider-line
  "20px separator: :blur?, :dashed?, native View props and :style.
  The 1px line uses 3px dashes and 4px gaps. Parent owns blur."
  xquo.divider.line.view/divider-line)

(def divider-new
  ":title, native View props and :style. Context-colored gradient; height 42."
  xquo.divider.new.view/divider-new)

(def divider-strength
  ":title, :status :informative/:alert/:very-weak/:weak/:okay/:strong/
  :very-strong, native View props and :style. Status sets design colors/progress;
  does not evaluate passwords. Designed for a dark backdrop."
  xquo.divider.strength.view/divider-strength)
(def bottom-actions xquo.components.drawer.bottom-actions.view/bottom-actions)
(def drawer-screen-options
  "Takes a Clojure map with :theme, :blur?, :handle? and native sheet options.
  Returns a JavaScript object for :screen-options or :options that matches drawer-content.
  Pass Reagent headers and footers to true-sheet-parts in a separate Clojure map.
  Configure the OS navigation bar separately."
  xquo.drawer.sheet/screen-options)

(def drawer-content
  "[props & children]: :theme, :blur?, :handle?, native View props/:style.
  Owns one backdrop and handle spacing. Mount within a TrueSheet navigation screen."
  xquo.drawer.content.view/content)

(def drawer-top
  ":title, :description, tagged :content, :context-tags, :button, :counter,
  :title-icon, :description-icon, :trailing-icon, :compact?, :blur?, :style."
  xquo.drawer.top.view/top)

(def drawer-action
  ":title, :description, tagged :content (icon/image), :action
  (nil/:arrow/:external/:toggle/:input), :input, :selected?, :on-select, press callbacks,
  :blur?, :style. Button/input maps retain their props."
  xquo.drawer.action.view/action)

(def drawer-actions
  ":items of drawer-action maps and :divider markers, :blur?, :style.
  Owns group spacing; compose inside drawer-content."
  xquo.drawer.actions.view/actions)

(def drawer-divider
  ":blur?, native View props and :style. Drawer section separator."
  xquo.drawer.divider.view/divider)

(def drawer-label
  ":label, :counter, :blur?, native View props and :style."
  xquo.drawer.label.view/label)

(def drawer-body
  "[props & children]: primary 15px string text or Hiccup children, :blur?, :style.
  Owns 20px horizontal padding, 4px above and 12px below its content."
  xquo.drawer.body.view/body)

(def drawer-bottom-actions
  ":buttons (full Button maps plus :label), :description
  {:position :status :text :icon}, :context-tag, :scroll?, :blur?, :style.
  Optional :icon is a full Icon map; defaults to size 16 and the description color.
  Descriptions with :icon use the shared Info Message layout.
  Owns drawer action spacing; button maps preserve caller overrides."
  xquo.drawer.bottom-actions.view/bottom-actions)

(def drawer-bottom-context
  ":left/:right Button maps, :blur?, :style."
  xquo.drawer.bottom-context.view/bottom-context)

(def drawer-permissions-context
  "[props & children]: optional :button map, :blur?, :style."
  xquo.drawer.permissions-context.view/permissions-context)
(def legacy-drawer-action
  "Previous Drawer Action API. New usages use drawer-action."
  xquo.components.drawer.drawer-action.view/drawer-action)
(def legacy-drawer-label
  "Previous Drawer Label :text API. New usages use drawer-label with :label."
  xquo.components.drawer.drawer-label.view/drawer-label)
(def drawer-handle xquo.components.drawer.top.view/drawer-handle)
(def legacy-drawer-top
  "Previous Drawer Top API, including its handle. New drawers compose drawer-top."
  xquo.components.drawer.top.view/drawer-top)
(def emoji-picker xquo.components.emoji-picker.view/emoji-picker)
(def emoji-picker-header xquo.components.emoji-picker.view/emoji-picker-header)
(def emoji-picker-footer xquo.components.emoji-picker.view/emoji-picker-footer)
(def icon xquo.components.icon.view/view)
(def info-message
  "[info-message props content]: :status :default/:success/:warning/:error,
  numeric :size 13 (default) or 11, :blur?, :color, full :icon map,
  :text-align :center to center icon/text together (default left), :style/native
  view props. Legacy :size :default/:tiny and :background :blur remain accepted;
  explicit :blur? takes precedence. Parent owns blur. Text wraps naturally."
  xquo.components.info.info-message.view/info-message)
(def information-box
  "[information-box props optional-content]: :status :default/:info/:error,
  also :success/:warning; optional :title, :description (text/Hiccup), :icon map,
  :button (full Button props plus :label; defaults to 24 and Primary/Danger),
  :close-button (pressable props and optional :icon map), :blur?, :style/native
  view props. :description takes precedence over content. Numeric :size 13/15
  controls body text; legacy :use-15-font? remains accepted. Parent owns blur."
  xquo.components.info.information-box.view/information-box)
(def list-info-box
  "List container with optional :title, :items (full existing List item maps),
  :style and native view props. Compact rows reuse List and preserve supplied
  content/icons/actions. Inherits light/dark theme; no fixed example content."
  xquo.components.info.list-info-box.view/list-info-box)
(def input
  "Input with numeric :size 32/40, :value or :default-value, :on-change-text,
  :label/:max-length, :placeholder, :blur?, :error?, :disabled?, and :clearable?.
  :content is {:type :icon :icon {...}} or {:type :image :image {...}}.
  :button accepts full Button props plus :label; defaults to Outline/24.
  :style targets the root, :field-style the bordered field. Flex is caller-owned.
  :multiline?, :min-height/:max-height, :font, :input-ref and :auto-focus? are
  supported. Other native TextInput props/events pass through. Clear emits
  on-change-text with an empty string, then optional :on-clear. Parent owns blur."
  xquo.input.text.view/input)
(def search-input
  "Search field, 32 px high. :value or :default-value, :on-change-text,
  :placeholder, :clearable? (true), :disabled?, :blur?, :input-ref,
  :auto-focus?, :on-clear and native TextInput props/events. :style is the root.
  :tags contains {:tag {...}} entries using unified Tag props; choose :variant
  inside each tag. Cursor and selection highlight follow the customization color;
  tag maps accept full props plus :label, default size 32. Tags may be mixed.
  Clear emits on-change-text with an empty string, then on-clear; the host removes
  controlled tags there. Clear is hidden when text and tags are empty.
  Parent owns blur; focus and selection stay native."
  xquo.input.search.view/search-input)

(def profile-input
  "Borderless Profile Input, 42 px high with semibold 19 px text. :value or
  :default-value, :on-change-text, :placeholder, :max-length, :disabled?, :blur?,
  :input-ref, :auto-focus?, :style (root), and native TextInput props/events.
  Shows the edit icon at rest and a character counter while focused when
  :max-length is supplied. The native field enforces that limit. Parent owns blur."
  xquo.input.profile.view/profile-input)

(def profile-card
  ":name, full :avatar (48 default), :description (up to two lines, 15px monospace),
  :name-icon, :tag and :button (full props plus :label; size 32/blur default),
  :right (header content), :color, :style/native View props.
  Inherits the theme, uses white text and accent fill 40%; parent owns blur.
  No emoji hash/ring. Child controls own presses; root is display-only."
  xquo.profile.card.view/card)

(def profile-tile
  ":title, :description, full :avatar (48 default), :description-props,
  :cover {:type :image :image {...}} or {:type :color :color ...}, :footer Hiccup,
  :loading?, :disabled?, press callbacks and :style/native props. Omit cover for
  plain layout. 176px cell surrounds a 160px card; context-colored cover at 20%."
  xquo.profile.tile.view/tile)

(def link-card
  ":title, :description, tagged :content (icon/image), :color, :disabled?,
  press callbacks and native root props. Height 88, radius 16; host controls width.
  Full content props retained; icon size 20 and contain image 20x20 default.
  Context color tints radial fill at 6%; shared animated press feedback."
  xquo.profile.link-card.view/link-card)

(def showcase-card
  "[props & children]: :title, :disabled?, press callbacks and :style/
  native props. Children fill a 32px preview slot. 176x104 cell surrounds a
  160x88 theme-aware surface, radius 16, shared press motion."
  xquo.profile.showcase-card.view/showcase-card)

(def list-item
  ":title, :description, :title-props/:description-props, :type
  (:default/:outline/:grey/:elevated), :compact? (48px; otherwise 56px), tagged
  :content, ordered :left/:right slots, :caption {:text :icon :text-props},
  :active?, :selected?, :disabled?, :blur?, :style and native press callbacks.
  Slots: icon/button/selector/counter/avatar/image/text/values/tag/custom. Full
  nested props retained; button adds :label, counter/text add :value. Values:
  :primary/:secondary text or change maps (:direction/:percentage/:value),
  optional :layout :balanced and text props. Custom renders :view Hiccup.
  Heights are minima; parent owns blur. Static without press callbacks; child
  controls retain callbacks. Selection adds a check if :right is omitted.
  Compose preview-list through a :custom slot."
  xquo.list.item.view/item)

(def list
  "Legacy :items/section listing container. New individual rows use list-item."
  xquo.components.list.view/view)
(def result-list xquo.components.list-items.result-list.view/result-list)
(def simple-item xquo.components.list-items.simple-item.view/simple-item)
(def bottom-nav-tab
  ":icon (24 default), :active?, :badge (Counter props plus :value, or
  {:type :notification}), :disabled?, press callbacks and :style. Reference 90x40;
  width/flex overridable. Context colors; pressed background animates without motion."
  xquo.navigation.bottom-nav-tab.view/bottom-nav-tab)

(def bottom-nav
  ":items (up to five bottom-nav-tab maps), :background-color (resolved
  tint), :blur-amount (40), :cursor-style, native View props/:style. A shared
  cursor animates to the item marked :active?. Host owns active state,
  callbacks and safe-area placement. Always dark with its own backdrop blur.
  Height 56, padding 8, radius 18; width capped at 68px per tab plus padding."
  xquo.navigation.bottom-nav.view/bottom-nav)

(def page-nav
  "[props & children]: 56px row, :left Button map or Hiccup, :right vector
  of those (Button size 32 default), :center map or custom Hiccup. Center accepts
  :title, :description, :caption, tagged :content, :icons, :text-align (:left/
  :center), press callbacks, :disabled?, :style. Avatar 32, image 24, icon 20
  default. :blur?/:photo? select control treatment; parent owns backdrop.
  Root :style/native props supported; children compose below the row. No implicit
  back navigation, action truncation or status-bar inset."
  xquo.navigation.page-nav.view/page-nav)
(def notification-toast
  "[props message]: blurred toast. Show via use-notifications within
  notification-provider to render above drawers; host supplies content."
  xquo.notification.toast.view/toast)

(def notification-in-app
  ":title, notification content props and native View props/:style.
  Show via use-notifications within notification-provider; blurs content behind it."
  xquo.notification.in-app.view/in-app)

(def notification-provider
  "[props & children]: wrap navigation to render notifications above
  drawers. Independent timers pause during touch; upward swipe dismisses,
  downward drag returns to the stack and restarts timed dismissal."
  xquo.notification.host.view/provider)

(def use-notifications
  "Returns show! (Hiccup plus optional id/duration/on-dismiss) and dismiss! (id).
  show! returns the supplied or generated id. Reusing an id exits the current
  notification before showing its latest replacement with a fresh timer."
  xquo.notification.host.view/use-notifications)
(def legacy-page-nav
  "Previous Page Nav API. New usages use page-nav."
  xquo.components.page-nav.view/page-nav)
(def page-nav-left-action xquo.components.page-nav.view/nav-left-action)
(def page-nav-title xquo.components.page-nav.view/nav-title)
(def page-top
  "Page Top: Title props or :heading Hiccup, plus :content (Avatar/Image/Icon),
  :description (string/Hiccup), :description-props, :description-spacing (8;
  identity rows 6), :search props or :footer Hiccup/:footer-style. Horizontal
  padding 20, vertical 12. Legacy :button/:leading-image supported. Parent owns blur."
  xquo.text.page-top.view/page-top)
(def category
  "Category [props & children]: :label, :label-props (Section Label props),
  :separated? (4px gaps instead of a shared surface/dividers), :blur?, :style
  and native root View props. Children are ordinary Hiccup, in caller order;
  pass blur? to children that support it. No forced item type/height or sorting.
  Grouped surface: radius 16, 1px separators, inside border without layout inset.
  Outer spacing: 20px sides, 12px top, 8px bottom, 12px label gap.
  Legacy :items maps still use the legacy-settings-item compatibility adapter.
  Parent owns blur. Compose showcase-list for handle-driven reordering."
  xquo.settings.category.view/category)
(def legacy-settings-item
  "Compatibility adapter for the previous Settings Item props; renders settings-item."
  xquo.settings.item.legacy/settings-item)
(def showcase-item
  ":title, :description, :title-props/:description-props, tagged :content,
  :title-icons, :action (privacy/icon/arrow/selector), :drag-handle Hiccup,
  :dragging?, :state (nil/hidden/empty/drop), :empty-label, :drop-actions Button
  maps plus :label/:selected?, :blur?, :disabled?, press callbacks, :style."
  xquo.settings.showcase-item.view/showcase-item)

(def showcase-list
  ":items (Showcase Item maps), :on-reorder, :blur? and sortable props.
  Handle-driven reordering; compose within Category."
  xquo.settings.showcase-item.sortable/sortable)

(def settings-item
  ":title, :caption, tagged :content, :description (text, Hiccup or
  {:text :icon :status :parts}), Hiccup :tags, ordered :right values (text/color/
  counter/icon/custom), :action (arrow/selector/button with full nested props),
  :blur?, :disabled?, press callbacks, :title-props/:description-props, :style.
  Parent owns blur; child controls retain their own callbacks."
  xquo.settings.item.view/item)

(def section-label
  ":label, optional :description, :counter text, :blur?, :style/native
  View props. Owns no outer padding."
  xquo.settings.section-label.view/section-label)

(def section-title
  ":label, optional full :counter map plus :value, :icon map, :blur?,
  :style/native View props. Owns 20px sides and 8px top spacing."
  xquo.settings.section-title.view/section-title)

(def sort-item
  ":label, :selected (:ascending/:descending/nil), :on-select (direction),
  :disabled?, :blur?, :style/native props. Height 48; parent owns blur."
  xquo.settings.sort-item.view/sort-item)

(def page-setting
  ":label, :selected?, :on-select (boolean), :disabled?, :blur?, :style.
  Press callbacks/:hit-slop belong to the toggle. Height 48; parent owns blur."
  xquo.settings.page-setting.view/page-setting)

(def sort-header
  "Sort header: :label, :direction (:ascending default, :descending, or nil to
  hide the arrow), :on-direction-change (next direction), optional full :button
  props plus :label. Button defaults to Outline/24 with the existing advanced icon.
  Host owns sorting and direction state. Theme-aware 36px row, 20px horizontal
  padding; native root props/:style pass through. Long labels truncate."
  xquo.sort.header.view/header)

(def disclaimer
  "Disclaimer with checkbox and label child. :selected?, :disabled?, :blur?,
  :on-select (next boolean), optional full :icon map, :text-props for string labels,
  root :style/native View props. :on-press/:on-press-in/:on-press-out and :hit-slop
  belong to the checkbox. Rich label children keep their own interactions.
  Includes Figma outer spacing (top 12, horizontal 20, bottom 8). Missing selected?
  is uncontrolled; a supplied nil is controlled off. Parent owns backdrop blur."
  xquo.components.selectors.disclaimer.view/disclaimer)
(def filter
  "Filter selector: controlled :selected?, :size 24/32 (32 default), :blur?,
  :disabled?, full :icon map (unread default), :on-select (next boolean),
  press callbacks and native props. Optional label child; omit for icon-only.
  Color inherits context; parent owns blur. :style applies to the control."
  xquo.components.selectors.filter.view/filter)
(def options xquo.components.selectors.options.view/view)
(def selector-button
  "Selector button with label child. :selected?, :on-select (next boolean),
  :disabled?, press callbacks, root :style/native Pressable props. Supplied selected?
  is controlled, including nil as off; omission uses internal state. Reuses Button
  and Checkbox; only the outer button handles presses and disabled opacity.
  Height 32, radius 10, context accent, theme-aware Neutral 5/90 surface. For Figma's
  Black surface, use Neutral95 through :style inside a dark context."
  xquo.selectors.button.view/selector-button)
(def selector
  "Selector: :type :toggle (default), :radio, :checkbox or :filled-checkbox;
  :selected?, :disabled?, :blur?, :on-select (next boolean), press callbacks,
  :hit-slop (6 default), :style and native Pressable props. Supplied selected?
  is controlled, including nil as off; omission enables internal state.
  Toggle is 30x20; other types 20x20. Color inherits context; parent owns blur."
  xquo.components.selectors.selector.view/selector)
(def context-tag xquo.components.tags.context-tag.view/context-tag)
(def title-input xquo.components.title-input.view/title-input)
(def unified-tab xquo.components.unified-tab.view/view)
(def unified-tab-content xquo.components.unified-tab.view/unified-tab-content)
(def text xquo.components.text.view/text)
(def title
  "Standard Title: :title, :title-props, optional :caption/:caption-props,
  :icons, :tag (full Tag props plus :label), :right tagged Button/Tag/Text/custom
  slot, :blur?, root :style/native props. Defaults to Semibold27/32."
  xquo.text.title.view/title)
(def username
  "Username: :name, optional :nickname, :status (:verified/:untrustworthy/
  :blocked), :contact?, plus Title props. Nickname becomes the heading and name
  its caption. Semantic status colors; contact inherits customization color.
  Additional :icons preserved. No ENS-specific flag or emoji hash."
  xquo.text.username.view/username)
(def channel-name
  "Channel name: bare :name, :prefix (default #, nil hides it), :locked?,
  :muted?, plus Title props. Uses Figma's open-lock glyph for its lock flag."
  xquo.text.channel-name.view/channel-name)

(def markdown-text
  "[props & children]: :type :body (default)/:body-bold/:h1/:h2/:h3/
  :h3-regular, :style (container), :text-style/native Text props. Children are
  ordinary text or inline Text Hiccup, not Markdown source."
  xquo.markdown.text.view/text)

(def markdown-list-item
  ":title/:description (string or ordered text/Hiccup controls), :step
  (full Step props plus :value; omitted gives a bullet), :blur?, :style,
  :title-props/:description-props, :color (optional bullet color token or resolved color).
  Bullets align with the first text line. Controls retain their own props."
  xquo.markdown.list-item.view/list-item)

(def option-card
  ":variant :small (default)/:big, :title, :description, standard :image
  map, :style. Parent owns dark blur. Small accepts optional description, :icon
  instead of image, :right-icon, :disabled?, :on-press. Big requires title and
  description, takes a full :button map plus :label (size 40/grey/blur defaults),
  image height 204 default. Both retain shared press animations."
  xquo.shell.option-card.view/option-card)

(def preview-list
  "Overlapping media preview. :items is a vector of tagged :image/:avatar/:custom
  entries, using :image props, full :avatar props, or :view Hiccup respectively.
  :size 14/16/20/24/32 (default 24), :shape :circle (default)/:rounded-square;
  entries may override :shape. :max-visible defaults to 3; :total defaults to
  item count. Hidden items render +N at 24/32, or dots below 24. Pass max-visible
  4 to show four items without overflow. :blur? adapts tokens to the parent's
  backdrop; separators remain transparent. Root style/native props supported."
  xquo.preview-list.view/preview-list)

(def link-preview
  "Link card: :title, :description, :url, full :favicon props, :image {:source/:url}.
  :type defaults to :default (139px media); :detail uses square media; :url renders
  only the wrapping customization-colored URL. :on-press and native press props;
  :style controls width. Host owns fetching metadata and opening links."
  xquo.link-preview.view/link-preview)

(def url-preview
  "56px composer preview: :title, :url, full :favicon props, optional :image map,
  :channel {:community :name}, :on-remove, :loading?, :loading-label (defaults to
  Generating preview), :style. Host owns fetching and removal."
  xquo.url-preview.view/url-preview)
