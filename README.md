# MPGram

Telegram client for J2ME platform based on [MPGram Web API](https://github.com/shinovon/mpgram-web), which is based on [MadelineProto](https://github.com/danog/MadelineProto)

Originally written in MIDletPascal by twsparkle in 2020 and later rewritten in Java by me, hence the name MPGram.

[Download](https://nnproject.cc/mp)

![img](/img/chat.jpg) ![img](/img/image_viewer.jpg) ![img](/img/music_player.jpg)

![img](/img/notification.jpg) ![img](/img/chat_info.jpg) ![img](/img/bot.jpg)

## Features

- Chat with automatic updates
- Music player with playlists and streaming
- Bot interactions
- Notifications (Pigler API, NokiaUI)
- Basic administration (message deletion, member banning & inviting)
- Forum chats
- File downloads and sending
- Image viewer
- Voice messages
- Stickers
- Folders
- Polls
- Emoji (disabled by default)
- Message search
- Contact list
- Customization: Themes, Custom wallpapers

## Device support

### Requirements

- MIDP 2.0
- Heap memory: at least 1 MB
- Screen size: at least 176x220 (for smaller screens use legacy UI)

Does not work on most of Samsung phones.

### Optional requirements

- JSR-75 (Files)
- JSR-135 (Audio recording)
- Nokia UI API (Clipboard, Keyboard, Notifications)
- [Pigler API](https://nnproject.cc/pna) (Symbian Belle Notifications)
- [Java patches for Symbian 8.1-9.4](https://nnproject.cc/hmidp/) (Apps integration)
- [SendUI plugin for Symbian 9.2+](https://nnproject.cc/dl/MPGramMTM.sis) (Sharing in system apps)

### Platform-specific versions

- Nokia: Full version with usage of Nokia OEM APIs.
- Samsung: Use this if you want to hide virtual keyboard on Samsung or LG touchscreen phones.
- Generic: Use this if installation fails with verification error (e.g. BlackBerry, or Sony Ericsson).
- Lite: Use this if your device does not support CLDC 1.1 or JSR-75.

### Lite version limitations

- Legacy UI only
  - No customization
  - No read status
  - No polls
  - No emoji
- No file uploads
- No notifications
- No chat or profile pictures
- No data compression
- No localization

## License notice

This project contains modified parts of TUBE42 imagelib (LGPL) and jazzlib (GPLv2 or later).

If you want to fork this project under the MIT license, you have to exclude jazzlib (src/zip) from it.
