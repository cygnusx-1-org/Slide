# CHANGELOG

The old changelog can be read in the [CHANGELOG.md](https://github.com/Haptic-Apps/Slide/blob/master/CHANGELOG.md).

---

8.1.4 / 2026-12-21
=============
* Imgur albums that are gone now fall back to the post's Reddit video or preview image
* Fixed Fix Copy Text to work on recovered posts #321

8.1.3 / 2026-11-21
=============
* Added a baseline profile for better performance

8.1.2 / 2026-11-9
============
* Fixed Submitting an edit of a comment leads to a "Would you like to try again?" error #318

8.1.1 / 2026-11-2
============
* Fixed History, Local Saved, and random subreddits
* Renamed `Settings > Comments > Use Old Load More Comments Method` to
`Settings > General > Use /api/info the Old Way`

8.1.0 / 2026-10-31
============
* Load more comments fails with 403 "blocked by network security"

8.0.9 / 2026-10-27
=============
* Fixed Inbox count in left sidebar doesn't reload on return from the Inbox #316
* Fixed Imgur video link in a Reddit selftext post just gives a black screen #315
* Fixed OAuth login failing after Login was recreated or its process died

8.0.8 / 2026-10-21
=============
* Fixed Gallery posting is broken #314
* Implemented Add ability to edit and remove subreddits from multi-reddits #313

8.0.7 / 2026-10-3
============
* Fixed Editing an existing comment sometimes doesn't show anything, but the input box #310
* Fixed the input boxes of other dialogs
* Fixed drawer list NPE by guarding scroll requests in every layoutChildren pass

8.0.6 / 2026-9-24
============
* Fixed Resume where I left off needs some polish #308
* Modernized the Megareddits screen and stopped needless refreshes

8.0.5 / 2026-9-20
============
* Added a Megareddit feature

Megareddits, local only, let you filter r/all to create something like a virtual
Multireddit. The goal is to bypass the 100 subreddit limit of Multireddits. In
my testing, as an example I created /mega/cuteanimals.

Megareddits have their own left navigation bar entry about Multireddits, and
can also be added as tabs.

Megareddits adds a new default for them sort, All. It combines all other sorts
into one, and deduplicates the posts. The goal is to maximize results.

/mega/cuteanimals uses two positive tags, cat and dog. It uses 10 negative tags,
and 42 negative subreddits. It uses 130 positive subreddits. Most of the
positive subreddits are not required to be added, and would still be applied
by positive tags. Note though that 130 is greater than 100. It proves over
time a Megareddit will show you more posts than the best possible Multireddit.

1. Positive tags, substrings to match a subreddit name and add those r/all
posts to the feed
  - cat matches cats, blackcats, and catholic
  - dog matches dogs, hotdogs, and dogvideos
2. Negative tags, substrings to match a subreddit name, and to remove those
r/all posts from the feed
  - catholic matches catholic, catholicism, and easterncatholicism
  - wildcats matches wildcats
  - catprep matches catpreparation, catprep, and catpreparationchannel
3. Positive subreddits, literal subreddit names, and add those r/all posts to
the feed
  - r/aww
  - r/bengalcats
  - r/bigcats
  - r/bulldogs
  - r/dogpictures
  - r/dogvideos
4. Negative subreddits, literal subreddit names, and remove those r/all posts
from the feed
  - r/batcat
  - r/catwoman1966
  - r/dojacat
  - r/wobbledogs
  - r/internetwatchdogs
  - r/dogowners

Additional features in the overflow menu are Subreddits, Import, Export, and
Export All.

Subreddits does a full scan of as much of r/all to list subreddits that match
the positive tags. Then it lets you add those subreddits to the positive or
negative subreddits lists.

Import, Export, and Export All are about being able to backup and restore
Megareddits. The exports are written as JSON files. It also lets you share
your Megareddit with others, or them with you.

8.0.4 / 2026-9-17
============
* Fixed Sorting options don't work for non subscribed subreddits #307

8.0.3 / 2026-9-14
============
* Drew a self post's inlined body image as its feed card lead image
* Put the card's selftext preview under the lead image in the comments screen's order
* Rendered a post's selftext images at full width on the comments screen
* Stopped the big-picture card modes from persisting noThumbnails
* Increased the comments font sizes to match each other

8.0.2 / 2026-9-13
============
* Implemented Improve translations of all strings #58

8.0.1 / 2026-9-13
============
* Fixed Inline Reddit Image As Comment With No Text Prevents Any Way To Access Toolbar Options #305

8.0.0 / 2026-9-11
============
* Implemented Feature Request: Option to show only the first few lines of selftext #93
* Implemented Make the Tag Feature easier to access #306
* Added Saved tags for filtering posts and comments
* Fixed slow profile search and made it show live results

The `Show first paragraph of selftext` settings in `Settings | Post Layout` is
now `Show selftext`. It now has two child settings, `Show first paragraph` and
Elliptize to the first 128 characters". You can only pick one of them. When
you enable one, it disables the other one.

The info button dialog in the Profile screen has been broken into two dialogs.
The original is the one with information about the account like its cake day
and badges. The other, behind the gear icon, were all the choices like
`Private message` through `Block user`. In the `overflow`/`...` menu of posts
and comments if you long-press the username it will now take you to the new dialog
with the options. The goal being to make `Tag User` easier to access.

There is now a tags feature in `You | Saved`. It is a way to filter posts and
comments in Saved. It allows you to create custom tags, use built-in tags, and
apply more than one tag at a time. The original goal was to allow
categorization, but tags are a more flexible form.

7.9.9 / 2026-9-8
===========
* Fixed some posts displaying a deleted image message

7.9.8 / 2026-9-5
===========
* Turned the "Settings | General | Resume where I left off" into a feature appearance toggle
* Added a feed overflow menu option called "Resume where I left off" that acts like a quick toggle

7.9.7 / 2026-8-30
============
* Added a "Settings | General | Hibernate | Resume where I left off" setting

This new feature, when active, doesn't take you to the first tab with an auto-refresh when the app is closed and re-opened. It takes you back to exactly where you were in the app before. This means the feed/tab, comments, settings, the multireddit screen, You, etc. It also covers the scrolling position. So if you are deep in the feed or the comments you don't lose your place.

7.9.6 / 2026-8-28
============
* Improved the new random subreddits feature again
* Made comments-view votes update the feed row on the way back

7.9.5 / 2026-8-26
============
* Improved the new random subreddits feature

7.9.4 / 2026-8-26
============
* Restored working r/random, r/randnsfw and r/myrandom with a hosted subreddit list

7.9.3 / 2026-8-25
============
* Fixed Improve Consistency for Albums in Shadowbox and Gallery Mode #41
* Removed dead code like Synccit and Toolbox

7.9.2 / 2026-8-23
============
* Implemented a workaround for Reddit comment caching
* Feature Request: Enhance user blocking #126

The new setting for hiding users comments is "Settings | Comments | Collapse comments from blocked users".

7.9.1 / 2026-8-20
============
* Added support for videos in posts and comments

7.9.0 / 2026-8-19
============
* Fixed the inbox unread count and gave it one stored source of truth

7.8.9 / 2026-8-17
============
* Changed three-image gallery grids to a 2 + 1 layout
* Fixed an ANR related to Android-Universal-Image-Loader

7.8.8 / 2026-8-17
============
* Added "Settings | Post layout | Show gallery posts as a grid" for Reddit gallery posts in a feed

7.8.7 / 2026-8-15
============
* Made backups encrypted zips with user selected passwords
* Replaced the Friends feature with friend marks on a new Users screen
* Updated many libraries
* Massive effort using Nullaway to prevent crashes

7.8.6 / 2026-7-27
============
* Implemented Feature request: Improve video previews in vertical gallery mode #170

7.8.5 / 2026-7-24
============
* Implemeneted Feature request: Show placeholder previews for Tumblr videos in post layout #171
* Hardened startup subreddit index clamp against out-of-range positions

7.8.4 / 2026-7-23
============
* Fixed Search dialog does not default to the correct subreddit if app is closed via back button #303
* Added support for comment recovery
* Fixed issue with the DONE button in the tutorial

7.8.3 / 2026-7-19
============
* Fixed stale reauth failure snackbar after silent token refresh
* Expanded day options and fixed the threshold for the filter-old-posts setting

7.8.2 / 2026-7-14
============
* Fixed cannot click links inside a table #299
* Added a configurable days dropdown for the filter-old-posts setting

7.8.1 / 2026-7-13
============
* Fixed blurry images when image is click #297
* Fixed Filter this content hidden #298

7.8.0 / 2026-7-11
============
* Improved thumbnail feed layout to avoid pop-in and redraws

7.7.9 / 2026-7-9
===========
* Improved Saved-tab search with full-history loading, and a hard-TTL cache
* Highlighted search terms in profile comment bodies to match the title color

7.7.8 / 2026-7-7
===========
* Improved "Recover Post"

7.7.7 / 2026-7-2
===========
* Fixed Filter by subreddit not removing posts after a feed refresh
* Fixed Hide post not removing the row after a feed refresh
* Fixed Read Later removal not removing the row after a feed refresh

7.7.6 / 2026-6-30
============
* Added Translate feature in the overflow menu for posts and comments via Google Translate
* Added Read Aloud feature in the overflow menu for posts and comments

7.7.5 / 2026-6-30
============
* Fixed reddit MP4-transcode GIFs opening as direct GIFs and closing instantly
* Implemented Feature Request: Ability to follow/unfollow users #129
* Allowed dashes in subreddit name for r/u_username subreddits
* Added a Letterboxed big picture layout
* Optimized main-feed redraws and image loading

7.7.4 / 2026-6-29
============
* Added a "Wide color gamut" toggle in "Settings | General", on by default
* Made the "High-Colorspace Images" now on by default

7.7.3 / 2026-6-27
============
* Fixed internal browser opening over reddit-link posts in Shadowbox
* Fixed blank reddit-link post previews by rewriting external-preview URLs to preview.redd.it
* Fixed the display of clicked giphy gifs in comments
* Fixed "Open Reddit link in clipboard" for v.redd.it links
* Fixed "Open Reddit link in clipboard"for reddit.com/gallery links

7.7.2 / 2026-6-27
============
* Added "Local Saved" to preserve saves Reddit drops from the saved API results
* Added Read Later and Local Saved to backups
* Added "Recover post" action in the post overflow menu to restore removed/deleted post title and body from the Arctic Shift archive

7.7.1 / 2026-6-24
============
* Fixed App is unusable for some devices on Android 15+ due to get started button being underneath the nav bar #294

7.7.0 / 2026-6-23
============
* Rendered legacy CSS spoiler links as spoilers in new-Reddit markdown
* Restored comment-search term highlighting in new-Reddit markdown
* Fixed blockquotes and spoilers showing as raw text in new-Reddit markdown
* Made new-Reddit blockquotes one continuous bar in the theme color
* Fixed new-Reddit spoilers breaking on backslashes and code blocks
* Made new-Reddit spoilers to match the classic hidden/revealed look

7.6.9 / 2026-6-22
============
* Improved the consistency of comment images and gifs
* Fixed issue with animated gifs' animation being intermittent
* Fixed issue with &amp;#x200B; with new-Reddit style enabled

7.6.8 / 2026-6-21
============
* Resurrected a color flag/triangle feature from 2016, like Relay's and now Continuum's
* Added "Settings | Post layout | Show colored corner flags on thumbnails" setting

7.6.7 / 2026-6-21
============
* Implemented Feature Request: Open reddit.com links found in clipboard #250
* Fixed issue with notification bar color inconsistency

7.6.6 / 2026-6-20
============
* Added warning dialogs on important login errors
* Improved inbox and unread tabs behavior
* Added a new slide://localhost redirect URI for external browsers
* Registered external browser login redirect URIs for BaconReader, Boost, Continuum, Infinity, Joey, RedReader, Relay, RIF, and Slide

7.6.5 / 2026-6-20
============
* Fixed bug with giphy image only comments
* Implemented respecting the new vs old Reddit style toggle for the preview when creating a comment

7.6.4 / 2026-6-18
============
* Implemented Feature Request: Proper Formatting for Code Blocks #179
* Added a "Settings | Markdown | New Reddit-style markdown", and made it the new default
* Added a "Show other rendering" option to the overflow menu of a comment
* Added a "Show other rendering" option to the overflow menu of self-text posts

This is a big change to how self-text posts and comments work, and is the new
default. Though there is a toggle to disable and go back to the way it was
before. In addition, given old posts, and that some people will continue to
use the old style, comments and self-text posts have a "Show other rendering"
option in their overflow menu. This will show you the opposite of the toggle
value. So if you have new enabled, you see old. If you have old enabled, you
see new.

7.6.3 / 2026-6-17
============
* Added Reddit Gallery caption support
* Implemented Reddit Gallery support in Submit
* Implemented Allow direct in post and in comment images #176
* Implemented image posting directly to Reddit in addition to Imgur

7.6.2 / 2026-6-15
============
* Fixed Thumbnails don't always work outside the main feed #274

7.6.1 / 2026-6-15
============
* Created a "Comment image size" setting with a new default of medium/1.5x
* Fixed Comment emote animation
* Massive improvement to the loading of comment images
* Fixed Multi-column borken on 7.5.9 #292

7.6.0 / 2026-6-14
============
* Fixed jumpy content on scroll up
* Fixed all dialogs to match the theming

7.5.9 / 2026-6-13
============
* Implemented Feature Request: Update Discover Section #67
* Fixed theme colors of various dialogs and snackbars
* Fixed navigation bar scrim flickering/transparency under edge-to-edge
* Enabled predictive back
* Fixed Images continue to load when Data saving has been set to "Don't load any images" #287

7.5.8 / 2026-6-10
============
* The new default is the RedReader client ID.
* New Enable Overrides toggle, off by default, to still allow overriding the client ID, user agent, and redirect URI
* Tons of enhanced exception handling

7.5.7 / 2026-6-7
===========
* Implemented Have separate folders for image/video downloads #268
* Fixed Frontpage sort->time would save as default sort->time #278
* Rewrite the filters in Settings | Filters into individual searchable views

7.5.6 / 2026-6-2
===========
* Added a video scrub feature by horizontally swiping back and forth(Disabled
in Albums and Galleries

7.5.5 / 2026-5-30
============
* Fixed cross-posts to show thumbnails as thumbnails when there is no preview image

7.5.4 / 2026-5-29
============
* Fixed feed position when switching to landscape mode with more than one column and back to portrait

7.5.3 / 2026-5-27
============
* Fixed Bug: Comment icon in MediaView broken universally #218
* Fixed Bug: Incorrect "Save Image" Label for Videos/GIFs in Pager #253
* Fixed Bug: Non-functional mute and HQ icons in TumblrPager bottom controls #256
* Upgraded many libraries
* Fixed audio via fallback to RedGifs for Reddit cached RedGifs videos that don't have audio

7.5.2 / 2026-5-24
============
* Fixed to use Reddit cache of Redgifs GIFs/videos when available
* Massive update of libraries
* Added detection and display of subreddit flair requirements for submitting a post

7.5.1 / 2026-5-17
============
* Fixed Crosspost function doesn't show the destination sub's flair (which is required in some subs) #283
* Apply vote colors to comments in the search results
* Comment search now searches usernames in addition to comment text
* Added support for rotation of gifs in Reddit Galleries and Tumblr albums

7.5.0 / 2026-5-12
============
* Fixed issue with cookie dialog on the login page when using WebView

7.4.9 / 2026-5-12
============
* Added image and video rotate support
* Made bottom buttons static in media views
* Fixed issue with the 30 day filter and subreddits that start with multi
* Fixed crash
* Fixed issue with transparent pngs as preview or thumbnails

7.4.8 / 2026-4-20
============
* Fixed issues with missing/phathom "Load X more" comments
* Changed "Load X more" to "Load more comments"
* Added whitespace trimming for the client ID and redirect URI
* Added leading and trailing only whitespace trimming to the user agent
* Retitled "Settings | General | Overrides" to "Settings | General | App details"
* Removed HLS suppport for better DASH support for the edge case of a user posting videos in self posts

7.4.7 / 2026-4-15
============
* Added support for overriding the redirect URI and user agent
* Changed the font used to display the the client ID to avoid typoes
* Added HLS video support, including in self posts

7.4.6 / 2026-4-9
===========
* Fixed the Reddit account's interface language being anything but English at login issue in the WebView case

7.4.5 / 2026-4-2
===========
* Fixed /r/all not loading by fixing it in JRAW and updating it

7.4.4 / 2026-3-31
============
* Fixed WebView login
* Fixed App crashes when opening a thread in the last subreddit in the sub list #281

7.4.3 / 2026-2-28
============
* Added button to the Login screen to open a Chrome custom tab via the default browser as a login alternative
* Fixed Some gifs in comments fail to embed

7.4.2 / 2026-2-25
============
* Removed READ_EXTERNAL_STORAGE, READ_MEDIA_IMAGES, and READ_MEDIA_VIDEO permissions

7.4.1 / 2026-2-25
============
* Completely removed TedImagePicker for the stock image picker

7.4.0 / 2026-2-21
============
* Switched to the stock image picker on Android 11+
* Added two retries on 500 errors while trying to load posts from a subreddit

7.3.9 / 2026-2-12
============
* Fixed giphy gifs marked invalid by Reddit when they are valid

7.3.8 / 2025-12-31
=============
* Added a search button to You/Profile tabs
* Improved caching for "Go to profile" tabs and in Saved posts
* Added "Filter posts older than 30 days" setting in Filters
* Fixed issue with some post's URLs causing them to be marked as Title/None instead of Link

7.3.7 / 2025-11-6
============
* Fixed Slideshow #271
* Fixed Clicking on post on widget doesn't open properly? #273
* Fixed The Score threshold dialog that is part of subreddit notification setup is inescapable #275
* Fixed Crash when marking inbox message as unread #276
* Fixed refreshing the authentication token

7.3.6 / 2025-8-1
===========
* Fixed Settings display by further opting out of edge-to-edge

7.3.5 / 2025-8-1
===========
* Updated to targetSdk 35
* Opted out of edge-to-edge in the themes
* Fixed Superscript ^ doesn't format in previews #266
* Fixed crash in SubmissionsView.java

7.3.4 / 2025-6-24
============
* Fixed External video playback pauses on videos that don't have audio #263
* Fixed "Method of sending removal reasons" setting resets on app restart #262
* Fixed Subreddit theme dialog crashing when accessed via sidebar #261
* Fixed Saving a post doesn't always highlight the star icon #257
* Fixed Sorting problem. #254

7.3.3 / 2025-5-30
============
* Fixed reddit.com/comments links
* Added ability to put the small content tag in the top right corner
* Fixed off-by-one bugs in Reddit Gallery in horizontal and verticals modes
* Fixed various crashes

7.3.2 / 2025-5-24
============
* Fixed the cascade effect while using oldSwipeMode
* Add playback speed control to video player
* Inconsistent tap behavior on comments with media
* Fixed an intermittent display issue with Selftext preview images
* Tumblr gif fixes

7.3.1 / 2025-5-9
===========
* Dismiss toolbar search and keyboard on suggestion selection
* Prioritize Search icon, move Shadowbox to overflow
* Fixed an intermittent display issue with Selftext preview images
* Fixed earch dialog scales weirdly from FAB  #215
* Fixed Tapping on "Moderation" does nothing. And I can't hide it either from drawer items #111
* Added Hide subscribed subreddit tabs setting in Settings | General
* Fixed NullPointerException on resume in MediaView (ExoPlayer) #178
* Fixed many different crashes

7.3.0 / 2025-4-24
============
* Fixed Downloaded images are always saved as <subreddit>/download.jpeg #173
* Fixed issue with badly formatted code blocks
* Fixed Brief flash when opening videos/GIFs #162
* Fixed Controls briefly reappear when tapping to hide them #121
* Fixed Controls briefly appear when opening a video #119
* Fixed Pinch-to-zoom causes jumping in video player #168
* Added support for inputting the client ID via a QR code
* Fixed opening redd.it links inside and outside Slide #172

7.2.9 / 2025-4-3
===========
* Fixed Some video downloads are corrupted #169

7.2.8 / 2025-4-3
================
* Fix for crash related to "Pause video instead of ducking"
* Fixed Add button for subreddits in "Manage your subreddits" is greyed out #167

7.2.7 / 2025-3-28
=================
* Fixed bug with old swipe mode and vertical mode Reddit galleries #165 #166
* Fixed Can't create multireddit tabs #142
* Fixed YouTube links open in browser instead of YouTube app when using custom tabs #164
* Properly themed all dialog boxes in Settings | Manage your subreddits
* Added setting to put colored border around dialog boxes. Currently limited to Settings | Manage your subreddits, and not the default.
* Truncated CHANGELOG.md to post fork, but added link to the old CHANGELOG.md

7.2.6 / 2025-3-26
=================
* Lots of improvements to Imgur albums and Reddit galleries
* Fixed /s/ style links #163
* Fixed preview image display for Reddit videos when there is no preview
* Fixed Posts with preview.redd.it urls and highlighted text using backticks display the images/urls wrong #161
* Fixed crash from going back from a video
* Ducking, lowering volume, audio play when it is interrupted by default
* Setting to pause instead of duck in general settings
* Fixed Crosspost has a blank preview when media list is empty #148
* Fixed how Subreddit sync writes the urls for multireddits #143
* Fixed Crash in SubmissionsView: NullPointerException on Click #144

7.2.5 / 2025-3-21
=================
* Fixed Slide doesn't request notification permission on first launch #146
* Disabling converting preview links into images when Show content type text beside links is enabled #159
* Fixed all storage location checks to also check for storage access
* Added longclick option to unset storage location
* Implemented same crash fix from #147 for Imgur and Tumblr
* Fixed Crash in crosspost when media list is empty #147
* Reverted change to preview images which fixes many cases

7.2.4 / 2025-3-15
=================
* Fixed "Open content" option doesn’t support Reddit Galleries #115
* Fixed Sorting in User Profiles #139
* Always fully collapse the sticky comment
* Added link to the Client ID instructions the dialog in General settings
* Allow user to unblock another user #126
* Made Peek content and No longclicks on preview images toggle each other
* Fixed an ANR when reloading subs #134
* Fixed crashes in MultiredditOverview.java #133 #141

7.2.3 / 2025-3-9
================
* Added a restore form file button to the Tutorial #132
* Added link to the Client ID instructions #106
* Added a background the the client id dialog in the tutorial #106
* Fixed Peek content on Reddit galleries opens Reddit website #123
* Removed peeking in comments
* Fixed Reddit GIF loading with peek #124
* Fixed missing video audio when saving files #122

7.2.2 / 2025-3-2
================
* Two more fixes for subreddit filters

7.2.1 / 2025-2-28
=================
* Fixed multiple free_emote_pack/snoomoji emoticons in the same comment
* Removed the Notifications dialog in MainActivity.java
* Disabled auto-offline
* Fixed the size of the Subreddit content filters dialog

7.2.0 / 2025-2-26
=================
* Fixed both regular notifications and piggyback notifications #80
* Fixed subreddit filters
* Fixed previews for Image and Reddit Video content types

7.1.9 / 2025-2-25
================
* Subreddit content filters dialog box enhancements
* Added Subreddit content filters till restart setting in Filters settings #109
* Made the Subreddit content filters till restart setting the default

7.1.8 / 2025-2-24
=================
* Made the video background black instead of transparent
* Changed the default to muted video
* Improved the mute and unmute icons
* Added setting in General settings to allow unmuted video by default
* Fixed gallery preview and thumbnail images
* Made Go to profile and Go to multis single line
* Fixed multireddit FAB search #101
* Another attempt at fixing Title text is sometimes cut off #11
* Implemented a new content filter toggle button functionality
* Added NSFW Tumblrs and NSFW Videos to the content filters #76
* Fixed LINK preview images that were appearing and disappearing
* Fixed Go to subreddit says subreddit not found for subscribed subreddits #108

7.1.7 / 2025-2-21
=================
* Added the Reddit Client ID override to the tutorial
* Fixed Crash related to reordering subreddits #105
* Fixed Crash related to multireddit overview #104
* Fixed Crash related to gif playback with null checks #103

7.1.6 / 2025-2-20
=================
* Fixed Multireddit longclick button text #100
* Fixed NSFW Content Visible Despite Being Turned Off #77
* Fixed Posts with Reddit links show empty previews #92
* Fixed Base Theme issue when swapping accounts #99
* Fixed search boxes to be single input line
* Removed Select storage location option #90
* Updated minSdk from 21(Android 5.0) to 29(Android 10)

7.1.5 / 2025-2-15
=================
* Fixed It creates a subfolder for each downloaded image/GIF/video #83
* Fixed Crossposts don't follow "Picture mode" setting in Post layout settings #86
* Fixed You button in the Navigation bar #87
* Fixed Crash on "Open Externally" in Vertical Gallery Mode #89
* Fixed Galleries won't download in vertical scroll mode #88
* Fix for Open externally for the gallery in the Reddit Gallery Pager
* Fixed image download notification crash
* Made the behavior of themes more consistent
* Fixed Slide crashes when opening a post with a large image preview #79
* Added notification permission to AndroidManifest.xml #80
* Fixed Content Settings Cause App Crash & Loading Issues #74

7.1.2 / 2025-2-10
=================
* Removing *.redd.it for Open by default
* Removed checkClipboard to fix #72
* Fixed "Crash when scrolling through image posts" with more null checks #73
* Fixed Slide crashes when trying to access subreddits #69
* Fixed Read Later crash #62
* Added support for i.redd.it links for inlined preview images
* Converted giphy emotes to inlined preview images style #38
* Themed Client ID override dialog
* Fixed FAB multi-choice #66
* Fixed separators, spacing, and padding for general settings #66
* Added separator between emote animation and longclick settings #66

7.1.1 / 2025-2-8
================
* Fixed crash when switching back from Guest mode #68
* Themed exit dialog
* Themed profile dialog

7.1.0 / 2025-2-8
================
* Added multireddit search for the FAB search button #63
* Made the search button at the top work for multireddit tabs #63
* Converted subreddit content filter dialogs to use the theme

7.0.9 / 2025-2-6
================
* Fixed crash in UserSubscriptions.java
* Converted preview reddit links to inline images #40
* Reversed the Subreddit content filter logic #55


7.0.8 / 2025-2-5
================
* Fixed sorting for multireddit tabs #44
* Fixed crash in AlbumPager.java
* Fixed comment emotes advance when you leave Slide and come back #56
* Fixed preview images for crossposts of Reddit videos #57


7.0.7 / 2025-2-3
================
* Fixed ability to download Reddit videos #49
* Fixed image picking crash #53
* Fixed ANR related to opening a Reddit link #52
* Fixed crash related to viewing a user's profile and gold #51
* Fixed crash related to blocking a subreddit #50
* Fixed Imgur for the various types #42
* Show galleries as images instead of thumbnails in Shadowbox mode #41
* Improved the strings related to no longclicks #48
* Fixed web browser selection in Settings | Link handling
* Made custom tabs setting use the selected web browser
* Improved RedGifs where more should have sound

7.0.6 / 2025-2-1
=================
* Added Old Swipe mode in General settings

* Improved support for RedGifs

7.0.5 / 2025-1-28
=================
* Restored BlankFragment for 3-button navigation

7.0.4 / 2025-1-27
=================
* Added a link to the privacy policy in the app

7.0.3 / 2025-1-26
=================
* Made PREF_IGNORE_SUB_SETTINGS default to true

7.0.2 / 2025-1-25
=================
* Fixed frontpage sort inconsistency #39
* Added Frontpage sort setting #39
* Fixed media controls by reverting the upgrade to media3

7.0.1 / 2025-1-24
=================
* Fixed crashes caused by duplicate gif emotes in comments #37
* Changed Reddit Client ID override in General settings to restart the app
* Updated from exoplayer to media3

7.0.0 / 2025-1-24
=================
* Fixed Google drive backup and restore #30
* Fixed local file backup and restore #30
* Moved client id to the top of General settings
* Renamed Save image location to Save storage location in General settings

6.9.9 / 2025-1-21
=================
Fixed share image #36
Fixed shortened URLs to work with the official Reddit app #35

6.9.8 / 2025-1-20
=================
* Fixed Multireddits button in the navigation bar #34

6.9.7 / 2025-1-18
=================
* Fixed comments screen swipe left behavior #32
* Added more options for filtering subreddit content
* Fixed gallery preview image size in comments #20

6.9.6 / 2025-1-16
=================
* Fixed comments screen #25

6.9.5 / 2025-1-16
=================
* Removed BlankFragment everywhere to fix cascade effect #22
* Fixed saving media by updating to SAF #21
* Fixed single image Imgur albums #24

6.9.3 / 2025-1-3
================
Tried android:autoVerify="false"

6.9.2 / 2025-1-1
================
* Added another fix for cutoff text in post titles

6.9.1 / 2024-12-31
==================

6.9.0 / 2024-12-31
==================
* Reverting the Open by default change

6.8.8 / 2024-12-26
==================
* Fixed bug with animated gif playback in non-galleries

6.8.7 / 2024-12-25
==================
* Removed all reference to the Donate button in Settings

6.8.6 / 2024-12-24
==================
* Fixed Open externally crash

6.8.5 / 2024-12-24
==================
* Fixed SELECT PICTURE button to only require one press
* Improved defaults
* Removed Android Beam(NFC) support
* Removed Open by default links

6.8.2 / 2024-12-24
==================
* Removed open with links

6.7.13 / 2024-12-22
===================
* Changed applicationId, minSdk, and versionCode for Google Play Store

6.7.12 / 2024-12-22
==================
* Fixed gif post issue #17
* Fixed a mix of animated and non-animated images in Reddit galleries #4

6.7.11 / 2024-12-20
===================
* Fixed gallery preview showing the last image instead of the first #16
* Fixed galleries being misdetected if the url wasn't a gallery url #15

6.7.10 / 2024-12-19
===================
* Fixed consistently of emotes in comments respecting the animation toggle
* Improved giphy gifs using the preview if it is available
* Fixed galleries to not show a preview where mediaInfo has all failed entries

6.7.9 / 2024-12-19
==================
* Fixed emotes with text before and after the gif
* Fixed the emote scaling
* Fixed the emote animation setting to be consistent
* Replaced all references to /r/slideforreddit with /r/slidereddit

6.7.8 / 2024-12-19
==================
* Added setting to disable longclicks on preview images

6.7.7 / 2024-12-18
==================
* Fixed gallery image previews to be consistent on scroll down and back

6.7.6 / 2024-12-15
==================
* Fixed crash in RedditGalleryView
* Changed layout/submission_largecard_middle.xml to be Linear instead of Relative to attempt to fix a cut off bug

6.7.5 / 2024-12-14
==================
* Removed Pro mode, but not any of the features
* Added support for giphy gifs in Reddit comments
* Added preview image for crossposted galleries
* Improved the consistency of gallery image display

6.7.4 / 2024-12-12
==================
* Added preview images for Reddit galleries
* Improved the consistency of displaying images in Reddit galleries in the default view

6.7.2 / 2024-12-11
==================
* Fixed multi-reddit tabs
* Added Reddit default emote support to comments

6.7.1.1 / 2024-12-09
==================
* Added a dynamic Client ID feature
* Added shared links fix
