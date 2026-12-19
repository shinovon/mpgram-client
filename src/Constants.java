/*
Copyright (c) 2026 Arman Jussupgaliyev

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
*/
public interface Constants {
	
	// threading tasks
	int RUN_SEND_MESSAGE = 1;
	int RUN_VALIDATE_AUTH = 2;
	int RUN_IMAGES = 3;
	int RUN_LOAD_FORM = 4;
	int RUN_AUTH = 6;
	int RUN_DELETE_MESSAGE = 7;
	int RUN_RESOLVE_INVITE = 8;
	int RUN_IMPORT_INVITE = 9;
	int RUN_JOIN_CHANNEL = 10;
	int RUN_LEAVE_CHANNEL = 11;
	int RUN_CHECK_OTA = 12;
	int RUN_CHAT_UPDATES = 13;
	int RUN_SET_TYPING = 14;
	int RUN_KEEP_ALIVE = 15;
	int RUN_CLOSE_CONNECTION = 16;
	int RUN_BOT_CALLBACK = 17;
	int RUN_BAN_MEMBER = 18;
	int RUN_ZOOM_VIEW = 19;
	int RUN_PIN_MESSAGE = 20;
	int RUN_SEND_STICKER = 21;
	int RUN_INSTALL_STICKER_SET = 22;
	int RUN_LOAD_PLAYLIST = 23;
	int RUN_PLAYER_LOOP = 24;
	int RUN_CANCEL_UPDATES = 25;
	int RUN_DOWNLOAD_DOCUMENT = 26;
	int RUN_LOGOUT = 27;
	int RUN_START_PLAYER = 28;
	int RUN_OPEN_URL = 29;
	int RUN_UNINSTALL_STICKER_SET = 30;
	int RUN_RESET_SETTINGS = 31;
	int RUN_INVITE_MEMBER = 32;
	int RUN_VIEW_INVITE_LINK = 33;
	int RUN_REPAINT_CANVAS = 34;
	int RUN_START_VOICE_PLAYER = 37;
	int RUN_VOICE_LOOP = 38;
	int RUN_VOICE_RECORDER = 39;
	int RUN_SEND_VOTE = 40;
	int RUN_MARK_AS_READ = 41;

	long ZERO_CHANNEL_ID = -1000000000000L;

	// RMS
	String SETTINGS_RECORD_NAME = "mp4config";
	String AUTH_RECORD_NAME = "mp4user";
	String CACHE_RECORD_PREFIX = "mc";
	String AVATAR_RECORD_PREFIX = "mcA";
	String FOLDERS_RECORD_NAME = "mcFolders";
	String EMOJI_RECORD_PREFIX = "mcE";

	// URLs
	String DEFAULT_INSTANCE_URL = "http://mp.nnproject.cc/";
	String DEFAULT_HTTPS_INSTANCE_URL = "https://mp.nnproject.cc/";
	String API_URL = "api.php";
	String AVA_URL = "ava.php";
	String FILE_URL = "file.php";
	String VOICE_URL = "voice.php";
	String OTA_URL = "http://nnproject.cc/mp/upd.php";
	String EMOJI_URL = "http://d.nnproject.cc/mp/e/";

	String SYMEXT = "cc.nnproject.symbianext.";
	String IPC_ID = "mpgram";

	String API_VERSION = "13";
	
	String T_ME = "t.me/";
	String HTTPS_T_ME = "https://t.me/";

//#ifdef MINI
//#	boolean LITE = true;
//#else
	boolean LITE = false;
//#endif

//#ifndef NO_CHAT_CANVAS
//#ifdef NO_AVATARS
//#error avatars support is required for canvas ui
//#endif
//#endif

}
