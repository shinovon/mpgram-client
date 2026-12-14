#!/usr/bin/python3

from os import listdir, makedirs, path
import json

enum_colors = {
    "CHAT_BG": 0,
    "CHAT_FG": 1,
    "CHAT_HIGHLIGHT_BG": 2,
    "CHAT_PANEL_BG": 3,
    "CHAT_PANEL_FG": 4,
    "CHAT_PANEL_BORDER": 5,
    "CHAT_MENU_BG": 6,
    "CHAT_MENU_HIGHLIGHT_BG": 7,
    "CHAT_MENU_FG": 8,
    "CHAT_MENU_SEPARATOR": 9,
    "CHAT_STATUS_FG": 10,
    "CHAT_STATUS_HIGHLIGHT_FG": 11,
    "CHAT_POINTER_HOLD": 12,
    "CHAT_INPUT_ICON": 13,
    "CHAT_SEND_ICON": 14,
    "CHAT_INPUT_BORDER": 15,
    "CHAT_SCROLLBAR": 16,
    "CHAT_TITLE_PANEL_BG": 17,
    "CHAT_TITLE_PANEL_FG": 18,
    "CHAT_TITLE_PANEL_BORDER": 19,

    "MESSAGE_BG": 20,
    "MESSAGE_OUT_BG": 21,
    "MESSAGE_FG": 22,
    "MESSAGE_LINK": 23,
    "MESSAGE_LINK_FOCUS": 24,
    "MESSAGE_SENDER": 25,
    "MESSAGE_ATTACHMENT_BORDER": 26,
    "MESSAGE_ATTACHMENT_TITLE": 27,
    "MESSAGE_ATTACHMENT_SUBTITLE": 28,
    "MESSAGE_ATTACHMENT_FOCUS_BG": 29,
    "MESSAGE_OUT_ATTACHMENT_FOCUS_BG": 48,
    "MESSAGE_COMMENT_BORDER": 30,
    "MESSAGE_IMAGE": 31,
    "MESSAGE_FOCUS_BORDER": 32,
    "MESSAGE_TIME": 33,
    "MESSAGE_OUT_TIME": 34,
    "ACTION_BG": 35,
    "MESSAGE_OUT_READ": 36,
    "MESSAGE_VOICE_WAVEFORM": 37,
    "MESSAGE_MONOSPACE_TEXT": 38,
    "MESSAGE_SPOILER_TEXT": 39,
    "MESSAGE_POLL_LINE": 40,
    "MESSAGE_POLL_VOTE_BUTTON": 41,
    "MESSAGE_POLL_VOTE_BUTTON_INACTIVE": 42,
    "MESSAGE_POLL_CHECKBOX": 43,
    "MESSAGE_OUT_POLL_LINE": 44,
    "MESSAGE_OUT_POLL_VOTE_BUTTON": 45,
    "MESSAGE_OUT_POLL_VOTE_BUTTON_INACTIVE": 46,
    "MESSAGE_OUT_POLL_CHECKBOX": 47,

    "CHATS_BG": 50,
    "CHATS_ITEM_HIGHLIGHT_BG": 51,
    "CHATS_ITEM_HIGHLIGHT_FG": 52,
    "CHATS_ITEM_TITLE": 53,
    "CHATS_ITEM_TEXT": 54,
    "CHATS_ITEM_MEDIA": 55,
    "CHATS_ITEM_SEPARATOR": 56,
    "CHATS_ITEM_UNREAD_BG": 57,
    "CHATS_ITEM_UNREAD_FG": 58,
    "CHATS_ITEM_UNREAD_MUTED_BG": 59
}

enum_style = {
    "MESSAGE_FILL": 0,
    "MESSAGE_ROUND": 1,
    "MESSAGE_BORDER": 2
}

if not path.exists("../res/c/"):
    makedirs("../res/c")

for n in listdir():
    if not n.endswith(".json"):
        continue
    print(n)
    
    j = None
    with open(n, encoding="utf-8") as f:
        j = json.load(f)
    
    theme = [0]*60
    style = [0]*20
    name = j["name"]
    
    for key in enum_colors.keys():
        if not key in j:
            print("Missing key:", key);
            continue
        theme[enum_colors[key]] = int(j[key], 16);
    
    for key in enum_style.keys():
        if not key in j:
            print("Missing key:", key);
            continue
        style[enum_style[key]] = 1 if j[key] else 0;
    
    with open("../res/c/" + n[:-5], mode='wb') as f:
        name = bytes(name, "utf-8")
        f.write((len(name)).to_bytes(2, byteorder='big', signed=False))
        f.write(name)
        for i in theme:
            f.write((i).to_bytes(4, byteorder='big', signed=False))
        for i in style:
            f.write((i).to_bytes(1, byteorder='big', signed=False))
    
    print()